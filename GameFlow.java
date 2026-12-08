package Poker_Project;

import java.util.Scanner;
import java.util.ArrayList;

public class GameFlow
{
    HandRank p1HandRank;
    HandRank p2HandRank;


    Scanner scanner = new Scanner(System.in);   // Scanner created, needed for choices 

    Deck deck = new Deck();

    Hands player1 = new Hands(deck);
    Hands player2 = new Hands(deck);
    Hands table = new Hands(deck);

    boolean user_folded = false;

    public void Game()
    {
        System.out.println("Hello World");
        // setting up the game
        DealToPlayer(player1, 2);   // deal 2 cards to each player
        DealToPlayer(player2, 2);   // 2 to player 2
        System.out.println("Player 1's hand");
        player1.showHand();
        System.out.println("Player 2's hand:");
        player2.showHand();

        System.out.println("--------------------");

        System.out.println("Table: ");  // show the tables cards
        table.showHand();

        EvaluateDecision(DecisionTime());   // player decision beforte seeing table's hand

        DealToTable(3);
        // Table has been set up - table reveals 3 cards after players choose what they want to do
        System.out.println("Table: ");
        table.showHand();

        if (!user_folded)
        {
            EvaluateDecision(DecisionTime());
        }



        DealToTable(1);     // Give table 1 more card, now 4
        table.showHand();
        if (!user_folded)
        {
            EvaluateDecision(DecisionTime());  
        }



        DealToTable(1);     // Give table 1 more card, now 5
        table.showHand();
        if (!user_folded)
        {
            EvaluateDecision(DecisionTime());  // Final time to either go all in or stick, before revealing cards to 
        }



        System.out.println("Tables final hand: ");
        table.showHand();  

        System.out.println();
        System.out.println("Player 1 hand: ");
        player1.showHand();

        System.out.println();
        System.out.println("Player 2 hand: ");
        player2.showHand();


        // This is the table with 5 cards on it

        // Next players will reveal their hands and decide who wins.



        HandDetection detector = new HandDetection();   // Create instance of HandDetection class, to count the ranks in each hand + table.


        HandResult p1HandRank = detector.evaluateHands(player1, table);         // This combines player1's card + table cards (to check for hand types across players hands and whats on the table)
        System.out.println();                           // because player could have pair of 9's, table could have extra 9, and 2 3's. Hand detected Full House

        


        HandResult p2HandRank = detector.evaluateHands(player2, table); // Combines players cards and tables cards into one, and then calls evaluate hands     
        System.out.println();
        // evaluate hands - big method in HandDetection, combines all cards, finds pairs, threes, fours, flushes, etc, finding best hand type and
        // then assigning it to each player. Then checks hand against hand to see who wins 


        
        // see whos hand is stronger
        // Used enum to create HandRanks, .orignal() gets the index / positioning of order in which ennum was added / created
        // so earlier made = lower .ordinal() value, meaning stronger hand

        if (p1HandRank.getHandRank().ordinal() < p2HandRank.getHandRank().ordinal())    // if p1 hand is lower rank, (listed earlier) then their hand is stronger so wins
        {
            System.out.println("Player 1 wins! Hand: " + p1HandRank.getHandRank() + ". Player 2 hand: " + p2HandRank.getHandRank());
        }
        else if (p2HandRank.getHandRank().ordinal() < p1HandRank.getHandRank().ordinal())   // if lower rank, (stronger hand as listed earlier), then p2 wins
        {
            System.out.println("Player 2 wins! Hand: " + p2HandRank.getHandRank() + ". Player 1 hand: " + p1HandRank.getHandRank());    
        }
        else if (p1HandRank.getHandRank().ordinal() == p2HandRank.getHandRank().ordinal())
        {
            int whoWon = SameHandDecider(p1HandRank.getTieBreakValues(), p2HandRank.getTieBreakValues());

            switch (whoWon)
            {
                case 1:
                    System.out.println("Player 1 Won! Hand: " + p1HandRank.getHandRank() + p1HandRank.getTieBreakValues().get(0) + " VS " + p2HandRank.getTieBreakValues().get(0));
                    break;
                case -1:
                   System.out.println("Player 2 Won! Hand: " + p2HandRank.getHandRank() + p2HandRank.getTieBreakValues().get(0) + " VS " + p1HandRank.getTieBreakValues().get(0));
                    break;
                case 0:
                    System.out.println("Draw:" + " p2 " + p2HandRank.getTieBreakValues().get(0) + " VS " + p1HandRank.getTieBreakValues().get(0));
                default:
                    break;
            }
        }

    }


    public void DealToPlayer(Hands player, int num_cards)
    {
        player.DealCard(num_cards);
    }

    public void AddOneCard(Hands player, Card c)
    {
        player.addCard(c);
    }


    public void DealToTable(int num_cards)
    {
        table.DealCard(num_cards);
    }





    public void EvaluateDecision(String user_decision)
    {
        switch (user_decision) {
            case "1":
                System.out.println("Check");
                break;
            case "2":
                System.out.println("Bet");
                System.out.println("User increasing their bet");
                break;
            case "3":
                System.out.println("Fold");
                user_folded = true;
                break;



            default:
                System.out.println("Invalid choice");
                break;
        }
    }




    public String DecisionTime()
    {
        System.out.println("Decision: ");

        System.out.println("1. Check");
        System.out.println("2. Bet");
        System.out.println("3. Fold");

        System.out.print("Choose 1-3: ");
        String user_decision = scanner.nextLine();

        return user_decision;
    }

    // If both have the same hand (pair, high card, etc) find out whos is stronger, or if both equal, find out who has the stronger other cards (kickers)
    public int SameHandDecider(ArrayList<Integer> p1TieBreakValues, ArrayList<Integer> p2TieBreakValues)
    {
        int result = 0; // This starts at 0 (needs value else will get error / bug), also useful, if every card matches (super rare), then 0 will be returned, and evaluated to be a draw.
        for (int i = 0; i < p1TieBreakValues.size(); i++)
        {
            if (p1TieBreakValues.get(i).equals(p2TieBreakValues.get(i)))    // using .equals, as '==' would check whether object == objects, would actually work for this case, but a bug in other cases
            {
                continue;   // if pair card / two pair card / high card is same strength, continue and move onto next (kickers, or next pair value if two pair)
                // Also means that result will be = 0
            }    
            else if (p1TieBreakValues.get(i) > (p2TieBreakValues.get(i)))
            {
                result = 1;     // if next card is greater p1 wins
                break;  
            }
            else if (p1TieBreakValues.get(i) < (p2TieBreakValues.get(i)))
            {
                result = -1;    // or if p2 next card is greater p2 wins
                break; 
            }
        }
        return result;
    }
    // This loop checks who's tieBreakValue at point (i) is greater (who wins)
    // 0 = draw, split pot, 1 = p1 wins, -1 = p2 wins


}
