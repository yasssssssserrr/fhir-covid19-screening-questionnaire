package de.ibourk.fhir.screening;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.fhirpath.IFhirPath;
import ca.uhn.fhir.fhirpath.IFhirPathEvaluationContext;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.Enumerations.ObservationStatus;
import org.hl7.fhir.r5.model.Expression;
import org.hl7.fhir.r5.model.Observation;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemComponent;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemComponent;
import org.hl7.fhir.r5.model.Reference;
import org.hl7.fhir.r5.model.Resource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Kleine Umsetzung von HL7 SDC (Structured Data Capture) für diesen Fragebogen: Vorausfüllen über
 * {@code initialExpression} ($populate), Aufbau der QuestionnaireResponse entlang der Fragebogenstruktur und
 * beobachtungsbasiertes $extract.
 */
final class Sdc {

    private static final String SDC = "http://hl7.org/fhir/uv/sdc/StructureDefinition/";
    static final String LAUNCH_CONTEXT = SDC + "sdc-questionnaire-launchContext";
    static final String INITIAL_EXPRESSION = SDC + "sdc-questionnaire-initialExpression";
    static final String OBSERVATION_EXTRACT = SDC + "sdc-questionnaire-observationExtract";
    static final String LAUNCH_CONTEXT_CODES = "http://hl7.org/fhir/uv/sdc/CodeSystem/launchContext";
    private static final String OBSERVATION_CATEGORY = "http://terminology.hl7.org/CodeSystem/observation-category";

    private Sdc() {
    }

    /**
     * $populate: wertet die initialExpression jedes Items aus. Fehlt eine Launch-Kontext-Variable, bleiben die
     * Items, die sie brauchen, leer.
     *
     * @param launchContext Ressourcen der Launch-Kontext-Variablen, z.B. {@code "patient"} für {@code %patient}
     * @return vorausgefüllte Antworten je linkId
     */
    static Map<String, List<DataType>> populate(Questionnaire questionnaire, Map<String, Resource> launchContext) {
        IFhirPath fhirPath = FhirContext.forR5Cached().newFhirPath();
        fhirPath.setEvaluationContext(new IFhirPathEvaluationContext() {
            @Override
            public List<IBase> resolveConstant(Object appContext, String name, ConstantEvaluationMode mode) {
                Resource resource = launchContext.get(name.startsWith("%") ? name.substring(1) : name);
                return resource == null ? List.of() : List.of(resource);
            }
        });
        Map<String, List<DataType>> answers = new LinkedHashMap<>();
        for (QuestionnaireItemComponent item : flatten(questionnaire.getItem())) {
            if (item.hasExtension(INITIAL_EXPRESSION)) {
                Expression expression = (Expression) item.getExtensionByUrl(INITIAL_EXPRESSION).getValue();
                List<DataType> values = fhirPath.evaluate(new QuestionnaireResponse(), expression.getExpression(), DataType.class);
                if (!values.isEmpty()) {
                    answers.put(item.getLinkId(), values);
                }
            }
        }
        return answers;
    }

    /**
     * Baut die Antwort-Items in Reihenfolge und Verschachtelung des Fragebogens: Gruppen enthalten ihre Items,
     * Folgefragen hängen an der Antwort ihrer Frage.
     *
     * @throws IllegalArgumentException für linkIds, die der Fragebogen nicht kennt, Antworten auf Gruppen und
     *                                  Folgefragen ohne Antwort auf ihre Frage; enableWhen prüft erst der Validator
     */
    static List<QuestionnaireResponseItemComponent> responseItems(Questionnaire questionnaire, Map<String, List<DataType>> answers) {
        Set<String> unknown = new HashSet<>(answers.keySet());
        flatten(questionnaire.getItem()).forEach(item -> unknown.remove(item.getLinkId()));
        if (!unknown.isEmpty()) {
            throw new IllegalArgumentException("Answers for linkIds that are not in the questionnaire: " + unknown);
        }
        return responseItems(questionnaire.getItem(), answers);
    }

