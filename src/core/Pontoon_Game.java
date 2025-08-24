package core;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Collections;

public class Pontoon_Game  {

    // Status codes for card validation. Using meaningful names instead of magic numbers.
    private static int NULL = 0;
    private static int EMPTY = -1;
    private static int INVALID_SIZE = -2;
    private static int INVALID_CHAR = -3;
    private static int VALID = 1;

    // Define the universe of valid cards for a standard 52-card deck.
    private static String validRanks = "23456789TJQKA"; // T stands for 10
    private static String validSuits = "DHCS"; // Diamonds, Hearts, Clubs, Spades

    /**
     * Validates if a string represents a single playing card.
     * A valid card is a 2-character string where the first character is a valid rank
     * and the second is a valid suit (e.g., "AS" for Ace of Spades, "TH" for 10 of Hearts).
     *
     * @param card The string to validate as a card.
     * @return Status code indicating the result (NULL, EMPTY, INVALID_SIZE, INVALID_CHAR, or VALID).
     */
    public static int ValidCard(String card) {
        // First, check for null or empty input.
        if (card == null) {
            return NULL;
        }
        if (card.isEmpty()) {
            return EMPTY;
        }
        // A card code must be exactly 2 characters long.
        if (card.length() != 2) {
            return INVALID_SIZE;
        }

        // Split the string into its rank and suit components.
        char rank = card.charAt(0);
        char suit = card.charAt(1);

        // Check if the rank is found in our valid characters string.
        if (validRanks.indexOf(rank) == -1) {
            return INVALID_CHAR;
        }
        // Check if the suit is found in our valid suits string.
        if (validSuits.indexOf(suit) == -1) {
            return INVALID_CHAR;
        }

        // If all checks pass, the card is valid.
        return VALID;
    }

    /**
     * Validates a whole hand (list) of cards by checking each individual card.
     *
     * @param hand The list of card strings to validate.
     * @return Status code. Returns the first error found, or VALID if all cards are good.
     */
    public static int ValidHand(List<String> hand) {
        if (hand == null) {
            return NULL;
        }
        if (hand.isEmpty()) {
            return EMPTY;
        }

        // Iterate through each card in the hand and validate it.
        for (String card : hand) {
            int cardValidationResult = ValidCard(card);
            if (cardValidationResult != VALID) {
                return cardValidationResult; // Return the specific error for the invalid card
            }
        }
        return VALID;
    }

    /**
     * Calculates the total score of a hand according to Pontoon/Blackjack rules.
     * Aces are worth 11, Face cards (T, J, Q, K) are worth 10, number cards are worth their face value.
     *
     *   hand The list of cards to score.
     *   The total numerical value of the hand.
     */
    public static int ScoreHand(List<String> hand) {
        int score = 0;
        for (String card : hand) {
            char rank = card.charAt(0); // Get the rank character from the card string
            switch (rank) {
                case 'A':
                    score += 11; // Ace is high (11)
                    break;
                case 'T': // Ten
                case 'J': // Jack
                case 'Q': // Queen
                case 'K': // King
                    score += 10; // All face cards are worth 10
                    break;
                default:
                    // For number cards '2' - '9', get their integer value.
                    score += Character.getNumericValue(rank);
            }
        }
        return score;
    }

    /**
     * Simple check to see if a hand's score is over 21, which is a bust.
     *
     *   hand The hand to check.
     *   True if the hand is bust, false otherwise.
     */
    public static boolean IsBust(List<String> hand) {
        return ScoreHand(hand) > 21;
    }

    /**
     * Determines the winner from a list of hands based on Pontoon rules.
     * The winner is the hand with the highest score not exceeding 21.
     * In case of a tie, the hand with fewer cards wins (closer to a natural 'Pontoon').
     * Also includes a crucial check for duplicate cards across all hands.
     *
     * @param hands A list of hands (each hand is a list of cards).
     * @return The index of the winning hand in the list.
     *         Returns -1 if all hands are bust.
     *         Returns -3 if duplicate cards are found (indicating an invalid game state).
     */
    public static int WinnerIndex(List<List<String>> hands) {
        // First, check for duplicate cards across all hands.
        // This is important to ensure no card has been dealt twice.
        for (int i = 0; i < hands.size(); i++) {
            List<String> currentHand = hands.get(i);
            // Check each card in the current hand...
            for (int j = 0; j < currentHand.size(); j++) {
                String cardToCheck = currentHand.get(j);
                // ...against every subsequent card in the same hand and all other hands.
                // We start the inner loop from j+1 in the same hand and then check all cards in subsequent hands.
                for (int k = i; k < hands.size(); k++) {
                    List<String> handToSearch = hands.get(k);
                    int startIndex = (k == i) ? j + 1 : 0; // If it's the same hand, start from the next card.

                    for (int l = startIndex; l < handToSearch.size(); l++) {
                        if (cardToCheck.equals(handToSearch.get(l))) {
                            System.out.println("Duplicate card found: " + cardToCheck + ". Game is invalid.");
                            return -3; // Duplicate found, invalid game.
                        }
                    }
                }
            }
        }

        int highestScore = -1;    // Tracks the highest valid score found so far.
        int winnerIndex = -1;     // Tracks the index of the current winning hand.

        // Now, evaluate each hand to find the actual winner.
        for (int i = 0; i < hands.size(); i++) {
            List<String> currentHand = hands.get(i);
            int currentScore = ScoreHand(currentHand);

            // Only consider hands that are not bust.
            if (!IsBust(currentHand)) {
                // Check if this hand has a new highest score.
                if (currentScore > highestScore) {
                    highestScore = currentScore;
                    winnerIndex = i;
                }
                // If it ties the highest score, apply the tie-breaker: fewer cards win.
                else if (currentScore == highestScore && currentHand.size() < hands.get(winnerIndex).size()) {
                    // This hand has the same score but fewer cards, so it wins the tie.
                    highestScore = currentScore;
                    winnerIndex = i;
                }
            }
            // If the hand is bust, we simply skip it.
        }
        // winnerIndex will still be -1 if all players bust.
        return winnerIndex;
    }

