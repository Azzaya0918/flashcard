package flashcard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CardLoader.
 */
class CardLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsBasicCards() throws IOException {
        Path file = tempDir.resolve("cards.txt");
        Files.writeString(file, """
                Q: Capital of France?
                A: Paris

                Q: 1 + 1?
                A: 2
                """);

        CardLoader loader = new CardLoader();
        List<Card> cards = loader.load(file.toString());

        assertEquals(2, cards.size());
        assertEquals("Capital of France?", cards.get(0).getQuestion());
        assertEquals("Paris", cards.get(0).getAnswer());
        assertEquals("1 + 1?", cards.get(1).getQuestion());
        assertEquals("2", cards.get(1).getAnswer());
    }

    @Test
    void throwsOnAnswerWithoutQuestion() throws IOException {
        Path file = tempDir.resolve("bad.txt");
        Files.writeString(file, "A: Orphan answer\n");

        CardLoader loader = new CardLoader();
        assertThrows(IllegalArgumentException.class, () -> loader.load(file.toString()));
    }

    @Test
    void throwsOnQuestionWithoutAnswer() throws IOException {
        Path file = tempDir.resolve("bad2.txt");
        Files.writeString(file, "Q: Question with no answer\n");

        CardLoader loader = new CardLoader();
        assertThrows(IllegalArgumentException.class, () -> loader.load(file.toString()));
    }

    @Test
    void throwsOnInvalidLine() throws IOException {
        Path file = tempDir.resolve("bad3.txt");
        Files.writeString(file, "This is not valid\n");

        CardLoader loader = new CardLoader();
        assertThrows(IllegalArgumentException.class, () -> loader.load(file.toString()));
    }

    @Test
    void emptyFileReturnsEmptyList() throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.writeString(file, "");

        CardLoader loader = new CardLoader();
        List<Card> cards = loader.load(file.toString());
        assertTrue(cards.isEmpty());
    }
}