    /** Beobachtungsbasiertes $extract: eine Observation je Antwort auf ein Item mit observationExtract = true. */
    static List<Observation> extractObservations(Questionnaire questionnaire, QuestionnaireResponse response) {
        Map<String, Coding> codes = new LinkedHashMap<>();
        for (QuestionnaireItemComponent item : flatten(questionnaire.getItem())) {
            if (item.hasExtension(OBSERVATION_EXTRACT)
                    && ((BooleanType) item.getExtensionByUrl(OBSERVATION_EXTRACT).getValue()).booleanValue()) {
                codes.put(item.getLinkId(), item.getCodeFirstRep());
            }
        }
        List<Observation> observations = new ArrayList<>();
        for (QuestionnaireResponseItemComponent item : flattenResponse(response.getItem())) {
            Coding code = codes.get(item.getLinkId());
            if (code == null) {
                continue;
            }
            for (QuestionnaireResponseItemAnswerComponent answer : item.getAnswer()) {
                Observation observation = new Observation();
                observation.setId(response.getIdPart() + "-obs-" + (observations.size() + 1));
                observation.setStatus(ObservationStatus.FINAL);
                observation.addCategory(new CodeableConcept(new Coding(OBSERVATION_CATEGORY, "survey", "Survey")));
                observation.setCode(new CodeableConcept(code.copy()));
                observation.setSubject(response.getSubject().copy());
                observation.setEffective(response.getAuthoredElement().copy());
                observation.addPerformer(response.getAuthor().copy());
                observation.addDerivedFrom(new Reference(response.fhirType() + "/" + response.getIdPart()));
                // Observation.value[x] kennt kein Coding, nur CodeableConcept
                DataType value = answer.getValue();
                observation.setValue(value instanceof Coding coding ? new CodeableConcept(coding.copy()) : value.copy());
                observations.add(observation);
            }
        }
        return observations;
    }

    /** Alle Items des Fragebogens in Dokumentreihenfolge. */
    static List<QuestionnaireItemComponent> flatten(List<QuestionnaireItemComponent> items) {
        List<QuestionnaireItemComponent> all = new ArrayList<>();
        for (QuestionnaireItemComponent item : items) {
            all.add(item);
            all.addAll(flatten(item.getItem()));
        }
        return all;
    }

    private static List<QuestionnaireResponseItemComponent> responseItems(
            List<QuestionnaireItemComponent> items, Map<String, List<DataType>> answers) {
        List<QuestionnaireResponseItemComponent> result = new ArrayList<>();
        for (QuestionnaireItemComponent item : items) {
            List<DataType> values = answers.getOrDefault(item.getLinkId(), List.of());
            List<QuestionnaireResponseItemComponent> children = responseItems(item.getItem(), answers);
            if (values.isEmpty() && children.isEmpty()) {
                continue;
            }
            QuestionnaireResponseItemComponent responseItem = new QuestionnaireResponseItemComponent().setLinkId(item.getLinkId());
            if (item.getType() == QuestionnaireItemType.GROUP) {
                if (!values.isEmpty()) {
                    throw new IllegalArgumentException(item.getLinkId() + " is a group and cannot be answered");
                }
                responseItem.setItem(children);
            } else if (values.isEmpty()) {
                throw new IllegalArgumentException("Follow-up answered, but question " + item.getLinkId() + " is not");
            } else {
                values.forEach(value -> responseItem.addAnswer().setValue(value.copy()));
                responseItem.getAnswerFirstRep().setItem(children);
            }
            result.add(responseItem);
        }
        return result;
    }

    private static List<QuestionnaireResponseItemComponent> flattenResponse(List<QuestionnaireResponseItemComponent> items) {
        List<QuestionnaireResponseItemComponent> all = new ArrayList<>();
        for (QuestionnaireResponseItemComponent item : items) {
            all.add(item);
            all.addAll(flattenResponse(item.getItem()));
            item.getAnswer().forEach(answer -> all.addAll(flattenResponse(answer.getItem())));
        }
        return all;
    }
}
