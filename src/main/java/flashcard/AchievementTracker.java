package flashcard;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks and reports achievements earned during a flashcard session.
 *
 * <p>Achievements:
 * <ul>
 *   <li>FAST      – average answer time under 5 seconds in a round</li>
 *   <li>CORRECT   – all cards answered correctly in the last round</li>
 *   <li>REPEAT    – a single card answered more than 5 times total</li>
 *   <li>CONFIDENT – a single card answered correctly at least 3 times</li>
 * </ul>
 */
public class AchievementTracker {

    private static final double FAST_THRESHOLD_SECONDS = 5.0;
    private static final int REPEAT_THRESHOLD = 5;
    private static final int CONFIDENT_THRESHOLD = 3;

    /** Total attempts per card (correct + incorrect). */
    private final Map<Card, Integer> totalAttempts = new HashMap<>();

    /** Correct attempts per card. */
    private final Map<Card, Integer> correctAttempts = new HashMap<>();

    /** Whether every card in the most recent round was answered correctly. */
    private boolean lastRoundAllCorrect = true;

    /**
     * Records the result of answering a card.
     *
     * @param card    the card that was answered
     * @param correct true if the answer was correct
     */
    public void record(Card card, boolean correct) {
        totalAttempts.merge(card, 1, Integer::sum);
        if (correct) {
            correctAttempts.merge(card, 1, Integer::sum);
        } else {
            lastRoundAllCorrect = false;
        }
    }

    /**
     * Resets the per-round "all correct" flag.
     * Call this at the start of each new round.
     */
    public void startNewRound() {
        lastRoundAllCorrect = true;
    }

    /**
     * Checks and prints achievements after a round ends.
     *
     * @param totalTimeSeconds total time spent on the round in seconds
     * @param cardCount        number of cards in the round
     */
    public void checkAndPrint(double totalTimeSeconds, int cardCount) {
        if (cardCount == 0) {
            return;
        }

        double avgTime = totalTimeSeconds / cardCount;

        if (avgTime < FAST_THRESHOLD_SECONDS) {
            System.out.println("🏆 Achievement unlocked: FAST – average answer time under 5 seconds!");
        }

        if (lastRoundAllCorrect) {
            System.out.println("🏆 Achievement unlocked: CORRECT – all cards answered correctly this round!");
        }

        for (Map.Entry<Card, Integer> entry : totalAttempts.entrySet()) {
            Card card = entry.getKey();
            int attempts = entry.getValue();

            if (attempts > REPEAT_THRESHOLD) {
                System.out.println("🏆 Achievement unlocked: REPEAT – answered card \""
                    + card.getQuestion() + "\" more than 5 times!");
            }

            int correct = correctAttempts.getOrDefault(card, 0);
            if (correct >= CONFIDENT_THRESHOLD) {
                System.out.println("🏆 Achievement unlocked: CONFIDENT – answered card \""
                    + card.getQuestion() + "\" correctly at least 3 times!");
            }
        }
    }
}
