// Generated from the Java model by DemoPage.java, do not edit. Refresh: mvnw test -DupdateExamples=true
const DEMO = {
"questionnaire": {
  "resourceType": "Questionnaire",
  "id": "covid19-screening-kinder",
  "language": "de-DE",
  "contained": [ {
    "resourceType": "ValueSet",
    "id": "covid19-symptome-erwachsene",
    "language": "de-DE",
    "url": "https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/ValueSet/covid19-symptome-erwachsene",
    "version": "2.1.0",
    "name": "COVID19SymptomeErwachsene",
    "title": "COVID-19-Symptome Erwachsene",
    "status": "active",
    "date": "2026-12-03",
    "publisher": "Gruppe C, MedDatInt WS 2025/26",
    "description": "Beschwerden, die bei der Begleitperson abgefragt werden (SNOMED CT).",
    "compose": {
      "include": [ {
        "system": "http://snomed.info/sct",
        "concept": [ {
          "code": "49727002",
          "display": "Husten"
        }, {
          "code": "50219008",
          "display": "Heiserkeit"
        }, {
          "code": "68962001",
          "display": "Gliederschmerz"
        }, {
          "code": "25064002",
          "display": "Kopfschmerz"
        }, {
          "code": "386661006",
          "display": "Fieber"
        }, {
          "code": "267036007",
          "display": "Luftnot"
        }, {
          "code": "62315008",
          "display": "Durchfall"
        }, {
          "code": "44169009",
          "display": "Geruchsverlust"
        }, {
          "code": "36955009",
          "display": "Geschmacksverlust"
        }, {
          "code": "16932000",
          "display": "Übelkeit/Erbrechen"
        }, {
          "code": "40917007",
          "display": "Verwirrtheit"
        } ]
      } ]
    },
    "expansion": {
      "timestamp": "2026-12-03",
      "contains": [ {
        "system": "http://snomed.info/sct",
        "code": "49727002",
        "display": "Husten"
      }, {
        "system": "http://snomed.info/sct",
        "code": "50219008",
        "display": "Heiserkeit"
      }, {
        "system": "http://snomed.info/sct",
        "code": "68962001",
        "display": "Gliederschmerz"
      }, {
        "system": "http://snomed.info/sct",
        "code": "25064002",
        "display": "Kopfschmerz"
      }, {
        "system": "http://snomed.info/sct",
        "code": "386661006",
        "display": "Fieber"
      }, {
        "system": "http://snomed.info/sct",
        "code": "267036007",
        "display": "Luftnot"
      }, {
        "system": "http://snomed.info/sct",
        "code": "62315008",
        "display": "Durchfall"
      }, {
        "system": "http://snomed.info/sct",
        "code": "44169009",
        "display": "Geruchsverlust"
      }, {
        "system": "http://snomed.info/sct",
        "code": "36955009",
        "display": "Geschmacksverlust"
      }, {
        "system": "http://snomed.info/sct",
        "code": "16932000",
        "display": "Übelkeit/Erbrechen"
      }, {
        "system": "http://snomed.info/sct",
        "code": "40917007",
        "display": "Verwirrtheit"
      } ]
    }
  }, {
    "resourceType": "ValueSet",
    "id": "covid19-symptome-kind",
    "language": "de-DE",
    "url": "https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/ValueSet/covid19-symptome-kind",
    "version": "2.1.0",
    "name": "COVID19SymptomeKind",
    "title": "COVID-19-Symptome Kind",
    "status": "active",
    "date": "2026-12-03",
    "publisher": "Gruppe C, MedDatInt WS 2025/26",
    "description": "Beschwerden, die beim Kind abgefragt werden, inkl. der Zusatzsymptome für Kinder unter 5 Jahren (SNOMED CT).",
    "compose": {
      "include": [ {
        "system": "http://snomed.info/sct",
        "concept": [ {
          "code": "49727002",
          "display": "Husten"
        }, {
          "code": "50219008",
          "display": "Heiserkeit"
        }, {
          "code": "68962001",
          "display": "Gliederschmerz"
        }, {
          "code": "25064002",
          "display": "Kopfschmerz"
        }, {
          "code": "386661006",
          "display": "Fieber"
        }, {
          "code": "267036007",
          "display": "Luftnot"
        }, {
          "code": "21522001",
          "display": "Bauchschmerz"
        }, {
          "code": "62315008",
          "display": "Durchfall"
        }, {
          "code": "16932000",
          "display": "Übelkeit/Erbrechen"
        } ]
      } ]
    },
    "expansion": {
      "timestamp": "2026-12-03",
      "contains": [ {
        "system": "http://snomed.info/sct",
        "code": "49727002",
        "display": "Husten"
      }, {
        "system": "http://snomed.info/sct",
        "code": "50219008",
        "display": "Heiserkeit"
      }, {
        "system": "http://snomed.info/sct",
        "code": "68962001",
        "display": "Gliederschmerz"
      }, {
        "system": "http://snomed.info/sct",
        "code": "25064002",
        "display": "Kopfschmerz"
      }, {
        "system": "http://snomed.info/sct",
        "code": "386661006",
        "display": "Fieber"
      }, {
        "system": "http://snomed.info/sct",
        "code": "267036007",
        "display": "Luftnot"
      }, {
        "system": "http://snomed.info/sct",
        "code": "21522001",
        "display": "Bauchschmerz"
      }, {
        "system": "http://snomed.info/sct",
        "code": "62315008",
        "display": "Durchfall"
      }, {
        "system": "http://snomed.info/sct",
        "code": "16932000",
        "display": "Übelkeit/Erbrechen"
      } ]
    }
  }, {
    "resourceType": "ValueSet",
    "id": "reiseziele",
    "language": "de-DE",
    "url": "https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/ValueSet/reiseziele",
    "version": "2.1.0",
    "name": "Reiseziele",
    "title": "Reiseziele (Länder und Bundesländer)",
    "status": "active",
    "date": "2026-12-03",
    "publisher": "Gruppe C, MedDatInt WS 2025/26",
    "description": "Alle Länder nach ISO 3166-1 (Alpha-2) und alle deutschen Bundesländer nach ISO 3166-2:DE.",
    "compose": {
      "include": [ {
        "valueSet": [ "http://hl7.org/fhir/ValueSet/iso3166-1-2" ]
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "concept": [ {
          "code": "DE-BW",
          "display": "Baden-Württemberg"
        }, {
          "code": "DE-BY",
          "display": "Bayern"
        }, {
          "code": "DE-BE",
          "display": "Berlin"
        }, {
          "code": "DE-BB",
          "display": "Brandenburg"
        }, {
          "code": "DE-HB",
          "display": "Bremen"
        }, {
          "code": "DE-HH",
          "display": "Hamburg"
        }, {
          "code": "DE-HE",
          "display": "Hessen"
        }, {
          "code": "DE-MV",
          "display": "Mecklenburg-Vorpommern"
        }, {
          "code": "DE-NI",
          "display": "Niedersachsen"
        }, {
          "code": "DE-NW",
          "display": "Nordrhein-Westfalen"
        }, {
          "code": "DE-RP",
          "display": "Rheinland-Pfalz"
        }, {
          "code": "DE-SL",
          "display": "Saarland"
        }, {
          "code": "DE-SN",
          "display": "Sachsen"
        }, {
          "code": "DE-ST",
          "display": "Sachsen-Anhalt"
        }, {
          "code": "DE-SH",
          "display": "Schleswig-Holstein"
        }, {
          "code": "DE-TH",
          "display": "Thüringen"
        } ]
      } ]
    },
    "expansion": {
      "timestamp": "2026-12-03",
      "contains": [ {
        "system": "urn:iso:std:iso:3166",
        "code": "AD",
        "display": "Andorra"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AE",
        "display": "United Arab Emirates"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AF",
        "display": "Afghanistan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AG",
        "display": "Antigua & Barbuda"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AI",
        "display": "Anguilla"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AL",
        "display": "Albania"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AM",
        "display": "Armenia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AO",
        "display": "Angola"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AQ",
        "display": "Antarctica"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AR",
        "display": "Argentina"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AS",
        "display": "American Samoa"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AT",
        "display": "Austria"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AU",
        "display": "Australia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AW",
        "display": "Aruba"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AX",
        "display": "Åland Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "AZ",
        "display": "Azerbaijan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BA",
        "display": "Bosnia & Herzegovina"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BB",
        "display": "Barbados"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BD",
        "display": "Bangladesh"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BE",
        "display": "Belgium"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BF",
        "display": "Burkina Faso"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BG",
        "display": "Bulgaria"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BH",
        "display": "Bahrain"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BI",
        "display": "Burundi"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BJ",
        "display": "Benin"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BL",
        "display": "St. Barthélemy"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BM",
        "display": "Bermuda"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BN",
        "display": "Brunei"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BO",
        "display": "Bolivia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BQ",
        "display": "Caribbean Netherlands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BR",
        "display": "Brazil"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BS",
        "display": "Bahamas"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BT",
        "display": "Bhutan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BV",
        "display": "Bouvet Island"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BW",
        "display": "Botswana"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BY",
        "display": "Belarus"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "BZ",
        "display": "Belize"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CA",
        "display": "Canada"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CC",
        "display": "Cocos (Keeling) Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CD",
        "display": "Congo - Kinshasa"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CF",
        "display": "Central African Republic"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CG",
        "display": "Congo - Brazzaville"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CH",
        "display": "Switzerland"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CI",
        "display": "Côte d’Ivoire"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CK",
        "display": "Cook Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CL",
        "display": "Chile"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CM",
        "display": "Cameroon"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CN",
        "display": "China"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CO",
        "display": "Colombia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CR",
        "display": "Costa Rica"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CU",
        "display": "Cuba"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CV",
        "display": "Cape Verde"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CW",
        "display": "Curaçao"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CX",
        "display": "Christmas Island"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CY",
        "display": "Cyprus"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "CZ",
        "display": "Czechia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "DE",
        "display": "Germany"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "DJ",
        "display": "Djibouti"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "DK",
        "display": "Denmark"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "DM",
        "display": "Dominica"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "DO",
        "display": "Dominican Republic"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "DZ",
        "display": "Algeria"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "EC",
        "display": "Ecuador"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "EE",
        "display": "Estonia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "EG",
        "display": "Egypt"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "EH",
        "display": "Western Sahara"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ER",
        "display": "Eritrea"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ES",
        "display": "Spain"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ET",
        "display": "Ethiopia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "FI",
        "display": "Finland"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "FJ",
        "display": "Fiji"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "FK",
        "display": "Falkland Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "FM",
        "display": "Micronesia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "FO",
        "display": "Faroe Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "FR",
        "display": "France"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GA",
        "display": "Gabon"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GB",
        "display": "United Kingdom"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GD",
        "display": "Grenada"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GE",
        "display": "Georgia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GF",
        "display": "French Guiana"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GG",
        "display": "Guernsey"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GH",
        "display": "Ghana"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GI",
        "display": "Gibraltar"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GL",
        "display": "Greenland"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GM",
        "display": "Gambia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GN",
        "display": "Guinea"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GP",
        "display": "Guadeloupe"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GQ",
        "display": "Equatorial Guinea"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GR",
        "display": "Greece"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GS",
        "display": "South Georgia & South Sandwich Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GT",
        "display": "Guatemala"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GU",
        "display": "Guam"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GW",
        "display": "Guinea-Bissau"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "GY",
        "display": "Guyana"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "HK",
        "display": "Hong Kong SAR China"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "HM",
        "display": "Heard & McDonald Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "HN",
        "display": "Honduras"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "HR",
        "display": "Croatia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "HT",
        "display": "Haiti"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "HU",
        "display": "Hungary"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ID",
        "display": "Indonesia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IE",
        "display": "Ireland"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IL",
        "display": "Israel"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IM",
        "display": "Isle of Man"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IN",
        "display": "India"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IO",
        "display": "British Indian Ocean Territory"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IQ",
        "display": "Iraq"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IR",
        "display": "Iran"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IS",
        "display": "Iceland"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "IT",
        "display": "Italy"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "JE",
        "display": "Jersey"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "JM",
        "display": "Jamaica"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "JO",
        "display": "Jordan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "JP",
        "display": "Japan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KE",
        "display": "Kenya"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KG",
        "display": "Kyrgyzstan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KH",
        "display": "Cambodia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KI",
        "display": "Kiribati"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KM",
        "display": "Comoros"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KN",
        "display": "St. Kitts & Nevis"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KP",
        "display": "North Korea"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KR",
        "display": "South Korea"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KW",
        "display": "Kuwait"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KY",
        "display": "Cayman Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "KZ",
        "display": "Kazakhstan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LA",
        "display": "Laos"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LB",
        "display": "Lebanon"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LC",
        "display": "St. Lucia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LI",
        "display": "Liechtenstein"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LK",
        "display": "Sri Lanka"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LR",
        "display": "Liberia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LS",
        "display": "Lesotho"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LT",
        "display": "Lithuania"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LU",
        "display": "Luxembourg"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LV",
        "display": "Latvia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "LY",
        "display": "Libya"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MA",
        "display": "Morocco"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MC",
        "display": "Monaco"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MD",
        "display": "Moldova"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ME",
        "display": "Montenegro"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MF",
        "display": "St. Martin"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MG",
        "display": "Madagascar"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MH",
        "display": "Marshall Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MK",
        "display": "North Macedonia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ML",
        "display": "Mali"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MM",
        "display": "Myanmar (Burma)"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MN",
        "display": "Mongolia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MO",
        "display": "Macao SAR China"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MP",
        "display": "Northern Mariana Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MQ",
        "display": "Martinique"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MR",
        "display": "Mauritania"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MS",
        "display": "Montserrat"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MT",
        "display": "Malta"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MU",
        "display": "Mauritius"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MV",
        "display": "Maldives"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MW",
        "display": "Malawi"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MX",
        "display": "Mexico"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MY",
        "display": "Malaysia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "MZ",
        "display": "Mozambique"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NA",
        "display": "Namibia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NC",
        "display": "New Caledonia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NE",
        "display": "Niger"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NF",
        "display": "Norfolk Island"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NG",
        "display": "Nigeria"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NI",
        "display": "Nicaragua"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NL",
        "display": "Netherlands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NO",
        "display": "Norway"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NP",
        "display": "Nepal"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NR",
        "display": "Nauru"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NU",
        "display": "Niue"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "NZ",
        "display": "New Zealand"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "OM",
        "display": "Oman"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PA",
        "display": "Panama"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PE",
        "display": "Peru"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PF",
        "display": "French Polynesia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PG",
        "display": "Papua New Guinea"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PH",
        "display": "Philippines"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PK",
        "display": "Pakistan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PL",
        "display": "Poland"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PM",
        "display": "St. Pierre & Miquelon"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PN",
        "display": "Pitcairn Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PR",
        "display": "Puerto Rico"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PS",
        "display": "Palestinian Territories"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PT",
        "display": "Portugal"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PW",
        "display": "Palau"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "PY",
        "display": "Paraguay"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "QA",
        "display": "Qatar"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "RE",
        "display": "Réunion"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "RO",
        "display": "Romania"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "RS",
        "display": "Serbia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "RU",
        "display": "Russia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "RW",
        "display": "Rwanda"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SA",
        "display": "Saudi Arabia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SB",
        "display": "Solomon Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SC",
        "display": "Seychelles"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SD",
        "display": "Sudan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SE",
        "display": "Sweden"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SG",
        "display": "Singapore"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SH",
        "display": "St. Helena"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SI",
        "display": "Slovenia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SJ",
        "display": "Svalbard & Jan Mayen"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SK",
        "display": "Slovakia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SL",
        "display": "Sierra Leone"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SM",
        "display": "San Marino"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SN",
        "display": "Senegal"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SO",
        "display": "Somalia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SR",
        "display": "Suriname"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SS",
        "display": "South Sudan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ST",
        "display": "São Tomé & Príncipe"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SV",
        "display": "El Salvador"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SX",
        "display": "Sint Maarten"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SY",
        "display": "Syria"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "SZ",
        "display": "Eswatini"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TC",
        "display": "Turks & Caicos Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TD",
        "display": "Chad"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TF",
        "display": "French Southern Territories"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TG",
        "display": "Togo"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TH",
        "display": "Thailand"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TJ",
        "display": "Tajikistan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TK",
        "display": "Tokelau"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TL",
        "display": "Timor-Leste"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TM",
        "display": "Turkmenistan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TN",
        "display": "Tunisia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TO",
        "display": "Tonga"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TR",
        "display": "Turkey"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TT",
        "display": "Trinidad & Tobago"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TV",
        "display": "Tuvalu"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TW",
        "display": "Taiwan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "TZ",
        "display": "Tanzania"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "UA",
        "display": "Ukraine"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "UG",
        "display": "Uganda"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "UM",
        "display": "U.S. Outlying Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "US",
        "display": "United States"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "UY",
        "display": "Uruguay"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "UZ",
        "display": "Uzbekistan"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "VA",
        "display": "Vatican City"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "VC",
        "display": "St. Vincent & Grenadines"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "VE",
        "display": "Venezuela"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "VG",
        "display": "British Virgin Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "VI",
        "display": "U.S. Virgin Islands"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "VN",
        "display": "Vietnam"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "VU",
        "display": "Vanuatu"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "WF",
        "display": "Wallis & Futuna"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "WS",
        "display": "Samoa"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "YE",
        "display": "Yemen"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "YT",
        "display": "Mayotte"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ZA",
        "display": "South Africa"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ZM",
        "display": "Zambia"
      }, {
        "system": "urn:iso:std:iso:3166",
        "code": "ZW",
        "display": "Zimbabwe"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-BW",
        "display": "Baden-Württemberg"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-BY",
        "display": "Bayern"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-BE",
        "display": "Berlin"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-BB",
        "display": "Brandenburg"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-HB",
        "display": "Bremen"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-HH",
        "display": "Hamburg"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-HE",
        "display": "Hessen"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-MV",
        "display": "Mecklenburg-Vorpommern"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-NI",
        "display": "Niedersachsen"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-NW",
        "display": "Nordrhein-Westfalen"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-RP",
        "display": "Rheinland-Pfalz"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-SL",
        "display": "Saarland"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-SN",
        "display": "Sachsen"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-ST",
        "display": "Sachsen-Anhalt"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-SH",
        "display": "Schleswig-Holstein"
      }, {
        "system": "urn:iso:std:iso:3166:-2",
        "code": "DE-TH",
        "display": "Thüringen"
      } ]
    }
  } ],
  "extension": [ {
    "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-launchContext",
    "extension": [ {
      "url": "name",
      "valueCoding": {
        "system": "http://hl7.org/fhir/uv/sdc/CodeSystem/launchContext",
        "code": "patient"
      }
    }, {
      "url": "type",
      "valueCode": "Patient"
    }, {
      "url": "description",
      "valueString": "Das Kind, für das der Fragebogen ausgefüllt wird"
    } ]
  }, {
    "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-launchContext",
    "extension": [ {
      "url": "name",
      "valueCoding": {
        "system": "http://hl7.org/fhir/uv/sdc/CodeSystem/launchContext",
        "code": "user"
      }
    }, {
      "url": "type",
      "valueCode": "RelatedPerson"
    }, {
      "url": "description",
      "valueString": "Das begleitende Elternteil, das den Fragebogen ausfüllt"
    } ]
  } ],
  "url": "https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/Questionnaire/covid19-screening-kinder",
  "version": "2.1.0",
  "name": "COVID19ScreeningKinder",
  "title": "Kinder-Fragebogen zur Erfassung des Risikos der Infektion mit SARS CoV-2",
  "status": "active",
  "subjectType": [ "Patient" ],
  "date": "2026-12-03",
  "publisher": "Gruppe C, MedDatInt WS 2025/26",
  "description": "Digitale Fassung des UKSH-Kinder-Fragebogens zur Erfassung des Risikos einer Infektion mit SARS-CoV-2 („Corona-Virus“) vor stationärer Aufnahme oder ambulanten Besuchen am UKSH (Formularversion 001/07.2020). Das begleitende Elternteil beantwortet je vier Fragen zu sich selbst und zum Kind (Beschwerden, Kontakt zu bestätigten Fällen, Quarantäne, Reisen) und bestätigt die Angaben. Vorlage: [UKSH-Patientenfragebogen](https://www.uksh.de/uksh_media/Corona/Patientenfragebogen_zur_Erfassung_des_Risikos_der_Infektion_mit_SARS_CoV_2_vor_station%C3%A4rer_Aufnahme_oder_ambulanten_Besuchen_am_UKSH_20210126-p-526218.docx).",
  "purpose": "Einschätzung des SARS-CoV-2-Infektionsrisikos von Kind und Begleitperson vor dem Klinikbesuch.",
  "copyright": "Fragebogeninhalt: UKSH – Universitätsklinikum Schleswig-Holstein.",
  "code": [ {
    "system": "http://loinc.org",
    "code": "99357-6",
    "display": "COVID-19 health questions panel"
  } ],
  "item": [ {
    "linkId": "begleitperson",
    "text": "Abfrage begleitendes Elternteil",
    "type": "group",
    "required": true,
    "item": [ {
      "linkId": "begleitperson.kontaktdaten",
      "text": "Kontaktdaten Begleitperson",
      "type": "group",
      "required": true,
      "item": [ {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "iif(%user.name.where(use = 'official').exists(), %user.name.where(use = 'official'), %user.name.where(use.empty() or use = 'usual')).first().family"
          }
        } ],
        "linkId": "begleitperson.kontaktdaten.nachname",
        "text": "Name",
        "type": "string",
        "required": true
      }, {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "iif(%user.name.where(use = 'official').exists(), %user.name.where(use = 'official'), %user.name.where(use.empty() or use = 'usual')).first().given.first()"
          }
        } ],
        "linkId": "begleitperson.kontaktdaten.vorname",
        "text": "Vorname",
        "type": "string",
        "required": true
      }, {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "%user.birthDate"
          }
        } ],
        "linkId": "begleitperson.kontaktdaten.geburtsdatum",
        "text": "Geburtsdatum",
        "type": "date",
        "required": true
      }, {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "%user.telecom.where(system = 'phone').value.first()"
          }
        } ],
        "linkId": "begleitperson.kontaktdaten.telefon",
        "text": "Telefonnummer",
        "type": "string",
        "required": true
      }, {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "(%user.address.first().postalCode | %user.address.first().city).join(' ').where($this != '')"
          }
        } ],
        "linkId": "begleitperson.kontaktdaten.plz-ort",
        "text": "PLZ/Ort",
        "type": "string",
        "required": true
      }, {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "%user.address.first().line.first()"
          }
        } ],
        "linkId": "begleitperson.kontaktdaten.strasse-hausnummer",
        "text": "Straße/Hausnummer",
        "type": "string",
        "required": true
      } ]
    }, {
      "linkId": "begleitperson.beschwerden",
      "prefix": "1.",
      "text": "Haben bzw. hatten Sie in den letzten 14 Tagen neu aufgetretene Beschwerden?",
      "type": "boolean",
      "required": true,
      "item": [ {
        "linkId": "begleitperson.beschwerden.symptome",
        "code": [ {
          "system": "http://loinc.org",
          "code": "75325-1",
          "display": "Symptom"
        } ],
        "text": "Welche Beschwerden?",
        "type": "coding",
        "enableWhen": [ {
          "question": "begleitperson.beschwerden",
          "operator": "=",
          "answerBoolean": true
        } ],
        "required": true,
        "repeats": true,
        "answerValueSet": "#covid19-symptome-erwachsene"
      }, {
        "linkId": "begleitperson.beschwerden.seit",
        "text": "Seit wann fühlen Sie sich krank?",
        "type": "string",
        "enableWhen": [ {
          "question": "begleitperson.beschwerden",
          "operator": "=",
          "answerBoolean": true
        } ],
        "required": false
      } ]
    }, {
      "linkId": "begleitperson.covid-kontakt",
      "code": [ {
        "system": "http://loinc.org",
        "code": "99348-5",
        "display": "Have you been in close contact with anyone with COVID-19 in the last two weeks?"
      } ],
      "prefix": "2.",
      "text": "Hatten Sie in den letzten 14 Tagen einen persönlichen Kontakt (z.B. Gespräch, Umarmung) mit einer Person von der Sie wissen, dass das Coronavirus sicher in einem Labor nachgewiesen wurde?",
      "type": "boolean",
      "required": true
    }, {
      "linkId": "begleitperson.quarantaene",
      "prefix": "3.",
      "text": "Befinden Sie sich derzeit in einer angeordneten Quarantäne?",
      "type": "boolean",
      "required": true
    }, {
      "linkId": "begleitperson.reise",
      "prefix": "4.",
      "text": "Waren Sie in den letzten 2 Wochen verreist?",
      "type": "boolean",
      "required": true,
      "item": [ {
        "linkId": "begleitperson.reise.ziel",
        "text": "Welches Land/Bundesland?",
        "type": "coding",
        "enableWhen": [ {
          "question": "begleitperson.reise",
          "operator": "=",
          "answerBoolean": true
        } ],
        "required": true,
        "repeats": true,
        "answerConstraint": "optionsOrString",
        "answerValueSet": "#reiseziele"
      } ]
    } ]
  }, {
    "linkId": "kind",
    "text": "Abfrage Kind",
    "type": "group",
    "required": true,
    "item": [ {
      "linkId": "kind.identifikation",
      "text": "Identifikation Kind",
      "type": "group",
      "required": true,
      "item": [ {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "iif(%patient.name.where(use = 'official').exists(), %patient.name.where(use = 'official'), %patient.name.where(use.empty() or use = 'usual')).first().family"
          }
        } ],
        "linkId": "kind.identifikation.nachname",
        "text": "Name",
        "type": "string",
        "required": true
      }, {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "iif(%patient.name.where(use = 'official').exists(), %patient.name.where(use = 'official'), %patient.name.where(use.empty() or use = 'usual')).first().given.first()"
          }
        } ],
        "linkId": "kind.identifikation.vorname",
        "text": "Vorname",
        "type": "string",
        "required": true
      }, {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-initialExpression",
          "valueExpression": {
            "language": "text/fhirpath",
            "expression": "%patient.birthDate"
          }
        } ],
        "linkId": "kind.identifikation.geburtsdatum",
        "text": "Geburtsdatum",
        "type": "date",
        "required": true
      } ]
    }, {
      "linkId": "kind.beschwerden",
      "prefix": "1.",
      "text": "Hat bzw. hatte Ihr Kind in den letzten 14 Tagen neu aufgetretene Beschwerden?",
      "type": "boolean",
      "required": true,
      "item": [ {
        "extension": [ {
          "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-observationExtract",
          "valueBoolean": true
        } ],
        "linkId": "kind.beschwerden.symptome",
        "code": [ {
          "system": "http://loinc.org",
          "code": "75325-1",
          "display": "Symptom"
        } ],
        "text": "Welche Beschwerden?",
        "type": "coding",
        "enableWhen": [ {
          "question": "kind.beschwerden",
          "operator": "=",
          "answerBoolean": true
        } ],
        "required": true,
        "repeats": true,
        "answerValueSet": "#covid19-symptome-kind"
      }, {
        "linkId": "kind.beschwerden.seit",
        "text": "Seit wann fühlt es sich krank?",
        "type": "string",
        "enableWhen": [ {
          "question": "kind.beschwerden",
          "operator": "=",
          "answerBoolean": true
        } ],
        "required": false
      } ]
    }, {
      "extension": [ {
        "url": "http://hl7.org/fhir/uv/sdc/StructureDefinition/sdc-questionnaire-observationExtract",
        "valueBoolean": true
      } ],
      "linkId": "kind.covid-kontakt",
      "code": [ {
        "system": "http://loinc.org",
        "code": "99348-5",
        "display": "Have you been in close contact with anyone with COVID-19 in the last two weeks?"
      } ],
      "prefix": "2.",
      "text": "Hatte Ihr Kind in den letzten 14 Tagen einen persönlichen Kontakt (z.B. Gespräch, Umarmung) mit einer Person von der Sie wissen, dass das Coronavirus sicher in einem Labor nachgewiesen wurde?",
      "type": "boolean",
      "required": true
    }, {
      "linkId": "kind.quarantaene",
      "prefix": "3.",
      "text": "Befindet sich Ihr Kind derzeit in einer angeordneten Quarantäne?",
      "type": "boolean",
      "required": true
    }, {
      "linkId": "kind.reise",
      "prefix": "4.",
      "text": "War Ihr Kind in den letzten 2 Wochen verreist?",
      "type": "boolean",
      "required": true,
      "item": [ {
        "linkId": "kind.reise.ziel",
        "text": "Welches Land/Bundesland?",
        "type": "coding",
        "enableWhen": [ {
          "question": "kind.reise",
          "operator": "=",
          "answerBoolean": true
        } ],
        "required": true,
        "repeats": true,
        "answerConstraint": "optionsOrString",
        "answerValueSet": "#reiseziele"
      } ]
    } ]
  }, {
    "linkId": "unterschrift",
    "text": "Rechtliche Bestätigung",
    "type": "group",
    "required": true,
    "item": [ {
      "linkId": "unterschrift.ort-datum",
      "text": "Ort/Datum",
      "type": "string",
      "required": true
    }, {
      "linkId": "unterschrift.bestaetigung",
      "text": "Ich bestätige, dass alle Angaben wahrheitsgemäß sind und mir die rechtlichen Konsequenzen falscher Angaben bewusst sind.",
      "type": "boolean",
      "required": true
    } ]
  } ]
},
"patient": {
  "resourceType": "Patient",
  "id": "erika-gruenlich",
  "name": [ {
    "family": "Grünlich",
    "given": [ "Erika" ]
  } ],
  "gender": "female",
  "birthDate": "1846-10-01"
},
"user": {
  "resourceType": "RelatedPerson",
  "id": "antonie-gruenlich",
  "patient": {
    "reference": "Patient/erika-gruenlich"
  },
  "relationship": [ {
    "coding": [ {
      "system": "http://terminology.hl7.org/CodeSystem/v3-RoleCode",
      "code": "MTH",
      "display": "mother"
    } ]
  } ],
  "name": [ {
    "use": "official",
    "family": "Grünlich",
    "given": [ "Antonie" ]
  }, {
    "use": "maiden",
    "family": "Buddenbrook",
    "given": [ "Antonie" ]
  } ],
  "telecom": [ {
    "system": "phone",
    "value": "(0451) 122-41"
  } ],
  "gender": "female",
  "birthDate": "1827-08-06",
  "address": [ {
    "line": [ "Mengstraße 4" ],
    "city": "Lübeck",
    "postalCode": "23552"
  } ]
},
"response": {
  "resourceType": "QuestionnaireResponse",
  "id": "covid19-screening-erika-gruenlich",
  "questionnaire": "https://github.com/yasssssssserrr/fhir-covid19-screening-questionnaire/Questionnaire/covid19-screening-kinder|2.1.0",
  "status": "completed",
  "subject": {
    "reference": "Patient/erika-gruenlich"
  },
  "authored": "1852-11-16T10:00:00Z",
  "author": {
    "reference": "RelatedPerson/antonie-gruenlich"
  },
  "source": {
    "reference": "RelatedPerson/antonie-gruenlich"
  },
  "item": [ {
    "linkId": "begleitperson",
    "item": [ {
      "linkId": "begleitperson.kontaktdaten",
      "item": [ {
        "linkId": "begleitperson.kontaktdaten.nachname",
        "answer": [ {
          "valueString": "Grünlich"
        } ]
      }, {
        "linkId": "begleitperson.kontaktdaten.vorname",
        "answer": [ {
          "valueString": "Antonie"
        } ]
      }, {
        "linkId": "begleitperson.kontaktdaten.geburtsdatum",
        "answer": [ {
          "valueDate": "1827-08-06"
        } ]
      }, {
        "linkId": "begleitperson.kontaktdaten.telefon",
        "answer": [ {
          "valueString": "(0451) 122-41"
        } ]
      }, {
        "linkId": "begleitperson.kontaktdaten.plz-ort",
        "answer": [ {
          "valueString": "23552 Lübeck"
        } ]
      }, {
        "linkId": "begleitperson.kontaktdaten.strasse-hausnummer",
        "answer": [ {
          "valueString": "Mengstraße 4"
        } ]
      } ]
    }, {
      "linkId": "begleitperson.beschwerden",
      "answer": [ {
        "valueBoolean": false
      } ]
    }, {
      "linkId": "begleitperson.covid-kontakt",
      "answer": [ {
        "valueBoolean": false
      } ]
    }, {
      "linkId": "begleitperson.quarantaene",
      "answer": [ {
        "valueBoolean": false
      } ]
    }, {
      "linkId": "begleitperson.reise",
      "answer": [ {
        "valueBoolean": true,
        "item": [ {
          "linkId": "begleitperson.reise.ziel",
          "answer": [ {
            "valueCoding": {
              "system": "urn:iso:std:iso:3166:-2",
              "code": "DE-MV",
              "display": "Mecklenburg-Vorpommern"
            }
          } ]
        } ]
      } ]
    } ]
  }, {
    "linkId": "kind",
    "item": [ {
      "linkId": "kind.identifikation",
      "item": [ {
        "linkId": "kind.identifikation.nachname",
        "answer": [ {
          "valueString": "Grünlich"
        } ]
      }, {
        "linkId": "kind.identifikation.vorname",
        "answer": [ {
          "valueString": "Erika"
        } ]
      }, {
        "linkId": "kind.identifikation.geburtsdatum",
        "answer": [ {
          "valueDate": "1846-10-01"
        } ]
      } ]
    }, {
      "linkId": "kind.beschwerden",
      "answer": [ {
        "valueBoolean": true,
        "item": [ {
          "linkId": "kind.beschwerden.symptome",
          "answer": [ {
            "valueCoding": {
              "system": "http://snomed.info/sct",
              "code": "50219008",
              "display": "Heiserkeit"
            }
          }, {
            "valueCoding": {
              "system": "http://snomed.info/sct",
              "code": "386661006",
              "display": "Fieber"
            }
          }, {
            "valueCoding": {
              "system": "http://snomed.info/sct",
              "code": "21522001",
              "display": "Bauchschmerz"
            }
          } ]
        }, {
          "linkId": "kind.beschwerden.seit",
          "answer": [ {
            "valueString": "Seit ihrem Geburtstag"
          } ]
        } ]
      } ]
    }, {
      "linkId": "kind.covid-kontakt",
      "answer": [ {
        "valueBoolean": true
      } ]
    }, {
      "linkId": "kind.quarantaene",
      "answer": [ {
        "valueBoolean": true
      } ]
    }, {
      "linkId": "kind.reise",
      "answer": [ {
        "valueBoolean": false
      } ]
    } ]
  }, {
    "linkId": "unterschrift",
    "item": [ {
      "linkId": "unterschrift.ort-datum",
      "answer": [ {
        "valueString": "Lübeck, 16.11.1852"
      } ]
    }, {
      "linkId": "unterschrift.bestaetigung",
      "answer": [ {
        "valueBoolean": true
      } ]
    } ]
  } ]
}
};
