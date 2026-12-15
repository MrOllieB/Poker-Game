package Poker_Project.tests;

import Poker_Project.cards.*;
import Poker_Project.evaluation.*;
import java.util.List;

// This file tests HandDetection, making sure it works out every type of hand correctly
// TC-001 = HR01 - HR20 (every hand type + edge cases), TC-002 = HR21 - HR23 (less than 7 cards)
// I print everything with \t (tabs) between so I can copy it straight into my test spreadsheet
public class HandRankTests
{
    static int passed = 0;   // keeps count of how many tests pass
    static int failed = 0;   // and how many fail
    static Deck deck = new Deck();  // Hands needs a deck when you make one, but im adding the cards myself so it doesnt actually deal from it

    public static void main(String[] args)
    {
        System.out.println("ID\tTest\tExpected\tActual\tResult");

        // TC-001: the best hands first
        // for royal flush, straight flush and four of a kind im only checking the hand type (null = dont check the tie break values)
        test("HR01", "Royal flush",
                HandRank.RoyalFlush, null,
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.King, Suit.Hearts)),
                hand(c(Rank.Queen, Suit.Hearts), c(Rank.Jack, Suit.Hearts), c(Rank.Ten, Suit.Hearts), c(Rank.Two, Suit.Clubs), c(Rank.Three, Suit.Diamonds)));

        test("HR02", "Straight flush (9 high)",
                HandRank.StraightFlush, null,
                hand(c(Rank.Nine, Suit.Spades), c(Rank.Eight, Suit.Spades)),
                hand(c(Rank.Seven, Suit.Spades), c(Rank.Six, Suit.Spades), c(Rank.Five, Suit.Spades), c(Rank.King, Suit.Diamonds), c(Rank.Two, Suit.Clubs)));

        // the ace has to count as low here (A-2-3-4-5)
        test("HR03", "Wheel straight flush (A-2-3-4-5 suited)",
                HandRank.StraightFlush, null,
                hand(c(Rank.Ace, Suit.Spades), c(Rank.Two, Suit.Spades)),
                hand(c(Rank.Three, Suit.Spades), c(Rank.Four, Suit.Spades), c(Rank.Five, Suit.Spades), c(Rank.King, Suit.Diamonds), c(Rank.Nine, Suit.Clubs)));

        test("HR04", "Four of a kind",
                HandRank.FourOfAKind, null,
                hand(c(Rank.Nine, Suit.Hearts), c(Rank.Nine, Suit.Diamonds)),
                hand(c(Rank.Nine, Suit.Spades), c(Rank.Nine, Suit.Clubs), c(Rank.King, Suit.Diamonds), c(Rank.Two, Suit.Hearts), c(Rank.Three, Suit.Clubs)));

        // full houses
        test("HR05", "Full house (kings full of sevens)",
                HandRank.FullHouse, List.of(13, 7),
                hand(c(Rank.King, Suit.Hearts), c(Rank.King, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Spades), c(Rank.Seven, Suit.Clubs), c(Rank.Seven, Suit.Diamonds), c(Rank.Two, Suit.Hearts), c(Rank.Three, Suit.Spades)));

        // 2 lots of three of a kind, it should use the higher one as the trips and the lower one as the pair
        test("HR06", "Full house from two sets of trips (uses higher trips)",
                HandRank.FullHouse, List.of(8, 4),
                hand(c(Rank.Eight, Suit.Hearts), c(Rank.Eight, Suit.Diamonds)),
                hand(c(Rank.Eight, Suit.Spades), c(Rank.Four, Suit.Clubs), c(Rank.Four, Suit.Diamonds), c(Rank.Four, Suit.Hearts), c(Rank.Ace, Suit.Diamonds)));

        // flushes
        test("HR07", "Flush (ace high)",
                HandRank.Flush, List.of(14, 9, 7, 4, 2),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Nine, Suit.Hearts)),
                hand(c(Rank.Seven, Suit.Hearts), c(Rank.Four, Suit.Hearts), c(Rank.Two, Suit.Hearts), c(Rank.King, Suit.Diamonds), c(Rank.Queen, Suit.Clubs)));

        // 6 hearts here, it should only use the best 5
        test("HR08", "Six suited cards: flush uses top 5 only",
                HandRank.Flush, List.of(14, 13, 9, 7, 4),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.King, Suit.Hearts)),
                hand(c(Rank.Nine, Suit.Hearts), c(Rank.Seven, Suit.Hearts), c(Rank.Four, Suit.Hearts), c(Rank.Two, Suit.Hearts), c(Rank.Queen, Suit.Clubs)));

        // theres a flush AND a straight here, but not a straight flush, so flush should win as its the better hand
        test("HR09", "Flush AND straight present, but not a straight flush -> Flush",
                HandRank.Flush, List.of(9, 8, 7, 5, 2),
                hand(c(Rank.Nine, Suit.Hearts), c(Rank.Eight, Suit.Hearts)),
                hand(c(Rank.Seven, Suit.Hearts), c(Rank.Six, Suit.Clubs), c(Rank.Five, Suit.Hearts), c(Rank.Two, Suit.Hearts), c(Rank.King, Suit.Diamonds)));

        // straights
        test("HR10", "Straight (9 high)",
                HandRank.Straight, List.of(9),
                hand(c(Rank.Nine, Suit.Clubs), c(Rank.Eight, Suit.Diamonds)),
                hand(c(Rank.Seven, Suit.Hearts), c(Rank.Six, Suit.Spades), c(Rank.Five, Suit.Clubs), c(Rank.King, Suit.Diamonds), c(Rank.Two, Suit.Hearts)));

        test("HR11", "Wheel straight (A-2-3-4-5): ace counts low, 5 high",
                HandRank.Straight, List.of(5),
                hand(c(Rank.Ace, Suit.Clubs), c(Rank.Two, Suit.Diamonds)),
                hand(c(Rank.Three, Suit.Hearts), c(Rank.Four, Suit.Spades), c(Rank.Five, Suit.Clubs), c(Rank.King, Suit.Diamonds), c(Rank.Nine, Suit.Hearts)));

        test("HR12", "Broadway straight (10-J-Q-K-A, not suited)",
                HandRank.Straight, List.of(14),
                hand(c(Rank.Ace, Suit.Clubs), c(Rank.King, Suit.Diamonds)),
                hand(c(Rank.Queen, Suit.Hearts), c(Rank.Jack, Suit.Spades), c(Rank.Ten, Suit.Clubs), c(Rank.Two, Suit.Diamonds), c(Rank.Three, Suit.Hearts)));

        // two 8s in this one, the extra 8 shouldnt break the straight
        test("HR13", "Straight with a duplicate rank inside it",
                HandRank.Straight, List.of(9),
                hand(c(Rank.Nine, Suit.Clubs), c(Rank.Eight, Suit.Diamonds)),
                hand(c(Rank.Eight, Suit.Hearts), c(Rank.Seven, Suit.Spades), c(Rank.Six, Suit.Clubs), c(Rank.Five, Suit.Diamonds), c(Rank.Two, Suit.Hearts)));

        // 5 to 10 is 6 cards in a row, it should pick the 10 high straight not the 9 high
        test("HR14", "Six cards in a row: uses the highest straight",
                HandRank.Straight, List.of(10),
                hand(c(Rank.Ten, Suit.Clubs), c(Rank.Nine, Suit.Diamonds)),
                hand(c(Rank.Eight, Suit.Hearts), c(Rank.Seven, Suit.Spades), c(Rank.Six, Suit.Clubs), c(Rank.Five, Suit.Diamonds), c(Rank.Two, Suit.Hearts)));

        // trips, pairs and high card
        test("HR15", "Three of a kind (with 2 kickers)",
                HandRank.ThreeOfAKind, List.of(7, 13, 9),
                hand(c(Rank.Seven, Suit.Hearts), c(Rank.Seven, Suit.Diamonds)),
                hand(c(Rank.Seven, Suit.Spades), c(Rank.King, Suit.Clubs), c(Rank.Nine, Suit.Diamonds), c(Rank.Four, Suit.Hearts), c(Rank.Two, Suit.Spades)));

        test("HR16", "Two pair (with 1 kicker)",
                HandRank.TwoPair, List.of(11, 4, 14),
                hand(c(Rank.Jack, Suit.Hearts), c(Rank.Jack, Suit.Diamonds)),
                hand(c(Rank.Four, Suit.Spades), c(Rank.Four, Suit.Clubs), c(Rank.Ace, Suit.Diamonds), c(Rank.Nine, Suit.Hearts), c(Rank.Two, Suit.Spades)));

        // 3 pairs here (kings, 9s, 5s), should use the best 2 and the 5s become the kicker
        test("HR17", "Three pairs: best two pairs used, third pair becomes the kicker",
                HandRank.TwoPair, List.of(13, 9, 5),
                hand(c(Rank.King, Suit.Hearts), c(Rank.King, Suit.Diamonds)),
                hand(c(Rank.Nine, Suit.Spades), c(Rank.Nine, Suit.Clubs), c(Rank.Five, Suit.Diamonds), c(Rank.Five, Suit.Hearts), c(Rank.Two, Suit.Spades)));

        test("HR18", "One pair (with 3 kickers)",
                HandRank.OnePair, List.of(12, 9, 7, 4),
                hand(c(Rank.Queen, Suit.Hearts), c(Rank.Queen, Suit.Diamonds)),
                hand(c(Rank.Nine, Suit.Spades), c(Rank.Seven, Suit.Clubs), c(Rank.Four, Suit.Diamonds), c(Rank.Three, Suit.Hearts), c(Rank.Two, Suit.Spades)));

        // the pair is on the table here, so the players own cards just end up as kickers
        test("HR19", "Pair only on the table (player's cards are kickers)",
                HandRank.OnePair, List.of(13, 9, 7, 5),
                hand(c(Rank.Two, Suit.Hearts), c(Rank.Seven, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Clubs), c(Rank.King, Suit.Spades), c(Rank.Nine, Suit.Hearts), c(Rank.Five, Suit.Clubs), c(Rank.Three, Suit.Diamonds)));

        test("HR20", "High card (best 5 of 7)",
                HandRank.HighCard, List.of(14, 11, 9, 7, 4),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Jack, Suit.Diamonds)),
                hand(c(Rank.Nine, Suit.Spades), c(Rank.Seven, Suit.Clubs), c(Rank.Four, Suit.Diamonds), c(Rank.Three, Suit.Hearts), c(Rank.Two, Suit.Spades)));

        // TC-002: less than 7 cards
        // the medium bot checks its hand before all the table cards are out, so this needs to work with 2 or 5 cards too
        // hand() with nothing in the brackets = empty table (pre flop)
        test("HR21", "Pre-flop: pocket aces, empty table",
                HandRank.OnePair, List.of(14),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Ace, Suit.Diamonds)),
                hand());

        test("HR22", "Pre-flop: ace-seven, empty table",
                HandRank.HighCard, List.of(14, 7),
                hand(c(Rank.Ace, Suit.Hearts), c(Rank.Seven, Suit.Diamonds)),
                hand());

        test("HR23", "Flop only (5 cards): full house",
                HandRank.FullHouse, List.of(13, 4),
                hand(c(Rank.King, Suit.Hearts), c(Rank.King, Suit.Diamonds)),
                hand(c(Rank.King, Suit.Spades), c(Rank.Four, Suit.Clubs), c(Rank.Four, Suit.Diamonds)));

        // print how many passed at the end
        System.out.println();
        System.out.println("Passed: " + passed + " / " + (passed + failed));
    }


    // small helper so I can just write c(Rank.Ace, Suit.Hearts) instead of new Card(...) every time
    static Card c(Rank rank, Suit suit)
    {
        return new Card(rank, suit);
    }

    // makes a Hands with exactly the cards I give it
    // Card... means it can take any amount of cards (0, 2, 5 etc.), thats how hand() can be an empty table
    static Hands hand(Card... cards)
    {
        Hands h = new Hands(deck);
        for (Card card : cards)
        {
            h.addCard(card);
        }
        return h;
    }

    // runs one test and prints the result on one line
    // if expectedTie is null it only checks the hand type
    static void test(String id, String description, HandRank expectedRank, List<Integer> expectedTie, Hands player, Hands table)
    {
        String expected = expectedRank + (expectedTie == null ? "" : " " + expectedTie);
        String actual;
        boolean pass;

        // try catch so if one hand makes it crash, it just counts as a fail and the rest of the tests still run
        try
        {
            HandResult result = new HandDetection().evaluateHands(player, table);
            actual = result.getHandRank() + " " + result.getTieBreakValues();

            // passes if the hand type is right, and the tie break values are right too (unless im not checking them)
            pass = result.getHandRank() == expectedRank
                    && (expectedTie == null || result.getTieBreakValues().equals(expectedTie));
        }
        catch (Exception e)
        {
            actual = "CRASHED: " + e;
            pass = false;
        }

        if (pass)
        {
            passed++;
        }
        else
        {
            failed++;
        }

        System.out.println(id + "\t" + description + "\t" + expected + "\t" + actual + "\t" + (pass ? "PASS" : "FAIL"));
    }
}