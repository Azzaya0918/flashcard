package flashcard;

import java.util.List;

/**
 * Interface for organizing (sorting/ordering) a list of flashcards.
 */
public interface CardOrganizer {

    /**
     * Returns a reordered list of cards based on the organizer's strategy.
     *
     * @param cards the original list of cards
     * @return reordered list of cards
     */
    List<Card> organize(List<Card> cards);
}
