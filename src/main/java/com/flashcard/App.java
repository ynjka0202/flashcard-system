package com.flashcard;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.BufferedReader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.Callable;

@Command(
        name = "flashcard",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "Flashcard study system for design patterns."
)
public class App implements Callable<Integer> {

    @Parameters(index = "0", description = "The CSV file containing flashcards.")
    private File file;

    @Option(
            names = {"--order"},
            description = "Study order: random, sequential, worst-first, recent-mistakes-first. Default: random",
            defaultValue = "random"
    )
    private String order;

    @Option(
            names = {"--repetitions"},
            description = "Number of times each card must be answered correctly. Default: 1",
            defaultValue = "1"
    )
    private int repetitions;

    @Option(
            names = {"--invertCards"},
            description = "Swap question and answer on all cards. Default: false"
    )
    private boolean invertCards;

    @Override
    public Integer call() throws Exception {
        if (!file.exists()) {
            System.err.println("Error: File not found at " + file.getAbsolutePath());
            return 1;
        }

        List<String> validOrders = List.of(
                "random",
                "sequential",
                "worst-first",
                "recent-mistakes-first"
        );

        if (!validOrders.contains(order.toLowerCase())) {
            System.err.println("Error: Invalid order '" + order + "'. Valid options: " + validOrders);
            return 1;
        }

        if (repetitions < 1) {
            System.err.println("Error: --repetitions must be at least 1.");
            return 1;
        }

        List<Card> cards = loadCardsFromCSV();
        if (cards.isEmpty()) {
            System.err.println("Error: No cards found in the file.");
            return 1;
        }

        if (invertCards) {
            for (Card card : cards) {
                card.invert();
            }
        }

        cards = applyOrder(cards);

        System.out.println("--- Starting Flashcard Session ---");
        System.out.println("File: " + file.getName());
        System.out.println("Order: " + order);
        System.out.println("Repetitions required per card: " + repetitions);
        System.out.println("Invert cards: " + invertCards);
        System.out.println("Total cards: " + cards.size());

        AchievementTracker achievements = new AchievementTracker();
        int roundNumber = 0;

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            boolean allDone = false;

            while (!allDone) {
                roundNumber++;

                if (roundNumber > 1) {
                    cards = applyOrder(cards);
                }

                System.out.println("\n--- Round " + roundNumber + " ---");

                boolean allCorrectThisRound = true;
                List<Long> roundTimes = new ArrayList<>();

                for (Card card : cards) {

                    // ✅ FIXED: use card-based progress
                    if (card.getCorrectCount() >= repetitions) {
                        continue;
                    }

                    System.out.println("\nQuestion: " + card.getQuestion());
                    System.out.print("Your Answer: ");

                    long startTime = System.currentTimeMillis();
                    String userAnswer = scanner.nextLine();
                    long elapsed = System.currentTimeMillis() - startTime;

                    roundTimes.add(elapsed);

                    if (userAnswer.equalsIgnoreCase(card.getAnswer())) {
                        card.incrementCorrect(); 
                        card.addResult(true, elapsed);
                        System.out.println("Correct! (" + card.getCorrectCount() + "/" + repetitions + ")");
                    } else {
                        allCorrectThisRound = false;
                        card.addResult(false, elapsed);
                        System.out.println("Wrong! Correct answer: " + card.getAnswer());
                    }
                }

                achievements.evaluateRound(cards, roundTimes, allCorrectThisRound);

                
                allDone = true;
                for (Card c : cards) {
                    if (c.getCorrectCount() < repetitions) {
                        allDone = false;
                        break;
                    }
                }
            }
        }

        System.out.println("\n=== Session Complete! ===");
        if (!achievements.getEarned().isEmpty()) {
            System.out.println("Achievements earned: " + achievements.getEarned());
        }
        System.out.println("Keep studying!");
        return 0;
    }

    private List<Card> applyOrder(List<Card> cards) {
        List<Card> result = new ArrayList<>(cards);
        switch (order.toLowerCase()) {
            case "random":
                Collections.shuffle(result);
                break;
            case "worst-first":
                result = new WorstFirstSorter().reorganize(result);
                break;
            case "recent-mistakes-first":
                result = new RecentMistakesFirstSorter().reorganize(result);
                break;
            case "sequential":
            default:
                break;
        }
        return result;
    }

    private List<Card> loadCardsFromCSV() throws Exception {
        List<Card> cards = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            int lineNum = 0;

            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split(",", 2);
                if (parts.length < 2) {
                    System.err.println("Warning: Skipping malformed line " + lineNum + ": " + line);
                    continue;
                }

                cards.add(new Card(parts[0].trim(), parts[1].trim()));
            }
        }
        return cards;
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new App()).execute(args);
        System.exit(exitCode);
    }
}