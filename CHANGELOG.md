# Changelog

## Unreleased

### Fixed

- Pre-fill takes the official name, else a usual or unlabelled one, and never a nickname or maiden name.
- A missing postcode or town no longer empties the PLZ/Ort field.
- Loss of smell (SNOMED `44169009`) and loss of taste (`36955009`) are two symptoms.
- The demo shows dates year first (`1827/08/06`) instead of month/day/year.

### Changed

- The HAPI FHIR server image is pinned to `v9.0.0-1` instead of `latest`.
- The local server from `docker compose` listens on this computer only.

## [2.1.0] – 2026-12-03

### Added

- **SDC pre-population**: the Questionnaire declares the child (`patient`) and the parent (`user`, a RelatedPerson) as `launchContext`; `initialExpression` (FHIRPath) fills in names, birth dates, phone and address from them. `Sdc.populate` evaluates the expressions with HAPI's FHIRPath engine, and the example response is built that way.
- **SDC observation extraction**: the child's symptoms (LOINC `75325-1`) and the contact question (LOINC `99348-5`) carry `item.code` and `observationExtract`. The example case now contains four Observations extracted from the response (`derivedFrom` points back to it).
- **FHIR R4**: every resource is also available as R4, converted with HAPI's `VersionConvertorFactory_40_50` and validated against R4. `exec:java -Dexec.args="<server> R4"` uploads to an R4 server; the R4 files are in `examples/r4/`.
- **Rendered form**: [live demo](https://yasssssssserrr.github.io/fhir-covid19-screening-questionnaire/) on GitHub Pages, rendered by LHC-Forms, showing the completed example, the SDC pre-population and the blank form. Its data file is generated from the Java model and checked by a test.
- `docker-compose.yml` for a local HAPI FHIR server, Dependabot for Maven and GitHub Actions.

### Changed

- The default server is now `http://localhost:8080/fhir/`; the course server (IMI Lübeck) is reachable only from the university network.
- The response is assembled along the questionnaire's structure (`Sdc.responseItems`), which rejects answers to unknown questions and follow-ups without their question.
- The mother's name is marked `official`, so pre-population picks it rather than the maiden name. The contact data therefore say "Grünlich" instead of "Grünlich, geb. Buddenbrook".
- Package `de.ibourk.fhir.screening` instead of `org.example`.
- CI uploads to both a HAPI FHIR R5 and an R4 server and also checks the extracted Observations.

## [2.0.0] – 2026-12-03

Rework after the course review of the submitted version. Breaking for existing responses: linkIds and answer types changed.

| Review point | Change |
|---|---|
| `description` not set | The Questionnaire now has `description`, plus `purpose`, `copyright`, `subjectType` and `language` |
| `answerOption` used for yes/no questions | Yes/no questions are `boolean` items; follow-ups are enabled with `answerBoolean = true` |
| `answerOption` instead of a ValueSet binding | The symptom questions are bound via `answerValueSet` to two new SNOMED CT ValueSets (adult, child) |
| linkId scheme not self-explanatory | linkIds name their content, e.g. `kind.beschwerden.symptome` instead of `kind.frage1.symptome`; the form's numbering moved to `item.prefix` |
| Very simple solution for country / federal state | The travel destination is a coded, repeatable answer bound to ValueSet *Reiseziele* (ISO 3166-1 countries and ISO 3166-2:DE federal states); free text is still allowed for anything else (`answerConstraint = optionsOrString`) |

### Also changed

- Canonical URLs in the project's own namespace instead of the UKSH document link, which is now referenced in `description`. `publisher` is the group; the UKSH content is credited in `copyright`.
- Fixed resource ids and upload via `PUT`: running the program again updates the resources instead of creating duplicates.
- Errors now stop the program with a non-zero exit code; before, they were only printed.
- `RelatedPerson` has the relationship (v3-RoleCode `MTH`), maiden name, birth date and address. The `QuestionnaireResponse` has `source` and points to the questionnaire with its version.
- Symptoms and travel destination are required when the question is answered yes.
- SNOMED CT code for *Übelkeit/Erbrechen* corrected from `422587007` (nausea) to `16932000` (nausea and vomiting).
- Sample answer corrected to "Grünlich, geb. Buddenbrook".
- Tests validate every resource with the HAPI FHIR instance validator, including the response against the questionnaire and its ValueSets. `examples/` is generated from the code and checked by a test.
- CI uploads everything to a HAPI FHIR R5 server and checks the result.
- Maven Wrapper; logging through SLF4J Simple; the sample case moved to its own class `ExampleCase`.

## [1.0.0] – 2025-12-08

Version as submitted for MedDatInt (CS4360).

[2.1.0]: https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/compare/v2.0.0...v2.1.0
[2.0.0]: https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/compare/v1.0.0...v2.0.0
[1.0.0]: https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/tree/v1.0.0
