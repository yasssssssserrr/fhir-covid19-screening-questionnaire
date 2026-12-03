package org.example;

import ca.uhn.fhir.context.FhirContext;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Questionnaire.QuestionnaireItemComponent;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemComponent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Offline checks: builds the Questionnaire in memory, no FHIR server needed. */
class Covid19ScreeningQuestionnaireTest {

    private static final FhirContext CTX = FhirContext.forR5();
    private static Questionnaire questionnaire;
    private static List<String> linkIds;

    @BeforeAll
    static void build() {
        questionnaire = new Covid19ScreeningQuestionnaire("http://localhost/fhir").createQuestionnaire();
        linkIds = new ArrayList<>();
        collect(questionnaire.getItem(), linkIds);
    }

    @Test
    void hasThreeSectionsAndUniqueLinkIds() {
        assertEquals(List.of("begleitperson", "kind", "unterschrift"),
                questionnaire.getItem().stream().map(QuestionnaireItemComponent::getLinkId).toList());
        assertEquals(linkIds.size(), new HashSet<>(linkIds).size(), "linkIds must be unique");
    }

    @Test
    void enableWhenPointsToExistingQuestions() {
        List<QuestionnaireItemComponent> all = new ArrayList<>();
        flatten(questionnaire.getItem(), all);
        all.forEach(item -> item.getEnableWhen().forEach(ew ->
                assertTrue(linkIds.contains(ew.getQuestion()), item.getLinkId() + " -> " + ew.getQuestion())));
    }

    @Test
    void matchesSubmittedServerExport() throws IOException {
        Questionnaire exported = CTX.newJsonParser().parseResource(Questionnaire.class, read("Questionnaire.json"));
        List<String> exportedIds = new ArrayList<>();
        collect(exported.getItem(), exportedIds);
        assertEquals(exportedIds, linkIds);
    }

    @Test
    void exampleResponseOnlyAnswersKnownQuestions() throws IOException {
        QuestionnaireResponse response = CTX.newJsonParser()
                .parseResource(QuestionnaireResponse.class, read("QuestionnaireResponse.json"));
        List<String> answered = new ArrayList<>();
        collectResponse(response.getItem(), answered);
        assertFalse(answered.isEmpty());
        answered.forEach(id -> assertTrue(linkIds.contains(id), "unknown linkId " + id));
    }

    private static String read(String name) throws IOException {
        return Files.readString(Path.of("examples", name));
    }

    private static void flatten(List<QuestionnaireItemComponent> items, List<QuestionnaireItemComponent> out) {
        for (QuestionnaireItemComponent item : items) {
            out.add(item);
            flatten(item.getItem(), out);
        }
    }

    private static void collect(List<QuestionnaireItemComponent> items, List<String> out) {
        List<QuestionnaireItemComponent> all = new ArrayList<>();
        flatten(items, all);
        all.forEach(item -> out.add(item.getLinkId()));
    }

    private static void collectResponse(List<QuestionnaireResponseItemComponent> items, List<String> out) {
        for (QuestionnaireResponseItemComponent item : items) {
            out.add(item.getLinkId());
            collectResponse(item.getItem(), out);
            for (QuestionnaireResponseItemAnswerComponent answer : item.getAnswer()) {
                collectResponse(answer.getItem(), out);
            }
        }
    }
}
