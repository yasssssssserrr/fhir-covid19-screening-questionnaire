package de.ibourk.fhir.screening;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.Enumerations.PublicationStatus;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireAnswerConstraint;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemComponent;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemOperator;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemType;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.ValueSet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

    static final String DEFAULT_SERVER = "https://blaze.imi.uni-luebeck.de/fhir/";
    static final String VERSION = "2.0.0";

    static final String CANONICAL_BASE = "https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/";
    static final String QUESTIONNAIRE_URL = CANONICAL_BASE + "Questionnaire/covid19-screening-kinder";
    static final String VS_SYMPTOME_ERWACHSENE = CANONICAL_BASE + "ValueSet/covid19-symptome-erwachsene";
    static final String VS_SYMPTOME_KIND = CANONICAL_BASE + "ValueSet/covid19-symptome-kind";
    static final String VS_REISEZIELE = CANONICAL_BASE + "ValueSet/reiseziele";

    static final String SNOMED = "http://snomed.info/sct";
    static final String ISO_3166_2 = "urn:iso:std:iso:3166:-2";
    private static final String ISO_3166_1_ALPHA_2 = "http://hl7.org/fhir/ValueSet/iso3166-1-2";

    private static final String PUBLISHER = "Gruppe C, MedDatInt WS 2025/26";
    private static final String LAST_CHANGED = "2026-12-03";
    private static final String UKSH_FORM = "https://www.uksh.de/uksh_media/Corona/Patientenfragebogen_zur_Erfassung_des_Risikos_der_Infektion_mit_SARS_CoV_2_vor_station%C3%A4rer_Aufnahme_oder_ambulanten_Besuchen_am_UKSH_20210126-p-526218.docx";

    private static final String[][] SYMPTOME_ALLE = {
            {"49727002", "Husten"}, {"50219008", "Heiserkeit"}, {"68962001", "Gliederschmerz"},
            {"25064002", "Kopfschmerz"}, {"386661006", "Fieber"}, {"267036007", "Luftnot"}};
    private static final String[][] SYMPTOME_NUR_KIND = {
            {"21522001", "Bauchschmerz"}, {"62315008", "Durchfall"}, {"16932000", "Übelkeit/Erbrechen"}};
    private static final String[][] SYMPTOME_NUR_ERWACHSENE = {
            {"62315008", "Durchfall"}, {"44169009", "Geruchs-/Geschmacksstörungen"},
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
        q.addCode(new Coding("http://loinc.org", "99357-6", "COVID-19 health questions panel"));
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

    /** Lädt alle Ressourcen hoch. Optionales erstes Argument: FHIR-Server-Basis-URL. */
    public static void main(String[] args) {
        String serverBase = args.length > 0 ? args[0] : DEFAULT_SERVER;
        IGenericClient client = FhirContext.forR5().newRestfulGenericClient(serverBase);
        // PUT mit festen IDs: ein erneuter Lauf aktualisiert die Ressourcen, statt Duplikate anzulegen
        for (Resource resource : allResources()) {
            client.update().resource(resource).execute();
            System.out.println("Gespeichert: " + resource.fhirType() + "/" + resource.getIdPart());
        }
    }

    private static QuestionnaireItemComponent section(String id, String text, boolean kind) {
        QuestionnaireItemComponent beschwerden = item(id + ".beschwerden", kind
                ? "Hat bzw. hatte Ihr Kind in den letzten 14 Tagen neu aufgetretene Beschwerden?"
                : "Haben bzw. hatten Sie in den letzten 14 Tagen neu aufgetretene Beschwerden?", BOOLEAN, true)
                .setPrefix("1.");
        beschwerden.addItem(onlyIfYes(beschwerden, item(id + ".beschwerden.symptome", "Welche Beschwerden?", CODING, true)
                .setRepeats(true)
                .setAnswerValueSet(kind ? VS_SYMPTOME_KIND : VS_SYMPTOME_ERWACHSENE)));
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
                .addItem(item(id + ".covid-kontakt", (kind ? "Hatte Ihr Kind" : "Hatten Sie")
                        + " in den letzten 14 Tagen einen persönlichen Kontakt (z.B. Gespräch, Umarmung) mit einer Person "
                        + "von der Sie wissen, dass das Coronavirus sicher in einem Labor nachgewiesen wurde?", BOOLEAN, true)
                        .setPrefix("2."))
                .addItem(item(id + ".quarantaene", kind
                        ? "Befindet sich Ihr Kind derzeit in einer angeordneten Quarantäne?"
                        : "Befinden Sie sich derzeit in einer angeordneten Quarantäne?", BOOLEAN, true)
                        .setPrefix("3."))
                .addItem(reise);
    }

    private static QuestionnaireItemComponent kontaktdatenBegleitperson() {
        String g = "begleitperson.kontaktdaten";
        return item(g, "Kontaktdaten Begleitperson", GROUP, true)
                .addItem(item(g + ".nachname", "Name", STRING, true))
                .addItem(item(g + ".vorname", "Vorname", STRING, true))
                .addItem(item(g + ".geburtsdatum", "Geburtsdatum", DATE, true))
                .addItem(item(g + ".telefon", "Telefonnummer", STRING, true))
                .addItem(item(g + ".plz-ort", "PLZ/Ort", STRING, true))
                .addItem(item(g + ".strasse-hausnummer", "Straße/Hausnummer", STRING, true));
    }

    private static QuestionnaireItemComponent identifikationKind() {
        String g = "kind.identifikation";
        return item(g, "Identifikation Kind", GROUP, true)
                .addItem(item(g + ".nachname", "Name", STRING, true))
                .addItem(item(g + ".vorname", "Vorname", STRING, true))
                .addItem(item(g + ".geburtsdatum", "Geburtsdatum", DATE, true));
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
