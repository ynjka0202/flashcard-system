package com.flashcard;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CardTest {

    @Test
    void testCorrectAnswerTracking() {
        Card card = new Card("Q", "A");

        card.addResult(true, 1000);
        card.addResult(false, 2000);
        card.addResult(true, 1500);

        assertEquals(3, card.totalAnswers());
        assertEquals(2, card.correctAnswers());
    }

    @Test
    void testIncrementCorrect() {
        Card card = new Card("Q", "A");

        card.incrementCorrect();
        card.incrementCorrect();

        assertEquals(2, card.getCorrectCount());
    }

    @Test
    void testLastAnswerWasWrong() {
        Card card = new Card("Q", "A");

        card.addResult(true, 1000);
        card.addResult(false, 1000);

        assertTrue(card.lastAnswerWasWrong());
    }
}