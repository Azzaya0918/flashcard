package flashcard;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CardOrganizer implementations.
 */
class CardOrganizerTest {

    private final Card cardA = new Card("Q1", "A1");
    private final Card cardB = new Card("Q2", "A2");
    private final Card cardC = new Card("Q3", "A3");
    private final List<Card> cards = List.of(cardA, cardB, cardC);

    // ---- RandomSorter ----

    @Test
    void randomSorterReturnsSameCards() {
        RandomSorter sorter = new RandomSorter();
        List<Card> result = sorter.organize(cards);
        assertEquals(cards.size(), result.size());
        assertTrue(result.containsAll(cards));
    }

    // ---- RecentMistakesFirstSorter ----

    @Test
    void recentMistakesFirstPutsWrongCardsFirst() {
        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        sorter.recordMistake(cardC);

        List<Card> result = sorter.organize(cards);

        assertEquals(cardC, result.get(0), "Wrong card should be first");
        assertTrue(result.contains(cardA));
        assertTrue(result.contains(cardB));
    }

    @Test
    void recentMistakesFirstClearResetsOrder() {
        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        sorter.recordMistake(cardB);
        sorter.clearMistakes();

        List<Card> result = sorter.organize(cards);
        // After clearing, original order preserved (no mistakes)
        assertEquals(cards.size(), result.size());
        assertNotEquals(cardB, result.get(0));
    }

    @Test
    void recentMistakesPreservesRelativeOrder() {
        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        sorter.recordMistake(cardC);
        sorter.recordMistake(cardA);

        List<Card> result = sorter.organize(cards);

        // cardA and cardC were wrong; cardA comes before cardC in original list
        int idxA = result.indexOf(cardA);
        int idxC = result.indexOf(cardC);
        assertTrue(idxA < idxC, "cardA should come before cardC (original order preserved)");
        // cardB (no mistake) should be last
        assertEquals(cardB, result.get(result.size() - 1));
    }

    // ---- WorstFirstSorter ----

    @Test
    void worstFirstSortsHighestMistakeRateFirst() {
        WorstFirstSorter sorter = new WorstFirstSorter();

        // cardA: 2 mistakes, 0 correct -> 100% mistake rate
        sorter.recordMistake(cardA);
        sorter.recordMistake(cardA);

        // cardB: 1 mistake, 1 correct -> 50% mistake rate
        sorter.recordMistake(cardB);
        sorter.recordCorrect(cardB);

        // cardC: 0 mistakes -> 0%
        sorter.recordCorrect(cardC);

        List<Card> result = sorter.organize(cards);

        assertEquals(cardA, result.get(0));
        assertEquals(cardB, result.get(1));
        assertEquals(cardC, result.get(2));
    }

    @Test
    void worstFirstNoDataPreservesCards() {
        WorstFirstSorter sorter = new WorstFirstSorter();
        List<Card> result = sorter.organize(cards);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(cards));
    }
}
