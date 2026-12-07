package Poker_Project;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
        Suit hasFlushSuit = findFlush(combinedCards);   // This searches for a Flush (5 of same suit)
        int straightFlushHigh = findStraightFlush(combinedCards, hasFlushSuit);





        // If-Else chain that returns the HandRank according to what the player has:
        // How it does it: it first makes 2 lists, tieBreakValues  - these are used incase both players get the same hands,
        // If they do, then the winner is decided based on whos's cards values are the highest.

        // inside every block, we return Hand.Rank.xyz, and the array lists of tieBreakValues (the kickers are at the end of the list, the cards that make up the hand are the first few)
                                                                                                // This is so if we have a pair of 4's, its stronger than one 10(King), but if both players have a pair of 4's, then the King is evaluated next 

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
        else if ((threes >= 1 && pairs >= 1) || threes >= 2)  // Full house can either be 1 three and pair combined, or 2 threes, using 3 from one and 2 from another
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            // dont need kickers in this class, as we only ever use three of a kind and pair combined.

            ArrayList<Integer> threeOfAKind = new ArrayList<>();
            ArrayList<Integer> onePairs = new ArrayList<>();

            for (Rank rank : rankCount.keySet())
            {
                if (rankCount.get(rank) == 3)   // if three of a kind add to temp list
                {
                    threeOfAKind.add(rank.getValue());    
                }
                else if (rankCount.get(rank) == 2)  // if pair, add to temp list
                {
                    onePairs.add(rank.getValue());  // if none, add to kickers
                }

            }

            threeOfAKind.sort(Collections.reverseOrder());
            
            if (threeOfAKind.size() > 1)
            {
                onePairs.add(threeOfAKind.get(1)); // Only possible to have 2x threes out of 7 cards, so add second index (lowest three of a kind) to the one pairs list - we could still use it to make full house
            }

            onePairs.sort(Collections.reverseOrder());

            tieBreakValues.add(threeOfAKind.get(0));
            tieBreakValues.add(onePairs.get(0));



            return new HandResult(HandRank.FullHouse, tieBreakValues);    
        }
        else if (hasFlushSuit != null)
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            ArrayList<Integer> flushValues = new ArrayList<>(); // add all cards with matching Suit to this, then add top 5 to tieBreakValues


            // This method: We are looping through combinedCards - a list containing Card objects, we want to get an integer from it to add to kickers eventually
            for (Card c : combinedCards)
            {
                if (c.getSuit() == hasFlushSuit)
                {
                    flushValues.add(c.getRank().getValue());    // This is called method chaining, each method will be called on what the previous method returns. 
                }                                           // c is the Card object, c.getRank() returns a Rank object, .getValue() returns an integer
                                                            // it has to be done in this way, as .getRank() can be called on a Card object (Card has a suit and rank attribute as per its constructor)
                                                            // and only then can we use .getValue() as this can only be performed on a Rank object
            }

            // So by using method chaining and returning different types can we go from a Card object, to an integer to add to kickers, then to tieBreakValues



            flushValues.sort(Collections.reverseOrder());   // Sort kickers from High -> Low

            // loop through and add 5 cards into tieBreakValues
            for (int i = 0; i < 5; i++)
            {
                tieBreakValues.add(flushValues.get(i));     // When adding new values to list, they get added onto the end
            }



            return new HandResult(HandRank.Flush, tieBreakValues);
        }
        else if (straightHigh > 0)
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();

            tieBreakValues.add(straightHigh);


            /* Unique condition - tieBreakValues only has 1 value here - the highest card found in the straight hand.


            This is because, this long chain of if - else statements only runs, if and when players have matching hands.

            
            in a game of poker its who has the strongest 5 cards:

            first evaluate hand

            if hand match, evaluate strength of the hand

            if strengh of hands match, evaluate remaining cards in the 5 cards the player has



            In this case of a straight, the fastest way to work out whos is stronger, is to look at what card it ended on

            A straight that ended on King (13) is obviously stronger than straight that ended on a 5.
            */

            return new HandResult(HandRank.Straight, tieBreakValues);
        }
        else if (threes == 1)
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            ArrayList<Integer> kickers = new ArrayList<>();

            for (Rank rank : rankCount.keySet())    // .keySet gets all available keys (Ace: 14, King: 13) .getValue() gets the integer
            {
                if (rankCount.get(rank) == 3)
                {
                    tieBreakValues.add(rank.getValue());
                }
                else
                {
                    kickers.add(rank.getValue());
                }
            }


            kickers.sort(Collections.reverseOrder());


            for (int i = 0; i < 2; i++) // only add 2 cards from kickers into the tieBreakValues (three of a kind - three cards but shown as 1 value in tieBreakValues)
            {
                tieBreakValues.add(kickers.get(i));    
            }


            


            return new HandResult(HandRank.ThreeOfAKind, tieBreakValues);
        }
        else if (pairs == 2)
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            ArrayList<Integer> kickers = new ArrayList<>();

            for (Rank rank : rankCount.keySet())    // This function checks to see if any cards in the rankCount hashmap have the same rank appear twice (2x 3's for example)
            {
                if (rankCount.get(rank) == 2)
                {
                    tieBreakValues.add(rank.getValue());    // This method will end up adding 2 values, as this only runs if 2 pair hand is fount / valid  
                }   
                else
                {
                    kickers.add(rank.getValue());   // If the cards rank values isnt seen twice (not a pair found) then it gets added into kickers (cards not in hand, but might be evaluated)
                }
            }

            // incase we have 3 pairs (possible with 7 cards) we need to find the top 2 pairs, and add the second pair value to kicker list
            tieBreakValues.sort(Collections.reverseOrder());    
            if (tieBreakValues.size() == 3)
            {
                kickers.add(tieBreakValues.remove(2));
            }


            kickers.sort(Collections.reverseOrder());   // Sort this list in reverse order - Highest to lowest


            // dont need to loop this - only 1 extra card value from kickers needs to be added (two pair hand type is already 4 cards) - winner hand is always decided on only 5 cards
            tieBreakValues.add(kickers.get(0));
            

            

            // tieBreakValues needs to be made up of 5 cards in total - a pair is alreayd 2 cards, shown as 1 value, two pair is 4 values


            return new HandResult(HandRank.TwoPair, tieBreakValues);    
        }
        else if (pairs == 1)
        {
            // if both players have a one pair, we will need ot see which is stronger, which is what the below code is for


            ArrayList<Integer> tieBreakValues = new ArrayList<>();  // This list contains the value of the cards that make up the pair
            ArrayList<Integer> kickers = new ArrayList<>();         // This list contains the other cards in the hand - if both contain pair of same cards, the decider goes down to strength of other remaining cards.

            for (Rank rank : rankCount.keySet())
            {
                if (rankCount.get(rank) == 2)
                {
                    tieBreakValues.add(rank.getValue());
                }
                else
                {
                    kickers.add(rank.getValue());
                }
            }

            kickers.sort(Collections.reverseOrder());   // Sort this kickers list out to make it go from high to low in value

            for (int i = 0; i < 3; i++)     // Add the first 3 highest values from Kickers into the tieBreakValues.
            {
                tieBreakValues.add(kickers.get(i));
            }   


            return new HandResult(HandRank.OnePair, tieBreakValues);    // doesnt give user a hand rank yet, this line just stores the HandRank, and values along with it for further evaluation later
        }
        else    // if no other available hand types - HighCard is the hand
        {   

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            ArrayList<Integer> kickers = new ArrayList<>();


            // add all cards from rankCount hashmap (all cards that have been dealt - rankCount takes in combined cards (players cards and table combined))
            for (Rank rank : rankCount.keySet())
            {
                kickers.add(rank.getValue());
            }


            kickers.sort(Collections.reverseOrder());   // Sort highest -> Lowest


            for (int i = 0; i < 5; i++) // add 5 cards into tieBreakValues (highest added first, then lower ones) - first card is the high card (Highest card thats been dealt), then the other 4 are the kickers
            {
                tieBreakValues.add(kickers.get(i));    
            }


            return new HandResult(HandRank.HighCard, tieBreakValues);
        }






        


    }// evaluate hands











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
