package de.ibourk.fhir.screening;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.convertors.factory.VersionConvertorFactory_40_50;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.Enumerations.PublicationStatus;
import org.hl7.fhir.r5.model.Expression;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireAnswerConstraint;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemComponent;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemOperator;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.ValueSet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType.BOOLEAN;
import static org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType.CODING;
import static org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType.DATE;
import static org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType.GROUP;
import static org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType.STRING;

/**
 * HAPI FHIR R5 Modell des UKSH-Kinder-Fragebogens zum SARS-CoV-2-Infektionsrisiko.
 * <p>
 * linkId-Schema: {@code <abschnitt>.<thema>[.<detail>]}, z.B. {@code kind.beschwerden.symptome}.
 * Die Nummerierung des Papierbogens (1.-4.) steht in {@code item.prefix}.
 */
public final class Covid19ScreeningQuestionnaire {

    static final String DEFAULT_SERVER = "http://localhost:8080/fhir/";
    static final String VERSION = "2.1.0";

    static final String CANONICAL_BASE = "https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/";
    static final String QUESTIONNAIRE_URL = CANONICAL_BASE + "Questionnaire/covid19-screening-kinder";
    static final String VS_SYMPTOME_ERWACHSENE = CANONICAL_BASE + "ValueSet/covid19-symptome-erwachsene";
    static final String VS_SYMPTOME_KIND = CANONICAL_BASE + "ValueSet/covid19-symptome-kind";
    static final String VS_REISEZIELE = CANONICAL_BASE + "ValueSet/reiseziele";

    static final String SNOMED = "http://snomed.info/sct";
    static final String LOINC = "http://loinc.org";
    static final String ISO_3166_2 = "urn:iso:std:iso:3166:-2";
    private static final String ISO_3166_1_ALPHA_2 = "http://hl7.org/fhir/ValueSet/iso3166-1-2";

    private static final String PUBLISHER = "Gruppe C, MedDatInt WS 2025/26";
    private static final String LAST_CHANGED = "2026-12-03";
    private static final String UKSH_FORM = "https://www.uksh.de/uksh_media/Corona/Patientenfragebogen_zur_Erfassung_des_Risikos_der_Infektion_mit_SARS_CoV_2_vor_station%C3%A4rer_Aufnahme_oder_ambulanten_Besuchen_am_UKSH_20210126-p-526218.docx";

    // The official name if there is one, else a usual or unlabelled one ("use" is optional); never a maiden name or nickname
    private static String bestName(String person) {
        String official = person + ".name.where(use = 'official')";
        return "iif(" + official + ".exists(), " + official + ", " + person + ".name.where(use.empty() or use = 'usual')).first()";
    }

    private static final String[][] SYMPTOME_ALLE = {
            {"49727002", "Husten"}, {"50219008", "Heiserkeit"}, {"68962001", "Gliederschmerz"},
            {"25064002", "Kopfschmerz"}, {"386661006", "Fieber"}, {"267036007", "Luftnot"}};
    private static final String[][] SYMPTOME_NUR_KIND = {
            {"21522001", "Bauchschmerz"}, {"62315008", "Durchfall"}, {"16932000", "Übelkeit/Erbrechen"}};
    private static final String[][] SYMPTOME_NUR_ERWACHSENE = {
            {"62315008", "Durchfall"}, {"44169009", "Geruchsverlust"}, {"36955009", "Geschmacksverlust"},
            {"16932000", "Übelkeit/Erbrechen"}, {"40917007", "Verwirrtheit"}};
    private static final String[][] BUNDESLAENDER = {
            {"DE-BW", "Baden-Württemberg"}, {"DE-BY", "Bayern"}, {"DE-BE", "Berlin"},
            {"DE-BB", "Brandenburg"}, {"DE-HB", "Bremen"}, {"DE-HH", "Hamburg"}, {"DE-HE", "Hessen"},
            {"DE-MV", "Mecklenburg-Vorpommern"}, {"DE-NI", "Niedersachsen"}, {"DE-NW", "Nordrhein-Westfalen"},
            {"DE-RP", "Rheinland-Pfalz"}, {"DE-SL", "Saarland"}, {"DE-SN", "Sachsen"},
            {"DE-ST", "Sachsen-Anhalt"}, {"DE-SH", "Schleswig-Holstein"}, {"DE-TH", "Thüringen"}};

    private Covid19ScreeningQuestionnaire() {
    }

