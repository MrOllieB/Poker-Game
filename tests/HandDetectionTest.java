package Poker_Project.tests;

import Poker_Project.Card;
import Poker_Project.HandDetection;
import Poker_Project.HandResult;
import Poker_Project.Hands;
import Poker_Project.Rank;
import Poker_Project.Suit;

// Testing the rarer hand types by building specific hands
public class HandDetectionTest
{
    public static void main(String[] args)
    {
        HandDetection detector = new HandDetection();

        // ---- Test 1: Royal flush ----
        Hands player = new Hands(null);    // null: test hands never deal from a deck
        Hands table = new Hands(null);

        player.addCard(new Card(Rank.Ace, Suit.Hearts));
        player.addCard(new Card(Rank.King, Suit.Hearts));

        table.addCard(new Card(Rank.Queen, Suit.Hearts));
        table.addCard(new Card(Rank.Jack, Suit.Hearts));
        table.addCard(new Card(Rank.Ten, Suit.Hearts));
        table.addCard(new Card(Rank.Two, Suit.Clubs));
        table.addCard(new Card(Rank.Seven, Suit.Diamonds));

        HandResult result = detector.evaluateHands(player, table);
        System.out.println("Royal flush test: expected RoyalFlush, got " + result.getHandRank());
    }
}



// This is purely a test for the rarer hand types - StraightFlush, RoyalFlush etc