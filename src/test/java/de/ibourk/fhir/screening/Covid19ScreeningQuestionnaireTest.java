package de.ibourk.fhir.screening;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.context.support.IValidationSupport;
import ca.uhn.fhir.parser.IParser;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.ResultSeverityEnum;
import ca.uhn.fhir.validation.SingleValidationMessage;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.PrePopulatedValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.UnknownCodeSystemWarningValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemComponent;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Offline checks: everything is built in memory, no FHIR server needed. */
class Covid19ScreeningQuestionnaireTest {

    private static final FhirContext CTX = FhirContext.forR5();
    private static final Path EXAMPLES = Path.of("examples");

    private static Questionnaire questionnaire;
    private static List<QuestionnaireItemComponent> items;

    @BeforeAll
    static void build() {
        questionnaire = Covid19ScreeningQuestionnaire.createQuestionnaire();
        items = new ArrayList<>();
        flatten(questionnaire.getItem(), items);
    }

    @Test
    void hasThreeSectionsAndUniqueLinkIds() {
        assertEquals(List.of("begleitperson", "kind", "unterschrift"),
                questionnaire.getItem().stream().map(QuestionnaireItemComponent::getLinkId).toList());
        assertEquals(items.size(), linkIds().size(), "linkIds must be unique");
    }

    @Test
    void choiceQuestionsAreBoundToTheProjectValueSets() {
        Set<String> valueSets = Covid19ScreeningQuestionnaire.createValueSets().stream()
                .map(ValueSet::getUrl).collect(Collectors.toSet());
        assertFalse(questionnaire.getDescription().isBlank(), "description must be set");
        for (QuestionnaireItemComponent item : items) {
            assertFalse(item.hasAnswerOption(), item.getLinkId() + " should use answerValueSet");
            if (item.getType() == QuestionnaireItemType.CODING) {
                assertTrue(valueSets.contains(item.getAnswerValueSet()), item.getLinkId());
            }
        }
    }

    @Test
    void followUpQuestionsDependOnAYesNoQuestion() {
        Set<String> booleanQuestions = items.stream()
                .filter(i -> i.getType() == QuestionnaireItemType.BOOLEAN)
                .map(QuestionnaireItemComponent::getLinkId).collect(Collectors.toSet());
        items.forEach(item -> item.getEnableWhen().forEach(condition -> {
            assertTrue(booleanQuestions.contains(condition.getQuestion()), item.getLinkId());
            assertTrue(condition.getAnswer() instanceof BooleanType, item.getLinkId());
        }));
    }

    @Test
    void allResourcesAreValidFhirR5() {
        FhirValidator validator = validator();
        for (Resource resource : Covid19ScreeningQuestionnaire.allResources()) {
            List<String> errors = validator.validateWithResult(resource).getMessages().stream()
                    .filter(m -> m.getSeverity().ordinal() >= ResultSeverityEnum.ERROR.ordinal())
                    .map(SingleValidationMessage::toString).toList();
            assertTrue(errors.isEmpty(), resource.fhirType() + "/" + resource.getIdPart() + ": " + errors);
        }
    }

    /** examples/ holds exactly what the program uploads. Refresh with: mvnw test -DupdateExamples=true */
    @Test
    void examplesAreUpToDate() throws IOException {
        IParser json = CTX.newJsonParser().setPrettyPrint(true);
        boolean update = Boolean.getBoolean("updateExamples");
        if (update) {
            Files.createDirectories(EXAMPLES);
            try (Stream<Path> old = Files.list(EXAMPLES)) {
                for (Path file : old.filter(f -> f.toString().endsWith(".json")).toList()) {
                    Files.delete(file);
                }
            }
        }
        Set<String> expected = new TreeSet<>();
        for (Resource resource : Covid19ScreeningQuestionnaire.allResources()) {
            Path file = EXAMPLES.resolve(resource.fhirType() + "-" + resource.getIdPart() + ".json");
            expected.add(file.getFileName().toString());
            String generated = json.encodeResourceToString(resource) + "\n";
            if (update) {
                Files.writeString(file, generated);
            } else {
                assertEquals(generated, Files.readString(file), file + " is outdated, run: mvnw test -DupdateExamples=true");
            }
        }
        try (Stream<Path> files = Files.list(EXAMPLES)) {
            assertEquals(expected, files.map(f -> f.getFileName().toString()).collect(Collectors.toCollection(TreeSet::new)),
                    "examples/ contains files the program no longer generates");
        }
    }

    /** Validator that knows the project's Questionnaire and ValueSets, so responses are checked against them. */
    static FhirValidator validator() {
        PrePopulatedValidationSupport project = new PrePopulatedValidationSupport(CTX);
        Covid19ScreeningQuestionnaire.createValueSets().forEach(project::addResource);
        Questionnaire projectQuestionnaire = Covid19ScreeningQuestionnaire.createQuestionnaire();
        // PrePopulatedValidationSupport does not serve Questionnaires, so resolve the canonical (with or without |version) here
        IValidationSupport questionnaires = new IValidationSupport() {
            @Override
            public FhirContext getFhirContext() {
                return CTX;
            }

            @Override
            public <T extends IBaseResource> T fetchResource(Class<T> type, String url) {
                String[] canonical = url == null ? new String[] {""} : url.split("\\|", 2);
                boolean match = canonical[0].equals(projectQuestionnaire.getUrl())
                        && (canonical.length == 1 || canonical[1].equals(projectQuestionnaire.getVersion()));
                return match && type.isInstance(projectQuestionnaire) ? type.cast(projectQuestionnaire) : null;
            }
        };
        // SNOMED CT and ISO 3166-2 cannot be checked offline: unknown code systems give a warning instead of an error
        UnknownCodeSystemWarningValidationSupport unknownCodeSystems = new UnknownCodeSystemWarningValidationSupport(CTX);
        unknownCodeSystems.setNonExistentCodeSystemSeverity(IValidationSupport.IssueSeverity.WARNING);
        ValidationSupportChain chain = new ValidationSupportChain(
                questionnaires,
                project,
                new DefaultProfileValidationSupport(CTX),
                new InMemoryTerminologyServerValidationSupport(CTX),
                new CommonCodeSystemsTerminologyService(CTX),
                unknownCodeSystems);
        FhirValidator validator = CTX.newValidator();
        validator.registerValidatorModule(new FhirInstanceValidator(chain));
        return validator;
    }

    private static Set<String> linkIds() {
        return items.stream().map(QuestionnaireItemComponent::getLinkId).collect(Collectors.toCollection(HashSet::new));
    }

    private static void flatten(List<QuestionnaireItemComponent> from, List<QuestionnaireItemComponent> into) {
        for (QuestionnaireItemComponent item : from) {
            into.add(item);
            flatten(item.getItem(), into);
        }
    }
}
