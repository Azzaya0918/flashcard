package flashcard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Organizes cards so that cards with the most mistakes appear first.
 */
public class WorstFirstSorter implements CardOrganizer {

    private final Map<Card, Integer> mistakeCount = new HashMap<>();
    private final Map<Card, Integer> correctCount = new HashMap<>();

    /**
     * Records a correct answer for the given card.
     *
     * @param card the card that was answered correctly
     */
    public void recordCorrect(Card card) {
        correctCount.merge(card, 1, Integer::sum);
    }

    /**
     * Records a wrong answer for the given card.
     *
     * @param card the card that was answered incorrectly
     */
    public void recordMistake(Card card) {
        mistakeCount.merge(card, 1, Integer::sum);
    }

    /**
     * Returns the mistake rate (mistakes / total attempts) for a card.
     *
     * @param card the card to evaluate
     * @return mistake rate between 0.0 and 1.0
     */
    private double mistakeRate(Card card) {
        int mistakes = mistakeCount.getOrDefault(card, 0);
        int correct = correctCount.getOrDefault(card, 0);
        int total = mistakes + correct;
        if (total == 0) {
            return 0.0;
        }
        return (double) mistakes / total;
    }

    /**
     * Returns a list sorted by descending mistake rate.
     *
     * @param cards the original list of cards
     * @return sorted list with worst cards first
     */
    @Override
    public List<Card> organize(List<Card> cards) {
        List<Card> sorted = new ArrayList<>(cards);
        sorted.sort((a, b) -> Double.compare(mistakeRate(b), mistakeRate(a)));
        return sorted;
    }
}
