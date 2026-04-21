package flashcard;

/**
 * Represents a single flashcard with a question and answer.
 */
public class Card {
    private final String question;
    private final String answer;

    /**
     * Constructs a Card with the given question and answer.
     *
     * @param question the question side of the card
     * @param answer   the answer side of the card
     */
    public Card(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    /**
     * Returns the question.
     *
     * @return question string
     */
    public String getQuestion() {
        return question;
    }

    /**
     * Returns the answer.
     *
     * @return answer string
     */
    public String getAnswer() {
        return answer;
    }

    @Override
    public String toString() {
        return "Card{question='" + question + "', answer='" + answer + "'}";
    }
}
