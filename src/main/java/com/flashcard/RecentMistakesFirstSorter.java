package com.flashcard;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Sorts cards so that recently incorrectly answered cards appear first.
 * Cards answered correctly (or not yet answered) follow in their original order.
 */
public class RecentMistakesFirstSorter implements CardOrganizer {

    @Override
    public List<Card> reorganize(List<Card> cards) {
        List<Card> mistakes = cards.stream()
                .filter(Card::lastAnswerWasWrong)
                .collect(Collectors.toList());

        List<Card> others = cards.stream()
                .filter(card -> !card.lastAnswerWasWrong())
                .collect(Collectors.toList());

        return Stream.concat(mistakes.stream(), others.stream())
                .collect(Collectors.toList());
    }
}
