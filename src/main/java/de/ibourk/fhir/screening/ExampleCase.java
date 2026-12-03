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
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemComponent;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseStatus;
import org.hl7.fhir.r5.model.Reference;
import org.hl7.fhir.r5.model.RelatedPerson;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;

import java.util.List;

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

    /** Alle Ressourcen des Falls; referenzierte Ressourcen zuerst. */
    static List<Resource> resources() {
        return List.of(erika(), antonie(), response(), signature());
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
        antonie.addName().setFamily("Grünlich").addGiven("Antonie");
        antonie.addName().setUse(NameUse.MAIDEN).setFamily("Buddenbrook").addGiven("Antonie");
        antonie.setGender(AdministrativeGender.FEMALE);
        antonie.setBirthDateElement(new DateType("1827-08-06"));
        antonie.addTelecom().setSystem(ContactPointSystem.PHONE).setValue("(0451) 122-41");
        antonie.addAddress().addLine("Mengstraße 4").setPostalCode("23552").setCity("Lübeck");
        return antonie;
    }

    static QuestionnaireResponse response() {
        QuestionnaireResponse response = new QuestionnaireResponse();
        response.setId(idOf(RESPONSE));
        response.setQuestionnaire(QUESTIONNAIRE_URL + "|" + VERSION);
        response.setStatus(QuestionnaireResponseStatus.COMPLETED);
        response.setSubject(new Reference(ERIKA));
        response.setAuthor(new Reference(ANTONIE));
        response.setSource(new Reference(ANTONIE));
        response.setAuthoredElement(new DateTimeType(SIGNED_AT));
        response.addItem(begleitperson()).addItem(kind()).addItem(unterschrift());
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

    private static QuestionnaireResponseItemComponent begleitperson() {
        QuestionnaireResponseItemComponent reise = answer("begleitperson.reise", new BooleanType(true));
        reise.getAnswerFirstRep().addItem(answer("begleitperson.reise.ziel",
                new Coding(ISO_3166_2, "DE-MV", "Mecklenburg-Vorpommern")));

        return answer("begleitperson")
                .addItem(answer("begleitperson.kontaktdaten")
                        .addItem(answer("begleitperson.kontaktdaten.nachname", new StringType("Grünlich, geb. Buddenbrook")))
                        .addItem(answer("begleitperson.kontaktdaten.vorname", new StringType("Antonie")))
                        .addItem(answer("begleitperson.kontaktdaten.geburtsdatum", new DateType("1827-08-06")))
                        .addItem(answer("begleitperson.kontaktdaten.telefon", new StringType("(0451) 122-41")))
                        .addItem(answer("begleitperson.kontaktdaten.plz-ort", new StringType("23552 Lübeck")))
                        .addItem(answer("begleitperson.kontaktdaten.strasse-hausnummer", new StringType("Mengstraße 4"))))
                .addItem(answer("begleitperson.beschwerden", new BooleanType(false)))
                .addItem(answer("begleitperson.covid-kontakt", new BooleanType(false)))
                .addItem(answer("begleitperson.quarantaene", new BooleanType(false)))
                .addItem(reise);
    }

    private static QuestionnaireResponseItemComponent kind() {
        QuestionnaireResponseItemComponent beschwerden = answer("kind.beschwerden", new BooleanType(true));
        beschwerden.getAnswerFirstRep()
                .addItem(answer("kind.beschwerden.symptome",
                        new Coding(SNOMED, "50219008", "Heiserkeit"),
                        new Coding(SNOMED, "386661006", "Fieber"),
                        new Coding(SNOMED, "21522001", "Bauchschmerz")))
                .addItem(answer("kind.beschwerden.seit", new StringType("Seit ihrem Geburtstag")));

        return answer("kind")
                .addItem(answer("kind.identifikation")
                        .addItem(answer("kind.identifikation.nachname", new StringType("Grünlich")))
                        .addItem(answer("kind.identifikation.vorname", new StringType("Erika")))
                        .addItem(answer("kind.identifikation.geburtsdatum", new DateType("1846-10-01"))))
                .addItem(beschwerden)
                .addItem(answer("kind.covid-kontakt", new BooleanType(true)))
                .addItem(answer("kind.quarantaene", new BooleanType(true)))
                .addItem(answer("kind.reise", new BooleanType(false)));
    }

    private static QuestionnaireResponseItemComponent unterschrift() {
        return answer("unterschrift")
                .addItem(answer("unterschrift.ort-datum", new StringType("Lübeck, 16.11.1852")))
                .addItem(answer("unterschrift.bestaetigung", new BooleanType(true)));
    }

    /** Antwort-Item mit beliebig vielen Antworten; ohne Werte eine Gruppe. */
    private static QuestionnaireResponseItemComponent answer(String linkId, DataType... values) {
        QuestionnaireResponseItemComponent item = new QuestionnaireResponseItemComponent().setLinkId(linkId);
        for (DataType value : values) {
            item.addAnswer().setValue(value);
        }
        return item;
    }

    private static String idOf(String reference) {
        return reference.substring(reference.indexOf('/') + 1);
    }
}
