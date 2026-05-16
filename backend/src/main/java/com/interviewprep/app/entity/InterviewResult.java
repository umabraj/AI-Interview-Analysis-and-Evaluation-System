package com.interviewprep.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "interview_results")
public class InterviewResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id", nullable = false)
    public Interview interview;

    public int averageScore;
    public int technicalScore;
    public int communicationScore;
    public int relevanceScore;

    @Column(length = 1500)
    public String strongAreas;

    @Column(length = 1500)
    public String weakAreas;

    @Column(length = 2000)
    public String summaryFeedback;

    public Instant createdAt;
}
