package de.ibourk.fhir.screening;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemComponent;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetExpansionComponent;

import java.nio.file.Path;

/**
 * Data for the rendered form in docs/index.html. LHC-Forms cannot resolve the canonical ValueSet URLs, so the
 * questionnaire carries its ValueSets contained and expanded.
 */
final class DemoPage {

    static final Path DATA = Path.of("docs", "demo-data.js");

    private static final FhirContext R5 = FhirContext.forR5Cached();
    private static final String ISO_3166_1_ALPHA_2 = "http://hl7.org/fhir/ValueSet/iso3166-1-2";

    private DemoPage() {
    }

    static String script() {
        Questionnaire questionnaire = Covid19ScreeningQuestionnaire.createQuestionnaire();
        for (ValueSet valueSet : Covid19ScreeningQuestionnaire.createValueSets()) {
            valueSet.setExpansion(expand(valueSet).setTimestampElement(questionnaire.getDateElement().copy()));
            questionnaire.addContained(valueSet);
        }
        for (QuestionnaireItemComponent item : Sdc.flatten(questionnaire.getItem())) {
            if (item.hasAnswerValueSet()) {
                item.setAnswerValueSet("#" + item.getAnswerValueSet().substring(item.getAnswerValueSet().lastIndexOf('/') + 1));
            }
        }
        IParser json = R5.newJsonParser().setPrettyPrint(true);
        return "// Generated from the Java model by DemoPage.java, do not edit. Refresh: mvnw test -DupdateExamples=true\n"
                + "const DEMO = {\n"
                + "\"questionnaire\": " + json.encodeResourceToString(questionnaire) + ",\n"
                + "\"patient\": " + json.encodeResourceToString(ExampleCase.erika()) + ",\n"
                + "\"user\": " + json.encodeResourceToString(ExampleCase.antonie()) + ",\n"
                + "\"response\": " + json.encodeResourceToString(ExampleCase.response(Covid19ScreeningQuestionnaire.createQuestionnaire())) + "\n"
                + "};\n";
    }

    private static ValueSetExpansionComponent expand(ValueSet valueSet) {
        ValueSetExpansionComponent expansion = new ValueSetExpansionComponent();
        for (ConceptSetComponent include : valueSet.getCompose().getInclude()) {
            include.getConcept().forEach(c -> expansion.addContains()
                    .setSystem(include.getSystem()).setCode(c.getCode()).setDisplay(c.getDisplay()));
            for (CanonicalType included : include.getValueSet()) {
                if (!included.getValue().equals(ISO_3166_1_ALPHA_2)) {
                    throw new IllegalStateException("Don't know how to expand " + included.getValue());
                }
                // HAPI cannot expand iso3166-1-2 (a regex filter on ISO 3166), so select its two-letter codes here
                CodeSystem countries = (CodeSystem) new CommonCodeSystemsTerminologyService(R5)
                        .fetchCodeSystem(CommonCodeSystemsTerminologyService.COUNTRIES_CODESYSTEM_URL);
                countries.getConcept().stream().filter(c -> c.getCode().matches("[A-Z]{2}")).forEach(c -> expansion.addContains()
                        .setSystem(countries.getUrl()).setCode(c.getCode()).setDisplay(c.getDisplay()));
            }
        }
        return expansion;
    }
}
