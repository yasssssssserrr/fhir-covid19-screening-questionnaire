package org.example;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r5.model.*;
import org.hl7.fhir.r5.model.Questionnaire.*;
import org.hl7.fhir.r5.model.QuestionnaireResponse.*;

import java.util.Date;

/**
 * HAPI FHIR R5 Implementation für COVID-19 Screening Fragebogen
 */
public class Covid19ScreeningQuestionnaire {

    private final FhirContext ctx;
    private final IGenericClient client;

    public Covid19ScreeningQuestionnaire(String serverBase) {
        // FHIR Context initialisieren
        this.ctx = FhirContext.forR5();
        this.client = ctx.newRestfulGenericClient(serverBase);
    }

    /**
     * Erstellt das Questionnaire für COVID-19 Screening
     */
    public Questionnaire createQuestionnaire() {
        Questionnaire q = new Questionnaire();
        q.setUrl("https://www.uksh.de/uksh_media/Corona/Patientenfragebogen_zur_Erfassung_des_Risikos_der_Infektion_mit_SARS_CoV_2_vor_station%C3%A4rer_Aufnahme_oder_ambulanten_Besuchen_am_UKSH_20210126-p-526218.docx");
        q.setVersion("001/07.2020");
        q.setName("COVID19ScreeningKinder");
        q.setTitle("Kinder-Fragebogen zur Erfassung des Risikos der Infektion mit SARS CoV-2");
        q.setStatus(Enumerations.PublicationStatus.ACTIVE);
        q.setDate(new Date());
        q.setPublisher("UKSH - Universitätsklinikum Schleswig-Holstein");

        // LOINC Code für COVID-19 Screening
        Coding loincCode = new Coding()
                .setSystem("http://loinc.org")
                .setCode("99357-6")
                .setDisplay("COVID-19 health questions panel");
        q.addCode(loincCode);

        // Begleitperson Sektion
        QuestionnaireItemComponent begleitperson = createBegleitpersonSection();
        q.addItem(begleitperson);

        // Kind Sektion
        QuestionnaireItemComponent kind = createKindSection();
        q.addItem(kind);

        // Unterschrift Sektion
        QuestionnaireItemComponent unterschrift = createUnterschriftSection();
        q.addItem(unterschrift);

        return q;
    }

    /**
     * Erstellt die Begleitperson-Sektion
     */
    private QuestionnaireItemComponent createBegleitpersonSection() {
        QuestionnaireItemComponent begleitperson = new QuestionnaireItemComponent()
                .setLinkId("begleitperson")
                .setText("Abfrage begleitendes Elternteil")
                .setType(QuestionnaireItemType.GROUP)
                .setRequired(true);

        // Kontaktdaten
        begleitperson.addItem(createKontaktdaten("begleitperson"));

        // Frage 1: Beschwerden
        begleitperson.addItem(createBeschwerdenFrage("begleitperson", false));

        // Frage 2: COVID-Kontakt
        begleitperson.addItem(createCovidKontaktFrage("begleitperson"));

        // Frage 3: Quarantäne
        begleitperson.addItem(createQuarantäneFrage("begleitperson"));

        // Frage 4: Reise
        begleitperson.addItem(createReiseFrage("begleitperson"));

        return begleitperson;
    }

    /**
     * Erstellt die Kind-Sektion
     */
    private QuestionnaireItemComponent createKindSection() {
        QuestionnaireItemComponent kind = new QuestionnaireItemComponent()
                .setLinkId("kind")
                .setText("Abfrage Kind")
                .setType(QuestionnaireItemType.GROUP)
                .setRequired(true);

        // Identifikation
        kind.addItem(createKindIdentifikation());

        // Frage 1: Beschwerden (mit Kinder-spezifischen Symptomen)
        kind.addItem(createBeschwerdenFrage("kind", true));

        // Frage 2: COVID-Kontakt
        kind.addItem(createCovidKontaktFrage("kind"));

        // Frage 3: Quarantäne
        kind.addItem(createQuarantäneFrage("kind"));

        // Frage 4: Reise
        kind.addItem(createReiseFrage("kind"));

        return kind;
    }

