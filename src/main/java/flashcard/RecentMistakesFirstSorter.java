package flashcard;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Organizes cards so that cards answered incorrectly in the previous round
 * appear first, while preserving the internal order within each group.
 */
public class RecentMistakesFirstSorter implements CardOrganizer {

    private final Set<Card> recentMistakes = new LinkedHashSet<>();

    /**
     * Records a card as incorrectly answered in the current round.
     *
     * @param card the card that was answered incorrectly
     */
    public void recordMistake(Card card) {
        recentMistakes.add(card);
    }

    /**
     * Clears the recent mistakes and prepares for the next round.
     * Call this at the start of each new round after organizing.
     */
    public void clearMistakes() {
        recentMistakes.clear();
    }

    /**
     * Returns cards with recent mistakes first, then the rest, preserving
     * relative order within each group.
     *
     * @param cards the original list of cards
     * @return reordered list with recent mistakes first
     */
    @Override
    public List<Card> organize(List<Card> cards) {
        List<Card> mistakeCards = new ArrayList<>();
        List<Card> otherCards = new ArrayList<>();

        for (Card card : cards) {
            if (recentMistakes.contains(card)) {
                mistakeCards.add(card);
            } else {
                otherCards.add(card);
            }
        }

        List<Card> result = new ArrayList<>();
        result.addAll(mistakeCards);
        result.addAll(otherCards);
        return result;
    }
}
