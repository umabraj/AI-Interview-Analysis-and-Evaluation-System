package com.interviewprep.app.service;

import com.interviewprep.app.ai.AiClient;
import com.interviewprep.app.dto.AppDtos.*;
import com.interviewprep.app.entity.*;
import com.interviewprep.app.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class InterviewService {
    private static final Set<String> QUESTION_STOPWORDS = Set.of(
            "what", "which", "when", "where", "why", "how", "would", "should", "could", "explain",
            "describe", "difference", "between", "about", "with", "from", "this", "that", "your",
            "have", "used", "using", "give", "real", "example", "examples", "tell", "mean", "means",
            "list", "walk", "through", "design", "implement", "internals", "works", "work"
    );
    private final AiClient aiClient;
    private final ResumeService resumeService;
    private final UserRepository userRepository;
    private final InterviewRepository interviewRepository;
    private final InterviewResultRepository resultRepository;
    private final RecommendationRepository recommendationRepository;

    public InterviewService(AiClient aiClient, ResumeService resumeService, UserRepository userRepository,
                            InterviewRepository interviewRepository, InterviewResultRepository resultRepository,
                            RecommendationRepository recommendationRepository) {
        this.aiClient = aiClient;
        this.resumeService = resumeService;
        this.userRepository = userRepository;
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
        this.recommendationRepository = recommendationRepository;
    }

    @Transactional
    public InterviewDto start(Long userId, GenerateQuestionsRequest request) {
        User user = userRepository.findById(userId).orElseThrow();
        List<String> skills = resumeService.latestSkills(userId);
        int count = request.count() <= 0 ? 8 : request.count();
        String prompt = "Generate " + count + " interview questions for " + request.roleName()
                + " at " + request.difficulty() + " level using resume skills " + skills
                + ". Include technical, HR, aptitude, and coding questions.";
        List<String> prompts = aiClient.generateQuestions(prompt, count);
        Interview interview = new Interview();
        interview.user = user;
        interview.roleName = request.roleName();
        interview.difficulty = request.difficulty();
        interview.startedAt = Instant.now();
        for (int i = 0; i < prompts.size(); i++) {
            Question question = new Question();
            question.interview = interview;
            question.prompt = prompts.get(i);
            question.type = typeForIndex(i);
            question.expectedKeywords = String.join(", ", keywordsForQuestion(question.prompt, request.roleName(), skills));
            interview.questions.add(question);
        }
        return toDto(interviewRepository.save(interview));
    }

    @Transactional
    public ResultDto submit(Long userId, Long interviewId, AnswerRequest request) {
        Interview interview = interviewRepository.findById(interviewId).orElseThrow();
        // handle lazy-loaded user
        Long interviewUserId = interview.user != null ? interview.user.id : null;
        if (interviewUserId != null && !interviewUserId.equals(userId)) {
            throw new SecurityException("Interview does not belong to user");
        }
        List<Question> questions = interview.questions;
        for (Question q : questions) {
            String answer = request.answers().getOrDefault(q.id, "");
            Evaluation evaluation = evaluate(answer, q.prompt, q.expectedKeywords);
            q.answer = answer;
            q.score = evaluation.score();
            q.feedback = evaluation.feedback();
            q.explanation = evaluation.explanation();
            if (q.score != null && q.score < 70) {
                ModelAnswer model = modelAnswer(q.prompt, q.expectedKeywords);
                q.correctAnswer = model.answer();
                q.correctExplanation = model.explanation();
            } else {
                q.correctAnswer = null;
                q.correctExplanation = null;
            }
        }
        int avg = (int) questions.stream().map(q -> q.score).filter(Objects::nonNull).mapToInt(Integer::intValue).average().orElse(0);
        int technical = averageByType(questions, QuestionType.TECHNICAL, QuestionType.CODING);
        int communication = (int) questions.stream().mapToInt(q -> grammarScore(q.answer)).average().orElse(0);
        int relevance = (int) questions.stream().mapToInt(q -> relevanceScore(q.answer, expectedTerms(q.prompt, q.expectedKeywords))).average().orElse(0);
        interview.completedAt = Instant.now();
        InterviewResult result = new InterviewResult();
        result.interview = interview;
        result.averageScore = avg;
        result.technicalScore = technical;
        result.communicationScore = communication;
        result.relevanceScore = relevance;
        result.strongAreas = strongAreas(avg, technical, communication);
        result.weakAreas = weakAreas(avg, technical, communication);
        result.summaryFeedback = "Your mock interview score is " + avg + "%. Review the feedback beside each answer and retake the role-specific round.";
        result.createdAt = Instant.now();
        interview.result = result;
        interviewRepository.save(interview);
        generateRecommendations(interview.user, result);
        return toResultDto(resultRepository.findByInterviewId(interviewId).orElse(result));
    }

    @Transactional(readOnly = true)
    public List<InterviewDto> list(Long userId) {
        return interviewRepository.findByUserIdOrderByStartedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ResultDto result(Long userId, Long interviewId) {
        InterviewResult result = resultRepository.findByInterviewId(interviewId).orElseThrow();
        Long interviewUserId = result.interview != null && result.interview.user != null ? result.interview.user.id : null;
        if (interviewUserId != null && !interviewUserId.equals(userId)) {
            throw new SecurityException("Result does not belong to user");
        }
        return toResultDto(result);
    }

    private Evaluation evaluate(String answer, String prompt, String expectedKeywords) {
        List<String> expectedTerms = expectedTerms(prompt, expectedKeywords);
        String expected = expectedTerms.isEmpty() ? "core concepts for this question" : String.join(", ", expectedTerms);
        if (answer == null || answer.isBlank()) {
            return new Evaluation(0, "No answer provided.",
                "You did not attempt this question. Review the topic and practice answering it out loud before your next mock round.");
        }
        int keyword = relevanceScore(answer, expectedTerms);
        int structure = structureScore(answer);
        if (keyword == 0 && structure < 45) {
            return new Evaluation(0, "Incorrect or incomplete answer.",
                    "Your answer did not match the expected concepts. Key points expected: " + expected
                            + ". Revise the topic and answer in this order: concept → explanation → one example.");
        }
        int score = keyword == 0
                ? Math.min(65, structure)
                : (int) Math.round((keyword * 0.7) + (structure * 0.3));
        score = Math.max(0, Math.min(100, score));
        String feedback;
        String explanation;
        if (score >= 70) {
            feedback = "Strong answer.";
            explanation = "Your answer covered the key concepts well. To make it interview-ready, add one concrete project example and quantify the impact where possible.";
        } else if (score >= 40) {
            feedback = "Decent answer. Needs improvement.";
            String firstKeyword = expectedTerms.isEmpty() ? "the key concepts" : expectedTerms.get(0);
            explanation = "Your answer touched on the topic but missed important keywords: " + firstKeyword + ". Structure your answer: define the concept → explain how it works → give a project example.";
        } else {
            feedback = "Incorrect or incomplete answer.";
            explanation = "Your answer did not address the core concept. Key points expected: " + expected + ". Revise the fundamentals, write a 3-sentence definition, and practice with an example from your project.";
        }
        return new Evaluation(score, feedback, explanation);
    }

    private int relevanceScore(String answer, String keywords) {
        return relevanceScore(answer, expectedTerms(null, keywords));
    }

    private int relevanceScore(String answer, List<String> expected) {
        if (answer == null || answer.isBlank()) return 0;
        if (expected.isEmpty()) return 0;
        String normalizedAnswer = answer.toLowerCase(Locale.ROOT);
        long matched = expected.stream().filter(k -> containsKeyword(normalizedAnswer, k)).count();
        return (int) Math.round((matched * 100.0) / expected.size());
    }

    private List<String> expectedTerms(String prompt, String expectedKeywords) {
        LinkedHashSet<String> terms = new LinkedHashSet<>();
        terms.addAll(extractPromptKeywords(prompt));
        terms.addAll(questionSpecificTerms(prompt));
        if (terms.isEmpty() && expectedKeywords != null) {
            Arrays.stream(expectedKeywords.split(","))
                    .map(String::trim)
                    .map(s -> s.toLowerCase(Locale.ROOT))
                    .filter(s -> s.length() >= 3)
                    .filter(s -> !QUESTION_STOPWORDS.contains(s))
                    .limit(5)
                    .forEach(terms::add);
        }
        return terms.stream().limit(8).toList();
    }

    private List<String> questionSpecificTerms(String prompt) {
        String p = prompt == null ? "" : prompt.toLowerCase(Locale.ROOT);
        if (p.contains("version control") || p.contains("git")) {
            return List.of("version", "control", "git", "commit", "push", "branch");
        }
        if (p.contains("database") || p.contains("sql")) {
            return List.of("database", "data", "sql", "select", "table", "records");
        }
        if (p.contains("object-oriented") || p.contains("oop")) {
            return List.of("object", "class", "encapsulation", "inheritance", "polymorphism", "abstraction");
        }
        if (p.contains("html") || p.contains("css")) {
            return List.of("html", "structure", "css", "style", "web", "page");
        }
        if (p.contains("loop")) {
            return List.of("loop", "repeat", "condition", "iteration", "for", "while");
        }
        return List.of();
    }

    private int grammarScore(String answer) {
        if (answer == null || answer.isBlank()) return 0;
        int words = answer.trim().split("\\s+").length;
        int sentenceCount = Math.max(1, answer.split("[.!?]+").length);
        int lengthComponent = Math.min(60, words * 2);
        int sentenceComponent = Math.min(40, sentenceCount * 10);
        return Math.min(100, lengthComponent + sentenceComponent);
    }

    private int structureScore(String answer) {
        if (answer == null || answer.isBlank()) return 0;
        int words = answer.trim().split("\\s+").length;
        int sentences = Math.max(1, answer.split("[.!?]+").length);
        int lengthScore = Math.min(70, words * 3);
        int sentenceScore = Math.min(30, sentences * 10);
        return Math.min(100, lengthScore + sentenceScore);
    }

    private boolean containsKeyword(String answer, String keyword) {
        if (keyword.contains(" ")) {
            return answer.contains(keyword);
        }
        return Pattern.compile("\\b" + Pattern.quote(keyword) + "\\b").matcher(answer).find();
    }

    private int averageByType(List<Question> questions, QuestionType... types) {
        Set<QuestionType> allowed = Set.of(types);
        return (int) questions.stream()
                .filter(q -> allowed.contains(q.type))
                .map(q -> q.score)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }

    private void generateRecommendations(User user, InterviewResult result) {
        List<Recommendation> recommendations = new ArrayList<>();
        if (result.technicalScore < 65) {
            recommendations.add(rec(user, "Technical Fundamentals", "Practice Java Collections, OOP, SQL joins, REST APIs, and exception handling.", "High"));
        }
        if (result.communicationScore < 70) {
            recommendations.add(rec(user, "Communication", "Record concise answers using Situation, Task, Action, Result and avoid one-line responses.", "Medium"));
        }
        if (result.relevanceScore < 70) {
            recommendations.add(rec(user, "Answer Relevance", "Map every answer to the question, then add one keyword and one project example.", "High"));
        }
        if (recommendations.isEmpty()) {
            recommendations.add(rec(user, "Coding Practice", "Move to timed DSA practice and system design basics for placement differentiation.", "Medium"));
        }
        recommendationRepository.saveAll(recommendations);
    }

    private Recommendation rec(User user, String topic, String message, String priority) {
        Recommendation recommendation = new Recommendation();
        recommendation.user = user;
        recommendation.topic = topic;
        recommendation.message = message;
        recommendation.priority = priority;
        recommendation.createdAt = Instant.now();
        return recommendation;
    }

    private QuestionType typeForIndex(int i) {
        return switch (i % 4) {
            case 1 -> QuestionType.HR;
            case 2 -> QuestionType.APTITUDE;
            case 3 -> QuestionType.CODING;
            default -> QuestionType.TECHNICAL;
        };
    }

    private List<String> keywordsForQuestion(String prompt, String role, List<String> skills) {
        LinkedHashSet<String> keywords = new LinkedHashSet<>(extractPromptKeywords(prompt));
        keywords.addAll(questionSpecificTerms(prompt));
        if (keywords.isEmpty()) {
            keywords.addAll(keywordsFor(role, skills));
        }
        return keywords.stream().limit(10).toList();
    }

    private List<String> extractPromptKeywords(String prompt) {
        if (prompt == null || prompt.isBlank()) return List.of();
        String normalized = prompt.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9\\s]", " ");
        return Arrays.stream(normalized.split("\\s+"))
                .map(String::trim)
                .filter(token -> token.length() >= 4)
                .filter(token -> !QUESTION_STOPWORDS.contains(token))
                .distinct()
                .limit(6)
                .toList();
    }

    private List<String> keywordsFor(String role, List<String> skills) {
        LinkedHashSet<String> keywords = new LinkedHashSet<>();
        skills.stream()
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(s -> s.toLowerCase(Locale.ROOT))
                .forEach(keywords::add);

        String normalizedRole = role == null ? "" : role.toLowerCase(Locale.ROOT);
        if (normalizedRole.contains("java")) {
            keywords.addAll(List.of("java", "spring", "jvm", "api", "sql", "collections"));
        } else if (normalizedRole.contains("full stack")) {
            keywords.addAll(List.of("react", "javascript", "api", "database", "spring", "state"));
        } else if (normalizedRole.contains("data")) {
            keywords.addAll(List.of("sql", "analytics", "statistics", "visualization", "dashboard"));
        } else if (normalizedRole.contains("aiml")) {
            keywords.addAll(List.of("model", "training", "features", "evaluation", "dataset"));
        } else {
            keywords.addAll(List.of("api", "database", "debugging", "testing"));
        }

        return keywords.stream().limit(10).toList();
    }

    private String strongAreas(int avg, int technical, int communication) {
        List<String> areas = new ArrayList<>();
        if (avg >= 70) areas.add("Overall consistency");
        if (technical >= 70) areas.add("Technical concepts");
        if (communication >= 70) areas.add("Communication");
        return areas.isEmpty() ? "Willingness to attempt questions" : String.join(", ", areas);
    }

    private String weakAreas(int avg, int technical, int communication) {
        List<String> areas = new ArrayList<>();
        if (avg < 70) areas.add("Answer depth");
        if (technical < 70) areas.add("Technical keywords");
        if (communication < 70) areas.add("Structured speaking");
        return String.join(", ", areas);
    }

    private InterviewDto toDto(Interview interview) {
        return new InterviewDto(interview.id, interview.roleName, interview.difficulty, interview.startedAt, interview.completedAt,
                interview.questions.stream().map(q -> new QuestionDto(q.id, q.type, q.prompt, q.expectedKeywords, q.answer, q.score, q.feedback)).toList());
    }

    private ResultDto toResultDto(InterviewResult result) {
        List<QuestionResultDto> questions = result.interview.questions.stream()
                .map(q -> new QuestionResultDto(q.id, q.prompt, q.type, q.answer, q.score, q.feedback, q.explanation, q.correctAnswer, q.correctExplanation))
                .toList();
        return new ResultDto(result.interview.id, result.averageScore, result.technicalScore, result.communicationScore, result.relevanceScore, result.strongAreas, result.weakAreas, result.summaryFeedback, questions);
    }

    private record Evaluation(int score, String feedback, String explanation) {}

    private ModelAnswer modelAnswer(String prompt, String expectedKeywords) {
        ModelAnswer specific = specificModelAnswer(prompt);
        if (specific != null) {
            return specific;
        }
        List<String> keys = Arrays.stream((expectedKeywords == null ? "" : expectedKeywords).split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .filter(s -> s.length() >= 3)
                .limit(6)
                .toList();

        String topic = (prompt == null || prompt.isBlank()) ? "this topic" : prompt.trim();
        String keywordsText = keys.isEmpty() ? "key concepts" : String.join(", ", keys);

        String answer = "A strong answer should cover " + keywordsText + ". In simple terms, explain the definition, how it works, and one practical example related to " + topic + ".";
        String explanation = "Structure: definition → working → example. Mention at least 2-3 keywords (" + keywordsText + ") and connect the explanation to a project or real use case.";

        return new ModelAnswer(answer, explanation);
    }

    private ModelAnswer specificModelAnswer(String prompt) {
        String p = prompt == null ? "" : prompt.toLowerCase(Locale.ROOT);
        if (p.contains("version control") || p.contains("git")) {
            return new ModelAnswer(
                    "Version control is a system for tracking changes in code over time so developers can review history, collaborate, and restore earlier versions. Git is a popular version control tool. Common commands include git add to stage files, git commit to save a version, git push to upload changes, git pull to download changes, and branches to work on features safely.",
                    "A strong answer should mention tracking changes, collaboration, history/rollback, and Git commands such as add, commit, push, pull, and branch."
            );
        }
        if (p.contains("database") || p.contains("sql")) {
            return new ModelAnswer(
                    "A database is an organized collection of data stored electronically so it can be accessed, managed, and updated. SQL is used to query relational databases. Example: SELECT * FROM students; returns all rows from the students table, while SELECT name FROM students WHERE id = 1; returns the name of one student.",
                    "A complete answer should define database, mention tables/records, and give a valid SELECT query with what it returns."
            );
        }
        if (p.contains("object-oriented") || p.contains("oop")) {
            return new ModelAnswer(
                    "Object-oriented programming organizes code using classes and objects. A class is a blueprint and an object is an instance of that blueprint. The main principles are encapsulation, inheritance, polymorphism, and abstraction. For example, a Car class can have fields like color and methods like start or accelerate.",
                    "A good OOP answer should define class/object and briefly explain the four pillars with a simple real-world example."
            );
        }
        if (p.contains("html") || p.contains("css")) {
            return new ModelAnswer(
                    "HTML defines the structure and content of a web page, such as headings, paragraphs, forms, and links. CSS controls how that page looks, including colors, spacing, layout, and fonts. For example, HTML creates a button and CSS makes it blue, rounded, and properly sized.",
                    "A correct answer should separate structure/content from styling/presentation and include a small web-page example."
            );
        }
        if (p.contains("loop")) {
            return new ModelAnswer(
                    "A loop is used to repeat a block of code while a condition is true or for a fixed number of times. For example, a for loop can print numbers from 1 to 5 by increasing a counter each time. Loops reduce repeated code and are useful for processing lists or arrays.",
                    "Mention repetition, condition/counter, and one simple for or while loop use case."
            );
        }
        return null;
    }

    private ParsedAnswer parseModelAnswer(String text) {
        if (text == null || text.isBlank()) {
            return new ParsedAnswer("Revise the key concepts and answer with definition, working, and example.", "Use a structured answer and include relevant keywords.");
        }
        String[] lines = text.split("\\r?\\n");
        String answer = "";
        String explanation = "";
        for (String raw : lines) {
            String line = raw.trim();
            if (line.toLowerCase(Locale.ROOT).startsWith("answer:")) {
                answer = line.substring("answer:".length()).trim();
            } else if (line.toLowerCase(Locale.ROOT).startsWith("explanation:")) {
                explanation = line.substring("explanation:".length()).trim();
            }
        }
        if (answer.isBlank()) {
            answer = text.trim();
        }
        if (explanation.isBlank()) {
            explanation = "Use the structure: definition → working → example, and include the expected keywords.";
        }
        return new ParsedAnswer(answer, explanation);
    }

    private record ModelAnswer(String answer, String explanation) {}
    private record ParsedAnswer(String answer, String explanation) {}
}
