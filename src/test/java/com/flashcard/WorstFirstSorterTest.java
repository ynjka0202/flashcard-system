package com.flashcard;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class WorstFirstSorterTest {

    @Test
    void testWorstFirstSorting() {
        Card good = new Card("Q1", "A1");
        good.addResult(true, 1000);

        Card bad = new Card("Q2", "A2");
        bad.addResult(false, 1000);

        List<Card> cards = List.of(good, bad);

        WorstFirstSorter sorter = new WorstFirstSorter();
        List<Card> sorted = sorter.reorganize(cards);

        assertEquals(bad, sorted.get(0));
    }
}