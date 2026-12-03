package de.ibourk.fhir.screening;

import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.ContactPoint.ContactPointSystem;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.DateType;
import org.hl7.fhir.r5.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r5.model.HumanName.NameUse;
import org.hl7.fhir.r5.model.InstantType;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Provenance;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseStatus;
import org.hl7.fhir.r5.model.Reference;
import org.hl7.fhir.r5.model.RelatedPerson;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static de.ibourk.fhir.screening.Covid19ScreeningQuestionnaire.ISO_3166_2;
import static de.ibourk.fhir.screening.Covid19ScreeningQuestionnaire.QUESTIONNAIRE_URL;
import static de.ibourk.fhir.screening.Covid19ScreeningQuestionnaire.SNOMED;
import static de.ibourk.fhir.screening.Covid19ScreeningQuestionnaire.VERSION;

/**
 * Beispielfall: Antonie Grünlich füllt den Fragebogen für ihre Tochter Erika aus und unterschreibt ihn.
 * Beide sind Figuren aus Thomas Manns Roman „Buddenbrooks“; alle Daten sind fiktiv.
 */
final class ExampleCase {

    private static final String ERIKA = "Patient/erika-gruenlich";
    private static final String ANTONIE = "RelatedPerson/antonie-gruenlich";
    private static final String RESPONSE = "QuestionnaireResponse/covid19-screening-erika-gruenlich";
    private static final String SIGNED_AT = "1852-11-16T10:00:00Z";

    private ExampleCase() {
    }

    /** Alle Ressourcen des Falls; referenzierte Ressourcen zuerst, danach die aus der Antwort extrahierten Observations. */
    static List<Resource> resources() {
        Questionnaire questionnaire = Covid19ScreeningQuestionnaire.createQuestionnaire();
        QuestionnaireResponse response = response(questionnaire);
        List<Resource> all = new ArrayList<>(List.of(erika(), antonie(), response, signature()));
        all.addAll(Sdc.extractObservations(questionnaire, response));
        return all;
    }

    static Patient erika() {
        Patient erika = new Patient();
        erika.setId(idOf(ERIKA));
        erika.addName().setFamily("Grünlich").addGiven("Erika");
        erika.setGender(AdministrativeGender.FEMALE);
        erika.setBirthDateElement(new DateType("1846-10-01"));
        return erika;
    }

    static RelatedPerson antonie() {
        RelatedPerson antonie = new RelatedPerson();
        antonie.setId(idOf(ANTONIE));
        antonie.setPatient(new Reference(ERIKA));
        antonie.addRelationship(new CodeableConcept(
                new Coding("http://terminology.hl7.org/CodeSystem/v3-RoleCode", "MTH", "mother")));
        antonie.addName().setUse(NameUse.OFFICIAL).setFamily("Grünlich").addGiven("Antonie");
        antonie.addName().setUse(NameUse.MAIDEN).setFamily("Buddenbrook").addGiven("Antonie");
        antonie.setGender(AdministrativeGender.FEMALE);
        antonie.setBirthDateElement(new DateType("1827-08-06"));
        antonie.addTelecom().setSystem(ContactPointSystem.PHONE).setValue("(0451) 122-41");
        antonie.addAddress().addLine("Mengstraße 4").setPostalCode("23552").setCity("Lübeck");
        return antonie;
    }

    /** Die Stammdaten kommen per SDC-Vorausfüllung aus Patient und RelatedPerson, den Rest beantwortet Antonie. */
    static QuestionnaireResponse response(Questionnaire questionnaire) {
        Map<String, List<DataType>> answers = new HashMap<>(
                Sdc.populate(questionnaire, Map.of("patient", erika(), "user", antonie())));
        answers.put("begleitperson.beschwerden", List.of(new BooleanType(false)));
        answers.put("begleitperson.covid-kontakt", List.of(new BooleanType(false)));
        answers.put("begleitperson.quarantaene", List.of(new BooleanType(false)));
        answers.put("begleitperson.reise", List.of(new BooleanType(true)));
        answers.put("begleitperson.reise.ziel", List.of(new Coding(ISO_3166_2, "DE-MV", "Mecklenburg-Vorpommern")));
        answers.put("kind.beschwerden", List.of(new BooleanType(true)));
        answers.put("kind.beschwerden.symptome", List.of(
                new Coding(SNOMED, "50219008", "Heiserkeit"),
                new Coding(SNOMED, "386661006", "Fieber"),
                new Coding(SNOMED, "21522001", "Bauchschmerz")));
        answers.put("kind.beschwerden.seit", List.of(new StringType("Seit ihrem Geburtstag")));
        answers.put("kind.covid-kontakt", List.of(new BooleanType(true)));
        answers.put("kind.quarantaene", List.of(new BooleanType(true)));
        answers.put("kind.reise", List.of(new BooleanType(false)));
        answers.put("unterschrift.ort-datum", List.of(new StringType("Lübeck, 16.11.1852")));
        answers.put("unterschrift.bestaetigung", List.of(new BooleanType(true)));

        QuestionnaireResponse response = new QuestionnaireResponse();
        response.setId(idOf(RESPONSE));
        response.setQuestionnaire(QUESTIONNAIRE_URL + "|" + VERSION);
        response.setStatus(QuestionnaireResponseStatus.COMPLETED);
        response.setSubject(new Reference(ERIKA));
        response.setAuthor(new Reference(ANTONIE));
        response.setSource(new Reference(ANTONIE));
        response.setAuthoredElement(new DateTimeType(SIGNED_AT));
        response.setItem(Sdc.responseItems(questionnaire, answers));
        return response;
    }

    /** Digitale Unterschrift: Antonie bestätigt (verifier) die Angaben im ausgefüllten Fragebogen. */
    static Provenance signature() {
        Provenance provenance = new Provenance();
        provenance.setId("signatur-" + idOf(RESPONSE));
        provenance.addTarget(new Reference(RESPONSE));
        provenance.setRecordedElement(new InstantType(SIGNED_AT));
        provenance.addAgent()
                .setType(new CodeableConcept(new Coding(
                        "http://terminology.hl7.org/CodeSystem/provenance-participant-type", "verifier", "Verifier")))
                .setWho(new Reference(ANTONIE));
        provenance.addSignature()
                .addType(new Coding("urn:iso-astm:E1762-95:2013", "1.2.840.10065.1.12.1.5", "Verification Signature"))
                .setWhenElement(new InstantType(SIGNED_AT))
                .setWho(new Reference(ANTONIE));
        return provenance;
    }

    private static String idOf(String reference) {
        return reference.substring(reference.indexOf('/') + 1);
    }
}
