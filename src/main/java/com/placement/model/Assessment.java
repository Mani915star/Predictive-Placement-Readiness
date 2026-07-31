package com.placement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "assessments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String studentName;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private Double cgpa;

    @Column(nullable = false)
    private Integer projects;

    @Column(nullable = false)
    private Integer certifications;

    @Column(nullable = false)
    private Integer codingScore;

    @Column(nullable = false)
    private Integer aptitudeScore;

    @Column(nullable = false)
    private Integer communicationScore;

    @Column(nullable = false)
    private Integer mockInterviewScore;

    @Column(nullable = false)
    private Boolean internship;

    @Column(nullable = false)
    private Boolean hackathon;

    @Column(nullable = false)
    private Double placementScore;

    @Column(nullable = false)
    private String status; // Excellent, Good, Average, Needs Improvement

    @Column(nullable = false)
    private LocalDateTime createdDate;

    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
    }
}