    /** Erstellt den Fragebogen (Questionnaire). */
    public static Questionnaire createQuestionnaire() {
        Questionnaire q = new Questionnaire();
        q.setId(idOf(QUESTIONNAIRE_URL));
        q.setLanguage("de-DE");
        q.setUrl(QUESTIONNAIRE_URL);
        q.setVersion(VERSION);
        q.setName("COVID19ScreeningKinder");
        q.setTitle("Kinder-Fragebogen zur Erfassung des Risikos der Infektion mit SARS CoV-2");
        q.setStatus(PublicationStatus.ACTIVE);
        q.addSubjectType("Patient");
        q.setDateElement(new DateTimeType(LAST_CHANGED));
        q.setPublisher(PUBLISHER);
        q.setDescription("Digitale Fassung des UKSH-Kinder-Fragebogens zur Erfassung des Risikos einer Infektion "
                + "mit SARS-CoV-2 („Corona-Virus“) vor stationärer Aufnahme oder ambulanten Besuchen am UKSH "
                + "(Formularversion 001/07.2020). Das begleitende Elternteil beantwortet je vier Fragen zu sich selbst "
                + "und zum Kind (Beschwerden, Kontakt zu bestätigten Fällen, Quarantäne, Reisen) und bestätigt die "
                + "Angaben. Vorlage: [UKSH-Patientenfragebogen](" + UKSH_FORM + ").");
        q.setPurpose("Einschätzung des SARS-CoV-2-Infektionsrisikos von Kind und Begleitperson vor dem Klinikbesuch.");
        q.setCopyright("Fragebogeninhalt: UKSH – Universitätsklinikum Schleswig-Holstein.");
        q.addCode(new Coding(LOINC, "99357-6", "COVID-19 health questions panel"));
        // SDC: Kind und Begleitperson stehen beim Öffnen fest, ihre Stammdaten füllen den Bogen vor
        q.addExtension(launchContext("patient", "Patient", "Das Kind, für das der Fragebogen ausgefüllt wird"));
        q.addExtension(launchContext("user", "RelatedPerson", "Das begleitende Elternteil, das den Fragebogen ausfüllt"));
        q.addItem(section("begleitperson", "Abfrage begleitendes Elternteil", false));
        q.addItem(section("kind", "Abfrage Kind", true));
        q.addItem(item("unterschrift", "Rechtliche Bestätigung", GROUP, true)
                .addItem(item("unterschrift.ort-datum", "Ort/Datum", STRING, true))
                .addItem(item("unterschrift.bestaetigung", "Ich bestätige, dass alle Angaben wahrheitsgemäß sind "
                        + "und mir die rechtlichen Konsequenzen falscher Angaben bewusst sind.", BOOLEAN, true)));
        return q;
    }

    /** Erstellt die ValueSets, an die die Auswahlfragen gebunden sind. */
    public static List<ValueSet> createValueSets() {
        ValueSet erwachsene = valueSet(VS_SYMPTOME_ERWACHSENE, "COVID19SymptomeErwachsene",
                "COVID-19-Symptome Erwachsene", "Beschwerden, die bei der Begleitperson abgefragt werden (SNOMED CT).");
        include(erwachsene, SNOMED, concat(SYMPTOME_ALLE, SYMPTOME_NUR_ERWACHSENE));

        ValueSet kind = valueSet(VS_SYMPTOME_KIND, "COVID19SymptomeKind", "COVID-19-Symptome Kind",
                "Beschwerden, die beim Kind abgefragt werden, inkl. der Zusatzsymptome für Kinder unter 5 Jahren (SNOMED CT).");
        include(kind, SNOMED, concat(SYMPTOME_ALLE, SYMPTOME_NUR_KIND));

        ValueSet reiseziele = valueSet(VS_REISEZIELE, "Reiseziele", "Reiseziele (Länder und Bundesländer)",
                "Alle Länder nach ISO 3166-1 (Alpha-2) und alle deutschen Bundesländer nach ISO 3166-2:DE.");
        reiseziele.getCompose().addInclude().addValueSet(ISO_3166_1_ALPHA_2);
        include(reiseziele, ISO_3166_2, BUNDESLAENDER);

        return List.of(erwachsene, kind, reiseziele);
    }

    /** Alle Ressourcen in Upload-Reihenfolge: referenzierte Ressourcen zuerst. */
    public static List<Resource> allResources() {
        List<Resource> all = new ArrayList<>(createValueSets());
        all.add(createQuestionnaire());
        all.addAll(ExampleCase.resources());
        return all;
    }

