package Poker_Project;

import java.util.Scanner;
import java.util.ArrayList;

public class GameFlow
{


    Scanner scanner = new Scanner(System.in);   // Scanner created, needed for choices

    Deck deck = new Deck();

    Hands player1Hand = new Hands(deck);
    Hands table = new Hands(deck);

    ArrayList<Player> players = new ArrayList<>();

    Player player1User = new Player("Player1User", player1Hand, 100);






    public void Game()
    {
        // asking user how many bots they want to play against with exception handling for invalid choices
        int numberOfBots = 0;
        boolean choosingBots = true;
        while (choosingBots)
        {
            System.out.println("How many bots to play against (2 - 5): ");
            String input = scanner.nextLine();  // Reads the whole line, pressing enter included as "\n"

            // try catch statement for my exception handling
            try     
            {
                numberOfBots = Integer.parseInt(input); // If it can successfully parse move on
            }
            catch (NumberFormatException e)
            {
                System.out.println("Please enter a number: ");  // if it cant, it will print this message
                continue;       // This line makes it skip the checks below (as not even needed yet), and start again from top, prompting them to input a number
            }

            // Once int has been input, check if its valid int
            if (numberOfBots >= 2 && numberOfBots <= 5)
            {
                break;
            }
            else
            {
                System.out.println("Invalid number of bots chosen");
            }
        }



        System.out.println();

        // adding all players into list of players.
        players.add(player1User);
        for (int i = 0; i < numberOfBots; i++)
        {
            players.add(new Player("Bot" + (i + 1), new Hands(deck), 100));
        }


        // Deal 2 cards to each made player
        for (int i = 0; i < 2; i++) // loops over each player twice
        {
            for (int j = 0; j < players.size(); j++ )
            {
                DealToPlayer(players.get(j).getHand(), 1);  // Deal 1 card each loop over each player
            }
        }


        // TEST
        for (Player p : players)
        {
            System.out.println(p.getName());
        }



        for (Player p : players)
        {
            Hands hand = p.getHand();

            hand.showHand();
        }

        // END OF TEST





        // setting up the game
        System.out.println("User's hand");
        player1Hand.showHand();

        System.out.println("--------------------");




        bettingRound();

        if (countPlayersStillIn() == 1)
        {
            Player winner = findWinningPlayer();
            System.out.println("Winner is: " + winner.getName() + "!");    
            return;
        }

        // this is to check how many players are left (Who hasnt folded yet) - there needs to be atleast 2 players left in the game to continue player


        DealToTable(3);     // Total on table - 3
        // Table has been set up - table reveals 3 cards after players choose what they want to do
        System.out.println("Table: ");
        table.showHand();



        bettingRound(); // Enter the betting stage where player and bots can choose their actions

        if (countPlayersStillIn() == 1)
        {
            Player winner = findWinningPlayer();
            System.out.println("Winner is: " + winner.getName() + "!");
            return;    
        }


        DealToTable(1);     // Total on table now 4
        System.out.println("Table: ");
        table.showHand();




        bettingRound();

        if (countPlayersStillIn() == 1)
        {
            Player winner = findWinningPlayer();
            System.out.println("Winner is: " + winner.getName() + "!");
            return;   
        }




        DealToTable(1); // Total on table now 5
        System.out.println("Table: ");
        table.showHand();



        // Final decision round - table has 5 cards on it, and players that are still in and havent folded yet get to make one more decision.
        bettingRound();


        if (countPlayersStillIn() == 1)
        {
            Player winner = findWinningPlayer();
            System.out.println("Winner is: " + winner.getName() + "!");
            return;   
        }






        System.out.println("Tables final hand: ");  // Revealing the final hand of the table (TEST)
        table.showHand();

        System.out.println();
        System.out.println("User's hand: ");    // Revealing users hand (TEST)
        player1Hand.showHand();







        HandDetection detector = new HandDetection();   // Create instance of HandDetection class, to count the ranks in each hand + table.





        System.out.println();                           // because player could have pair of 9's, table could have extra 9, and 2 3's. Hand detected Full House

        ArrayList<Player> winners = new ArrayList<>();
        HandResult bestResult = null;

        for (Player player : players)
        {
            
            if (player.checkIfFolded() == true)
            {
                continue;    
            }

            HandResult result = detector.evaluateHands(player.getHand(), table);

            if (bestResult == null)
            {
                bestResult = result;
                winners.add(player);
                continue;   
            }
            int comparisonResult = compareHands(result, bestResult);
            if (comparisonResult == 1)
            {
                bestResult = result;
                winners.clear();
                winners.add(player);
            }
            else if (comparisonResult == -1)
            {
                continue;    
            }
            else
            {
                winners.add(player);
            }
        }


        System.out.println("------------");
        System.out.println("Game Over!");
        System.out.println("------------");

        System.out.println("The winner of this game was:");


        if (winners.size() > 1)
        {
            System.out.println("Split pot between:");
            for (Player player : winners)
            {
                System.out.println(player.getName() + "With a hand of : " + bestResult.getHandRank());
                System.out.println();    
            }    
        }
        else
        {
            for (Player player : winners)
            {
                System.out.println(player.getName() + "With a hand of : " + bestResult.getHandRank()); 
                System.out.println();  
            }
            System.out.println("------------");
        }




    }




