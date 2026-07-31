package com.placement.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentFormDto {

    @NotBlank(message = "Student name is required")
    private String studentName;

    @NotBlank(message = "Department is required")
    private String department;

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.0", message = "CGPA cannot be less than 0.0")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0")
    private Double cgpa;

    @NotNull(message = "Number of projects is required")
    @Min(value = 0, message = "Projects count cannot be negative")
    @Max(value = 50, message = "Projects count exceeds reasonable limit")
    private Integer projects;

    @NotNull(message = "Certifications count is required")
    @Min(value = 0, message = "Certifications count cannot be negative")
    @Max(value = 50, message = "Certifications count exceeds reasonable limit")
    private Integer certifications;

    @NotNull(message = "Coding skill score is required")
    @Min(value = 0, message = "Coding score must be between 0 and 100")
    @Max(value = 100, message = "Coding score must be between 0 and 100")
    private Integer codingScore;

    @NotNull(message = "Aptitude score is required")
    @Min(value = 0, message = "Aptitude score must be between 0 and 100")
    @Max(value = 100, message = "Aptitude score must be between 0 and 100")
    private Integer aptitudeScore;

    @NotNull(message = "Communication score is required")
    @Min(value = 0, message = "Communication score must be between 0 and 100")
    @Max(value = 100, message = "Communication score must be between 0 and 100")
    private Integer communicationScore;

    @NotNull(message = "Mock interview score is required")
    @Min(value = 0, message = "Mock interview score must be between 0 and 100")
    @Max(value = 100, message = "Mock interview score must be between 0 and 100")
    private Integer mockInterviewScore;

    @NotNull(message = "Internship status is required")
    private Boolean internship;

    @NotNull(message = "Hackathon participation status is required")
    private Boolean hackathon;
}
