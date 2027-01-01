# FHIR COVID-19 Screening Questionnaire

[![CI](https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/actions/workflows/ci.yml/badge.svg)](https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![HL7 FHIR R5 | R4](https://img.shields.io/badge/HL7%20FHIR-R5%20%7C%20R4-e44d26)
![HAPI FHIR 9](https://img.shields.io/badge/HAPI%20FHIR-9.0-blue)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A paper clinical form turned into interoperable HL7 FHIR resources with HAPI FHIR, pre-filled from the patient record and rendered in the browser.

**[Live demo](https://yasssssssserrr.github.io/fhir-covid19-screening-questionnaire/)**: the questionnaire rendered by [LHC-Forms](https://lhncbc.github.io/lforms/), as a completed example, pre-filled from FHIR resources, or blank.

[![The questionnaire rendered with LHC-Forms, filled in for the example patient](docs/screenshot.png)](https://yasssssssserrr.github.io/fhir-covid19-screening-questionnaire/)

The source is the UKSH (Universitätsklinikum Schleswig-Holstein) *Kinder-Fragebogen zur Erfassung des Risikos der Infektion mit SARS CoV-2*: a COVID-19 risk screening that a parent fills in before their child is admitted or seen as an outpatient. This project models the blank form as a FHIR `Questionnaire` with coded answers bound to `ValueSet`s, pre-fills it from the child's and the parent's records (SDC), fills it in for a sample patient as a `QuestionnaireResponse`, extracts the clinically relevant answers as `Observation`s, and records the parent's signature as a `Provenance`.

Built for *Medizinische Datenintegration* (CS4360), M.Sc. Medical Informatics, Universität zu Lübeck, winter term 2025/26, as a group project (Gruppe C). I wrote the implementation, all the code in this repository; the group analysed the paper form and prepared the presentation.

## What it does

The program uploads twelve resources to a FHIR server, referenced resources first:

1. **3 ValueSets**: symptoms for adults, symptoms for children, travel destinations.
2. **Questionnaire**: the screening form with three sections (accompanying parent, child, legal confirmation).
3. **Patient** and **RelatedPerson**: the child and her mother.
4. **QuestionnaireResponse**: the form filled in for the child, answered by the mother.
5. **Provenance**: the mother's verification signature on the response.
6. **4 Observations**: the child's three symptoms and her contact with a confirmed case, extracted from the response.

The model is FHIR R5; the same resources are also converted to FHIR R4. Every resource has a fixed id and is sent with `PUT`, so running the program again updates the resources instead of creating duplicates.

```mermaid
flowchart LR
    QR["QuestionnaireResponse<br/>completed form"] -- "questionnaire (canonical)" --> Q["Questionnaire<br/>COVID19ScreeningKinder"]
    Q -- answerValueSet --> VS["ValueSets<br/>symptoms · travel destinations"]
    QR -- subject --> P["Patient<br/>child"]
    QR -- "author / source" --> RP["RelatedPerson<br/>mother"]
    RP -- patient --> P
    PV["Provenance<br/>digital signature"] -- target --> QR
    PV -- "agent.who / signature.who" --> RP
    OBS["Observations<br/>symptoms · COVID-19 contact"] -- derivedFrom --> QR
    OBS -- subject --> P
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
| Contact data, child's name and birth date | Pre-filled from the Patient and RelatedPerson resources, see [SDC](#structured-data-capture-sdc) |
| Confirmation of truthful answers | `boolean` item plus place/date `string` |
| Mother | `RelatedPerson` with relationship v3-RoleCode `MTH`, official and maiden name, birth date, phone and address |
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

## Structured Data Capture (SDC)

The questionnaire uses three extensions from the [HL7 SDC implementation guide](https://build.fhir.org/ig/HL7/sdc/):

- **`launchContext`** declares what is known when the form is opened: the child as `patient` and the accompanying parent as `user` (a `RelatedPerson`).
- **`initialExpression`** pre-fills nine fields with FHIRPath, for example `%patient.birthDate` or `(%user.address.first().postalCode | %user.address.first().city).join(' ').where($this != '')`, which still fills in the town when the postcode is missing. Names come from the `official` name, else a `usual` or unlabelled one, never a maiden name or nickname.
- **`observationExtract`** with an `item.code` marks the answers that become Observations: the child's symptoms (LOINC `75325-1` *Symptom*, one Observation per symptom) and the contact question (LOINC `99348-5`). Only answers about the child are extracted, since she is the subject; the parent's items carry the codes too, without the flag.

[`Sdc.java`](src/main/java/de/ibourk/fhir/screening/Sdc.java) implements the two operations for this form: `populate` evaluates the expressions with HAPI's FHIRPath engine, and `extractObservations` turns flagged answers into Observations that point back to the response (`derivedFrom`). The example response is built from the pre-filled answers plus the mother's own. In the browser, the [demo](https://yasssssssserrr.github.io/fhir-covid19-screening-questionnaire/) shows LHC-Forms evaluating the same expressions.

## FHIR R4

Most servers in production still speak R4, so every resource is also converted with HAPI's `VersionConvertorFactory_40_50`. The converter maps the R5 constructs to their R4 equivalents: a `coding` item becomes `choice`, and `coding` with `answerConstraint = optionsOrString` becomes `open-choice`. The SDC extensions are the same in both versions. The R4 resources are validated against R4 in the tests and are in [`examples/r4/`](examples/r4).

## Getting started

You need JDK 17 or newer. The Maven Wrapper downloads Maven on first use (on Windows use `mvnw.cmd` instead of `./mvnw`).

```bash
# build and run all offline tests
./mvnw verify

# start a local HAPI FHIR server (R5) and upload everything to it
docker compose up -d
./mvnw compile exec:java
```

The program takes the server's base URL and the FHIR version as optional arguments:

```bash
# an R4 server
FHIR_VERSION=R4 docker compose up -d
./mvnw compile exec:java -Dexec.args="http://localhost:8080/fhir/ R4"

# the course server at IMI Lübeck (reachable from the university network only)
./mvnw compile exec:java -Dexec.args="https://blaze.imi.uni-luebeck.de/fhir/"
```

## Example output

[`examples/`](examples) holds every resource exactly as the program uploads it, one file per resource (`<type>-<id>.json`), and [`examples/r4/`](examples/r4) the R4 versions. The demo's data file [`docs/demo-data.js`](docs/demo-data.js) carries the questionnaire with its ValueSets contained and expanded, because the renderer cannot resolve the canonical URLs. All of these are generated from the code, and a test fails if they drift. After changing the model, refresh them with:

```bash
./mvnw test -DupdateExamples=true
```

All personal data is fictional: Erika Grünlich and her mother Antonie (née Buddenbrook) are characters from Thomas Mann's novel *Buddenbrooks*, set in 19th-century Lübeck.

## Tests

[`Covid19ScreeningQuestionnaireTest`](src/test/java/de/ibourk/fhir/screening/Covid19ScreeningQuestionnaireTest.java) runs without a network connection and checks that:

- the questionnaire has its three sections and every `linkId` is unique,
- `description` is set, no item uses `answerOption`, and every coded question is bound to one of the project's ValueSets,
- every follow-up question depends on a yes/no question,
- pre-population fills in the expected nine values, extraction yields the four Observations, and answers the questionnaire cannot hold are rejected,
- every resource is valid FHIR R5, and its R4 conversion valid FHIR R4, according to the HAPI instance validator, including the response against the questionnaire: linkIds, answer types, required follow-ups and codes from the bound ValueSets. A further test makes sure the validator does reject a response that does not match,
- `examples/` and `docs/demo-data.js` match what the code generates.

CI runs the tests on every push and pull request. Two more jobs start a HAPI FHIR server, one R5 and one R4, upload everything twice and check that the server stored each resource once.

## Project structure

```text
├── src/main/java/de/ibourk/fhir/screening/
│   ├── Covid19ScreeningQuestionnaire.java   Questionnaire, ValueSets, R4 conversion, upload
│   ├── Sdc.java                             pre-population, response assembly, observation extraction
│   └── ExampleCase.java                     sample patient, mother, response, signature
├── src/test/java/de/ibourk/fhir/screening/
│   ├── Covid19ScreeningQuestionnaireTest.java
│   └── DemoPage.java                        generates docs/demo-data.js
├── examples/                                generated resources (R5, R4 in examples/r4)
├── docs/                                    live demo (GitHub Pages)
├── docker-compose.yml                       local HAPI FHIR server
├── CHANGELOG.md
└── .github/                                 CI workflow, Dependabot
```

## Limitations

- The `Signature` records who signed and when, but carries no cryptographic signature data (`data` / `sigFormat`).
- The extra child symptoms apply to children under 5, but the form shows them for every child; restricting them by age would need an SDC `enableWhenExpression`.
- SNOMED CT and ISO 3166-2 codes are checked against the ValueSets, but not against the code systems themselves, which would need a terminology server.
- `Sdc.java` covers what this form uses: launch context resources passed in directly (no `x-fhir-query`) and observation-based extraction (no definition-based extraction).
- "Since when?" stays free text, as on the paper form.
- The canonical URLs are identifiers in this repository's namespace and do not resolve to the resources.

## Acknowledgements

Task and FHIR server by the Institut für Medizinische Informatik, Universität zu Lübeck. The questionnaire content comes from the UKSH patient form, form version 001/07.2020. The demo uses [LHC-Forms](https://lhncbc.github.io/lforms/) by the U.S. National Library of Medicine. This is a student project and is not affiliated with or endorsed by UKSH or the university.

## License

[MIT](LICENSE)
