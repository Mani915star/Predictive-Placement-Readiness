package com.placement.service;

import com.placement.dto.AssessmentFormDto;
import com.placement.dto.PredictionResultDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class PlacementPredictionEngine {

    /**
     * Calculates placement readiness score (0-100%) based on input parameters.
     * Weight Allocation:
     * - CGPA: 20%
     * - Coding Skill: 20%
     * - Aptitude Score: 15%
     * - Communication Skill: 15%
     * - Mock Interview: 10%
     * - Projects: 8% (2% per project up to 4)
     * - Certifications: 4% (1.33% per certification up to 3)
     * - Internship Experience: 4%
     * - Hackathon Participation: 4%
     */
    public PredictionResultDto predictReadiness(AssessmentFormDto dto) {
        // 1. CGPA Contribution (max 20 points)
        double cgpaNormalized = Math.min(10.0, Math.max(0.0, dto.getCgpa())) / 10.0;
        double cgpaPoints = cgpaNormalized * 20.0;

        // 2. Coding Skill Contribution (max 20 points)
        double codingPoints = (Math.min(100, Math.max(0, dto.getCodingScore())) / 100.0) * 20.0;

        // 3. Aptitude Score Contribution (max 15 points)
        double aptitudePoints = (Math.min(100, Math.max(0, dto.getAptitudeScore())) / 100.0) * 15.0;

        // 4. Communication Skill Contribution (max 15 points)
        double commPoints = (Math.min(100, Math.max(0, dto.getCommunicationScore())) / 100.0) * 15.0;

        // 5. Mock Interview Contribution (max 10 points)
        double mockPoints = (Math.min(100, Math.max(0, dto.getMockInterviewScore())) / 100.0) * 10.0;

        // 6. Projects Contribution (max 8 points: 2 points per project up to 4)
        int projectCount = Math.max(0, dto.getProjects());
        double projectPoints = Math.min(4, projectCount) * 2.0;

        // 7. Certifications Contribution (max 4 points: ~1.33 points per cert up to 3)
        int certCount = Math.max(0, dto.getCertifications());
        double certPoints = Math.min(3, certCount) * 1.3333333333;

        // 8. Internship Experience (max 4 points)
        double internshipPoints = Boolean.TRUE.equals(dto.getInternship()) ? 4.0 : 0.0;

        // 9. Hackathon Participation (max 4 points)
        double hackathonPoints = Boolean.TRUE.equals(dto.getHackathon()) ? 4.0 : 0.0;

        // Calculate total score out of 100
        double totalScoreRaw = cgpaPoints + codingPoints + aptitudePoints + commPoints +
                               mockPoints + projectPoints + certPoints + internshipPoints + hackathonPoints;

        // Round to 1 decimal place
        double finalScore = BigDecimal.valueOf(totalScoreRaw)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();

        // Categorize Status
        String status;
        String badgeClass;
        if (finalScore >= 85.0) {
            status = "Excellent";
            badgeClass = "bg-success";
        } else if (finalScore >= 70.0) {
            status = "Good";
            badgeClass = "bg-info";
        } else if (finalScore >= 55.0) {
            status = "Average";
            badgeClass = "bg-warning text-dark";
        } else {
            status = "Needs Improvement";
            badgeClass = "bg-danger";
        }

        // Generate personalized recommendations
        List<String> suggestions = generateSuggestions(dto, finalScore);

        // Build detailed skill breakdown list for visual radar/bar reporting
        List<PredictionResultDto.SkillBreakdown> breakdown = new ArrayList<>();
        breakdown.add(new PredictionResultDto.SkillBreakdown("Academics (CGPA)", roundVal(cgpaPoints), 20.0, (cgpaPoints / 20.0) * 100, getStatusLabel(cgpaPoints / 20.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Coding & DSA", roundVal(codingPoints), 20.0, (codingPoints / 20.0) * 100, getStatusLabel(codingPoints / 20.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Aptitude & Logic", roundVal(aptitudePoints), 15.0, (aptitudePoints / 15.0) * 100, getStatusLabel(aptitudePoints / 15.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Communication Skills", roundVal(commPoints), 15.0, (commPoints / 15.0) * 100, getStatusLabel(commPoints / 15.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Mock Interview Performance", roundVal(mockPoints), 10.0, (mockPoints / 10.0) * 100, getStatusLabel(mockPoints / 10.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Projects & Portfolio", roundVal(projectPoints), 8.0, (projectPoints / 8.0) * 100, getStatusLabel(projectPoints / 8.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Industry Certifications", roundVal(certPoints), 4.0, (certPoints / 4.0) * 100, getStatusLabel(certPoints / 4.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Practical Internship", roundVal(internshipPoints), 4.0, (internshipPoints / 4.0) * 100, getStatusLabel(internshipPoints / 4.0)));
        breakdown.add(new PredictionResultDto.SkillBreakdown("Hackathon Experience", roundVal(hackathonPoints), 4.0, (hackathonPoints / 4.0) * 100, getStatusLabel(hackathonPoints / 4.0)));

        return PredictionResultDto.builder()
                .score(finalScore)
                .status(status)
                .badgeClass(badgeClass)
                .suggestions(suggestions)
                .skillBreakdown(breakdown)
                .build();
    }

    private List<String> generateSuggestions(AssessmentFormDto dto, double finalScore) {
        List<String> suggestions = new ArrayList<>();

        if (dto.getCgpa() < 7.5) {
            suggestions.add("Academic Focus: Your CGPA is " + dto.getCgpa() + ". Aim to improve academics above 7.5 to clear initial corporate screening filters.");
        }

        if (dto.getCodingScore() < 75) {
            suggestions.add("Coding Mastery: Improve coding skill score (currently " + dto.getCodingScore() + "/100). Practice Data Structures & Algorithms daily on LeetCode/HackerRank.");
        }

        if (dto.getAptitudeScore() < 70) {
            suggestions.add("Aptitude Preparation: Solve timed quantitative aptitude, logical reasoning, and data interpretation practice tests weekly.");
        }

        if (dto.getCommunicationScore() < 70) {
            suggestions.add("Communication & Soft Skills: Participate in group discussions, technical presentations, and practice clear articulation during technical explanations.");
        }

        if (dto.getMockInterviewScore() < 70) {
            suggestions.add("Mock Interviews: Schedule mock technical & HR interviews to build confidence under real interview pressure.");
        }

        if (dto.getProjects() < 2) {
            suggestions.add("Project Portfolio: Build at least 2 end-to-end full-stack projects (e.g. Spring Boot + REST API + Modern Web Frontend) and upload clean code to GitHub.");
        }

        if (dto.getCertifications() < 1) {
            suggestions.add("Certifications: Earn recognized tech certifications (e.g., AWS Certified Cloud Practitioner, Java/Spring Boot Certification).");
        }

        if (Boolean.FALSE.equals(dto.getInternship())) {
            suggestions.add("Practical Experience: Apply for internships, virtual corporate experiences, or open-source software contributions.");
        }

        if (Boolean.FALSE.equals(dto.getHackathon())) {
            suggestions.add("Hackathons & Contests: Participate in hackathons and coding contests to showcase problem-solving capabilities under deadlines.");
        }

        // If the candidate has few weak areas but still needs high-level polishing
        if (suggestions.isEmpty() || finalScore >= 85.0) {
            suggestions.add("Advanced System Design: Learn High-Level (HLD) & Low-Level (LLD) system design principles for tier-1 product software engineering roles.");
            suggestions.add("Behavioral Excellence: Practice the STAR method (Situation, Task, Action, Result) for leadership and behavioral interview questions.");
        }

        return suggestions;
    }

    private double roundVal(double val) {
        return BigDecimal.valueOf(val).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private String getStatusLabel(double ratio) {
        if (ratio >= 0.8) return "Strong";
        if (ratio >= 0.6) return "Satisfactory";
        return "Needs Improvement";
    }
}
