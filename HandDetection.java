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


        int straightHigh = findStraightHigh(combinedCards); // This gets the straightHigh value, the highest value found in the Straight (if one was found)

        findFlush(combinedCards);   // This searches for a Flush (5 of same suit)


        System.out.println(straightHigh);

        // If-Else chain that returns the HandRank according to what the player has:

        if (fours >= 1)
        {
            return HandRank.FourOfAKind;
        }
        else if (threes >= 1 && pairs >= 1 || threes >= 2)  // Full house can either be 1 three and pair combined, or 2 threes, using 3 from one and 2 from another
        {
            return HandRank.FullHouse;    
        }
        else if (straightHigh > 0)
        {
            return HandRank.Straight;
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




    // methods for harder hand types: Straight, Flush, Whos is stronger etc




    // Finding Straight, and how strong it is (if it ends on 9, its stronger than straight that ends on 5)

    private int findStraightHigh(ArrayList<Card> cards)    // pass in parameter of ArrayList with type Cards, temp name cards
    {
        ArrayList<Integer> listForStraightDetection = new ArrayList<>();   // new arraylist to use for straight detection, contains no duplications.
                                                                        // This will allow me to loop over it to detect a straight

        // add 1 of each card to new list (so there are no duplicates) (if there are duplicates, this can mess up the straight detection algorithm)
        for (Card c : cards)
        {
            if (listForStraightDetection.contains(c.getRank().getValue())) // check if new 'no dupe' list already contains this rank
            {
                continue;   // if this rank already in the list, skip over it 
            }
            else
            {
                listForStraightDetection.add(c.getRank().getValue());    // if its not in there yet, add it
            }
        }

        // Code below: test that it prints out all value correctly - test passed, all ranks printed correctly

        // System.out.println("Testing for the no dupe list");
        // for (int rankValue : listForStraightDetection)
        // {
        //     System.out.println(rankValue);    
        // }
        // System.out.println("End of testing");


        // This is incase an Ace is in the combined hand, add a '1' to list. This is because in a straight, Ace can be 'Ace' or '1'
        if (listForStraightDetection.contains(14))  
        {
            listForStraightDetection.add(1);    // add 1 to start, to simulate Ace being 1 also 
        }

        listForStraightDetection.sort(null);    // This orders the list in value order


        // for (int rankValue : listForStraightDetection)  // Prints out the no dupe list's values. - Testing
        // {
        //     System.out.println(rankValue);    
        // }


        // find out if a straight exists:
        int run = 1;    // run always starts from 1 (current number must count)
        int high = 0;   

        for (int i = 1; i < listForStraightDetection.size(); i++)
        {
            int current = listForStraightDetection.get(i);
            int previous = listForStraightDetection.get(i - 1);

            if (current == (previous + 1))  // if current number is previous + 1 (one above it)
            {
                run ++; // increment run by 1
            }
            else
            {
                run = 1;    // re start the run from 1
            }

            if (run >= 5)   
            {
                high = listForStraightDetection.get(i); // if straight is detected, then give high a value (may need to check against oponents straight to see whos is stronger.)
            }


        }


        return high;    // will return this even if they have no straight.
        // if they BOTH have a straight, this will be used to determine whos is stronger.
    }
    

    private void findFlush(ArrayList<Card> cards)
    {
        for (Card i : cards)
        {
            System.out.println(i.getSuit());    
        }
    }

}
