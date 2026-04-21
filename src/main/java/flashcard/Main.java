package flashcard;

import java.io.IOException;
import java.util.List;

public class Main {

    private static final String USAGE = """
            Usage: flashcard <cards-file> [options]

            Options:
              --help                        Show this help message
              --order <order>               Ordering strategy (default: random)
                                            Choices: random, worst-first, recent-mistakes-first
              --repetitions <num>           Required correct answers per card (default: 1)
              --invertCards                 Swap question and answer sides (default: false)

            Cards file format (plain text):
              Q: Your question here
              A: Your answer here

            Example:
              flashcard vocab.txt --order worst-first --repetitions 3
            """;

    /**
     * Main method.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Error: No cards file specified.\n");
            System.out.print(USAGE);
            System.exit(1);
        }

        // Check for --help anywhere in args
        for (String arg : args) {
            if ("--help".equals(arg)) {
                System.out.print(USAGE);
                System.exit(0);
            }
        }

        String cardsFile = args[0];
        String order = "random";
        int repetitions = 1;
        boolean invertCards = false;

        // Parse options starting from index 1
        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--order" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Error: --order requires a value.");
                        System.exit(1);
                    }
                    order = args[++i];
                    if (!order.equals("random")
                            && !order.equals("worst-first")
                            && !order.equals("recent-mistakes-first")) {
                        System.err.println("Error: Unknown order '" + order + "'.");
                        System.err.println("Valid options: random, worst-first, recent-mistakes-first");
                        System.exit(1);
                    }
                }
                case "--repetitions" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Error: --repetitions requires a number.");
                        System.exit(1);
                    }
                    try {
                        repetitions = Integer.parseInt(args[++i]);
                        if (repetitions < 1) {
                            throw new NumberFormatException();
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Error: --repetitions must be a positive integer.");
                        System.exit(1);
                    }
                }
                case "--invertCards" -> invertCards = true;
                default -> {
                    System.err.println("Error: Unknown option '" + args[i] + "'.");
                    System.err.println("Use --help for usage information.");
                    System.exit(1);
                }
            }
        }

        // Load cards
        CardLoader loader = new CardLoader();
        List<Card> cards;
        try {
            cards = loader.load(cardsFile);
        } catch (IOException e) {
            System.err.println("Error: Cannot read file '" + cardsFile + "': " + e.getMessage());
            System.exit(1);
            return;
        } catch (IllegalArgumentException e) {
            System.err.println("Error: Invalid file format – " + e.getMessage());
            System.exit(1);
            return;
        }

        if (cards.isEmpty()) {
            System.err.println("Error: No cards found in '" + cardsFile + "'.");
            System.exit(1);
        }

        // Build organizer
        CardOrganizer organizer = switch (order) {
            case "worst-first" -> new WorstFirstSorter();
            case "recent-mistakes-first" -> new RecentMistakesFirstSorter();
            default -> new RandomSorter();
        };

        // Run session
        FlashcardSession session = new FlashcardSession(cards, organizer, repetitions, invertCards);
        session.start();
    }
}
