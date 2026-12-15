package Poker_Project.tests;

import Poker_Project.cards.*;
import Poker_Project.evaluation.*;
import Poker_Project.game.*;

// This file tests compareHands (and SameHandDecider inside it), making sure the right player wins
// 1 = player 1 wins, -1 = player 2 wins, 0 = split pot
// TC-003 = W01 - W02, TC-005 = W03, W05 - W14, TC-014 = W03 + W04 (swapping players), TC-006 = W15 - W16
public class WinnerTests
{
    static int passed = 0;
    static int failed = 0;
    static Deck deck = new Deck();

    // null because there's no window in a test, compareHands doesnt use the gui anyway so its fine
    static GameFlow game = new GameFlow(null);

    public static void main(String[] args)
    {
        System.out.println("ID\tTest\tP1 hand\tP2 hand\tExpected\tActual\tResult");

        // TC-003: different hand types, the better type should win
        test("W01", "Flush beats straight", 1,
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Two, Suit.Hearts)),
                hand(c(Rank.Ten, Suit.Clubs), c(Rank.Six, Suit.Spades)),
                hand(c(Rank.Nine, Suit.Hearts), c(Rank.Eight, Suit.Hearts), c(Rank.Seven, Suit.Diamonds), c(Rank.Five, Suit.Hearts), c(Rank.King, Suit.Clubs)));

        test("W02", "One pair loses to two pair", -1,
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.Nine, Suit.Clubs), c(Rank.Seven, Suit.Spades)),
                hand(c(Rank.Ace, Suit.Clubs), c(Rank.Nine, Suit.Hearts), c(Rank.Seven, Suit.Diamonds), c(Rank.Four, Suit.Spades), c(Rank.Two, Suit.Clubs)));

        // TC-005: same hand type, so the tie break values decide it
        test("W03", "Same pair (kings): kicker decides (Q beats J)", 1,
                hand(c(Rank.King, Suit.Hearts), c(Rank.Queen, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Diamonds), c(Rank.Jack, Suit.Clubs)),
                hand(c(Rank.King, Suit.Spades), c(Rank.Nine, Suit.Hearts), c(Rank.Five, Suit.Clubs), c(Rank.Three, Suit.Diamonds), c(Rank.Two, Suit.Spades)));

        // TC-014: exact same hands as W03 but swapped round, so the answer should flip to player 2
        test("W04", "Reverse of W03: result flips", -1,
                hand(c(Rank.King, Suit.Diamonds), c(Rank.Jack, Suit.Clubs)),
                hand(c(Rank.King, Suit.Hearts), c(Rank.Queen, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Spades), c(Rank.Nine, Suit.Hearts), c(Rank.Five, Suit.Clubs), c(Rank.Three, Suit.Diamonds), c(Rank.Two, Suit.Spades)));

        test("W05", "Higher pair wins (aces beat kings)", 1,
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Ace, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Hearts), c(Rank.King, Suit.Diamonds)),
                hand(c(Rank.Nine, Suit.Spades), c(Rank.Seven, Suit.Clubs), c(Rank.Four, Suit.Diamonds), c(Rank.Three, Suit.Hearts), c(Rank.Two, Suit.Clubs)));

        // both have kings from the table, so its the second pair that decides
        test("W06", "Two pair: same top pair, second pair decides", 1,
                hand(c(Rank.Nine, Suit.Clubs), c(Rank.Nine, Suit.Diamonds)),
                hand(c(Rank.Eight, Suit.Clubs), c(Rank.Eight, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Hearts), c(Rank.King, Suit.Diamonds), c(Rank.Seven, Suit.Spades), c(Rank.Four, Suit.Clubs), c(Rank.Two, Suit.Hearts)));

        test("W07", "Two pair on the table: kicker decides (A beats Q)", 1,
                hand(c(Rank.Ace, Suit.Clubs), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.Queen, Suit.Clubs), c(Rank.Four, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Hearts), c(Rank.King, Suit.Diamonds), c(Rank.Nine, Suit.Spades), c(Rank.Nine, Suit.Clubs), c(Rank.Two, Suit.Hearts)));

        test("W08", "Straights: 10-high beats 9-high", 1,
                hand(c(Rank.Ten, Suit.Clubs), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.Five, Suit.Clubs), c(Rank.Three, Suit.Spades)),
                hand(c(Rank.Nine, Suit.Hearts), c(Rank.Eight, Suit.Diamonds), c(Rank.Seven, Suit.Spades), c(Rank.Six, Suit.Clubs), c(Rank.Two, Suit.Hearts)));

        // the wheel is only 5 high, so a 6 high straight should beat it even though it has an ace
        test("W09", "Wheel (5-high) loses to a 6-high straight", -1,
                hand(c(Rank.Ace, Suit.Clubs), c(Rank.Queen, Suit.Diamonds)),
                hand(c(Rank.Six, Suit.Clubs), c(Rank.Queen, Suit.Spades)),
                hand(c(Rank.Two, Suit.Hearts), c(Rank.Three, Suit.Diamonds), c(Rank.Four, Suit.Spades), c(Rank.Five, Suit.Clubs), c(Rank.King, Suit.Hearts)));

        test("W10", "Flush vs flush: second-highest card decides", 1,
                hand(c(Rank.Queen, Suit.Hearts), c(Rank.Three, Suit.Clubs)),
                hand(c(Rank.Jack, Suit.Hearts), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Nine, Suit.Hearts), c(Rank.Six, Suit.Hearts), c(Rank.Two, Suit.Hearts), c(Rank.King, Suit.Clubs)));

        test("W11", "Full houses: higher trips win (777-44 beats 444-77)", 1,
                hand(c(Rank.Seven, Suit.Clubs), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.Four, Suit.Diamonds), c(Rank.Three, Suit.Spades)),
                hand(c(Rank.Seven, Suit.Spades), c(Rank.Seven, Suit.Diamonds), c(Rank.Four, Suit.Clubs), c(Rank.Four, Suit.Hearts), c(Rank.Two, Suit.Spades)));

        test("W12", "Full houses: same trips, higher pair wins", 1,
                hand(c(Rank.Nine, Suit.Clubs), c(Rank.Nine, Suit.Diamonds)),
                hand(c(Rank.Five, Suit.Clubs), c(Rank.Three, Suit.Spades)),
                hand(c(Rank.King, Suit.Spades), c(Rank.King, Suit.Diamonds), c(Rank.King, Suit.Clubs), c(Rank.Five, Suit.Hearts), c(Rank.Two, Suit.Diamonds)));

        // all four 8s are on the table so both players have quads, the kicker decides
        test("W13", "Four of a kind on the table: kicker decides", 1,
                hand(c(Rank.Ace, Suit.Clubs), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Clubs), c(Rank.Three, Suit.Spades)),
                hand(c(Rank.Eight, Suit.Hearts), c(Rank.Eight, Suit.Diamonds), c(Rank.Eight, Suit.Spades), c(Rank.Eight, Suit.Clubs), c(Rank.Two, Suit.Diamonds)));

        // first 4 cards are the same, it only gets decided on the 5th card (5 vs 4)
        test("W14", "High card: fifth card decides", 1,
                hand(c(Rank.Five, Suit.Clubs), c(Rank.Two, Suit.Diamonds)),
                hand(c(Rank.Four, Suit.Clubs), c(Rank.Two, Suit.Spades)),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Jack, Suit.Diamonds), c(Rank.Nine, Suit.Spades), c(Rank.Six, Suit.Clubs), c(Rank.Three, Suit.Hearts)));

        // TC-006: split pots, both players end up with the exact same best 5 cards
        test("W15", "Split: straight on the table, neither player improves", 0,
                hand(c(Rank.Two, Suit.Clubs), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.Four, Suit.Clubs), c(Rank.Five, Suit.Spades)),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.King, Suit.Hearts), c(Rank.Queen, Suit.Hearts), c(Rank.Jack, Suit.Clubs), c(Rank.Ten, Suit.Diamonds)));

        // the players cards are different but too low to be in the best 5, so they shouldnt matter
        test("W16", "Split: different 6th/7th cards don't count (only best 5)", 0,
                hand(c(Rank.Two, Suit.Clubs), c(Rank.Three, Suit.Diamonds)),
                hand(c(Rank.Four, Suit.Clubs), c(Rank.Five, Suit.Diamonds)),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Ace, Suit.Diamonds), c(Rank.King, Suit.Clubs), c(Rank.Queen, Suit.Spades), c(Rank.Jack, Suit.Spades)));

        System.out.println();
        System.out.println("Passed: " + passed + " / " + (passed + failed));
    }


    // same helpers as in HandRankTests
    static Card c(Rank rank, Suit suit)
    {
        return new Card(rank, suit);
    }

    static Hands hand(Card... cards)
    {
        Hands h = new Hands(deck);
        for (Card card : cards)
        {
            h.addCard(card);
        }
        return h;
    }

    // turns 1 / -1 / 0 into words so the output is easier to read
    static String label(int result)
    {
        if (result == 1) return "P1 wins";
        if (result == -1) return "P2 wins";
        return "Split";
    }

    // works out both players hands, compares them, and checks the right one won
    static void test(String id, String description, int expected, Hands p1, Hands p2, Hands table)
    {
        String p1Text = "-";
        String p2Text = "-";
        String actualText;
        boolean pass;

        try
        {
            HandDetection detector = new HandDetection();
            HandResult r1 = detector.evaluateHands(p1, table);
            HandResult r2 = detector.evaluateHands(p2, table);
            p1Text = r1.getHandRank() + " " + r1.getTieBreakValues();
            p2Text = r2.getHandRank() + " " + r2.getTieBreakValues();

            int actual = game.compareHands(r1, r2);
            actualText = label(actual);
            pass = (actual == expected);
        }
        catch (Exception e)
        {
            actualText = "CRASHED: " + e;
            pass = false;
        }

        if (pass) passed++;
        else failed++;

        System.out.println(id + "\t" + description + "\t" + p1Text + "\t" + p2Text + "\t"
                + label(expected) + "\t" + actualText + "\t" + (pass ? "PASS" : "FAIL"));
    }
}