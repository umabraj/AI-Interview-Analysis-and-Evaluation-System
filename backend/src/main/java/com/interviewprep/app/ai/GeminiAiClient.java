package com.interviewprep.app.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class GeminiAiClient implements AiClient {
    private final RestTemplateBuilder builder;

    @Value("${app.ai.provider:mock}")
    private String provider;

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.base-url:}")
    private String baseUrl;

    @Value("${app.ai.model:gpt-4o-mini}")
    private String model;

    public GeminiAiClient(RestTemplateBuilder builder) {
        this.builder = builder;
    }

    @Override
    public List<String> generateQuestions(String prompt, int count) {
        if (!isRemoteAiEnabled()) {
            return mockQuestions(prompt, count);
        }
        try {
            String response = callProvider(prompt + "\nReturn exactly " + count + " unique interview questions as a numbered list.");
            List<String> parsed = parseQuestions(response);
            return parsed.isEmpty() ? mockQuestions(prompt, count) : parsed.stream().limit(count).toList();
        } catch (RuntimeException ex) {
            return mockQuestions(prompt, count);
        }
    }

    @Override
    public String chat(String message) {
        if (!isRemoteAiEnabled()) {
            return localChatReply(message);
        }
        try {
            String response = callProvider("You are a placement interview preparation coach."
                    + " Give a concise answer tailored to the exact user question."
                    + " Include a short explanation and one practical tip.\n\nUser question: " + message);
            return response == null || response.isBlank() ? localChatReply(message) : response;
        } catch (RuntimeException ex) {
            return localChatReply(message);
        }
    }

    private boolean isRemoteAiEnabled() {
        if (provider == null || provider.isBlank()) return false;
        if (apiKey == null || apiKey.isBlank()) return false;
        String normalized = provider.trim().toLowerCase(Locale.ROOT);
        return "gemini".equals(normalized) || "openai".equals(normalized);
    }

    private String callProvider(String prompt) {
        String normalized = provider == null ? "" : provider.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "gemini" -> callGemini(prompt);
            case "openai" -> callOpenAi(prompt);
            default -> "";
        };
    }

    private String localChatReply(String message) {
        String normalizedMessage = message == null ? "" : message.trim().replaceAll("\\s+", " ");
        if (normalizedMessage.isBlank()) {
            return "Please ask a specific interview preparation question. I can help with Java, Spring, SQL, React, DSA, HR questions, aptitude, or interview strategies. The more specific your question, the better I can guide you.";
        }
        String lower = normalizedMessage.toLowerCase(Locale.ROOT);
        
        // Use time-based variation for openers to add variety
        long timeSeed = System.currentTimeMillis() / 60000; // Changes every minute
        String[] openers = {
            "Here's a focused approach:",
            "For this question, consider:",
            "Interview-ready answer strategy:",
            "Key points to cover:",
            "Here's how to structure your answer:"
        };
        String opener = openers[(int) (timeSeed % openers.length)];
        
        String[] closers = {
            "Practice saying this in under 60 seconds.",
            "Try adding a personal project example to make it memorable.",
            "Record yourself answering this to improve delivery.",
            "Focus on clarity and confidence when presenting this.",
            "Remember to relate this back to your own experience."
        };
        String closer = closers[(int) ((timeSeed + normalizedMessage.length()) % closers.length)];
        
        // More specific keyword matching with better context
        if (lower.contains("java") && (lower.contains("collection") || lower.contains("arraylist") || lower.contains("hashmap"))) {
            return opener + " Java Collections: Start with the interface hierarchy (List/Set/Map). For ArrayList vs LinkedList, discuss array vs node-based storage, random access O(1) vs O(n), and when to use each. For HashMap, explain hashing, buckets, collision handling with LinkedList/red-black tree (Java 8+), and load factor. Always mention thread-safety considerations. " + closer;
        } else if (lower.contains("java") && lower.contains("spring")) {
            return opener + " Spring Framework: Explain dependency injection (constructor vs setter), @Autowired, @Component/@Service/@Repository stereotypes. For Spring Boot, cover auto-configuration, starter dependencies, and embedded servers. Mention how @SpringBootApplication combines @Configuration, @EnableAutoConfiguration, and @ComponentScan. " + closer;
        } else if (lower.contains("java") || lower.contains("jvm") || lower.contains("oops") || lower.contains("class") || lower.contains("object")) {
            return opener + " Core Java: Cover the four pillars of OOP - Abstraction (hiding complexity), Encapsulation (data hiding with private fields), Inheritance (code reuse), Polymorphism (method overloading/overriding). Give real examples like a Car class with start(), accelerate() methods. Mention abstraction levels: abstract classes vs interfaces. " + closer;
        } else if (lower.contains("sql") || lower.contains("database") || lower.contains("mysql") || lower.contains("join") || lower.contains("query")) {
            return opener + " SQL Fundamentals: Master JOINs (INNER, LEFT, RIGHT, FULL), GROUP BY with aggregate functions (COUNT, SUM, AVG), HAVING vs WHERE clause, subqueries, and indexing strategies. Practice common patterns: finding duplicates, Nth highest salary, self-joins. Always consider query performance and execution plans. " + closer;
        } else if (lower.contains("react") && (lower.contains("hook") || lower.contains("state") || lower.contains("effect"))) {
            return opener + " React Hooks: useState for local state management, useEffect for side effects (data fetching, subscriptions), useContext for global state, custom hooks for reusable logic. Explain dependency arrays, cleanup functions, and rules of hooks (call at top level, only in React functions). Mention common pitfalls like stale closures. " + closer;
        } else if (lower.contains("react") || lower.contains("javascript") || lower.contains("frontend") || lower.contains("component")) {
            return opener + " React/JavaScript: Explain component lifecycle (mount, update, unmount), props vs state, virtual DOM diffing, and one-way data flow. For JavaScript, cover closures, event loop, async/await, and ES6+ features (destructuring, spread operator, arrow functions). Always relate to user experience and performance. " + closer;
        } else if (lower.contains("hr") || lower.contains("introduce") || lower.contains("about yourself") || lower.contains("strength") || lower.contains("weakness") || lower.contains("tell me")) {
            return opener + " HR/Behavioral: Use the STAR method - Situation (set context), Task (your responsibility), Action (what you did), Result (quantifiable outcome). For 'tell me about yourself', structure: present role → key achievements → why this opportunity. For weaknesses, pick real ones with improvement actions. Keep answers 1-2 minutes max. " + closer;
        } else if (lower.contains("aptitude") || lower.contains("math") || lower.contains("logical") || lower.contains("reasoning") || lower.contains("percentage") || lower.contains("ratio")) {
            return opener + " Aptitude Strategy: Focus on high-frequency topics - percentages (increase/decrease), ratios and proportions, time-speed-distance, time-work, permutations/combinations, probability. Learn shortcuts: percentage change formula, compound vs simple interest, work efficiency ratios. Practice mental math daily for speed. " + closer;
        } else if (lower.contains("dsa") || lower.contains("data structure") || lower.contains("algorithm") || lower.contains("array") || lower.contains("linked list") || lower.contains("tree") || lower.contains("sorting")) {
            return opener + " DSA Approach: Start with brute force, then optimize. For arrays: two-pointer technique, sliding window. For strings: hashing, pattern matching. For trees: DFS/BFS traversals. Always analyze time/space complexity. Practice pattern recognition - many problems reuse the same core algorithms. Code on paper first, then implement. " + closer;
        } else if (lower.contains("improve") || lower.contains("score") || lower.contains("better") || lower.contains("performance")) {
            return opener + " Score Improvement: 1) Answer every question - partial attempts still earn points. 2) Map answers to expected keywords from the job description. 3) Use the structure: Definition → How it works → Real example from your projects. 4) Practice aloud daily. 5) Review feedback after each mock interview and target weak areas specifically. " + closer;
        } else if (lower.contains("prepare") || lower.contains("plan") || lower.contains("study") || lower.contains("schedule") || lower.contains("roadmap")) {
            return opener + " Study Plan: Week 1-2: Core language fundamentals + SQL basics. Week 3-4: Data structures and algorithms (focus on patterns). Week 5-6: Framework-specific concepts (Spring/React). Week 7-8: Mock interviews daily + HR preparation. Daily: 2 hours theory, 2 hours coding, 1 hour mock interviews. Track progress and revise weak topics weekly. " + closer;
        } else if (lower.contains("project") || lower.contains("experience") || lower.contains("internship")) {
            return opener + " Project Discussion: Use the STAR framework. Start with project overview (tech stack, team size, your role). Explain challenges faced and how you overcame them. Quantify impact (performance improvements, user metrics). Be ready to explain any technology mentioned on your resume. Practice explaining technical decisions and trade-offs you made. " + closer;
        } else if (lower.contains("salary") || lower.contains("expected") || lower.contains("negotiate")) {
            return opener + " Salary Discussion: Research market rates for your role and location. Give a range based on your research, not a fixed number. Consider total compensation (bonus, stocks, benefits). If asked about current salary, you can deflect politely: 'I'm focused on finding the right fit and believe your compensation is competitive.' Always negotiate professionally after receiving an offer. " + closer;
        } else {
            return opener + " For interview questions, structure your answer: 1) Define the concept clearly, 2) Explain how it works with technical details, 3) Provide a real-world example from your projects or experience, 4) Mention any trade-offs or alternatives. If you're unsure, say 'Let me think about this...' and work through it logically. Practice makes perfect! " + closer;
        }
    }

    private String callGemini(String prompt) {
        RestTemplate restTemplate = builder.build();
        String url = (baseUrl == null || baseUrl.isBlank())
                ? "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent"
                : baseUrl;
        url = url + "?key=" + apiKey;
        Map<String, Object> body = Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(body, headers), Map.class);
        return extractGeminiText(response.getBody());
    }

    private String callOpenAi(String prompt) {
        RestTemplate restTemplate = builder.build();
        String url = (baseUrl == null || baseUrl.isBlank())
                ? "https://api.openai.com/v1/chat/completions"
                : baseUrl;
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", prompt)),
                "temperature", 0.4
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(body, headers), Map.class);
        return extractOpenAiText(response.getBody());
    }

    private String extractGeminiText(Map<?, ?> body) {
        if (body == null) return "";
        Object candidatesObj = body.get("candidates");
        if (!(candidatesObj instanceof List<?> candidates) || candidates.isEmpty()) return "";
        Object firstCandidateObj = candidates.get(0);
        if (!(firstCandidateObj instanceof Map<?, ?> firstCandidate)) return "";
        Object contentObj = firstCandidate.get("content");
        if (!(contentObj instanceof Map<?, ?> contentMap)) return "";
        Object partsObj = contentMap.get("parts");
        if (!(partsObj instanceof List<?> parts) || parts.isEmpty()) return "";

        StringBuilder out = new StringBuilder();
        for (Object partObj : parts) {
            if (!(partObj instanceof Map<?, ?> partMap)) continue;
            Object textObj = partMap.get("text");
            if (textObj == null) continue;
            String text = textObj.toString().trim();
            if (text.isBlank()) continue;
            if (out.length() > 0) out.append("\n");
            out.append(text);
        }
        return out.toString().trim();
    }

    private String extractOpenAiText(Map<?, ?> body) {
        if (body == null) return "";
        Object choicesObj = body.get("choices");
        if (!(choicesObj instanceof List<?> choices) || choices.isEmpty()) return "";
        Object firstChoiceObj = choices.get(0);
        if (!(firstChoiceObj instanceof Map<?, ?> firstChoice)) return "";
        Object messageObj = firstChoice.get("message");
        if (!(messageObj instanceof Map<?, ?> messageMap)) return "";
        Object contentObj = messageMap.get("content");
        return contentObj == null ? "" : contentObj.toString().trim();
    }

    private List<String> parseQuestions(String text) {
        List<String> questions = new ArrayList<>();
        if (text == null || text.isBlank()) return questions;
        for (String rawLine : text.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isBlank()) continue;
            String cleaned = line.replaceFirst("^\\d+[.)\\-]\\s*", "").trim();
            if (cleaned.length() < 8) continue;
            if (!cleaned.endsWith("?")) cleaned = cleaned + "?";
            questions.add(cleaned);
        }
        if (questions.isEmpty()) {
            Matcher matcher = Pattern.compile("(?:^|[,\\n])\\s*\\d+[.)-]\\s*([^?]+\\?)").matcher(text);
            while (matcher.find()) {
                questions.add(matcher.group(1).trim());
            }
        }
        return questions;
    }

    private List<String> mockQuestions(String prompt, int count) {
        String lower = prompt.toLowerCase(Locale.ROOT);
        List<String> bank;

        if (lower.contains("hard")) {
            bank = List.of(
                "Explain the internals of the JVM garbage collector and how G1GC differs from ZGC.",
                "Design a distributed rate limiter that works across multiple data centers.",
                "How would you implement a lock-free concurrent queue in Java?",
                "Describe the CAP theorem and how you would design a system that prioritizes consistency over availability.",
                "Walk through how you would debug a memory leak in a production Spring Boot application.",
                "Implement an LRU cache with O(1) get and put operations — explain your design choices.",
                "How does the Java memory model handle visibility and ordering guarantees across threads?",
                "Design a real-time leaderboard system that handles 1 million concurrent users."
            );
        } else if (lower.contains("medium")) {
            bank = List.of(
                "Explain the difference between HashMap and ConcurrentHashMap and when to use each.",
                "How does Spring Boot auto-configuration work internally?",
                "Write a SQL query to find the second highest salary from an employees table.",
                "Describe the SOLID principles and give a real example of applying the Open/Closed principle.",
                "How would you handle database transactions in a microservices architecture?",
                "Explain how JWT authentication works and what its security limitations are.",
                "What is the difference between optimistic and pessimistic locking in JPA?",
                "How would you design a REST API for a multi-tenant SaaS application?"
            );
        } else if (lower.contains("easy")) {
            bank = List.of(
                "What is the difference between an abstract class and an interface in Java?",
                "Explain what REST means and list the HTTP methods with their use cases.",
                "What is a primary key and a foreign key in a relational database?",
                "What is the difference between == and .equals() in Java?",
                "Explain what Git branching is and why it is useful.",
                "What is dependency injection and why is it used in Spring?",
                "What is the difference between ArrayList and LinkedList?",
                "Explain what a try-catch-finally block does in Java."
            );
        } else {
            // FRESHER
            bank = List.of(
                "Tell me about yourself and why you chose software development.",
                "What is object-oriented programming? Explain with a real-life example.",
                "What is the difference between a class and an object?",
                "Explain what a database is and give an example of a simple SQL SELECT query.",
                "What is HTML and how does it differ from CSS?",
                "What is a loop? Write a simple example in any language you know.",
                "What does version control mean and have you used Git?",
                "Where do you see yourself in 2 years and what skills are you currently building?"
            );
        }

        List<String> shuffled = new ArrayList<>(bank);
        Collections.shuffle(shuffled);
        return shuffled.stream().limit(Math.max(1, Math.min(count, shuffled.size()))).toList();
    }

    private String pick(int seed, String... options) {
        int index = Math.floorMod(seed, options.length);
        return options[index];
    }
}
