package flashcard;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads flashcards from a plain-text file.
 *
 * <p>File format: each card occupies two lines.
 * <pre>
 * Q: What is the capital of Mongolia?
 * A: Ulaanbaatar
 * Q: What is 2 + 2?
 * A: 4
 * </pre>
 * Blank lines between cards are ignored.
 */
public class CardLoader {

    /**
     * Loads cards from the given file path.
     *
     * @param filePath path to the cards file
     * @return list of loaded cards
     * @throws IOException            if the file cannot be read
     * @throws IllegalArgumentException if the file format is invalid
     */
    public List<Card> load(String filePath) throws IOException {
        List<Card> cards = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            String question = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                if (line.startsWith("Q:")) {
                    question = line.substring(2).trim();
                } else if (line.startsWith("A:")) {
                    if (question == null) {
                        throw new IllegalArgumentException(
                            "Answer line found without a preceding question in: " + filePath);
                    }
                    String answer = line.substring(2).trim();
                    cards.add(new Card(question, answer));
                    question = null;
                } else {
                    throw new IllegalArgumentException(
                        "Unexpected line format (expected 'Q:' or 'A:'): " + line);
                }
            }

            if (question != null) {
                throw new IllegalArgumentException(
                    "Question without answer at end of file: " + filePath);
            }
        }

        return cards;
    }
}
