package flashcard;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple test runner (no external dependencies).
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Running Tests ===\n");

        testCardBasics();
        testRandomSorter();
        testRecentMistakesFirstSorter();
        testWorstFirstSorter();
        testCardLoader();

        System.out.println("\n=== Results: " + passed + " passed, " + failed + " failed ===");
        if (failed > 0) System.exit(1);
    }

    // ---- helpers ----

    static void assertTrue(String name, boolean condition) {
        if (condition) {
            System.out.println("  PASS: " + name);
            passed++;
        } else {
            System.out.println("  FAIL: " + name);
            failed++;
        }
    }

    static void assertEquals(String name, Object expected, Object actual) {
        assertTrue(name + " (expected=" + expected + ", got=" + actual + ")",
                   expected.equals(actual));
    }

    // ---- Card tests ----

    static void testCardBasics() {
        System.out.println("-- Card --");
        Card c = new Card("Q?", "A!");
        assertEquals("getQuestion", "Q?", c.getQuestion());
        assertEquals("getAnswer", "A!", c.getAnswer());
    }

    // ---- RandomSorter tests ----

    static void testRandomSorter() {
        System.out.println("-- RandomSorter --");
        Card a = new Card("Q1", "A1");
        Card b = new Card("Q2", "A2");
        Card c = new Card("Q3", "A3");
        List<Card> cards = List.of(a, b, c);

        RandomSorter sorter = new RandomSorter();
        List<Card> result = sorter.organize(cards);

        assertEquals("same size", cards.size(), result.size());
        assertTrue("contains all", result.containsAll(cards));
    }

    // ---- RecentMistakesFirstSorter tests ----

    static void testRecentMistakesFirstSorter() {
        System.out.println("-- RecentMistakesFirstSorter --");
        Card a = new Card("Q1", "A1");
        Card b = new Card("Q2", "A2");
        Card c = new Card("Q3", "A3");
        List<Card> cards = new ArrayList<>(List.of(a, b, c));

        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        sorter.recordMistake(c);
        List<Card> result = sorter.organize(cards);

        assertEquals("wrong card first", c, result.get(0));
        assertTrue("contains all", result.containsAll(cards));

        // After clear, no longer first
        sorter.clearMistakes();
        List<Card> result2 = sorter.organize(cards);
        assertTrue("c not forced first after clear",
                   !result2.get(0).equals(c) || result2.get(0).equals(cards.get(0)));

        // Preserves relative order of mistakes
        sorter.recordMistake(c);
        sorter.recordMistake(a);
        List<Card> result3 = sorter.organize(cards);
        int idxA = result3.indexOf(a);
        int idxC = result3.indexOf(c);
        assertTrue("a before c (original order within mistakes)", idxA < idxC);
        assertEquals("b is last (no mistake)", b, result3.get(result3.size() - 1));
    }

    // ---- WorstFirstSorter tests ----

    static void testWorstFirstSorter() {
        System.out.println("-- WorstFirstSorter --");
        Card a = new Card("Q1", "A1");
        Card b = new Card("Q2", "A2");
        Card c = new Card("Q3", "A3");
        List<Card> cards = new ArrayList<>(List.of(a, b, c));

        WorstFirstSorter sorter = new WorstFirstSorter();
        // a: 2 wrong, 0 right -> 100%
        sorter.recordMistake(a);
        sorter.recordMistake(a);
        // b: 1 wrong, 1 right -> 50%
        sorter.recordMistake(b);
        sorter.recordCorrect(b);
        // c: 0 wrong, 1 right -> 0%
        sorter.recordCorrect(c);

        List<Card> result = sorter.organize(cards);
        assertEquals("a first (100%)", a, result.get(0));
        assertEquals("b second (50%)", b, result.get(1));
        assertEquals("c last (0%)", c, result.get(2));
    }

    // ---- CardLoader tests ----

    static void testCardLoader() throws IOException {
        System.out.println("-- CardLoader --");

        // Valid file
        Path f = Files.createTempFile("cards", ".txt");
        Files.writeString(f, "Q: Capital of France?\nA: Paris\n\nQ: 1+1?\nA: 2\n");

        CardLoader loader = new CardLoader();
        List<Card> cards = loader.load(f.toString());
        assertEquals("loaded 2 cards", 2, cards.size());
        assertEquals("first question", "Capital of France?", cards.get(0).getQuestion());
        assertEquals("first answer", "Paris", cards.get(0).getAnswer());

        // Empty file
        Path empty = Files.createTempFile("empty", ".txt");
        List<Card> empty_cards = loader.load(empty.toString());
        assertEquals("empty file -> 0 cards", 0, empty_cards.size());

        // Answer without question
        Path bad = Files.createTempFile("bad", ".txt");
        Files.writeString(bad, "A: orphan\n");
        try {
            loader.load(bad.toString());
            assertTrue("should have thrown for orphan answer", false);
        } catch (IllegalArgumentException e) {
            assertTrue("throws on orphan answer", true);
        }

        // Question without answer
        Path bad2 = Files.createTempFile("bad2", ".txt");
        Files.writeString(bad2, "Q: unanswered\n");
        try {
            loader.load(bad2.toString());
            assertTrue("should have thrown for missing answer", false);
        } catch (IllegalArgumentException e) {
            assertTrue("throws on missing answer", true);
        }

        // Cleanup
        Files.deleteIfExists(f);
        Files.deleteIfExists(empty);
        Files.deleteIfExists(bad);
        Files.deleteIfExists(bad2);
    }
}
