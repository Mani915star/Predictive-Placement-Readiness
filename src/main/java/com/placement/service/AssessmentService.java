package com.placement.service;

import com.placement.dto.AssessmentFormDto;
import com.placement.dto.PredictionResultDto;
import com.placement.model.Assessment;
import com.placement.model.User;
import com.placement.repository.AssessmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AssessmentService {

    @Autowired
    private AssessmentRepository assessmentRepository;

    @Autowired
    private PlacementPredictionEngine predictionEngine;

    @Transactional
    public Assessment saveAssessment(AssessmentFormDto formDto, User user) {
        PredictionResultDto result = predictionEngine.predictReadiness(formDto);

        Assessment assessment = Assessment.builder()
                .user(user)
                .studentName(formDto.getStudentName())
                .department(formDto.getDepartment())
                .cgpa(formDto.getCgpa())
                .projects(formDto.getProjects())
                .certifications(formDto.getCertifications())
                .codingScore(formDto.getCodingScore())
                .aptitudeScore(formDto.getAptitudeScore())
                .communicationScore(formDto.getCommunicationScore())
                .mockInterviewScore(formDto.getMockInterviewScore())
                .internship(formDto.getInternship())
                .hackathon(formDto.getHackathon())
                .placementScore(result.getScore())
                .status(result.getStatus())
                .createdDate(LocalDateTime.now())
                .build();

        return assessmentRepository.save(assessment);
    }

    @Transactional
    public Assessment updateAssessment(Long id, AssessmentFormDto formDto, User user) {
        Assessment existing = assessmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + id));

        if (!existing.getUser().getId().equals(user.getId()) && !user.getRole().name().equals("ROLE_ADMIN")) {
            throw new SecurityException("Unauthorized assessment update access");
        }

        PredictionResultDto result = predictionEngine.predictReadiness(formDto);

        existing.setStudentName(formDto.getStudentName());
        existing.setDepartment(formDto.getDepartment());
        existing.setCgpa(formDto.getCgpa());
        existing.setProjects(formDto.getProjects());
        existing.setCertifications(formDto.getCertifications());
        existing.setCodingScore(formDto.getCodingScore());
        existing.setAptitudeScore(formDto.getAptitudeScore());
        existing.setCommunicationScore(formDto.getCommunicationScore());
        existing.setMockInterviewScore(formDto.getMockInterviewScore());
        existing.setInternship(formDto.getInternship());
        existing.setHackathon(formDto.getHackathon());
        existing.setPlacementScore(result.getScore());
        existing.setStatus(result.getStatus());

        return assessmentRepository.save(existing);
    }

    public List<Assessment> getStudentAssessments(User user) {
        return assessmentRepository.findByUserOrderByCreatedDateDesc(user);
    }

    public Optional<Assessment> getLatestAssessment(User user) {
        return assessmentRepository.findTopByUserOrderByCreatedDateDesc(user);
    }

    public Optional<Assessment> getAssessmentById(Long id) {
        return assessmentRepository.findById(id);
    }

    public List<Assessment> getAllAssessments() {
        return assessmentRepository.findAllByOrderByCreatedDateDesc();
    }

    public List<Assessment> searchAssessments(String query) {
        if (query == null || query.isBlank()) {
            return getAllAssessments();
        }
        return assessmentRepository.searchAssessments(query);
    }

    @Transactional
    public void deleteAssessment(Long id) {
        assessmentRepository.deleteById(id);
    }

    public PredictionResultDto evaluateForm(AssessmentFormDto formDto) {
        return predictionEngine.predictReadiness(formDto);
    }

    public Map<String, Object> getAdminStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<Assessment> all = assessmentRepository.findAllByOrderByCreatedDateDesc();

        long totalAssessments = all.size();
        double avgScore = assessmentRepository.getAveragePlacementScore() != null ?
                Math.round(assessmentRepository.getAveragePlacementScore() * 10.0) / 10.0 : 0.0;

        long excellentCount = assessmentRepository.countByStatus("Excellent");
        long goodCount = assessmentRepository.countByStatus("Good");
        long averageCount = assessmentRepository.countByStatus("Average");
        long needsImprovementCount = assessmentRepository.countByStatus("Needs Improvement");

        stats.put("totalAssessments", totalAssessments);
        stats.put("averagePlacementScore", avgScore);
        stats.put("excellentCount", excellentCount);
        stats.put("goodCount", goodCount);
        stats.put("averageCount", averageCount);
        stats.put("needsImprovementCount", needsImprovementCount);

        return stats;
    }
}
