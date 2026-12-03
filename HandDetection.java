package Poker_Project;

import java.util.ArrayList;
import java.util.HashMap;

public class HandDetection
{

    public HandResult evaluateHands(Hands playerHand, Hands tableHand)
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




        // methods to find more complex hand sizes (Straight, Flushes etc)

        int straightHigh = findStraightHigh(combinedCards); // This gets the straightHigh value, the highest value found in the Straight (if one was found)
        Suit hasFlush = findFlush(combinedCards);   // This searches for a Flush (5 of same suit)
        int straightFlushHigh = findStraightFlush(combinedCards, hasFlush);





        // If-Else chain that returns the HandRank according to what the player has:
        if (straightFlushHigh == 14)
        {
            return new HandResult(HandRank.RoyalFlush, new ArrayList<>());    
        }
        else if (straightFlushHigh > 0)
        {
            return new HandResult(HandRank.StraightFlush, new ArrayList<>());
        }
        else if (fours >= 1)
        {
            return new HandResult(HandRank.FourOfAKind, new ArrayList<>());
        }
        else if (threes >= 1 && pairs >= 1 || threes >= 2)  // Full house can either be 1 three and pair combined, or 2 threes, using 3 from one and 2 from another
        {
            return new HandResult(HandRank.FullHouse, new ArrayList<>());    
        }
        else if (hasFlush != null)
        {
            return new HandResult(HandRank.Flush, new ArrayList<>());
        }
        else if (straightHigh > 0)
        {
            return new HandResult(HandRank.Straight, new ArrayList<>());
        }
        else if (threes >= 1)
        {
            return new HandResult(HandRank.ThreeOfAKind, new ArrayList<>());
        }
        else if (pairs >= 2)
        {
            return new HandResult(HandRank.TwoPair, new ArrayList<>());    
        }
        else if (pairs >= 1)
        {
            return new HandResult(HandRank.OnePair, new ArrayList<>());    
        }
        else
        {
            return new HandResult(HandRank.HighCard, new ArrayList<>());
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
            listForStraightDetection.add(1);    // add 1 to the list, to simulate Ace being 1 also (will be at start after sort(null)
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
    }// findStraightHigh
    
    // method to find out if user has enough cards in hand and table to have a flush
    private Suit findFlush(ArrayList<Card> cards)// combined cards passed into function as cards
    {
        // Creating a HashMap: Key (Suit), Value (count of suit)
        HashMap<Suit, Integer> suitCount = new HashMap<>();

        
        for (Card c : cards)    // For each card inside of combinedcards list (player + table)
        {
            Suit s = c.getSuit();   

            if (suitCount.containsKey(s))   // if this suit is already in the hashmap (counted atleast once)
            {
                suitCount.put(s, suitCount.get(s) + 1); // .put(key, value) so key = s (suit), hashmap.get() gives you the value of the specified key + 1 then increases the count by 1 and replaces old count
            }
            else    // if it has not been counted in the hashmap before
            {
                suitCount.put(s, 1);    // .put(key, value) so it inserts a new key value pair at key 's' and value '1'
            }
        }

        // hashmap.get('key') will return the value at this specific key

        // hashmap.put('key', value) inserts a new / changes a key value pair, if key exists already, it overrides it

        System.out.println(suitCount);

        Suit flushSuit = null;      // Set to null so that I dont get error in code - error being flusSuit may not have value set to it, so wont be able to return it
                                    // But I know it will have a value set to it based on the program logic and flow

        for (Suit s : suitCount.keySet())   // .keySet() gets us all the available keys from inside of the hashmap
        {
            if (suitCount.get(s) >= 5)      // if s (hearts, or diamonds...) count is > 5, then return that suit
            {
                return flushSuit = s;
            }
        }

        return flushSuit;


    }// findFlush


    private int findStraightFlush(ArrayList<Card> cards, Suit flushSuit)
    {
        int straightFlushHigh = 0;

        if (flushSuit != null)  // if there even is a flush (flushSuit will be populated)
        {

            // This first part just makes a list containing only the cards that make up the flush

            ArrayList<Card> royalFlushTest = new ArrayList<>(); // We need a list with non duplicates to find it there is a flush or not (will have no dupes in it anyway as all from 1 house)
            
            for (Card card : cards) // for each card inside of combined cards
            {
                if (card.getSuit() == flushSuit)
                {
                    royalFlushTest.add(card);   // add only the cards in the flush to the list.
                }    
            }

            // this code here re-uses the method that find if a flush exists, and if it does exits, what the highest in the run is.

            straightFlushHigh = findStraightHigh(royalFlushTest);


        }// if flushSuit != null

        return straightFlushHigh;

    }// findStraightFlush






    /* Find Royal Flush
    
    To find a royalFlush, its the exact same principle as finding a StraightFlush, but the highest card must be an Ace, or of value == 14


    So instead of re-writing a whole new method with the same logic, just an extra check

    just use the extra check on the existing logic
    
    -- When evalutaing the different hand types, and assigning each player their hand rank, One extra check is done to check if the StraightFlush, is a RoyalFlush
    (if straightFlushHigh == 14, meaning Flush ended on an Ace (10, J, Q, K, A))
    */




}
