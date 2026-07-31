package com.placement.controller;

import com.placement.dto.AssessmentFormDto;
import com.placement.dto.PredictionResultDto;
import com.placement.model.Assessment;
import com.placement.model.User;
import com.placement.service.AssessmentService;
import com.placement.service.PlacementPredictionEngine;
import com.placement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentApiController {

    @Autowired
    private AssessmentService assessmentService;

    @Autowired
    private UserService userService;

    @Autowired
    private PlacementPredictionEngine predictionEngine;

    @PostMapping("/evaluate")
    public ResponseEntity<PredictionResultDto> evaluateAssessment(@Valid @RequestBody AssessmentFormDto dto) {
        PredictionResultDto result = predictionEngine.predictReadiness(dto);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/latest")
    public ResponseEntity<Map<String, Object>> getLatest(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Optional<Assessment> latest = assessmentService.getLatestAssessment(user);
        if (latest.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        Assessment a = latest.get();
        AssessmentFormDto dto = new AssessmentFormDto(
                a.getStudentName(), a.getDepartment(), a.getCgpa(),
                a.getProjects(), a.getCertifications(), a.getCodingScore(),
                a.getAptitudeScore(), a.getCommunicationScore(), a.getMockInterviewScore(),
                a.getInternship(), a.getHackathon()
        );

        PredictionResultDto prediction = predictionEngine.predictReadiness(dto);

        Map<String, Object> response = new HashMap<>();
        response.put("assessment", a);
        response.put("prediction", prediction);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<Assessment>> getHistory(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(assessmentService.getStudentAssessments(user));
    }
}
