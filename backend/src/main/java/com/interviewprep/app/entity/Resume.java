package com.interviewprep.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "resumes")
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @Column(nullable = false)
    public String fileName;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    public String extractedText;

    @Column(length = 1000)
    public String education;

    @Column(nullable = false)
    public Instant uploadedAt;

    @Column(length = 200)
    public String suggestedDomain;

    @Column(length = 1500)
    public String suggestedDomainReason;

    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Skill> skills = new ArrayList<>();
}
