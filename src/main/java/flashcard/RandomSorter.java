package flashcard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Organizes cards in a random order each round.
 */
public class RandomSorter implements CardOrganizer {

    /**
     * Returns a shuffled copy of the card list.
     *
     * @param cards the original list of cards
     * @return randomly shuffled list
     */
    @Override
    public List<Card> organize(List<Card> cards) {
        List<Card> shuffled = new ArrayList<>(cards);
        Collections.shuffle(shuffled);
        return shuffled;
    }
}
