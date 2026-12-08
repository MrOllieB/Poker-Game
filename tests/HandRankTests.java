package Poker_Project.tests;
import Poker_Project.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 * HAND RANK TESTS
 * Checks that evaluateHands gives the right HandRank AND the right tiebreak values
 * for one player's cards (player hand + table).
 *
 * Each test prints one line:
 *   PASS/FAIL | test name | expected hand + values | actual hand + values
 * and a summary at the end, so the output can be copied into a spreadsheet.
 *
 * Tiebreak values reminder: the cards that make the hand come first, then kickers,
 * highest first, and only the best 5 cards count.
 */
public class HandRankTests
{
    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args)
    {
        // ======================= STRAIGHT FLUSHES =======================

        // 1. Royal flush: 10-J-Q-K-A all hearts
        test("Royal flush",
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.Queen, Suit.Hearts), c(Rank.Jack, Suit.Hearts), c(Rank.Ten, Suit.Hearts),
                      c(Rank.Two, Suit.Clubs), c(Rank.Seven, Suit.Diamonds)),
                HandRank.RoyalFlush, 14);

        // 2. King-high straight flush: must NOT be called a royal flush
        test("Straight flush, King high (not royal)",
                cards(c(Rank.Nine, Suit.Spades), c(Rank.Ten, Suit.Spades)),
                cards(c(Rank.Jack, Suit.Spades), c(Rank.Queen, Suit.Spades), c(Rank.King, Suit.Spades),
                      c(Rank.Two, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),
                HandRank.StraightFlush, 13);

        // 3. Wheel straight flush A-2-3-4-5: Ace counts low, top card is 5 (not royal)
        test("Straight flush, wheel A-5",
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.Two, Suit.Hearts)),
                cards(c(Rank.Three, Suit.Hearts), c(Rank.Four, Suit.Hearts), c(Rank.Five, Suit.Hearts),
                      c(Rank.King, Suit.Clubs), c(Rank.Nine, Suit.Diamonds)),
                HandRank.StraightFlush, 5);

        // ======================= FOUR OF A KIND =======================

        // 4. Quads where the kicker comes from a pair (K K) - kicker must still be found
        test("Four of a kind, kicker from a pair",
                cards(c(Rank.Nine, Suit.Spades), c(Rank.Nine, Suit.Hearts)),
                cards(c(Rank.Nine, Suit.Diamonds), c(Rank.Nine, Suit.Clubs), c(Rank.King, Suit.Spades),
                      c(Rank.King, Suit.Hearts), c(Rank.Two, Suit.Diamonds)),
                HandRank.FourOfAKind, 9, 13);

        // ======================= FULL HOUSE =======================

        // 5. Standard full house: trips + one pair
        test("Full house, trips + pair",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.King, Suit.Diamonds), c(Rank.Seven, Suit.Clubs), c(Rank.Seven, Suit.Hearts),
                      c(Rank.Ace, Suit.Spades), c(Rank.Two, Suit.Diamonds)),
                HandRank.FullHouse, 13, 7);

        // 6. Trips + two pairs: the HIGHER pair is used
        test("Full house, trips + two pairs (higher pair used)",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.King, Suit.Diamonds), c(Rank.Seven, Suit.Clubs), c(Rank.Seven, Suit.Hearts),
                      c(Rank.Four, Suit.Spades), c(Rank.Four, Suit.Diamonds)),
                HandRank.FullHouse, 13, 7);

        // 7. Two sets of trips: higher trips first, lower trips act as the pair
        test("Full house, two sets of trips",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.King, Suit.Diamonds), c(Rank.Three, Suit.Clubs), c(Rank.Three, Suit.Hearts),
                      c(Rank.Three, Suit.Spades), c(Rank.Ace, Suit.Diamonds)),
                HandRank.FullHouse, 13, 3);

        // 8. Trips lower than the pair: trips must still come FIRST
        test("Full house, trips first even when pair is higher",
                cards(c(Rank.Three, Suit.Spades), c(Rank.Three, Suit.Hearts)),
                cards(c(Rank.Three, Suit.Diamonds), c(Rank.King, Suit.Clubs), c(Rank.King, Suit.Hearts),
                      c(Rank.Ace, Suit.Spades), c(Rank.Two, Suit.Diamonds)),
                HandRank.FullHouse, 3, 13);

        // ======================= FLUSH =======================

        // 9. Flush and straight from DIFFERENT cards: must be Flush, not StraightFlush
        test("Flush, with a separate non-suited straight",
                cards(c(Rank.Five, Suit.Hearts), c(Rank.Six, Suit.Clubs)),
                cards(c(Rank.Seven, Suit.Hearts), c(Rank.Eight, Suit.Hearts), c(Rank.Nine, Suit.Diamonds),
                      c(Rank.King, Suit.Hearts), c(Rank.Two, Suit.Hearts)),
                HandRank.Flush, 13, 8, 7, 5, 2);

        // 10. Six cards of one suit: only the best 5 count (the 3 is dropped)
        test("Flush, six suited cards (best 5 only)",
                cards(c(Rank.Ace, Suit.Hearts), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.Nine, Suit.Hearts), c(Rank.Six, Suit.Hearts), c(Rank.Four, Suit.Hearts),
                      c(Rank.Three, Suit.Hearts), c(Rank.Two, Suit.Clubs)),
                HandRank.Flush, 14, 13, 9, 6, 4);

        // ======================= STRAIGHT =======================

        // 11. Basic straight 5-9
        test("Straight, 5 to 9",
                cards(c(Rank.Five, Suit.Spades), c(Rank.Six, Suit.Hearts)),
                cards(c(Rank.Seven, Suit.Diamonds), c(Rank.Eight, Suit.Clubs), c(Rank.Nine, Suit.Hearts),
                      c(Rank.King, Suit.Spades), c(Rank.Two, Suit.Diamonds)),
                HandRank.Straight, 9);

        // 12. Wheel straight A-2-3-4-5: top card is 5
        test("Straight, wheel A-5",
                cards(c(Rank.Ace, Suit.Spades), c(Rank.Two, Suit.Hearts)),
                cards(c(Rank.Three, Suit.Diamonds), c(Rank.Four, Suit.Clubs), c(Rank.Five, Suit.Hearts),
                      c(Rank.King, Suit.Spades), c(Rank.Nine, Suit.Diamonds)),
                HandRank.Straight, 5);

        // 13. Ace-high straight 10-J-Q-K-A (mixed suits, so not a royal flush)
        test("Straight, Ace high (Broadway)",
                cards(c(Rank.Ace, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.Queen, Suit.Diamonds), c(Rank.Jack, Suit.Clubs), c(Rank.Ten, Suit.Hearts),
                      c(Rank.Two, Suit.Spades), c(Rank.Three, Suit.Diamonds)),
                HandRank.Straight, 14);

        // 14. Six in a row (4-9): the HIGHER straight is used, top card 9
        test("Straight, six in a row (highest used)",
                cards(c(Rank.Four, Suit.Spades), c(Rank.Five, Suit.Hearts)),
                cards(c(Rank.Six, Suit.Diamonds), c(Rank.Seven, Suit.Clubs), c(Rank.Eight, Suit.Hearts),
                      c(Rank.Nine, Suit.Spades), c(Rank.King, Suit.Diamonds)),
                HandRank.Straight, 9);

        // 15. Straight containing a duplicate rank: the pair must not break the run
        test("Straight, with a duplicate rank inside",
                cards(c(Rank.Five, Suit.Spades), c(Rank.Five, Suit.Hearts)),
                cards(c(Rank.Six, Suit.Diamonds), c(Rank.Seven, Suit.Clubs), c(Rank.Eight, Suit.Hearts),
                      c(Rank.Nine, Suit.Spades), c(Rank.King, Suit.Diamonds)),
                HandRank.Straight, 9);

        // 16. No wrap-around: Q-K-A-2-3 is NOT a straight
        test("No straight, Q-K-A-2-3 does not wrap",
                cards(c(Rank.Queen, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.Ace, Suit.Diamonds), c(Rank.Two, Suit.Clubs), c(Rank.Three, Suit.Hearts),
                      c(Rank.Eight, Suit.Spades), c(Rank.Nine, Suit.Diamonds)),
                HandRank.HighCard, 14, 13, 12, 9, 8);

        // ======================= THREE OF A KIND =======================

        // 17. Trips + 2 kickers
        test("Three of a kind",
                cards(c(Rank.Nine, Suit.Spades), c(Rank.Nine, Suit.Hearts)),
                cards(c(Rank.Nine, Suit.Diamonds), c(Rank.King, Suit.Clubs), c(Rank.Seven, Suit.Hearts),
                      c(Rank.Four, Suit.Spades), c(Rank.Two, Suit.Diamonds)),
                HandRank.ThreeOfAKind, 9, 13, 7);

        // ======================= TWO PAIR =======================

        // 18. Two pair + 1 kicker
        test("Two pair",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.Seven, Suit.Diamonds), c(Rank.Seven, Suit.Clubs), c(Rank.Ace, Suit.Hearts),
                      c(Rank.Nine, Suit.Spades), c(Rank.Three, Suit.Diamonds)),
                HandRank.TwoPair, 13, 7, 14);

        // 19. Three pairs: top 2 pairs, the lowest pair's 4 beats the 2 as kicker
        test("Two pair, from three pairs",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.Seven, Suit.Diamonds), c(Rank.Seven, Suit.Clubs), c(Rank.Four, Suit.Hearts),
                      c(Rank.Four, Suit.Spades), c(Rank.Two, Suit.Diamonds)),
                HandRank.TwoPair, 13, 7, 4);

        // ======================= ONE PAIR =======================

        // 20. One pair + 3 kickers (the 3 and 2 are dropped)
        test("One pair",
                cards(c(Rank.Ace, Suit.Spades), c(Rank.Ace, Suit.Hearts)),
                cards(c(Rank.King, Suit.Diamonds), c(Rank.Nine, Suit.Clubs), c(Rank.Four, Suit.Hearts),
                      c(Rank.Three, Suit.Spades), c(Rank.Two, Suit.Diamonds)),
                HandRank.OnePair, 14, 13, 9, 4);

        // ======================= HIGH CARD =======================

        // 21. High card: best 5 values
        test("High card",
                cards(c(Rank.Ace, Suit.Spades), c(Rank.Jack, Suit.Hearts)),
                cards(c(Rank.Nine, Suit.Diamonds), c(Rank.Six, Suit.Clubs), c(Rank.Four, Suit.Hearts),
                      c(Rank.Three, Suit.Spades), c(Rank.Two, Suit.Diamonds)),
                HandRank.HighCard, 14, 11, 9, 6, 4);

        // ======================= FEWER THAN 7 CARDS (for the bots later) =======================

        // 22. Pre-flop pocket pair, empty table: must not crash, 0 kickers available
        test("Fewer cards, pre-flop pocket pair",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(),
                HandRank.OnePair, 13);

        // 23. Pre-flop unpaired, empty table: must not crash, only 2 values available
        test("Fewer cards, pre-flop high card",
                cards(c(Rank.King, Suit.Spades), c(Rank.Seven, Suit.Hearts)),
                cards(),
                HandRank.HighCard, 13, 7);

        // 24. On the flop (5 cards): two pair with 1 kicker
        test("Fewer cards, flop two pair",
                cards(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Hearts)),
                cards(c(Rank.Seven, Suit.Diamonds), c(Rank.Seven, Suit.Clubs), c(Rank.Two, Suit.Hearts)),
                HandRank.TwoPair, 13, 7, 2);

        System.out.println();
        System.out.println("Hand rank tests: " + passed + " passed, " + failed + " failed, " + (passed + failed) + " total");
    }


    // ----------------------- helpers -----------------------

    // Runs one test: evaluates the hand and compares the HandRank and tiebreak values with what's expected
    static void test(String name, Hands player, Hands table, HandRank expectedRank, Integer... expectedValues)
    {
        HandResult result;
        try
        {
            result = new HandDetection().evaluateHands(player, table);
        }
        catch (Exception e)
        {
            failed++;
            System.out.println("FAIL | " + name + " | expected " + expectedRank + " " + Arrays.toString(expectedValues)
                    + " | CRASHED: " + e);
            return;
        }

        List<Integer> expectedList = Arrays.asList(expectedValues);
        boolean ok = result.getHandRank() == expectedRank && result.getTieBreakValues().equals(expectedList);

        if (ok) { passed++; } else { failed++; }

        System.out.println((ok ? "PASS" : "FAIL") + " | " + name
                + " | expected " + expectedRank + " " + expectedList
                + " | got " + result.getHandRank() + " " + result.getTieBreakValues());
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