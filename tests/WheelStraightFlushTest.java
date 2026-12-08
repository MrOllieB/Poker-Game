package Poker_Project.tests;

import Poker_Project.Card;
import Poker_Project.HandDetection;
import Poker_Project.HandResult;
import Poker_Project.Hands;
import Poker_Project.Rank;
import Poker_Project.Suit;

// Test: wheel straight flush (A-2-3-4-5, all the same suit)
// Checks the Ace-low trick works inside the flush filter,
// and that it is NOT called a royal flush (Ace is present, but the top card is 5)
public class WheelStraightFlushTest
{
    public static void main(String[] args)
    {
        HandDetection detector = new HandDetection();

        Hands player = new Hands(null);    // null: test hands never deal from a deck
        Hands table = new Hands(null);

        player.addCard(new Card(Rank.Ace, Suit.Hearts));
        player.addCard(new Card(Rank.Two, Suit.Hearts));

        table.addCard(new Card(Rank.Three, Suit.Hearts));
        table.addCard(new Card(Rank.Four, Suit.Hearts));
        table.addCard(new Card(Rank.Five, Suit.Hearts));
        table.addCard(new Card(Rank.King, Suit.Clubs));
        table.addCard(new Card(Rank.Nine, Suit.Diamonds));

        HandResult result = detector.evaluateHands(player, table);
        System.out.println("Wheel straight flush test: expected StraightFlush, got " + result.getHandRank());
    }
}