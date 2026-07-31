package com.placement.service;

import com.placement.dto.AssessmentFormDto;
import com.placement.dto.PredictionResultDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlacementPredictionEngineTest {

    private PlacementPredictionEngine engine;

    @BeforeEach
    void setUp() {
        engine = new PlacementPredictionEngine();
    }

    @Test
    void testPerfectScorePrediction() {
        AssessmentFormDto form = new AssessmentFormDto(
                "Top Student", "Computer Science", 10.0, 5, 4, 100, 100, 100, 100, true, true
        );

        PredictionResultDto result = engine.predictReadiness(form);

        assertEquals(100.0, result.getScore());
        assertEquals("Excellent", result.getStatus());
        assertEquals("bg-success", result.getBadgeClass());
        assertNotNull(result.getSuggestions());
        assertFalse(result.getSuggestions().isEmpty());
    }

    @Test
    void testLowScorePrediction() {
        AssessmentFormDto form = new AssessmentFormDto(
                "Struggling Student", "Electrical", 5.0, 0, 0, 30, 40, 45, 35, false, false
        );

        PredictionResultDto result = engine.predictReadiness(form);

        assertTrue(result.getScore() < 55.0, "Score should be less than 55%");
        assertEquals("Needs Improvement", result.getStatus());
        assertEquals("bg-danger", result.getBadgeClass());
        assertTrue(result.getSuggestions().size() >= 5, "Should generate multiple suggestions for weak areas");
    }

    @Test
    void testGoodScoreCategory() {
        AssessmentFormDto form = new AssessmentFormDto(
                "Good Student", "Information Technology", 8.0, 3, 1, 80, 75, 75, 70, true, false
        );

        PredictionResultDto result = engine.predictReadiness(form);

        assertTrue(result.getScore() >= 70.0 && result.getScore() < 85.0, "Expected score to be between 70.0 and 85.0, got: " + result.getScore());
        assertEquals("Good", result.getStatus());
    }
}