    /**
     * Erstellt Kontaktdaten-Gruppe
     */
    private QuestionnaireItemComponent createKontaktdaten(String prefix) {
        QuestionnaireItemComponent kontakt = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".kontakt")
                .setText("Kontaktdaten " + (prefix.equals("kind") ? "Kind" : "Begleitperson"))
                .setType(QuestionnaireItemType.GROUP)
                .setRequired(true);

        kontakt.addItem(new QuestionnaireItemComponent()
                .setLinkId(prefix + ".kontakt.name")
                .setText("Name")
                .setType(QuestionnaireItemType.STRING)
                .setRequired(true));

        kontakt.addItem(new QuestionnaireItemComponent()
                .setLinkId(prefix + ".kontakt.vorname")
                .setText("Vorname")
                .setType(QuestionnaireItemType.STRING)
                .setRequired(true));

        kontakt.addItem(new QuestionnaireItemComponent()
                .setLinkId(prefix + ".kontakt.geburtsdatum")
                .setText("Geburtsdatum")
                .setType(QuestionnaireItemType.DATE)
                .setRequired(true));

        if (prefix.equals("begleitperson")) {
            kontakt.addItem(new QuestionnaireItemComponent()
                    .setLinkId(prefix + ".kontakt.telefon")
                    .setText("Telefonnummer")
                    .setType(QuestionnaireItemType.STRING)
                    .setRequired(true));

            kontakt.addItem(new QuestionnaireItemComponent()
                    .setLinkId(prefix + ".kontakt.plz")
                    .setText("PLZ/Ort")
                    .setType(QuestionnaireItemType.STRING)
                    .setRequired(true));

            kontakt.addItem(new QuestionnaireItemComponent()
                    .setLinkId(prefix + ".kontakt.strasse")
                    .setText("Straße/Hausnummer")
                    .setType(QuestionnaireItemType.STRING)
                    .setRequired(true));
        }

