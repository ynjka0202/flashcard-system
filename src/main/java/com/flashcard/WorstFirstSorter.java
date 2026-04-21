package com.flashcard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sorts cards by their overall error rate, worst (most mistakes) appearing first.
 * Cards with no history are placed at the end.
 */
public class WorstFirstSorter implements CardOrganizer {

    @Override
    public List<Card> reorganize(List<Card> cards) {
        List<Card> sorted = new ArrayList<>(cards);
        sorted.sort(Comparator.comparingDouble(this::errorRate).reversed());
        return sorted;
    }

    /**
     * Calculates the error rate of a card (wrong answers / total answers).
     * Returns -1 for cards with no history so they sort to the end.
     */
    private double errorRate(Card card) {
        int total = card.totalAnswers();
        if (total == 0) return -1.0;
        int wrong = total - card.correctAnswers();
        return (double) wrong / total;
    }
}
