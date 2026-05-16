package com.interviewprep.app.ai;

import java.util.List;

public interface AiClient {
    List<String> generateQuestions(String prompt, int count);
    String chat(String message);
}
