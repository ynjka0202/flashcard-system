package com.flashcard;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks and evaluates achievements during a flashcard session.
 *
 * <p>Supported achievements:
 * <ul>
 *   <li>SPEED    - Answered all cards in a round in under 5 seconds average.</li>
 *   <li>CORRECT  - Answered every card correctly in the last round.</li>
 *   <li>REPEAT   - Answered a single card more than 5 times.</li>
 *   <li>CONFIDENT - Answered at least one card correctly at least 3 times.</li>
 * </ul>
 */
public class AchievementTracker {

    private final List<String> earned = new ArrayList<>();

    /**
     * Evaluates achievements after a completed round.
     *
     * @param cards      all cards in the session
     * @param roundTimes total response time (ms) per card in this round
     * @param allCorrect whether every card was answered correctly this round
     */
    public void evaluateRound(List<Card> cards, List<Long> roundTimes, boolean allCorrect) {
        checkSpeed(cards, roundTimes);
        checkCorrect(allCorrect);
        checkRepeat(cards);
        checkConfident(cards);
    }

    /** SPEED: average response time under 5 seconds per card this round. */
    private void checkSpeed(List<Card> cards, List<Long> roundTimes) {
        if (roundTimes.isEmpty()) return;
        long total = roundTimes.stream().mapToLong(Long::longValue).sum();
        double avgSeconds = (total / (double) roundTimes.size()) / 1000.0;
        if (avgSeconds < 5.0) {
            awardOnce("SPEED", "Average response time was under 5 seconds!");
        }
    }

    /** CORRECT: all cards answered correctly in the last round. */
    private void checkCorrect(boolean allCorrect) {
        if (allCorrect) {
            awardOnce("CORRECT", "All cards answered correctly this round!");
        }
    }

    /** REPEAT: at least one card has been answered more than 5 times. */
    private void checkRepeat(List<Card> cards) {
        for (Card card : cards) {
            if (card.totalAnswers() > 5) {
                awardOnce("REPEAT", "You answered a card more than 5 times!");
                return;
            }
        }
    }

    /** CONFIDENT: at least one card answered correctly at least 3 times. */
    private void checkConfident(List<Card> cards) {
        for (Card card : cards) {
            if (card.correctAnswers() >= 3) {
                awardOnce("CONFIDENT", "You answered a card correctly at least 3 times!");
                return;
            }
        }
    }

    /** Awards an achievement only once per session. */
    private void awardOnce(String name, String message) {
        if (!earned.contains(name)) {
            earned.add(name);
            System.out.println("🏆 Achievement unlocked: " + name + " — " + message);
        }
    }

    public List<String> getEarned() {
        return earned;
    }
}