    /** Dieselben Ressourcen als FHIR R4, umgewandelt mit dem Versionskonverter von HAPI FHIR. */
    public static List<org.hl7.fhir.r4.model.Resource> allResourcesR4() {
        return allResources().stream().map(VersionConvertorFactory_40_50::convertResource).toList();
    }

    /** Lädt alle Ressourcen hoch. Optionale Argumente: FHIR-Server-Basis-URL, FHIR-Version (R5 oder R4). */
    public static void main(String[] args) {
        String serverBase = args.length > 0 ? args[0] : DEFAULT_SERVER;
        String fhirVersion = args.length > 1 ? args[1].toUpperCase(Locale.ROOT) : "R5";
        if (!fhirVersion.equals("R5") && !fhirVersion.equals("R4")) {
            throw new IllegalArgumentException("FHIR version must be R5 or R4, not " + args[1]);
        }
        boolean r4 = fhirVersion.equals("R4");
        IGenericClient client = (r4 ? FhirContext.forR4() : FhirContext.forR5()).newRestfulGenericClient(serverBase);
        // PUT mit festen IDs: ein erneuter Lauf aktualisiert die Ressourcen, statt Duplikate anzulegen
        for (IBaseResource resource : r4 ? allResourcesR4() : allResources()) {
            client.update().resource(resource).execute();
            System.out.println("Gespeichert: " + resource.fhirType() + "/" + resource.getIdElement().getIdPart());
        }
    }

    private static QuestionnaireItemComponent section(String id, String text, boolean kind) {
        QuestionnaireItemComponent beschwerden = item(id + ".beschwerden", kind
                ? "Hat bzw. hatte Ihr Kind in den letzten 14 Tagen neu aufgetretene Beschwerden?"
                : "Haben bzw. hatten Sie in den letzten 14 Tagen neu aufgetretene Beschwerden?", BOOLEAN, true)
                .setPrefix("1.");
        beschwerden.addItem(onlyIfYes(beschwerden, coded(item(id + ".beschwerden.symptome", "Welche Beschwerden?", CODING, true)
                .setRepeats(true)
                .setAnswerValueSet(kind ? VS_SYMPTOME_KIND : VS_SYMPTOME_ERWACHSENE), "75325-1", "Symptom", kind)));
        beschwerden.addItem(onlyIfYes(beschwerden, item(id + ".beschwerden.seit",
                kind ? "Seit wann fühlt es sich krank?" : "Seit wann fühlen Sie sich krank?", STRING, false)));

        QuestionnaireItemComponent reise = item(id + ".reise", kind
                ? "War Ihr Kind in den letzten 2 Wochen verreist?"
                : "Waren Sie in den letzten 2 Wochen verreist?", BOOLEAN, true)
                .setPrefix("4.");
        // Land oder Bundesland aus der Liste, für alles andere (z.B. eine Region) Freitext
        reise.addItem(onlyIfYes(reise, item(id + ".reise.ziel", "Welches Land/Bundesland?", CODING, true)
                .setRepeats(true)
                .setAnswerValueSet(VS_REISEZIELE)
                .setAnswerConstraint(QuestionnaireAnswerConstraint.OPTIONSORSTRING)));

        return item(id, text, GROUP, true)
                .addItem(kind ? identifikationKind() : kontaktdatenBegleitperson())
                .addItem(beschwerden)
                .addItem(coded(item(id + ".covid-kontakt", (kind ? "Hatte Ihr Kind" : "Hatten Sie")
                        + " in den letzten 14 Tagen einen persönlichen Kontakt (z.B. Gespräch, Umarmung) mit einer Person "
                        + "von der Sie wissen, dass das Coronavirus sicher in einem Labor nachgewiesen wurde?", BOOLEAN, true)
                        .setPrefix("2."), "99348-5",
                        "Have you been in close contact with anyone with COVID-19 in the last two weeks?", kind))
                .addItem(item(id + ".quarantaene", kind
                        ? "Befindet sich Ihr Kind derzeit in einer angeordneten Quarantäne?"
                        : "Befinden Sie sich derzeit in einer angeordneten Quarantäne?", BOOLEAN, true)
                        .setPrefix("3."))
                .addItem(reise);
    }