    /**
     * Generates a list of all cards from a standard 52-card deck that are NOT present in any of the provided hands.
     * This represents the remaining cards in the deck/shoe.
     *
     *   hands The list of hands that have been dealt.
     *   A list of strings representing the remaining cards.
     */
    public static List<String> GetRemainingCards(List<List<String>> hands) {
        // Start by generating a complete deck of every possible card.
        List<String> completeDeck = new ArrayList<>();
        for (int s = 0; s < validSuits.length(); s++) {
            char suit = validSuits.charAt(s);
            for (int r = 0; r < validRanks.length(); r++) {
                char rank = validRanks.charAt(r);
                completeDeck.add("" + rank + suit); // Create the card string, e.g., "2D", "3H"
            }
        }

        // Create a working list that we can modify.
        List<String> remainingCards = new ArrayList<>(completeDeck);

        // Remove every card that appears in any hand.
        for (List<String> hand : hands) {
            for (String card : hand) {
                remainingCards.remove(card); // This removes the first occurrence of the card.
            }
        }

        return remainingCards;
    }

    // --- Game Execution Methods Below ---

    /**
     * Creates and shuffles a standard 52-card deck.
     *
     *   A new, shuffled list of cards.
     */
    private static List<String> createShuffledDeck() {
        List<String> deck = new ArrayList<>();
        // Generate all combinations of rank and suit.
        for (char suit : validSuits.toCharArray()) {
            for (char rank : validRanks.toCharArray()) {
                deck.add("" + rank + suit);
            }
        }
        // Randomize the order of the deck.
        Collections.shuffle(deck);
        return deck;
    }

    /**
     * Deals the top card from the deck to a hand.
     *
     *   hand The hand to receive the card (will be modified).
     *   deck The deck to draw from (will be modified).
     */
    private static void dealCard(List<String> hand, List<String> deck) {
        if (!deck.isEmpty()) {
            hand.add(deck.remove(0)); // Take the first card from the deck and add it to the hand.
        }
    }

    /**
     * Prints a player's hand and its current score to the console in a readable format.
     *
     *   playerName The name of the hand's owner (e.g., "Player", "Dealer").
     *   hand The hand to print.
     */
    private static void printHand(String playerName, List<String> hand) {
        System.out.println(playerName + "'s hand: " + hand + " (Score: " + ScoreHand(hand) + ")");
        if (IsBust(hand)) {
            System.out.println("BUST!");
        }
    }

    /**
     * The main method that runs a simple console-based Pontoon game between a player and the dealer.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Setup: Create and shuffle the deck, initialize empty hands.
        List<String> deck = createShuffledDeck();
        List<String> playerHand = new ArrayList<>();
        List<String> dealerHand = new ArrayList<>();

        // Initial deal: 2 cards to each player.
        dealCard(playerHand, deck);
        dealCard(dealerHand, deck);
        dealCard(playerHand, deck);
        dealCard(dealerHand, deck);

        System.out.println("=== PONTOON GAME ===");
        // The dealer's first card is hidden to add suspense.
        System.out.println("Dealer shows: [" + dealerHand.get(0) + ", ?]");
        printHand("You", playerHand);

        // Player's turn: Let the player hit or stand until they stand or bust.
        while (true) {
            System.out.print("\nHit or Stand? (h/s): ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("h")) {
                dealCard(playerHand, deck);
                printHand("You", playerHand);
                if (IsBust(playerHand)) {
                    System.out.println("You busted!");
                    break; // Player's turn is over if they bust.
                }
            } else if (input.equals("s")) {
                break; // Player chooses to end their turn.
            } else {
                System.out.println("Invalid input. Please enter 'h' or 's'");
            }
        }

        // Dealer's turn: The dealer must hit until their score is 17 or higher.
        if (!IsBust(playerHand)) {
            System.out.println("\nDealer's turn...");
            printHand("Dealer", dealerHand); // Now reveal the dealer's full hand.

            // Standard "dealer stands on 17" rule.
            while (ScoreHand(dealerHand) < 17 && !IsBust(dealerHand)) {
                System.out.println("Dealer hits");
                dealCard(dealerHand, deck);
                printHand("Dealer", dealerHand);
            }
        }

        // Determine and announce the final results.
        System.out.println("\n=== FINAL RESULTS ===");
        printHand("Your hand", playerHand);
        printHand("Dealer's hand", dealerHand);

        // Collect both hands into a list to use our WinnerIndex function.
        List<List<String>> allHands = new ArrayList<>();
        allHands.add(playerHand);
        allHands.add(dealerHand);

        int winner = WinnerIndex(allHands);
        // Interpret the returned index.
        if (winner == 0) {
            System.out.println("\nYOU WIN!");
        } else if (winner == 1) {
            System.out.println("\nDEALER WINS!");
        } else {
            // This covers ties (return -1) or all players busting.
            System.out.println("\nIt's a tie! (Or everyone is bust)");
        }

        // Show what's left in the deck for debugging or curiosity.
        System.out.println("Cards remaining in deck: " + GetRemainingCards(allHands));
        scanner.close();
    }
}
