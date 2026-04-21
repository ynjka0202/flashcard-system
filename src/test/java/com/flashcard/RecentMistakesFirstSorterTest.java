package com.flashcard;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class RecentMistakesFirstSorterTest {

    @Test
    void testRecentMistakesFirst() {
        Card correct = new Card("Q1", "A1");
        correct.addResult(true, 1000);

        Card wrong = new Card("Q2", "A2");
        wrong.addResult(false, 1000);

        List<Card> cards = List.of(correct, wrong);

        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        List<Card> result = sorter.reorganize(cards);

        assertEquals(wrong, result.get(0));
    }
}