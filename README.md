# FHIR COVID-19 Screening Questionnaire

[![CI](https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/actions/workflows/ci.yml/badge.svg)](https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![HL7 FHIR R5](https://img.shields.io/badge/HL7%20FHIR-R5-e44d26)
![HAPI FHIR 9](https://img.shields.io/badge/HAPI%20FHIR-9.0-blue)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A paper clinical form turned into interoperable HL7 FHIR R5 resources with HAPI FHIR.

The source is the UKSH (Universitätsklinikum Schleswig-Holstein) *Kinder-Fragebogen zur Erfassung des Risikos der Infektion mit SARS CoV-2*: a COVID-19 risk screening that a parent fills in before their child is admitted or seen as an outpatient. This project models the blank form as a FHIR `Questionnaire`, fills it in for a sample patient as a `QuestionnaireResponse`, and records the parent's signature as a `Provenance`. Everything is stored on a FHIR server.

Built as the FHIR project for *Medizinische Datenintegration* (CS4360), M.Sc. Medical Informatics, Universität zu Lübeck, winter term 2025/26.

## What it does

Running the program performs four steps against a FHIR server:

1. **Questionnaire**: builds and uploads the screening form, with three sections (accompanying parent, child, legal confirmation), conditional follow-up questions and coded answers.
2. **Patient and RelatedPerson**: creates the child (`Patient`) and the accompanying mother (`RelatedPerson`).
3. **QuestionnaireResponse**: fills in the form for that child, authored by the mother.
4. **Provenance**: signs the response with a verification signature by the mother.

```mermaid
flowchart LR
    QR["QuestionnaireResponse<br/>completed form"] -- "questionnaire (canonical)" --> Q["Questionnaire<br/>COVID19ScreeningKinder"]
    QR -- subject --> P["Patient<br/>child"]
    QR -- author --> RP["RelatedPerson<br/>accompanying parent"]
    RP -- patient --> P
    PV["Provenance<br/>digital signature"] -- target --> QR
    PV -- "agent.who / signature.who" --> RP
```

## Modelling decisions

| Form element | FHIR modelling |
|---|---|
| Whole form | `Questionnaire.code` = LOINC [`99357-6`](https://loinc.org/99357-6) *COVID-19 health questions panel* |
| Sections (parent, child, signature) | `group` items, `required: true` |
| Yes / No questions | `coding` items with answer options from HL7 v2 table [`0136`](http://terminology.hl7.org/CodeSystem/v2-0136) (`Y` / `N`) |
| Symptom checklist | `coding` item with `repeats: true`; each symptom is a SNOMED CT concept, e.g. `49727002` cough, `386661006` fever |
| Child-specific symptoms (< 5 years) | Separate symptom set for the child section: abdominal pain, diarrhoea, nausea/vomiting |
| "Since when?" / "Which country?" | Sub-items that only show up when the parent question is answered `Y` (`enableWhen`) |
| Confirmation of truthful answers | `boolean` item plus place/date `string` |
| Handwritten signature | `Provenance` with agent type `verifier` and a `Signature` of type ISO-ASTM E1762 `1.2.840.10065.1.12.1.5` (*Verification Signature*) |

### Questionnaire structure

```text
begleitperson                 Accompanying parent
├── begleitperson.kontakt       name, first name, birth date, phone, postcode/city, street
├── begleitperson.frage1        New symptoms in the last 14 days?  → .symptome, .seit
├── begleitperson.frage2        Contact with a lab-confirmed case?
├── begleitperson.frage3        Currently in ordered quarantine?
└── begleitperson.frage4        Travelled in the last 2 weeks?     → .ziel
kind                          Child (same questions, child-specific symptoms)
unterschrift                  Place/date and confirmation
```

## Getting started

You need JDK 17+ and Maven 3.9+.

```bash
# build and run the offline tests
mvn verify

# run the full workflow against the default server (IMI Lübeck Blaze)
mvn compile exec:java

# or against any other FHIR R5 server
mvn compile exec:java -Dexec.args="http://localhost:8080/fhir"
```

To try it locally without touching a shared server, start a [Blaze](https://github.com/samply/blaze) instance first:

```bash
docker run --rm -p 8080:8080 samply/blaze:latest
mvn compile exec:java -Dexec.args="http://localhost:8080/fhir"
```

The program prints the server-assigned id of every resource it creates.

## Example output

[`examples/`](examples) holds the resources exactly as the server returned them after a run:

| File | Resource |
|---|---|
| [`Questionnaire.json`](examples/Questionnaire.json) | The blank screening form |
| [`QuestionnaireResponse.json`](examples/QuestionnaireResponse.json) | The completed form |
| [`Patient-Erika.json`](examples/Patient-Erika.json) | The child |
| [`RelatedPerson-Antonie.json`](examples/RelatedPerson-Antonie.json) | The accompanying mother |
| [`Provenance-Signature.json`](examples/Provenance-Signature.json) | The digital signature |

All personal data is fictional: Erika and Antonie Grünlich are characters from Thomas Mann's novel *Buddenbrooks*, set in 19th-century Lübeck.

## Tests

`mvn verify` runs [`Covid19ScreeningQuestionnaireTest`](src/test/java/org/example/Covid19ScreeningQuestionnaireTest.java) without a network connection. It checks that:

- the questionnaire has its three sections and every `linkId` is unique,
- every `enableWhen` points to a question that exists,
- the generated structure matches the submitted server export,
- the example response only answers questions that exist in the questionnaire.

CI runs the same on every push and pull request.

## Project structure

```text
├── src/main/java/org/example/Covid19ScreeningQuestionnaire.java   model + upload workflow
├── src/test/java/org/example/Covid19ScreeningQuestionnaireTest.java
├── examples/                                                      server exports
├── pom.xml
└── .github/workflows/ci.yml
```

## Limitations

- The `Signature` records who signed and when, but carries no cryptographic signature data (`data` / `sigFormat`).
- The questionnaire's canonical `url` reuses the address of the original UKSH document instead of a dedicated FHIR canonical.
- Free-text answers ("since when?") are kept as `string`, as on the paper form, not as dates.

## Acknowledgements

Task and FHIR server by the Institut für Medizinische Informatik, Universität zu Lübeck. The questionnaire content comes from the UKSH patient form, form version 001/07.2020. This is a student project and is not affiliated with or endorsed by UKSH or the university.

## License

[MIT](LICENSE)
