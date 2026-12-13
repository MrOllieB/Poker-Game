package Poker_Project.evaluation;

import Poker_Project.cards.*;

import java.util.ArrayList;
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





        // see how many cards are of matching values - uses combined cards (table + players hand) - will be used when evaluating hand types and strength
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
            ArrayList<Integer> tiebreakValues = new ArrayList<>();

            tiebreakValues.add(straightFlushHigh);

            // Royal Flush hand case, - if there is a straight flush, that has a straightHigh value of 14 (meaning it ended on 14)
            // this means the straight has to be 10, J, Q, K, A (ending on A, 14)

            // Also is a flush, that check is also handled from inside of its method - findStraightFlush


            // This is almost identical to straightFlushHigh code, but we only enter this block if the high value is 14.



            return new HandResult(HandRank.RoyalFlush, tiebreakValues);    
        }
        else if (straightFlushHigh > 0)
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();

            tieBreakValues.add(straightFlushHigh);


            /* Straight and Straight flush are simple, as the logic is already handles inside of findStraightHigh, and findStraightFlush

            these methods run the logic whether a straight exists or not

            if it does, then straightHigh, or straightFlushHigh will be given a value,

            if not then they will remain 0


            the if - else chain looks to see if these values are > 0, if not then skipped - which is why its so simple


            */


            return new HandResult(HandRank.StraightFlush, tieBreakValues);
        }
        else if (fours == 1)
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            ArrayList<Integer> kickers = new ArrayList<>();

            for (Rank rank : rankCount.keySet())
            {
                if (rankCount.get(rank) == 4)
                {
                    tieBreakValues.add(rank.getValue());    // if four matching values (four of a kind) add this value into the tieBreakValues array list  
                }    
                else    // using else instaed of else if == 1, for handling edge cases of four of a kind and a three of a kind. if it was else if == 1, then three of a kind would be skipped over (same for pair etc)
                {
                    kickers.add(rank.getValue());           // if not in four of a king, add to kickers 
                }
            }

            ArrayList<Integer> fromKickers = getFromKickers(kickers, 1); // Only need 1 from kickers


            tieBreakValues.addAll(fromKickers);


            return new HandResult(HandRank.FourOfAKind, tieBreakValues);
        }
        else if ((threes >= 1 && pairs >= 1) || threes >= 2)  // Full house can either be 1 three and pair combined, or 2 threes, using 3 from one and 2 from another
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            // dont need kickers in this class, as we only ever use three of a kind and pair combined.

            ArrayList<Integer> threeOfAKind = new ArrayList<>();    // list containing threes found (will be atleast one as full hosue)
            ArrayList<Integer> onePairs = new ArrayList<>();        // list containing pairs found (will be atleast one as full house)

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



            ArrayList<Integer> fromKickers = getFromKickers(flushValues, 5);    // using flushValues - more appropriate name for the list
            // requesting 5 values. There could be 6 of the same suit, but we can only play / use a hand of size 5

            tieBreakValues.addAll(fromKickers);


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
                if (rankCount.get(rank) == 3)   // if the same rank appears 3 times 
                {
                    tieBreakValues.add(rank.getValue());
                }
                else
                {
                    kickers.add(rank.getValue());   // if it doesnt, add it into kickers
                }
            }



            ArrayList<Integer> fromKickers = getFromKickers(kickers, 2);

        
            tieBreakValues.addAll(fromKickers);


            return new HandResult(HandRank.ThreeOfAKind, tieBreakValues);
        }
        else if (pairs >= 2) // Pairs - has to be >= 2, as 
        {

            ArrayList<Integer> tieBreakValues = new ArrayList<>();
            ArrayList<Integer> kickers = new ArrayList<>();

            for (Rank rank : rankCount.keySet())    // This function checks to see if any cards in the rankCount hashmap have the same rank appear twice (2x 3's for example)
            {
                if (rankCount.get(rank) == 2)
                {
                    tieBreakValues.add(rank.getValue());    // if same rank found twice, add this rank, as its a pair 
                }   
                else
                {
                    kickers.add(rank.getValue());   // If the cards rank values isnt seen twice (not a pair found) then it gets added into kickers (cards not in hand, but might be evaluated)
                }
            }


            tieBreakValues.sort(Collections.reverseOrder());

            if (tieBreakValues.size() == 3) // Incase there are 3 pairs inside of tieBreakValues
            {
                kickers.add(tieBreakValues.remove(2));  // Move weaker pair value from tieBreakValues into kickers (could still be used to see who won) 
            }


            ArrayList<Integer> fromKickers = getFromKickers(kickers, 1);    // Gets 1 from kickers



            tieBreakValues.addAll(fromKickers);     // Uses addAll to add them into tieBreakValues

            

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
                if (rankCount.get(rank) == 2)   // if 2 of the same rank cards, add into tiebBreakValues
                {
                    tieBreakValues.add(rank.getValue());
                }
                else
                {
                    kickers.add(rank.getValue());   // else add them into kickers 
                }
            }


            ArrayList<Integer> fromKickers = getFromKickers(kickers, 3);    // this method takes kickers and extracts 3 from it


            tieBreakValues.addAll(fromKickers);     // adds the 3 from kickers into tieBreakValues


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

            ArrayList<Integer> fromKickers = getFromKickers(kickers, 5);    // This method gets 5 first values from kickers and stores in temp arraylist

            tieBreakValues.addAll(fromKickers); // .addAll method adds all values from one list. into another.

            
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

    

    // Loop to get 'n' numbers from kickers list, saves me re-wrting this loop many times inside of the hand-assignment if-else chain.
    private ArrayList<Integer> getFromKickers(ArrayList<Integer> kickers, int n)
    {
        kickers.sort(Collections.reverseOrder());

        ArrayList<Integer> fromKickers = new ArrayList<>(); // New temp array list, to get 'n' values from inside of kickers list

        int sizeOfKickers = kickers.size();

        if (sizeOfKickers > n)  // If we ask for n, (3) but kickers is currently 5 big, we can run it the amount asked for without it breaking 
        {
            for (int i = 0; i < n; i++)
            {
                fromKickers.add(kickers.get(i));
            }
        }
        else    // else if we ask for n (3), but kickers is currently 2 big, we only run it the amount of times we can, without it breaking
        {       // if kickers is size 0, we run it while i < 0 (never) - Doesnt break
            for (int i = 0; i < sizeOfKickers; i++)
            {
                fromKickers.add(kickers.get(i));
            }
        }


        return fromKickers; // return the new temp list
    }
    // The whole premise for this method is so that if we requests 'n' and there isnt 'n' insife of the kickers list, it wont crash, we can handle it easier - also stops re-writing loads of code. 
    // (Useful for the Medium difficulty bot)





}// end of class