    // This is a method that takes 2 hands (one is the current player that we are looping over, the other is the currently winning player - player with best hand seen yet)
    public int compareHands(HandResult a, HandResult b)
    {
        if (a.getHandRank().ordinal() < b.getHandRank().ordinal())  // Lower ordinal is better, ordinal means which index is the enum (0 is first)
        {   
            return 1;  
        }
        else if (a.getHandRank().ordinal() > b.getHandRank().ordinal())
        {
            return -1;    
        }
        else
        {   
            return SameHandDecider(a.getTieBreakValues(), b.getTieBreakValues());   // This runs a method found below, it takes each hand, and then gets their tieBreakValues(the card values that make up the hand), and sees whos cards are stronger
        }
    }



    //  This method loops over each player made, and sees who is currently folded or not
    public int countPlayersStillIn()
    {
        int count = 0;  // keep count of who is and who isnt folded
        for (Player player : players)
        {
            if (player.checkIfFolded() == false)
            {
                count ++;    
            }    
        }
        return count;
    }



    // This method simplifies when we want to give 1 card to any player (game setup)
    public void DealToPlayer(Hands player, int num_cards)   
    {
        player.DealCard(num_cards);
    }



    // This method simplifies when we want to give 'x' cards to the table (game setup and throughout game)
    public void DealToTable(int num_cards)
    {
        table.DealCard(num_cards);
    }




    // This method evaluated the decisions of the players and bots
    public void EvaluateDecision(String user_decision, Player player)
    {
        switch (user_decision) {
            case "1":
                System.out.println(player.getName() + "Checks");
                break;
            case "2":
                System.out.println("Bet");
                System.out.println("User increasing their bet");
                break;
            case "3":
                System.out.println("Fold");
                player.playerFolded();
                break;



            default:
                System.out.println("Invalid choice");
                break;
        }
    }



    // This simplifies printing out the decision menu for the user / player to choose an option from. Used in bettingRound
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




    // this further simplified the decision making part of the game - for easy bots, they always choose to check / stick
    // brings up menu for player to choose what they want to do
    public void bettingRound()
    {
        for (Player player : players)
        {
            if (player.checkIfFolded() == true)
            {
                continue;    
            }
            else if (player.getName().contains("Bot"))
            {
                EvaluateDecision("1", player);
            }
            else
            {
                EvaluateDecision(DecisionTime(), player);
            }
        }
    }


    // This method loops through all players and find one that isnt folded - This will be the winner, only called when not enough players left to carry on play
    public Player findWinningPlayer()
    {   
        for (Player player : players)
        {
            if (!player.checkIfFolded())
            {
                return player;
            } 
        }
        return null;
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
