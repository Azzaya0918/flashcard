package flashcard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Manages a single interactive flashcard study session.
 */
public class FlashcardSession {

    private final List<Card> allCards;
    private final CardOrganizer organizer;
    private final int repetitions;
    private final boolean invertCards;
    private final AchievementTracker achievements;

    /**
     * Constructs a FlashcardSession.
     *
     * @param cards       the full list of cards to study
     * @param organizer   the ordering strategy to apply each round
     * @param repetitions how many times each card must be answered correctly
     * @param invertCards if true, swaps question and answer
     */
    public FlashcardSession(List<Card> cards, CardOrganizer organizer,
                            int repetitions, boolean invertCards) {
        this.allCards = new ArrayList<>(cards);
        this.organizer = organizer;
        this.repetitions = repetitions;
        this.invertCards = invertCards;
        this.achievements = new AchievementTracker();
    }

    /**
     * Starts the interactive session using standard input/output.
     */
    public void start() {
        Scanner scanner = new Scanner(System.in);

        Map<Card, Integer> correctReps = new HashMap<>();
        for (Card card : allCards) {
            correctReps.put(card, 0);
        }

        List<Card> remaining = new ArrayList<>(allCards);

        System.out.println("=== Flashcard Study Session ===");
        System.out.println("Cards: " + allCards.size()
            + " | Required correct answers per card: " + repetitions);
        System.out.println("Type your answer and press Enter.\n");

        while (!remaining.isEmpty()) {
            achievements.startNewRound();

            if (organizer instanceof RecentMistakesFirstSorter recentSorter) {
                recentSorter.clearMistakes();
            }

            List<Card> round = organizer.organize(remaining);
            List<Card> stillWrong = new ArrayList<>();

            long roundStart = System.currentTimeMillis();

            for (Card card : round) {
                String prompt = invertCards ? card.getAnswer() : card.getQuestion();
                String expected = invertCards ? card.getQuestion() : card.getAnswer();

                System.out.println("Q: " + prompt);
                System.out.print("Your answer: ");

                if (!scanner.hasNextLine()) {
                    System.out.println("\n[Input ended]");
                    scanner.close();
                    return;
                }

                String userAnswer = scanner.nextLine().trim();
                boolean correct = userAnswer.equalsIgnoreCase(expected);

                achievements.record(card, correct);

                if (correct) {
                    System.out.println("Correct!\n");
                    int reps = correctReps.getOrDefault(card, 0) + 1;
                    correctReps.put(card, reps);

                    if (reps < repetitions) {
                        stillWrong.add(card);
                    }
                    if (organizer instanceof WorstFirstSorter worstSorter) {
                        worstSorter.recordCorrect(card);
                    }
                } else {
                    System.out.println("Wrong. Correct answer: " + expected + "\n");
                    stillWrong.add(card);

                    if (organizer instanceof RecentMistakesFirstSorter recentSorter) {
                        recentSorter.recordMistake(card);
                    }
                    if (organizer instanceof WorstFirstSorter worstSorter) {
                        worstSorter.recordMistake(card);
                    }
                }
            }

            long roundEnd = System.currentTimeMillis();
            double totalSeconds = (roundEnd - roundStart) / 1000.0;

            achievements.checkAndPrint(totalSeconds, round.size());

            remaining = stillWrong;

            if (!remaining.isEmpty()) {
                System.out.println("--- Round complete. Cards left: " + remaining.size() + " ---\n");
            }
        }

        System.out.println("\nSession complete! All cards mastered.");
        scanner.close();
    }
}
