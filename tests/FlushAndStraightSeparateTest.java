package Poker_Project.tests;
import Poker_Project.*;

import Poker_Project.Card;
import Poker_Project.HandDetection;
import Poker_Project.HandResult;
import Poker_Project.Hands;
import Poker_Project.Rank;
import Poker_Project.Suit;

// Test: a flush and a straight made from DIFFERENT cards
// Hearts: 5, 7, 8, K, 2   -> flush (5 hearts)
// Straight: 5, 6, 7, 8, 9 -> but 6 is Clubs and 9 is Diamonds, so not all hearts
// Checks the flush filter works: this must be a Flush, NOT a StraightFlush
public class FlushAndStraightSeparateTest
{
    public static void main(String[] args)
    {
        HandDetection detector = new HandDetection();

        Hands player = new Hands(null);    // null: test hands never deal from a deck
        Hands table = new Hands(null);

        player.addCard(new Card(Rank.Five, Suit.Hearts));
        player.addCard(new Card(Rank.Six, Suit.Clubs));

        table.addCard(new Card(Rank.Seven, Suit.Hearts));
        table.addCard(new Card(Rank.Eight, Suit.Hearts));
        table.addCard(new Card(Rank.Nine, Suit.Diamonds));
        table.addCard(new Card(Rank.King, Suit.Hearts));
        table.addCard(new Card(Rank.Two, Suit.Hearts));

        HandResult result = detector.evaluateHands(player, table);
        System.out.println("Flush + separate straight test: expected Flush, got " + result.getHandRank());
    }
}