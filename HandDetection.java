package Poker_Project;

import java.util.ArrayList;
import java.util.HashMap;

public class HandDetection
{

    public HandRank evaluateHands(Hands playerHand, Hands tableHand)
    {

        ArrayList<Card> combinedCards = new ArrayList<>();  // will contain cards from player and table 

        ArrayList<Card> playerCards = playerHand.getHand(); // getHand() returns Cards inside of the hand, later on loop through these cards 1 by 1 adding them into combined.
        ArrayList<Card> tableCards = tableHand.getHand();   // Same here, get cards via .getHand(), then 1 by 1 add them into combinedCards


        // Then combine them together
        for (Card c : playerCards)  // looping through and adding them all into combinedCards
        {
            combinedCards.add(c);    
        }

        for (Card c : tableCards)
        {
            combinedCards.add(c);
        }




        // Then count ranks in hands. (E.g: 2 9's)


        // Will use a hashmap for key : value pairs. Rank will be they key, value will be the count
        // Easiest way to count ranks

        HashMap<Rank, Integer> rankCount = new HashMap<>();     // What type the "key" is, and what type the "value" is .

        for (Card c : combinedCards)    // loop through combinedCards for each Card object
        {

            Rank r = c.getRank();   // assigns the Rank of each card to 'r' instead of doing c.getRank() each time

            if (rankCount.containsKey(r))   // Is this rank already counted atleast once.
            {
                rankCount.put(r, rankCount.get(r) + 1); // .get(r) gets the value assigned to key (r) , then adds 1 to it as its been counted again
            }    
            else        // This rank is not yet counted.
            {
                rankCount.put(r, 1);    // adds this rank as a new key, and assigns it value of 1 (count of 1)
            }
        }

        System.out.println(rankCount);  // print it out for testing


        int pairs = 0;
        int threes = 0;
        int fours = 0;

        for (int count : rankCount.values())
        {
            switch (count) {
                case 2:
                    pairs ++;   // ++ increments up by 1
                    break;
                case 3:
                    threes ++;
                    break;
                case 4:
                    fours ++;
                    break;
                default:
                    break;
            } 
        }

        System.out.println("Pairs: " + pairs + " Threes: " + threes + " Fours: " + fours);


        // If-Else chain that returns the HandRank according to what the player has:

        if (fours >= 1)
        {
            return HandRank.FourOfAKind;
        }
        else if (threes >= 1 && pairs >= 1 || threes >= 2)  // Full house can either be 1 three and pair combined, or 2 threes, using 3 from one and 2 from another
        {
            return HandRank.FullHouse;    
        }
        else if (threes >= 1)
        {
            return HandRank.ThreeOfAKind;
        }
        else if (pairs >= 2)
        {
            return HandRank.TwoPair;    
        }
        else if (pairs >= 1)
        {
            return HandRank.OnePair;    
        }
        else
        {
            return HandRank.HighCard;
        }




    }

}
