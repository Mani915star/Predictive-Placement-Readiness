package com.placement.controller;

import com.placement.model.Assessment;
import com.placement.model.User;
import com.placement.service.AssessmentService;
import com.placement.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AssessmentService assessmentService;

    @GetMapping("/dashboard")
    public String adminDashboard(@RequestParam(value = "query", required = false) String query,
                                 Model model,
                                 Authentication authentication) {
        User adminUser = userService.findByEmail(authentication.getName()).orElse(null);
        List<Assessment> assessments = assessmentService.searchAssessments(query);
        List<User> students = userService.searchStudents(query);
        Map<String, Object> stats = assessmentService.getAdminStatistics();

        model.addAttribute("adminUser", adminUser);
        model.addAttribute("assessments", assessments);
        model.addAttribute("students", students);
        model.addAttribute("stats", stats);
        model.addAttribute("query", query);

        return "admin/dashboard";
    }

    @PostMapping("/assessment/delete/{id}")
    public String deleteAssessment(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            assessmentService.deleteAssessment(id);
            redirectAttributes.addFlashAttribute("successMessage", "Assessment record deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting assessment record: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/student/delete/{id}")
    public String deleteStudent(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student user account deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting student account: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/export/csv")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"Placement_Readiness_Report.csv\"");

        List<Assessment> list = assessmentService.getAllAssessments();
        PrintWriter writer = response.getWriter();

        // Write CSV Header
        writer.println("Assessment ID,Student Name,Email,Department,CGPA,Projects,Certifications,Coding Score,Aptitude Score,Comm Score,Mock Interview,Internship,Hackathon,Placement Score (%),Status,Created Date");

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Write CSV Data
        for (Assessment a : list) {
            String email = (a.getUser() != null) ? a.getUser().getEmail() : "N/A";
            writer.printf("%d,\"%s\",\"%s\",\"%s\",%.2f,%d,%d,%d,%d,%d,%d,%s,%s,%.1f,\"%s\",\"%s\"\n",
                    a.getId(),
                    escapeCsv(a.getStudentName()),
                    escapeCsv(email),
                    escapeCsv(a.getDepartment()),
                    a.getCgpa(),
                    a.getProjects(),
                    a.getCertifications(),
                    a.getCodingScore(),
                    a.getAptitudeScore(),
                    a.getCommunicationScore(),
                    a.getMockInterviewScore(),
                    Boolean.TRUE.equals(a.getInternship()) ? "Yes" : "No",
                    Boolean.TRUE.equals(a.getHackathon()) ? "Yes" : "No",
                    a.getPlacementScore(),
                    escapeCsv(a.getStatus()),
                    a.getCreatedDate() != null ? a.getCreatedDate().format(dtf) : ""
            );
        }
        writer.flush();
    }

    private String escapeCsv(String str) {
        if (str == null) return "";
        return str.replace("\"", "\"\"");
    }
}
