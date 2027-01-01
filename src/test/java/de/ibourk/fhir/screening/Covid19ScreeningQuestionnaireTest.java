package de.ibourk.fhir.screening;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.context.support.IValidationSupport;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.ResultSeverityEnum;
import ca.uhn.fhir.validation.SingleValidationMessage;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.PrePopulatedValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.UnknownCodeSystemWarningValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import org.hl7.fhir.convertors.factory.VersionConvertorFactory_40_50;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.HumanName.NameUse;
import org.hl7.fhir.r5.model.Observation;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemComponent;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.RelatedPerson;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static de.ibourk.fhir.screening.Covid19ScreeningQuestionnaire.QUESTIONNAIRE_URL;
import static de.ibourk.fhir.screening.Covid19ScreeningQuestionnaire.VERSION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Offline checks: everything is built in memory, no FHIR server needed. */
class Covid19ScreeningQuestionnaireTest {

    private static final FhirContext R5 = FhirContext.forR5Cached();
    private static final FhirContext R4 = FhirContext.forR4Cached();
    private static final Path EXAMPLES = Path.of("examples");

    private static Questionnaire questionnaire;
    private static List<QuestionnaireItemComponent> items;

    @BeforeAll
    static void build() {
        questionnaire = Covid19ScreeningQuestionnaire.createQuestionnaire();
        items = Sdc.flatten(questionnaire.getItem());
    }

