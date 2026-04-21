package com.flashcard;

import java.util.ArrayList;
import java.util.List;

public class Card {

    private String question;
    private String answer;
    private final List<Boolean> results = new ArrayList<>();
    private final List<Long> responseTimes = new ArrayList<>();

    private int correctCount = 0;

    public Card(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public List<Boolean> getResults() { return results; }
    public List<Long> getResponseTimes() { return responseTimes; }

    public void invert() {
        String temp = this.question;
        this.question = this.answer;
        this.answer = temp;
    }

    public void addResult(boolean isCorrect, long responseTimeMs) {
        results.add(isCorrect);
        responseTimes.add(responseTimeMs);
    }

    public boolean lastAnswerWasWrong() {
        if (results.isEmpty()) return false;
        return !results.get(results.size() - 1);
    }

    public int totalAnswers() {
        return results.size();
    }

    public int correctAnswers() {
        return (int) results.stream().filter(r -> r).count();
    }
 public void incrementCorrect() {
        correctCount++;
    }

    public int getCorrectCount() {
        return correctCount;
    }
}