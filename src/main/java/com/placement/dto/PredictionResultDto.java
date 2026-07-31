package com.placement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionResultDto {
    private Double score;
    private String status; // Excellent, Good, Average, Needs Improvement
    private String badgeClass; // badge-success, badge-primary, badge-warning, badge-danger
    private List<String> suggestions;
    private List<SkillBreakdown> skillBreakdown;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SkillBreakdown {
        private String category;
        private double achievedScore;
        private double maxScore;
        private double percentage;
        private String status; // Strong, Satisfactory, Needs Work
    }
}