    private static QuestionnaireItemComponent kontaktdatenBegleitperson() {
        String g = "begleitperson.kontaktdaten";
        return item(g, "Kontaktdaten Begleitperson", GROUP, true)
                .addItem(prefill(item(g + ".nachname", "Name", STRING, true),
                        bestName("%user") + ".family"))
                .addItem(prefill(item(g + ".vorname", "Vorname", STRING, true),
                        bestName("%user") + ".given.first()"))
                .addItem(prefill(item(g + ".geburtsdatum", "Geburtsdatum", DATE, true), "%user.birthDate"))
                .addItem(prefill(item(g + ".telefon", "Telefonnummer", STRING, true),
                        "%user.telecom.where(system = 'phone').value.first()"))
                .addItem(prefill(item(g + ".plz-ort", "PLZ/Ort", STRING, true),
                        "(%user.address.first().postalCode | %user.address.first().city).join(' ').where($this != '')"))
                .addItem(prefill(item(g + ".strasse-hausnummer", "Straße/Hausnummer", STRING, true),
                        "%user.address.first().line.first()"));
    }

    private static QuestionnaireItemComponent identifikationKind() {
        String g = "kind.identifikation";
        return item(g, "Identifikation Kind", GROUP, true)
                .addItem(prefill(item(g + ".nachname", "Name", STRING, true), bestName("%patient") + ".family"))
                .addItem(prefill(item(g + ".vorname", "Vorname", STRING, true), bestName("%patient") + ".given.first()"))
                .addItem(prefill(item(g + ".geburtsdatum", "Geburtsdatum", DATE, true), "%patient.birthDate"));
    }

    /** SDC initialExpression: FHIRPath-Ausdruck, der die Antwort aus dem Launch-Kontext vorbelegt. */
    private static QuestionnaireItemComponent prefill(QuestionnaireItemComponent item, String fhirPath) {
        item.addExtension(Sdc.INITIAL_EXPRESSION, new Expression().setLanguage("text/fhirpath").setExpression(fhirPath));
        return item;
    }

    /** LOINC-Code der Frage; nur Antworten zum Kind, dem Patienten, werden als Observation extrahiert. */
    private static QuestionnaireItemComponent coded(QuestionnaireItemComponent item, String loinc, String display, boolean extract) {
        item.addCode(new Coding(LOINC, loinc, display));
        if (extract) {
            item.addExtension(Sdc.OBSERVATION_EXTRACT, new BooleanType(true));
        }
        return item;
    }

    private static Extension launchContext(String name, String type, String description) {
        Extension launchContext = new Extension(Sdc.LAUNCH_CONTEXT);
        launchContext.addExtension("name", new Coding(Sdc.LAUNCH_CONTEXT_CODES, name, null));
        launchContext.addExtension("type", new CodeType(type));
        launchContext.addExtension("description", new StringType(description));
        return launchContext;
    }

    private static QuestionnaireItemComponent item(String linkId, String text, QuestionnaireItemType type, boolean required) {
        return new QuestionnaireItemComponent().setLinkId(linkId).setText(text).setType(type).setRequired(required);
    }

    /** Zeigt {@code item} nur an, wenn {@code question} mit Ja beantwortet wurde. */
    private static QuestionnaireItemComponent onlyIfYes(QuestionnaireItemComponent question, QuestionnaireItemComponent item) {
        item.addEnableWhen()
                .setQuestion(question.getLinkId())
                .setOperator(QuestionnaireItemOperator.EQUAL)
                .setAnswer(new BooleanType(true));
        return item;
    }

    private static ValueSet valueSet(String url, String name, String title, String description) {
        ValueSet vs = new ValueSet();
        vs.setId(idOf(url));
        vs.setLanguage("de-DE");
        vs.setUrl(url);
        vs.setVersion(VERSION);
        vs.setName(name);
        vs.setTitle(title);
        vs.setStatus(PublicationStatus.ACTIVE);
        vs.setDateElement(new DateTimeType(LAST_CHANGED));
        vs.setPublisher(PUBLISHER);
        vs.setDescription(description);
        return vs;
    }

    private static void include(ValueSet vs, String system, String[][] concepts) {
        ValueSet.ConceptSetComponent include = vs.getCompose().addInclude().setSystem(system);
        for (String[] concept : concepts) {
            include.addConcept().setCode(concept[0]).setDisplay(concept[1]);
        }
    }

    private static String[][] concat(String[][] a, String[][] b) {
        return Stream.concat(Arrays.stream(a), Arrays.stream(b)).toArray(String[][]::new);
    }

    private static String idOf(String canonical) {
        return canonical.substring(canonical.lastIndexOf('/') + 1);
    }
}