    @Test
    void hasThreeSectionsAndUniqueLinkIds() {
        assertEquals(List.of("begleitperson", "kind", "unterschrift"),
                questionnaire.getItem().stream().map(QuestionnaireItemComponent::getLinkId).toList());
        assertEquals(items.size(), items.stream().map(QuestionnaireItemComponent::getLinkId).distinct().count(),
                "linkIds must be unique");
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
    void prefillsContactDataFromPatientAndRelatedPerson() {
        Map<String, List<DataType>> prefilled = Sdc.populate(questionnaire,
                Map.of("patient", ExampleCase.erika(), "user", ExampleCase.antonie()));
        Map<String, String> values = new TreeMap<>();
        prefilled.forEach((linkId, answers) -> values.put(linkId,
                answers.stream().map(DataType::primitiveValue).collect(Collectors.joining(" | "))));
        assertEquals(Map.of(
                "kind.identifikation.nachname", "Grünlich",
                "kind.identifikation.vorname", "Erika",
                "kind.identifikation.geburtsdatum", "1846-10-01",
                // the official name, not the maiden name
                "begleitperson.kontaktdaten.nachname", "Grünlich",
                "begleitperson.kontaktdaten.vorname", "Antonie",
                "begleitperson.kontaktdaten.geburtsdatum", "1827-08-06",
                "begleitperson.kontaktdaten.telefon", "(0451) 122-41",
                "begleitperson.kontaktdaten.plz-ort", "23552 Lübeck",
                "begleitperson.kontaktdaten.strasse-hausnummer", "Mengstraße 4"), values);
        // without the parent in the launch context only the child's fields are filled in
        assertEquals(Set.of("kind.identifikation.nachname", "kind.identifikation.vorname", "kind.identifikation.geburtsdatum"),
                Sdc.populate(questionnaire, Map.of("patient", ExampleCase.erika())).keySet());
    }

    @Test
    void prefillsFromRecordsThatLeaveFieldsOut() {
        Patient child = new Patient();
        child.addName().setUse(NameUse.NICKNAME).addGiven("Rika");
        child.addName().setUse(NameUse.OFFICIAL).setFamily("Grünlich").addGiven("Erika");
        RelatedPerson parent = new RelatedPerson();
        parent.addName().setUse(NameUse.MAIDEN).setFamily("Buddenbrook").addGiven("Antonie");
        parent.addName().setFamily("Grünlich").addGiven("Antonie");
        parent.addAddress().setCity("Lübeck");

        Map<String, List<DataType>> prefilled = Sdc.populate(questionnaire, Map.of("patient", child, "user", parent));
        assertEquals("Grünlich", prefilled.get("kind.identifikation.nachname").get(0).primitiveValue());
        assertEquals("Erika", prefilled.get("kind.identifikation.vorname").get(0).primitiveValue());
        assertEquals("Grünlich", prefilled.get("begleitperson.kontaktdaten.nachname").get(0).primitiveValue());
        assertEquals("Lübeck", prefilled.get("begleitperson.kontaktdaten.plz-ort").get(0).primitiveValue());

        parent.getAddressFirstRep().setCity(null).setPostalCode("23552");
        assertEquals("23552", Sdc.populate(questionnaire, Map.of("user", parent))
                .get("begleitperson.kontaktdaten.plz-ort").get(0).primitiveValue());
        parent.getAddress().clear();
        assertFalse(Sdc.populate(questionnaire, Map.of("user", parent)).containsKey("begleitperson.kontaktdaten.plz-ort"));
    }

    @Test
    void prefillPrefersTheOfficialNameWhereverItIsListed() {
        Patient child = new Patient();
        child.addName().setFamily("Other").addGiven("Rika");
        child.addName().setUse(NameUse.OFFICIAL).setFamily("Grünlich").addGiven("Erika");
        RelatedPerson parent = new RelatedPerson();
        parent.addName().setUse(NameUse.USUAL).setFamily("Other").addGiven("Toni");
        parent.addName().setUse(NameUse.OFFICIAL).setFamily("Grünlich").addGiven("Antonie");

        Map<String, List<DataType>> prefilled = Sdc.populate(questionnaire, Map.of("patient", child, "user", parent));
        assertEquals("Erika", prefilled.get("kind.identifikation.vorname").get(0).primitiveValue());
        assertEquals("Grünlich", prefilled.get("kind.identifikation.nachname").get(0).primitiveValue());
        assertEquals("Antonie", prefilled.get("begleitperson.kontaktdaten.vorname").get(0).primitiveValue());
        assertEquals("Grünlich", prefilled.get("begleitperson.kontaktdaten.nachname").get(0).primitiveValue());
    }

    /** 44169009 means loss of smell only, so loss of taste needs its own concept. */
    @Test
    void smellAndTasteAreSeparateSymptoms() {
        List<String> adult = Covid19ScreeningQuestionnaire.createValueSets().get(0).getCompose()
                .getIncludeFirstRep().getConcept().stream().map(c -> c.getCode()).toList();
        assertTrue(adult.containsAll(List.of("44169009", "36955009")), adult.toString());
    }

    @Test
    void extractsOneObservationPerAnswerAboutTheChild() {
        List<Observation> observations = Covid19ScreeningQuestionnaire.allResources().stream()
                .filter(Observation.class::isInstance).map(Observation.class::cast).toList();
        assertEquals(List.of("75325-1", "75325-1", "75325-1", "99348-5"),
                observations.stream().map(o -> o.getCode().getCodingFirstRep().getCode()).toList());
        observations.forEach(o -> assertEquals("Patient/erika-gruenlich", o.getSubject().getReference()));
    }

    @Test
    void rejectsAnswersTheQuestionnaireCannotHold() {
        assertThrows(IllegalArgumentException.class, () -> Sdc.responseItems(questionnaire,
                Map.of("kind.unbekannt", List.of(new BooleanType(true)))));
        assertThrows(IllegalArgumentException.class, () -> Sdc.responseItems(questionnaire,
                Map.of("kind.reise.ziel", List.of(new Coding("urn:iso:std:iso:3166", "FR", "Frankreich")))));
        assertThrows(IllegalArgumentException.class, () -> Sdc.responseItems(questionnaire,
                Map.of("kind", List.of(new BooleanType(true)))));
    }

    @Test
    void allResourcesAreValidFhirR5() {
        FhirValidator validator = validatorR5();
        Covid19ScreeningQuestionnaire.allResources().forEach(r -> assertTrue(errors(validator, r).isEmpty(), () -> fileName(r) + ": " + errors(validator, r)));
    }

    @Test
    void allResourcesAreValidFhirR4() {
        FhirValidator validator = validatorR4();
        Covid19ScreeningQuestionnaire.allResourcesR4().forEach(r -> assertTrue(errors(validator, r).isEmpty(), () -> fileName(r) + ": " + errors(validator, r)));
    }

    /** Guards the two tests above: without the questionnaire, the validator would skip checking the response silently. */
    @Test
    void validatorRejectsAResponseThatDoesNotMatchTheQuestionnaire() {
        QuestionnaireResponse broken = ExampleCase.response(questionnaire);
        broken.getItemFirstRep().setLinkId("unbekannt");
        assertFalse(errors(validatorR5(), broken).isEmpty());
        assertFalse(errors(validatorR4(), VersionConvertorFactory_40_50.convertResource(broken)).isEmpty());
    }

    /**
     * examples/ holds exactly what the program uploads, R4 in examples/r4, and docs/demo-data.js feeds the rendered form.
     * Refresh with: mvnw test -DupdateExamples=true
     */
    @Test
    void generatedFilesAreUpToDate() throws IOException {
        Map<Path, String> expected = new TreeMap<>();
        Covid19ScreeningQuestionnaire.allResources().forEach(r -> expected.put(EXAMPLES.resolve(fileName(r)), json(R5, r)));
        Covid19ScreeningQuestionnaire.allResourcesR4().forEach(r -> expected.put(EXAMPLES.resolve("r4").resolve(fileName(r)), json(R4, r)));

        if (Boolean.getBoolean("updateExamples")) {
            String demoData = DemoPage.script(); // build everything before deleting anything
            try (Stream<Path> old = Files.walk(EXAMPLES)) {
                for (Path file : old.filter(f -> f.toString().endsWith(".json")).toList()) {
                    Files.delete(file);
                }
            }
            expected.put(DemoPage.DATA, demoData);
            for (Map.Entry<Path, String> file : expected.entrySet()) {
                Files.createDirectories(file.getKey().getParent());
                Files.writeString(file.getKey(), file.getValue());
            }
            expected.remove(DemoPage.DATA);
        }
        assertEquals(DemoPage.script(), Files.readString(DemoPage.DATA), DemoPage.DATA + " is outdated, run: mvnw test -DupdateExamples=true");
        for (Map.Entry<Path, String> file : expected.entrySet()) {
            assertEquals(file.getValue(), Files.readString(file.getKey()),
                    file.getKey() + " is outdated, run: mvnw test -DupdateExamples=true");
        }
        try (Stream<Path> files = Files.walk(EXAMPLES)) {
            assertEquals(expected.keySet(), files.filter(f -> f.toString().endsWith(".json")).collect(Collectors.toCollection(TreeSet::new)),
                    "examples/ contains files the program no longer generates");
        }
    }

    private static List<String> errors(FhirValidator validator, IBaseResource resource) {
        return validator.validateWithResult(resource).getMessages().stream()
                .filter(m -> m.getSeverity().ordinal() >= ResultSeverityEnum.ERROR.ordinal())
                .map(SingleValidationMessage::toString).toList();
    }

    private static FhirValidator validatorR5() {
        return validator(R5, Covid19ScreeningQuestionnaire.createValueSets(), questionnaire);
    }

    private static FhirValidator validatorR4() {
        List<IBaseResource> valueSets = Covid19ScreeningQuestionnaire.createValueSets().stream()
                .map(VersionConvertorFactory_40_50::convertResource).collect(Collectors.toList());
        return validator(R4, valueSets, VersionConvertorFactory_40_50.convertResource(questionnaire));
    }

    /** Validator that knows the project's Questionnaire and ValueSets, so responses are checked against them. */
    private static FhirValidator validator(FhirContext ctx, List<? extends IBaseResource> valueSets, IBaseResource projectQuestionnaire) {
        PrePopulatedValidationSupport project = new PrePopulatedValidationSupport(ctx);
        valueSets.forEach(project::addResource);
        // PrePopulatedValidationSupport does not serve Questionnaires, so resolve the canonical (with or without |version) here
        IValidationSupport questionnaires = new IValidationSupport() {
            @Override
            public FhirContext getFhirContext() {
                return ctx;
            }

            @Override
            public <T extends IBaseResource> T fetchResource(Class<T> type, String url) {
                String[] canonical = url == null ? new String[] {""} : url.split("\\|", 2);
                boolean match = canonical[0].equals(QUESTIONNAIRE_URL) && (canonical.length == 1 || canonical[1].equals(VERSION));
                return match && type.isInstance(projectQuestionnaire) ? type.cast(projectQuestionnaire) : null;
            }
        };
        // SNOMED CT and ISO 3166-2 cannot be checked offline: unknown code systems give a warning instead of an error
        UnknownCodeSystemWarningValidationSupport unknownCodeSystems = new UnknownCodeSystemWarningValidationSupport(ctx);
        unknownCodeSystems.setNonExistentCodeSystemSeverity(IValidationSupport.IssueSeverity.WARNING);
        ValidationSupportChain chain = new ValidationSupportChain(
                questionnaires,
                project,
                new DefaultProfileValidationSupport(ctx),
                new InMemoryTerminologyServerValidationSupport(ctx),
                new CommonCodeSystemsTerminologyService(ctx),
                unknownCodeSystems);
        FhirValidator validator = ctx.newValidator();
        validator.registerValidatorModule(new FhirInstanceValidator(chain));
        return validator;
    }

    private static String fileName(IBaseResource resource) {
        return resource.fhirType() + "-" + resource.getIdElement().getIdPart() + ".json";
    }

    private static String json(FhirContext ctx, IBaseResource resource) {
        return ctx.newJsonParser().setPrettyPrint(true).encodeResourceToString(resource) + "\n";
    }
}
