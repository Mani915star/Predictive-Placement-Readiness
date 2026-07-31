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
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class StudentController {

    @Autowired
    private UserService userService;

    @Autowired
    private AssessmentService assessmentService;

    @Autowired
    private PlacementPredictionEngine predictionEngine;

    @GetMapping("/dashboard")
    public String studentDashboard(Model model, Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<Assessment> history = assessmentService.getStudentAssessments(user);
        Optional<Assessment> latestOpt = assessmentService.getLatestAssessment(user);

        model.addAttribute("user", user);
        model.addAttribute("history", history);

        if (latestOpt.isPresent()) {
            Assessment latest = latestOpt.get();
            model.addAttribute("latestAssessment", latest);

            // Reconstruct PredictionResultDto for detailed skill breakdown and recommendations
            AssessmentFormDto latestForm = new AssessmentFormDto(
                    latest.getStudentName(),
                    latest.getDepartment(),
                    latest.getCgpa(),
                    latest.getProjects(),
                    latest.getCertifications(),
                    latest.getCodingScore(),
                    latest.getAptitudeScore(),
                    latest.getCommunicationScore(),
                    latest.getMockInterviewScore(),
                    latest.getInternship(),
                    latest.getHackathon()
            );
            PredictionResultDto prediction = predictionEngine.predictReadiness(latestForm);
            model.addAttribute("prediction", prediction);
        }

        return "student/dashboard";
    }

    @GetMapping("/assessment/new")
    public String assessmentForm(Model model, Authentication authentication) {
        User user = getCurrentUser(authentication);
        AssessmentFormDto formDto = new AssessmentFormDto();
        formDto.setStudentName(user.getName());
        formDto.setDepartment(user.getDepartment());

        model.addAttribute("user", user);
        model.addAttribute("assessmentForm", formDto);
        return "student/assessment-form";
    }

    @PostMapping("/assessment/submit")
    public String submitAssessment(@Valid @ModelAttribute("assessmentForm") AssessmentFormDto formDto,
                                   BindingResult bindingResult,
                                   Model model,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(authentication);

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            return "student/assessment-form";
        }

        Assessment saved = assessmentService.saveAssessment(formDto, user);
        redirectAttributes.addFlashAttribute("successMessage", "Placement readiness score calculated successfully!");
        return "redirect:/assessment/result/" + saved.getId();
    }

    @GetMapping("/assessment/result/{id}")
    public String viewAssessmentResult(@PathVariable("id") Long id, Model model, Authentication authentication) {
        User user = getCurrentUser(authentication);
        Assessment assessment = assessmentService.getAssessmentById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + id));

        // Ensure user owns assessment or is admin
        if (!assessment.getUser().getId().equals(user.getId()) && !user.getRole().name().equals("ROLE_ADMIN")) {
            return "redirect:/dashboard";
        }

        AssessmentFormDto formDto = new AssessmentFormDto(
                assessment.getStudentName(),
                assessment.getDepartment(),
                assessment.getCgpa(),
                assessment.getProjects(),
                assessment.getCertifications(),
                assessment.getCodingScore(),
                assessment.getAptitudeScore(),
                assessment.getCommunicationScore(),
                assessment.getMockInterviewScore(),
                assessment.getInternship(),
                assessment.getHackathon()
        );

        PredictionResultDto result = predictionEngine.predictReadiness(formDto);

        model.addAttribute("user", user);
        model.addAttribute("assessment", assessment);
        model.addAttribute("result", result);

        return "student/assessment-result";
    }

    @GetMapping("/assessment/history")
    public String viewHistory(Model model, Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<Assessment> history = assessmentService.getStudentAssessments(user);

        model.addAttribute("user", user);
        model.addAttribute("history", history);
        return "student/history";
    }

    @GetMapping("/assessment/edit/{id}")
    public String editAssessmentForm(@PathVariable("id") Long id, Model model, Authentication authentication) {
        User user = getCurrentUser(authentication);
        Assessment assessment = assessmentService.getAssessmentById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + id));

        if (!assessment.getUser().getId().equals(user.getId()) && !user.getRole().name().equals("ROLE_ADMIN")) {
            return "redirect:/dashboard";
        }

        AssessmentFormDto formDto = new AssessmentFormDto(
                assessment.getStudentName(),
                assessment.getDepartment(),
                assessment.getCgpa(),
                assessment.getProjects(),
                assessment.getCertifications(),
                assessment.getCodingScore(),
                assessment.getAptitudeScore(),
                assessment.getCommunicationScore(),
                assessment.getMockInterviewScore(),
                assessment.getInternship(),
                assessment.getHackathon()
        );

        model.addAttribute("user", user);
        model.addAttribute("assessmentForm", formDto);
        model.addAttribute("editingId", id);
        return "student/assessment-form";
    }

    @PostMapping("/assessment/update/{id}")
    public String updateAssessment(@PathVariable("id") Long id,
                                   @Valid @ModelAttribute("assessmentForm") AssessmentFormDto formDto,
                                   BindingResult bindingResult,
                                   Model model,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(authentication);

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("editingId", id);
            return "student/assessment-form";
        }

        Assessment updated = assessmentService.updateAssessment(id, formDto, user);
        redirectAttributes.addFlashAttribute("successMessage", "Placement readiness assessment updated successfully!");
        return "redirect:/assessment/result/" + updated.getId();
    }

    @PostMapping("/assessment/delete/{id}")
    public String deleteAssessment(@PathVariable("id") Long id,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(authentication);
        Assessment assessment = assessmentService.getAssessmentById(id).orElse(null);

        if (assessment != null && (assessment.getUser().getId().equals(user.getId()) || user.getRole().name().equals("ROLE_ADMIN"))) {
            assessmentService.deleteAssessment(id);
            redirectAttributes.addFlashAttribute("successMessage", "Assessment record deleted successfully.");
        }
        return "redirect:/assessment/history";
    }

    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userService.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Logged in user not found: " + email));
    }
}
