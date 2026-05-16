package com.interviewprep.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id")
    public Interview interview;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public QuestionType type;

    @Column(nullable = false, length = 1000)
    public String prompt;

    @Column(length = 1000)
    public String expectedKeywords;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    public String answer;

    public Integer score;

    @Column(length = 1500)
    public String feedback;

    @Column(length = 2000)
    public String explanation;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    public String correctAnswer;

    @Column(length = 2000)
    public String correctExplanation;
}
