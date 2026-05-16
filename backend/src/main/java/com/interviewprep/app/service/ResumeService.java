package com.interviewprep.app.service;

import com.interviewprep.app.dto.AppDtos.ResumeDto;
import com.interviewprep.app.dto.AppDtos.SkillDto;
import com.interviewprep.app.entity.Resume;
import com.interviewprep.app.entity.Skill;
import com.interviewprep.app.entity.User;
import com.interviewprep.app.repository.ResumeRepository;
import com.interviewprep.app.repository.UserRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.regex.Pattern;
import java.util.*;

@Service
public class ResumeService {
    private static final List<String> KNOWN_SKILLS = List.of(
            "Java", "Spring Boot", "React", "MySQL", "SQL", "Python", "Machine Learning", "AI", "ML",
            "Data Analysis", "JavaScript", "HTML", "CSS", "Tailwind", "Docker", "Git", "REST API",
            "Hibernate", "JPA", "AWS", "Node.js", "Collections", "Exception Handling", "TypeScript",
            "Angular", "Vue", "Express", "MongoDB", "PostgreSQL", "Oracle", "C", "C++", "C#",
            "Data Structures", "Algorithms", "Power BI", "Tableau", "Excel", "TensorFlow", "PyTorch",
            "Scikit-learn", "NLP", "Deep Learning", "Pandas", "NumPy", "Flask", "Django", "Kubernetes",
            "Linux", "Jenkins", "CI/CD", "Figma", "Communication", "Problem Solving"
    );

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    public ResumeService(ResumeRepository resumeRepository, UserRepository userRepository) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ResumeDto upload(Long userId, MultipartFile file) throws IOException {
        User user = userRepository.findById(userId).orElseThrow();
        String text;
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            text = new PDFTextStripper().getText(document);
        }
        Resume resume = new Resume();
        resume.user = user;
        resume.fileName = file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename();
        resume.extractedText = text;
        resume.education = extractEducation(text);
        resume.uploadedAt = Instant.now();
        for (String skillName : extractSkills(text)) {
            Skill skill = new Skill();
            skill.resume = resume;
            skill.name = skillName;
            skill.category = category(skillName);
            resume.skills.add(skill);
        }
        DomainSuggestion suggestion = suggestDomain(resume.skills);
        resume.suggestedDomain = suggestion.domain();
        resume.suggestedDomainReason = suggestion.reason();
        return toDto(resumeRepository.save(resume));
    }

    @Transactional(readOnly = true)
    public List<ResumeDto> list(Long userId) {
        return resumeRepository.findByUserIdOrderByUploadedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<String> latestSkills(Long userId) {
        return resumeRepository.findFirstByUserIdOrderByUploadedAtDesc(userId)
                .map(resume -> resume.skills.stream().map(skill -> skill.name).toList())
                .orElse(List.of("Java", "Problem Solving", "Communication"));
    }

    private Set<String> extractSkills(String text) {
        Set<String> found = new LinkedHashSet<>();
        for (String skill : KNOWN_SKILLS) {
            if (containsSkill(text, skill)) {
                found.add(skill);
            }
        }
        found.addAll(extractSkillsFromSection(text));
        return found;
    }

    private boolean containsSkill(String text, String skill) {
        String quoted = Pattern.quote(skill);
        String separatorAware = quoted.replace("\\ ", "\\E[\\s-]+\\Q");
        Pattern pattern = Pattern.compile("(?i)(?<![A-Za-z0-9+#.])" + separatorAware + "(?![A-Za-z0-9+#.])");
        return pattern.matcher(text).find();
    }

    private Set<String> extractSkillsFromSection(String text) {
        Set<String> skills = new LinkedHashSet<>();
        String[] lines = text.replace("\r", "").split("\n");
        boolean inSkills = false;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isBlank()) {
                if (inSkills) break;
                continue;
            }
            String normalized = line.toLowerCase(Locale.ROOT).replace(":", "").trim();
            if (isSkillsHeading(normalized)) {
                inSkills = true;
                String inline = line.contains(":") ? line.substring(line.indexOf(':') + 1) : "";
                addSkillTokens(skills, inline);
                continue;
            }
            if (inSkills && isNewSectionHeading(normalized)) {
                break;
            }
            if (inSkills) {
                addSkillTokens(skills, line);
            }
        }
        return skills;
    }

    private boolean isSkillsHeading(String normalized) {
        return normalized.equals("skills")
                || normalized.equals("technical skills")
                || normalized.equals("key skills")
                || normalized.equals("core skills")
                || normalized.equals("technologies")
                || normalized.equals("technical competencies");
    }

    private boolean isNewSectionHeading(String normalized) {
        return normalized.matches("(education|experience|work experience|projects|certifications|achievements|summary|profile|objective|interests|languages)");
    }

    private void addSkillTokens(Set<String> skills, String text) {
        for (String token : text.split("[,;|]")) {
            String skill = token.trim()
                    .replaceAll("^[-*]+\\s*", "")
                    .replaceAll("\\s+", " ");
            if (isLikelySkill(skill)) {
                skills.add(canonicalSkillName(skill));
            }
        }
    }

    private boolean isLikelySkill(String skill) {
        if (skill.length() < 2 || skill.length() > 40) return false;
        if (skill.matches(".*\\d{4}.*")) return false;
        String lower = skill.toLowerCase(Locale.ROOT);
        return !Set.of("and", "or", "with", "skills", "technical skills").contains(lower);
    }

    private String canonicalSkillName(String skill) {
        return KNOWN_SKILLS.stream()
                .filter(known -> known.equalsIgnoreCase(skill))
                .findFirst()
                .orElse(skill);
    }

    private String extractEducation(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("b.tech") || lower.contains("bachelor")) return "Bachelor degree detected";
        if (lower.contains("m.tech") || lower.contains("master")) return "Master degree detected";
        return "Education details extracted from resume text";
    }

    private String category(String skill) {
        if (List.of("Java", "Spring Boot", "Hibernate", "JPA").contains(skill)) return "Backend";
        if (List.of("React", "JavaScript", "HTML", "CSS", "Tailwind").contains(skill)) return "Frontend";
        if (List.of("MySQL", "SQL", "Data Analysis").contains(skill)) return "Data";
        return "Core";
    }

    private ResumeDto toDto(Resume resume) {
        return new ResumeDto(
                resume.id,
                resume.fileName,
                resume.skills.stream().map(skill -> new SkillDto(skill.id, skill.name, skill.category)).toList(),
                resume.education,
                resume.uploadedAt,
                resume.suggestedDomain,
                resume.suggestedDomainReason
        );
    }

    private DomainSuggestion suggestDomain(List<Skill> skills) {
        Set<String> names = skills.stream()
                .map(s -> s.name == null ? "" : s.name.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isBlank())
                .collect(LinkedHashSet::new, Set::add, Set::addAll);

        boolean hasBackend = names.stream().anyMatch(s -> s.contains("java") || s.contains("spring") || s.contains("hibernate") || s.contains("jpa") || s.contains("rest"));
        boolean hasFrontend = names.stream().anyMatch(s -> s.contains("react") || s.contains("javascript") || s.contains("html") || s.contains("css") || s.contains("tailwind"));
        boolean hasData = names.stream().anyMatch(s -> s.contains("sql") || s.contains("mysql") || s.contains("data analysis") || s.contains("analytics"));
        boolean hasMachineLearning = names.stream().anyMatch(s ->
                s.equals("machine learning")
                        || s.equals("ml")
                        || s.contains("deep learning")
                        || s.contains("nlp")
                        || s.contains("model")
                        || s.contains("tensorflow")
                        || s.contains("pytorch")
                        || s.contains("scikit"));
        boolean hasAi = names.contains("ai") || hasMachineLearning;
        boolean hasPython = names.contains("python");

        if (hasMachineLearning || (hasAi && hasPython) || (hasAi && hasData && !hasFrontend && !hasBackend)) {
            return new DomainSuggestion(
                    "AI/ML Engineer",
                    "Your resume shows Machine Learning/AI plus data skills. Target ML Engineer, Applied Scientist, or Data Scientist roles, and highlight model-building projects and evaluation metrics."
            );
        }
        if (hasBackend && hasFrontend) {
            return new DomainSuggestion(
                    "Full Stack Developer",
                    "Your skills cover both backend and frontend. Target Full Stack roles and emphasize end-to-end projects with APIs + UI, deployment, and testing."
            );
        }
        if (hasData) {
            return new DomainSuggestion(
                    "Data Analyst",
                    "Your resume indicates SQL/data work. Target Data Analyst or BI roles and showcase dashboards, analysis projects, and clear business insights."
            );
        }
        if (hasBackend) {
            return new DomainSuggestion(
                    "Backend Developer",
                    "Your resume is strongest in backend technologies. Target Java/Spring Boot backend roles and highlight REST APIs, database design, security, and performance."
            );
        }
        if (hasFrontend) {
            return new DomainSuggestion(
                    "Frontend Developer",
                    "Your resume is strongest in frontend technologies. Target React/UI roles and highlight responsive UI, component design, state management, and performance."
            );
        }
        return new DomainSuggestion(
                "Software Developer (Generalist)",
                "Your resume has a mixed skill profile. Pick one domain (backend/frontend/data) and build 1-2 strong projects to align your profile with job requirements."
        );
    }

    private record DomainSuggestion(String domain, String reason) {}
}