        return kontakt;
    }

    /**
     * Erstellt Kind-Identifikation
     */
    private QuestionnaireItemComponent createKindIdentifikation() {
        QuestionnaireItemComponent ident = new QuestionnaireItemComponent()
                .setLinkId("kind.kontakt")
                .setText("Identifikation Kind")
                .setType(QuestionnaireItemType.GROUP)
                .setRequired(true);

        ident.addItem(new QuestionnaireItemComponent()
                .setLinkId("kind.kontakt.name")
                .setText("Name")
                .setType(QuestionnaireItemType.STRING)
                .setRequired(true));

        ident.addItem(new QuestionnaireItemComponent()
                .setLinkId("kind.kontakt.vorname")
                .setText("Vorname")
                .setType(QuestionnaireItemType.STRING)
                .setRequired(true));

        ident.addItem(new QuestionnaireItemComponent()
                .setLinkId("kind.kontakt.geburtsdatum")
                .setText("Geburtsdatum")
                .setType(QuestionnaireItemType.DATE)
                .setRequired(true));

        return ident;
    }

    /**
     * Erstellt Beschwerden-Frage mit Symptomen
     */
    private QuestionnaireItemComponent createBeschwerdenFrage(String prefix, boolean isKind) {
        QuestionnaireItemComponent frage = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".frage1")
                .setText(isKind ?
                        "Hat bzw. hatte Ihr Kind in den letzten 14 Tagen neu aufgetretene Beschwerden?" :
                        "Haben bzw. hatten Sie in den letzten 14 Tagen neu aufgetretene Beschwerden?")
                .setType(QuestionnaireItemType.CODING)
                .setRequired(true);

        // Ja/Nein Antwortoptionen
        frage.addAnswerOption(new QuestionnaireItemAnswerOptionComponent()
                .setValue(new Coding()
                        .setSystem("http://terminology.hl7.org/CodeSystem/v2-0136")
                        .setCode("N")
                        .setDisplay("Nein")));

        frage.addAnswerOption(new QuestionnaireItemAnswerOptionComponent()
                .setValue(new Coding()
                        .setSystem("http://terminology.hl7.org/CodeSystem/v2-0136")
                        .setCode("Y")
                        .setDisplay("Ja")));

        // Symptome-Unterfrage
        QuestionnaireItemComponent symptome = createSymptomeUnterfrage(prefix, isKind);
        frage.addItem(symptome);

        // "Seit wann"-Unterfrage
        QuestionnaireItemComponent seit = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".frage1.seit")
                .setText(isKind ? "Seit wann fühlt es sich krank?" : "Seit wann fühlen Sie sich krank?")
                .setType(QuestionnaireItemType.STRING) // Changed to STRING
                .setRequired(false);

        seit.addEnableWhen(new QuestionnaireItemEnableWhenComponent()
                .setQuestion(prefix + ".frage1")
                .setOperator(QuestionnaireItemOperator.EQUAL)
                .setAnswer(new Coding()
                        .setSystem("http://terminology.hl7.org/CodeSystem/v2-0136")
                        .setCode("Y")));

        frage.addItem(seit);

        return frage;
    }

    /**
     * Erstellt Symptome-Unterfrage
     */
    private QuestionnaireItemComponent createSymptomeUnterfrage(String prefix, boolean isKind) {
        QuestionnaireItemComponent symptome = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".frage1.symptome")
                .setText("Welche Beschwerden?")
                .setType(QuestionnaireItemType.CODING)
                .setRequired(false)
                .setRepeats(true);

        symptome.addEnableWhen(new QuestionnaireItemEnableWhenComponent()
                .setQuestion(prefix + ".frage1")
                .setOperator(QuestionnaireItemOperator.EQUAL)
                .setAnswer(new Coding()
                        .setSystem("http://terminology.hl7.org/CodeSystem/v2-0136")
                        .setCode("Y")));

        // Gemeinsame Symptome
        addSymptom(symptome, "49727002", "Husten");
        addSymptom(symptome, "50219008", "Heiserkeit");
        addSymptom(symptome, "68962001", "Gliederschmerz");
        addSymptom(symptome, "25064002", "Kopfschmerz");
        addSymptom(symptome, "386661006", "Fieber");
        addSymptom(symptome, "267036007", "Luftnot");

        if (isKind) {
            // Kinder-spezifische Symptome (< 5 Jahre)
            addSymptom(symptome, "21522001", "Bauchschmerz");
            addSymptom(symptome, "62315008", "Durchfall");
            addSymptom(symptome, "422587007", "Übelkeit/Erbrechen");
        } else {
            // Erwachsenen-spezifische Symptome
            addSymptom(symptome, "62315008", "Durchfall");
            addSymptom(symptome, "44169009", "Geruchs-/Geschmacksstörungen");
            addSymptom(symptome, "422587007", "Übelkeit/Erbrechen");
            addSymptom(symptome, "40917007", "Verwirrtheit");
        }

        return symptome;
    }

    /**
     * Fügt ein Symptom als Antwortoption hinzu
     */
    private void addSymptom(QuestionnaireItemComponent item, String code, String display) {
        item.addAnswerOption(new QuestionnaireItemAnswerOptionComponent()
                .setValue(new Coding()
                        .setSystem("http://snomed.info/sct")
                        .setCode(code)
                        .setDisplay(display)));
    }

    /**
     * Erstellt COVID-Kontakt Frage
     */
    private QuestionnaireItemComponent createCovidKontaktFrage(String prefix) {
        QuestionnaireItemComponent frage = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".frage2")
                .setText(prefix.equals("kind") ?
                        "Hatte Ihr Kind in den letzten 14 Tagen einen persönlichen Kontakt (z.B. Gespräch, Umarmung) mit einer Person von der Sie wissen, dass das Coronavirus sicher in einem Labor nachgewiesen wurde?" :
                        "Hatten Sie in den letzten 14 Tagen einen persönlichen Kontakt (z.B. Gespräch, Umarmung) mit einer Person von der Sie wissen, dass das Coronavirus sicher in einem Labor nachgewiesen wurde?")
                .setType(QuestionnaireItemType.CODING)
                .setRequired(true);

        addJaNeinAntworten(frage);
        return frage;
    }

    /**
     * Erstellt Quarantäne Frage
     */
    private QuestionnaireItemComponent createQuarantäneFrage(String prefix) {
        QuestionnaireItemComponent frage = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".frage3")
                .setText(prefix.equals("kind") ?
                        "Befindet sich Ihr Kind derzeit in einer angeordneten Quarantäne?" :
                        "Befinden Sie sich derzeit in einer angeordneten Quarantäne?")
                .setType(QuestionnaireItemType.CODING)
                .setRequired(true);

        addJaNeinAntworten(frage);
        return frage;
    }

    /**
     * Erstellt Reise Frage
     */
    private QuestionnaireItemComponent createReiseFrage(String prefix) {
        QuestionnaireItemComponent frage = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".frage4")
                .setText(prefix.equals("kind") ?
                        "War Ihr Kind in den letzten 2 Wochen verreist?" :
                        "Waren Sie in den letzten 2 Wochen verreist?")
                .setType(QuestionnaireItemType.CODING)
                .setRequired(true);

        addJaNeinAntworten(frage);

        // Reiseziel Unterfrage
        QuestionnaireItemComponent ziel = new QuestionnaireItemComponent()
                .setLinkId(prefix + ".frage4.ziel")
                .setText("Welches Land/Bundesland?")
                .setType(QuestionnaireItemType.STRING)
                .setRequired(false);

        ziel.addEnableWhen(new QuestionnaireItemEnableWhenComponent()
                .setQuestion(prefix + ".frage4")
                .setOperator(QuestionnaireItemOperator.EQUAL)
                .setAnswer(new Coding()
                        .setSystem("http://terminology.hl7.org/CodeSystem/v2-0136")
                        .setCode("Y")));

        frage.addItem(ziel);
        return frage;
    }

    /**
     * Erstellt Unterschrift Sektion
     */
    private QuestionnaireItemComponent createUnterschriftSection() {
        QuestionnaireItemComponent unterschrift = new QuestionnaireItemComponent()
                .setLinkId("unterschrift")
                .setText("Rechtliche Bestätigung")
                .setType(QuestionnaireItemType.GROUP)
                .setRequired(true);

        unterschrift.addItem(new QuestionnaireItemComponent()
                .setLinkId("unterschrift.ort")
                .setText("Ort/Datum")
                .setType(QuestionnaireItemType.STRING)
                .setRequired(true));

        unterschrift.addItem(new QuestionnaireItemComponent()
                .setLinkId("unterschrift.bestaetigung")
                .setText("Ich bestätige, dass alle Angaben wahrheitsgemäß sind und mir die rechtlichen Konsequenzen falscher Angaben bewusst sind.")
                .setType(QuestionnaireItemType.BOOLEAN)
                .setRequired(true));

        return unterschrift;
    }

    /**
     * Fügt Ja/Nein Antwortoptionen hinzu
     */
    private void addJaNeinAntworten(QuestionnaireItemComponent item) {
        item.addAnswerOption(new QuestionnaireItemAnswerOptionComponent()
                .setValue(new Coding()
                        .setSystem("http://terminology.hl7.org/CodeSystem/v2-0136")
                        .setCode("N")
                        .setDisplay("Nein")));

        item.addAnswerOption(new QuestionnaireItemAnswerOptionComponent()
                .setValue(new Coding()
                        .setSystem("http://terminology.hl7.org/CodeSystem/v2-0136")
                        .setCode("Y")
                        .setDisplay("Ja")));
    }

    /**
     * Speichert das Questionnaire auf dem FHIR Server
     */
    public String saveQuestionnaire(Questionnaire questionnaire) {
        MethodOutcome outcome = client.create().resource(questionnaire).execute();
        String id = outcome.getId().getIdPart();
        System.out.println("Questionnaire gespeichert: " + id);
        return id;
    }

    /**
     * Erstellt eine QuestionnaireResponse
     */
    public QuestionnaireResponse createResponse(
            String questionnaireUrl,
            Patient kind,
            RelatedPerson begleitperson) {

        QuestionnaireResponse response = new QuestionnaireResponse();
        response.setQuestionnaire(questionnaireUrl);
        response.setStatus(QuestionnaireResponseStatus.COMPLETED);
        response.setAuthored(new Date());
        response.setSubject(new Reference(kind));
        response.setAuthor(new Reference(begleitperson));

        return response;
    }

    /**
     * Speichert eine QuestionnaireResponse auf dem FHIR Server
     */
    public void saveResponse(QuestionnaireResponse response) {
        MethodOutcome outcome = client.create()
                .resource(response)
                .execute();
        String id = outcome.getId().getIdPart();
        System.out.println("QuestionnaireResponse gespeichert: " + id);
    }
    /**
     * Erstellt eine Provenance-Ressource als digitale Unterschrift (
     * @param responseId Die ID der QuestionnaireResponse, die unterschrieben wird.
     * @param verifierId Die ID der Person (RelatedPerson), die unterschreibt.
     * @param timestamp  Der Zeitpunkt der Unterschrift (als String, z.B. "1852-11-16T10:00:00Z").
     */
    public void signResponse(String responseId, String verifierId, String timestamp) {
        Provenance provenance = new Provenance();

        // 1. Target: Was wird unterschrieben?
        provenance.addTarget(new Reference("QuestionnaireResponse/" + responseId));

        // 2. Recorded: Wann wurde unterschrieben?
        provenance.setRecordedElement(new InstantType(timestamp));

        // 3. Agent: Wer hat unterschrieben?
        Provenance.ProvenanceAgentComponent agent = provenance.addAgent();
        agent.setWho(new Reference("RelatedPerson/" + verifierId));

        // Rolle festlegen: "Verifier" (Bestätiger)
        agent.setType(new CodeableConcept().addCoding(new Coding(
                "http://terminology.hl7.org/CodeSystem/provenance-participant-type",
                "verifier",
                "Verifier"
        )));

        // 4. Elektronische Signatur hinzufügen
        Signature signature = new Signature();
        signature.addType(new Coding("urn:iso-astm:E1762-95:2013", "1.2.840.10065.1.12.1.5", "Verification Signature"));
        signature.setWhenElement(new InstantType(timestamp));
        signature.setWho(new Reference("RelatedPerson/" + verifierId));
        provenance.addSignature(signature);
        // 5. Speichern auf dem Server
        MethodOutcome outcome = client.create().resource(provenance).execute();
        System.out.println("Digitale Unterschrift (Provenance) gespeichert: ID " + outcome.getId().getIdPart());
    }

    /**
     * Main-Methode für Testing. Optionales erstes Argument: FHIR-Server-Basis-URL.
     */
    public static void main(String[] args) {
        String serverBase = args.length > 0 ? args[0] : "https://blaze.imi.uni-luebeck.de/fhir/";
        Covid19ScreeningQuestionnaire app = new Covid19ScreeningQuestionnaire(serverBase);

        try {
            // --- SCHRITT 1: Questionnaire ---
            Questionnaire questionnaire = app.createQuestionnaire();
            app.saveQuestionnaire(questionnaire);
            String questionnaireUrl = questionnaire.getUrl();
            // --- SCHRITT 2: Patienten & Begleitperson ---
            // Erika
            Patient erika = new Patient();
            erika.addName().setFamily("Grünlich").addGiven("Erika");
            erika.setBirthDateElement(new DateType("1846-10-01"));
            erika.setGender(Enumerations.AdministrativeGender.FEMALE);
            String erikaId = app.client.create().resource(erika).execute().getId().getIdPart();
            System.out.println("Patientin Erika ID: " + erikaId);

            // Antonie
            RelatedPerson antonie = new RelatedPerson();
            antonie.setPatient(new Reference("Patient/" + erikaId));
            antonie.addName().setFamily("Grünlich").addGiven("Antonie");
            antonie.addTelecom().setSystem(ContactPoint.ContactPointSystem.PHONE).setValue("(0451) 122-41");
            String antonieId = app.client.create().resource(antonie).execute().getId().getIdPart();
            System.out.println("Mutter Antonie ID: " + antonieId);

            // --- SCHRITT 3: QuestionnaireResponse ---
            QuestionnaireResponse response = new QuestionnaireResponse();
            response.setQuestionnaire(questionnaireUrl);
            response.setStatus(QuestionnaireResponseStatus.COMPLETED);
            response.setSubject(new Reference("Patient/" + erikaId));
            response.setAuthor(new Reference("RelatedPerson/" + antonieId));
            response.setAuthored(new Date());

            // BEGLEITPERSON
            QuestionnaireResponseItemComponent begleitGroup = response.addItem();
            begleitGroup.setLinkId("begleitperson");

            QuestionnaireResponseItemComponent bpKontakt = begleitGroup.addItem();
            bpKontakt.setLinkId("begleitperson.kontakt");
            bpKontakt.addItem().setLinkId("begleitperson.kontakt.name").addAnswer().setValue(new StringType("Grünlich (né Buddenbrooks)"));
            bpKontakt.addItem().setLinkId("begleitperson.kontakt.vorname").addAnswer().setValue(new StringType("Antonie"));
            bpKontakt.addItem().setLinkId("begleitperson.kontakt.geburtsdatum").addAnswer().setValue(new DateType("1827-08-06"));
            bpKontakt.addItem().setLinkId("begleitperson.kontakt.telefon").addAnswer().setValue(new StringType("(0451) 122-41"));
            bpKontakt.addItem().setLinkId("begleitperson.kontakt.plz").addAnswer().setValue(new StringType("23552 Lübeck"));
            bpKontakt.addItem().setLinkId("begleitperson.kontakt.strasse").addAnswer().setValue(new StringType("Mengstraße 4"));

            begleitGroup.addItem().setLinkId("begleitperson.frage1").addAnswer().setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "N", "Nein"));
            begleitGroup.addItem().setLinkId("begleitperson.frage2").addAnswer().setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "N", "Nein"));
            begleitGroup.addItem().setLinkId("begleitperson.frage3").addAnswer().setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "N", "Nein"));

            // Begleitperson Reise (verschachtelt)
            QuestionnaireResponseItemComponent bpFrage4 = begleitGroup.addItem();
            bpFrage4.setLinkId("begleitperson.frage4");
            bpFrage4.addAnswer().setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "Y", "Ja"))
                    .addItem().setLinkId("begleitperson.frage4.ziel").addAnswer().setValue(new StringType("Mecklenburg-Vorpommern"));

            // KIND
            QuestionnaireResponseItemComponent kindGroup = response.addItem();
            kindGroup.setLinkId("kind");

            QuestionnaireResponseItemComponent kindIdent = kindGroup.addItem();
            kindIdent.setLinkId("kind.kontakt");
            kindIdent.addItem().setLinkId("kind.kontakt.name").addAnswer().setValue(new StringType("Grünlich"));
            kindIdent.addItem().setLinkId("kind.kontakt.vorname").addAnswer().setValue(new StringType("Erika"));
            kindIdent.addItem().setLinkId("kind.kontakt.geburtsdatum").addAnswer().setValue(new DateType("1846-10-01"));

            // Kind Symptome (verschachtelt)
            QuestionnaireResponseItemComponent kindFrage1 = kindGroup.addItem();
            kindFrage1.setLinkId("kind.frage1");
            QuestionnaireResponseItemAnswerComponent k1Answer = kindFrage1.addAnswer();
            k1Answer.setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "Y", "Ja"));

            QuestionnaireResponseItemComponent kSymptome = k1Answer.addItem();
            kSymptome.setLinkId("kind.frage1.symptome");
            kSymptome.addAnswer().setValue(new Coding("http://snomed.info/sct", "50219008", "Heiserkeit"));
            kSymptome.addAnswer().setValue(new Coding("http://snomed.info/sct", "386661006", "Fieber"));
            kSymptome.addAnswer().setValue(new Coding("http://snomed.info/sct", "21522001", "Bauchschmerz"));

            k1Answer.addItem().setLinkId("kind.frage1.seit").addAnswer().setValue(new StringType("Seit ihrem Geburtstag"));

            kindGroup.addItem().setLinkId("kind.frage2").addAnswer().setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "Y", "Ja"));
            kindGroup.addItem().setLinkId("kind.frage3").addAnswer().setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "Y", "Ja"));
            kindGroup.addItem().setLinkId("kind.frage4").addAnswer().setValue(new Coding("http://terminology.hl7.org/CodeSystem/v2-0136", "N", "Nein"));

            // Unterschrift
            QuestionnaireResponseItemComponent unterschrift = response.addItem();
            unterschrift.setLinkId("unterschrift");
            unterschrift.addItem().setLinkId("unterschrift.ort").addAnswer().setValue(new StringType("Lübeck, 16.11.1852"));
            unterschrift.addItem().setLinkId("unterschrift.bestaetigung").addAnswer().setValue(new BooleanType(true));

            // Speichern
            String responseId = app.client.create().resource(response).execute().getId().getIdPart();
            System.out.println("QuestionnaireResponse gespeichert: ID " + responseId);

            // --- SCHRITT 4: DIGITALE UNTERSCHRIFT ---
            app.signResponse(responseId, antonieId, "1852-11-16T10:00:00Z");
            System.out.println("\n>>> PROJEKT ABGESCHLOSSEN <<<");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}