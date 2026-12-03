# FHIR COVID-19 Screening Questionnaire

[![CI](https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/actions/workflows/ci.yml/badge.svg)](https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![HL7 FHIR R5](https://img.shields.io/badge/HL7%20FHIR-R5-e44d26)
![HAPI FHIR 9](https://img.shields.io/badge/HAPI%20FHIR-9.0-blue)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A paper clinical form turned into interoperable HL7 FHIR R5 resources with HAPI FHIR.

The source is the UKSH (Universitätsklinikum Schleswig-Holstein) *Kinder-Fragebogen zur Erfassung des Risikos der Infektion mit SARS CoV-2*: a COVID-19 risk screening that a parent fills in before their child is admitted or seen as an outpatient. This project models the blank form as a FHIR `Questionnaire` with coded answers bound to `ValueSet`s, fills it in for a sample patient as a `QuestionnaireResponse`, and records the parent's signature as a `Provenance`.

Built as the FHIR project for *Medizinische Datenintegration* (CS4360), M.Sc. Medical Informatics, Universität zu Lübeck, winter term 2025/26. Version 2.0.0 reworks the model after the course review, see the [changelog](CHANGELOG.md). The version as submitted is tagged [`v1.0.0`](https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/tree/v1.0.0).

## What it does

The program uploads eight resources to a FHIR R5 server, referenced resources first:

1. **3 ValueSets**: symptoms for adults, symptoms for children, travel destinations.
2. **Questionnaire**: the screening form with three sections (accompanying parent, child, legal confirmation).
3. **Patient** and **RelatedPerson**: the child and her mother.
4. **QuestionnaireResponse**: the form filled in for the child, answered by the mother.
5. **Provenance**: the mother's verification signature on the response.

Every resource has a fixed id and is sent with `PUT`, so running the program again updates the resources instead of creating duplicates.

```mermaid
flowchart LR
    QR["QuestionnaireResponse<br/>completed form"] -- "questionnaire (canonical)" --> Q["Questionnaire<br/>COVID19ScreeningKinder"]
    Q -- answerValueSet --> VS["ValueSets<br/>symptoms · travel destinations"]
    QR -- subject --> P["Patient<br/>child"]
    QR -- "author / source" --> RP["RelatedPerson<br/>mother"]
    RP -- patient --> P
    PV["Provenance<br/>digital signature"] -- target --> QR
    PV -- "agent.who / signature.who" --> RP
```

## Modelling decisions

| Form element | FHIR modelling |
|---|---|
| Whole form | `Questionnaire` with `description`, `purpose`, `subjectType = Patient`, `language = de-DE`; `code` = LOINC [`99357-6`](https://loinc.org/99357-6) *COVID-19 health questions panel* |
| Sections (parent, child, signature) | `group` items, `required: true` |
| Yes / No questions | `boolean` items; the form's numbering 1.–4. is kept in `item.prefix` |
| Symptom checklist | `coding` item, `repeats: true`, bound via `answerValueSet` to a SNOMED CT ValueSet: one for the parent, one for the child with the extra symptoms for children under 5 |
| "Since when?" | `string` follow-up, shown only when the symptom question is answered yes (`enableWhen … answerBoolean = true`) |
| "Which country / federal state?" | `coding` item, `repeats: true`, bound to ValueSet *Reiseziele*: all ISO 3166-1 countries plus the 16 German federal states (ISO 3166-2:DE). `answerConstraint = optionsOrString` still allows free text for anything else, e.g. a region |
| Required follow-ups | Symptoms and travel destination are `required`, which FHIR applies only when the follow-up is enabled |
| Confirmation of truthful answers | `boolean` item plus place/date `string` |
| Mother | `RelatedPerson` with relationship v3-RoleCode `MTH`, maiden name, birth date, phone and address |
| Handwritten signature | `Provenance` with agent type `verifier` and a `Signature` of type ISO-ASTM E1762 `1.2.840.10065.1.12.1.5` (*Verification Signature*) |

### linkId scheme

`<section>.<topic>[.<detail>]`, all lower case, German like the form: the linkId names the content, so a response can be read without the questionnaire next to it.

```text
begleitperson                          Accompanying parent
├── begleitperson.kontaktdaten           .nachname .vorname .geburtsdatum .telefon .plz-ort .strasse-hausnummer
├── begleitperson.beschwerden       1.   New symptoms in the last 14 days?   → .symptome  .seit
├── begleitperson.covid-kontakt     2.   Contact with a lab-confirmed case?
├── begleitperson.quarantaene       3.   Currently in ordered quarantine?
└── begleitperson.reise             4.   Travelled in the last 2 weeks?      → .ziel
kind                                   Child (same questions, child symptom list)
├── kind.identifikation                  .nachname .vorname .geburtsdatum
└── kind.beschwerden, kind.covid-kontakt, kind.quarantaene, kind.reise
unterschrift                           .ort-datum  .bestaetigung
```

## Getting started

You need JDK 17 or newer. The Maven Wrapper downloads Maven on first use (on Windows use `mvnw.cmd` instead of `./mvnw`).

```bash
# build and run all offline tests
./mvnw verify

# upload everything to the default server (IMI Lübeck, reachable from the university network)
./mvnw compile exec:java

# or to any other FHIR R5 server
./mvnw compile exec:java -Dexec.args="http://localhost:8080/fhir/"
```

To try it without touching a shared server, start a local HAPI FHIR server in R5 mode first:

```bash
docker run --rm -p 8080:8080 -e hapi.fhir.fhir_version=R5 hapiproject/hapi:latest
./mvnw compile exec:java -Dexec.args="http://localhost:8080/fhir/"
```

## Example output

[`examples/`](examples) holds every resource exactly as the program uploads it, one file per resource (`<type>-<id>.json`). The files are generated from the code, and a test fails if they drift. After changing the model, refresh them with:

```bash
./mvnw test -DupdateExamples=true
```

All personal data is fictional: Erika Grünlich and her mother Antonie (née Buddenbrook) are characters from Thomas Mann's novel *Buddenbrooks*, set in 19th-century Lübeck.

## Tests

[`Covid19ScreeningQuestionnaireTest`](src/test/java/org/example/Covid19ScreeningQuestionnaireTest.java) runs without a network connection and checks that:

- the questionnaire has its three sections and every `linkId` is unique,
- `description` is set, no item uses `answerOption`, and every coded question is bound to one of the project's ValueSets,
- every follow-up question depends on a yes/no question,
- every resource is valid FHIR R5 according to the HAPI instance validator, including the response against the questionnaire: linkIds, answer types, required follow-ups and codes from the bound ValueSets,
- `examples/` matches what the program generates.

CI runs the tests on every push and pull request. A second job starts a HAPI FHIR R5 server, uploads everything twice and checks that the server stored each resource once.

## Project structure

```text
├── src/main/java/org/example/
│   ├── Covid19ScreeningQuestionnaire.java   Questionnaire, ValueSets, upload
│   └── ExampleCase.java                     sample patient, mother, response, signature
├── src/test/java/org/example/Covid19ScreeningQuestionnaireTest.java
├── examples/                                generated resources
├── CHANGELOG.md
└── .github/workflows/ci.yml
```

## Limitations

- The `Signature` records who signed and when, but carries no cryptographic signature data (`data` / `sigFormat`).
- The extra child symptoms apply to children under 5, but the form shows them for every child; restricting them by age would need an SDC `enableWhenExpression`.
- SNOMED CT and ISO 3166-2 codes are checked against the ValueSets, but not against the code systems themselves, which would need a terminology server.
- "Since when?" stays free text, as on the paper form.
- The canonical URLs are identifiers in this repository's namespace and do not resolve to the resources.

## Acknowledgements

Task and FHIR server by the Institut für Medizinische Informatik, Universität zu Lübeck. The questionnaire content comes from the UKSH patient form, form version 001/07.2020. This is a student project and is not affiliated with or endorsed by UKSH or the university.

## License

[MIT](LICENSE)
