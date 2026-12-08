package Poker_Project.tests;

import Poker_Project.*;

/*
 * WINNER TESTS
 * Two players share the same 5 table cards. Checks that the right player wins,
 * mostly in ties where both players have the SAME hand type and the tiebreak values decide it.
 *
 * Winner logic (same as GameFlow):
 *   1. Different HandRank -> lower ordinal (stronger hand) wins
 *   2. Same HandRank      -> GameFlow's SameHandDecider compares the tiebreak lists
 *
 * Each test prints one line:
 *   PASS/FAIL | test name | expected winner | actual winner | both hands + values
 * and a summary at the end, so the output can be copied into a spreadsheet.
 */
public class WinnerTests
{
    static final String P1 = "Player 1";
    static final String P2 = "Player 2";
    static final String SPLIT = "Split";

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args)
    {
        // ======================= DIFFERENT HAND TYPES =======================

        // 1. Flush beats straight (sanity check that the ordinal comparison is the right way round)
        test("Flush beats straight",
                cards(c(Rank.Five, Suit.Hearts), c(Rank.Six, Suit.Hearts), c(Rank.Seven, Suit.Clubs),
                      c(Rank.Eight, Suit.Diamonds), c(Rank.Two, Suit.Hearts)),
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.King, Suit.Hearts)),        // P1: flush
                cards(c(Rank.Nine, Suit.Clubs), c(Rank.Four, Suit.Spades)),       // P2: straight 5-9
                P1);

        // ======================= ONE PAIR TIES =======================

        // 2. Same pair (Aces on the table), first kicker decides: King beats Queen
        test("Same pair, first kicker decides",
                cards(c(Rank.Ace, Suit.Spades), c(Rank.Ace, Suit.Hearts), c(Rank.Nine, Suit.Diamonds),
                      c(Rank.Six, Suit.Clubs), c(Rank.Two, Suit.Spades)),
                cards(c(Rank.King, Suit.Diamonds), c(Rank.Three, Suit.Hearts)),   // P1: [14, 13, 9, 6]
                cards(c(Rank.Queen, Suit.Clubs), c(Rank.Three, Suit.Diamonds)),   // P2: [14, 12, 9, 6]
                P1);

        // 3. Same pair, decided by the LAST kicker (4th value): 9 beats 8
        test("Same pair, last kicker decides",
                cards(c(Rank.Ace, Suit.Spades), c(Rank.Ace, Suit.Hearts), c(Rank.King, Suit.Diamonds),
                      c(Rank.Queen, Suit.Clubs), c(Rank.Two, Suit.Spades)),
                cards(c(Rank.Nine, Suit.Hearts), c(Rank.Three, Suit.Clubs)),      // P1: [14, 13, 12, 9]
                cards(c(Rank.Eight, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),  // P2: [14, 13, 12, 8]
                P1);

        // ======================= TWO PAIR TIES =======================

        // 4. Same top pair (Kings), second pair decides: 7s beat 5s
        test("Two pair, second pair decides",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts), c(Rank.Seven, Suit.Diamonds),
                      c(Rank.Two, Suit.Clubs), c(Rank.Three, Suit.Spades)),
                cards(c(Rank.Seven, Suit.Clubs), c(Rank.Four, Suit.Hearts)),      // P1: [13, 7, 4]
                cards(c(Rank.Five, Suit.Hearts), c(Rank.Five, Suit.Diamonds)),    // P2: [13, 5, 7]
                P1);

        // 5. Both play the table's two pair, kicker decides: Ace beats Queen
        test("Two pair, kicker decides",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts), c(Rank.Seven, Suit.Diamonds),
                      c(Rank.Seven, Suit.Clubs), c(Rank.Two, Suit.Spades)),
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),    // P1: [13, 7, 14]
                cards(c(Rank.Queen, Suit.Hearts), c(Rank.Three, Suit.Clubs)),     // P2: [13, 7, 12]
                P1);

        // ======================= THREE / FOUR OF A KIND TIES =======================

        // 6. Same trips on the table, kickers decide
        test("Three of a kind, kickers decide",
                cards(c(Rank.Seven, Suit.Spades), c(Rank.Seven, Suit.Hearts), c(Rank.Seven, Suit.Diamonds),
                      c(Rank.King, Suit.Clubs), c(Rank.Two, Suit.Spades)),
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),    // P1: [7, 14, 13]
                cards(c(Rank.Queen, Suit.Hearts), c(Rank.Three, Suit.Clubs)),     // P2: [7, 13, 12]
                P1);

        // 7. Quads on the table, kicker decides: Ace beats King
        test("Four of a kind, kicker decides",
                cards(c(Rank.Nine, Suit.Spades), c(Rank.Nine, Suit.Hearts), c(Rank.Nine, Suit.Diamonds),
                      c(Rank.Nine, Suit.Clubs), c(Rank.Two, Suit.Spades)),
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),    // P1: [9, 14]
                cards(c(Rank.King, Suit.Hearts), c(Rank.Three, Suit.Clubs)),      // P2: [9, 13]
                P1);

        // ======================= FULL HOUSE TIES =======================

        // 8. Trips decide a full house, not the pair: Kings full of 8s beats 8s full of Kings
        test("Full house, trips decide",
                cards(c(Rank.Eight, Suit.Spades), c(Rank.Eight, Suit.Hearts), c(Rank.King, Suit.Diamonds),
                      c(Rank.King, Suit.Clubs), c(Rank.Two, Suit.Spades)),
                cards(c(Rank.Eight, Suit.Diamonds), c(Rank.Three, Suit.Hearts)),  // P1: [8, 13]
                cards(c(Rank.King, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),   // P2: [13, 8]
                P2);

        // ======================= FLUSH / STRAIGHT TIES =======================

        // 9. Both have a heart flush, highest flush card decides: Ace beats King
        test("Flush vs flush, highest card decides",
                cards(c(Rank.Two, Suit.Hearts), c(Rank.Five, Suit.Hearts), c(Rank.Nine, Suit.Hearts),
                      c(Rank.Jack, Suit.Hearts), c(Rank.Three, Suit.Clubs)),
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.Four, Suit.Spades)),       // P1: [14, 11, 9, 5, 2]
                cards(c(Rank.King, Suit.Hearts), c(Rank.Four, Suit.Diamonds)),    // P2: [13, 11, 9, 5, 2]
                P1);

        // 10. Higher straight wins: 9-high beats 8-high
        test("Straight vs straight, higher top card",
                cards(c(Rank.Five, Suit.Spades), c(Rank.Six, Suit.Hearts), c(Rank.Seven, Suit.Diamonds),
                      c(Rank.Eight, Suit.Clubs), c(Rank.King, Suit.Spades)),
                cards(c(Rank.Nine, Suit.Hearts), c(Rank.Two, Suit.Diamonds)),     // P1: [9]
                cards(c(Rank.Four, Suit.Clubs), c(Rank.Two, Suit.Hearts)),        // P2: [8]
                P1);

        // ======================= SPLIT POTS =======================

        // 11. Both play the straight on the table: split
        test("Split, both play the table's straight",
                cards(c(Rank.Five, Suit.Spades), c(Rank.Six, Suit.Hearts), c(Rank.Seven, Suit.Diamonds),
                      c(Rank.Eight, Suit.Clubs), c(Rank.Nine, Suit.Spades)),
                cards(c(Rank.Two, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),    // P1: [9]
                cards(c(Rank.Two, Suit.Clubs), c(Rank.Three, Suit.Hearts)),       // P2: [9]
                SPLIT);

        // 12. Both play the table's 5 high cards: their own cards are too low to count, so split
        test("Split, high card played from the table",
                cards(c(Rank.Ace, Suit.Spades), c(Rank.King, Suit.Hearts), c(Rank.Queen, Suit.Diamonds),
                      c(Rank.Nine, Suit.Clubs), c(Rank.Seven, Suit.Spades)),
                cards(c(Rank.Three, Suit.Hearts), c(Rank.Two, Suit.Diamonds)),    // P1: [14, 13, 12, 9, 7]
                cards(c(Rank.Four, Suit.Clubs), c(Rank.Two, Suit.Clubs)),         // P2: [14, 13, 12, 9, 7]
                SPLIT);

        System.out.println();
        System.out.println("Winner tests: " + passed + " passed, " + failed + " failed, " + (passed + failed) + " total");
    }


    // ----------------------- helpers -----------------------

    // Runs one test: evaluates both players with the shared table and checks who wins
    static void test(String name, Hands table, Hands player1, Hands player2, String expectedWinner)
    {
        HandResult p1;
        HandResult p2;
        String winner;

        try
        {
            HandDetection detector = new HandDetection();
            p1 = detector.evaluateHands(player1, table);
            p2 = detector.evaluateHands(player2, table);
            winner = decideWinner(p1, p2);
        }
        catch (Exception e)
        {
            failed++;
            System.out.println("FAIL | " + name + " | expected " + expectedWinner + " | CRASHED: " + e);
            return;
        }

        boolean ok = winner.equals(expectedWinner);
        if (ok) { passed++; } else { failed++; }

        System.out.println((ok ? "PASS" : "FAIL") + " | " + name
                + " | expected " + expectedWinner + " | got " + winner
                + " | P1 " + p1.getHandRank() + " " + p1.getTieBreakValues()
                + " vs P2 " + p2.getHandRank() + " " + p2.getTieBreakValues());
    }

    // Same decision as GameFlow: ordinal first, then the tiebreak lists via SameHandDecider
    static String decideWinner(HandResult p1, HandResult p2)
    {
        int p1Ordinal = p1.getHandRank().ordinal();
        int p2Ordinal = p2.getHandRank().ordinal();

        if (p1Ordinal < p2Ordinal) { return P1; }   // lower ordinal = stronger hand
        if (p2Ordinal < p1Ordinal) { return P2; }

        int result = new GameFlow().SameHandDecider(p1.getTieBreakValues(), p2.getTieBreakValues());

        if (result == 1)  { return P1; }
        if (result == -1) { return P2; }
        return SPLIT;
    }

    // Shorthand for making one card
    static Card c(Rank rank, Suit suit)
    {
        return new Card(rank, suit);
    }

    // Builds a Hands object from any number of cards (null deck: test hands never deal)
    static Hands cards(Card... cardsToAdd)
    {
        Hands hand = new Hands(null);
        for (Card card : cardsToAdd)
        {
            hand.addCard(card);
        }
        return hand;
    }
}