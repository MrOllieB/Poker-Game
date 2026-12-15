package Poker_Project.game;

import Poker_Project.cards.*;
import Poker_Project.evaluation.*;
import Poker_Project.bots.*;
import Poker_Project.ui.*;

import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;


public class GameFlow
{

    PokerGUI gui;   // creating a variable called gui, of type PokerGUI


    public GameFlow(PokerGUI gui)
    {
        this.gui = gui; // this gives GameFlow access to the gui window
    }
    // i've done it this way so that I can code GameFlow and the whole programs logic as I like, then instead of re-doing it all to suit a GUI flow
    // I can just let GameFlow run as it was built, inside of that window.


    final int STARTING_CHIPS = 1000;
    final int ANTE = 10;
    Difficulty botDifficulty;
    BotStrategy botBrain;


    Scanner scanner = new Scanner(System.in);   // Scanner created, needed for choices

    Deck deck = new Deck();

    Hands player1Hand = new Hands(deck);
    Hands table = new Hands(deck);

    ArrayList<Player> players = new ArrayList<>();

    Player player1User = new Player("Player1User", player1Hand, STARTING_CHIPS);



    int pot = 0;
    int currentBet = 0;





    // This method sets up the hands we are going to play (hands - rounds)
    public void Game()
    {

        // This big block of code that has been commented out - Was needed for when the game ran in the terminal (needed the try catch() logic to validate user input)
        // But now as I have built and implemented the gui, we can display to users only the valid options, so we dont need input validation anymore.


        // // asking user how many bots they want to play against with exception handling for invalid choices
        // int numberOfBots = 0;
        // while (true)
        // {
        //     System.out.println("How many bots to play against (2 - 5): ");
        //     String input = scanner.nextLine();  // Reads the whole line, pressing enter included as "\n"

        //     // try catch statement for my exception handling
        //     try     
        //     {
        //         numberOfBots = Integer.parseInt(input); // If it can successfully parse move on
        //     }
        //     catch (NumberFormatException e)
        //     {
        //         System.out.println("Please enter a number: ");  // if it cant, it will print this message
        //         continue;       // This line makes it skip the checks below (as not even needed yet), and start again from top, prompting them to input a number
        //     }

        //     // Once int has been input, check if its valid int
        //     if (numberOfBots >= 2 && numberOfBots <= 5)
        //     {
        //         break;
        //     }
        //     else
        //     {
        //         System.out.println("Invalid number of bots chosen");
        //     }
        // }


        // Ask how many bots using pop-up buttons, so only valid choices are possible
        int choiceBots = gui.askChoice("How many bots do you want to play against?", new String[] {"2", "3", "4", "5"});
        int numberOfBots = choiceBots + 2;      // button index 0 = "2" bots, so add 2


        // Choosing bot difficulty (Easy, Medium Insane)
        // int botDifficultyInt = 0;
        // while (true)
        // {
        //     System.out.println("Choose bot difficulty: 1. Easy   2. Medium   3. Insane");

        //     String input = scanner.nextLine();


        //     try 
        //     {
        //         botDifficultyInt = Integer.parseInt(input); // if this works it moves onto next steps
        //     }
        //     catch (NumberFormatException e) // if doesnt work due to this error message here, gets handled below:
        //     {
        //         System.out.println("Invalid number, please enter an integer");
        //         continue; // basically says - go back to the top of the while loop and start again
        //     }

        //     // Check if the int is valid or not 
        //     if (botDifficultyInt <= 0)
        //     {
        //         System.out.println("Invalid number, please enter a number greater than 0");    
        //         continue;
        //     }
        //     else if (botDifficultyInt > 3)
        //     {
        //         System.out.println("Invalid number, please enter a number 1-3");
        //         continue;    
        //     }
        //     else
        //     {
        //         break;
        //     }
        // }// choosing bot difficulty

        int choiceDifficulty = gui.askChoice("Choose Bot Difficulty?", new String[] {"1. Easy", "2. Medium"});
        int botDifficultyInt = choiceDifficulty + 1;     // need to + 1 as the switch statement was build on the code block above (when it ran in terminal)  


        if (botDifficultyInt == 1)
        {
            botDifficulty = Difficulty.EASY;    
        }
        else if (botDifficultyInt == 2)
        {
            botDifficulty = Difficulty.MEDIUM;    
        }
        else if (botDifficultyInt == 3)
        {
            botDifficulty = Difficulty.INSANE;    
        }


        // Make the botBrain
        switch (botDifficulty)
        {
            case EASY:
                botBrain = new EasyBot();
                break;
            case MEDIUM:
                botBrain = new MediumBot();
                break;
            case INSANE:
                botBrain = new MediumBot();
                break;


            default:
                break;
        }



        System.out.println();

        // adding all players (bots + player) into list of players.
        players.add(player1User);
        for (int i = 0; i < numberOfBots; i++)
        {
            players.add(new Player("Bot" + (i + 1), new Hands(deck), STARTING_CHIPS));
        }



        // new for PokerGUI - tell the GUI which bots exist (for HashMap in there)
        ArrayList<String> botNames = new ArrayList<>();

        for (Player player : players)
        {
            if (!player.getName().equals("Player1User"))    // if bot and not player:
            {
                botNames.add(player.getName());
            }
        }
        gui.setupBots(botNames);





        while (true)
        {

            // running 2 checks to see if players have enough to even start the game

            if (player1User.getChips() < ANTE)
            {
                System.out.println("User does not have enough chips to play on");
                return; // if user doesnt have enough - end game completely
            }

            // check if any bots done have enough
            ArrayList<Player> keep = new ArrayList<>();
            for (Player player : players)
            {
                if (player.getChips() >= ANTE)
                {
                    keep.add(player);   // if they have enough to carry on, add them to the keep playing list
                }    
                else
                {
                    System.out.println(player.getName() + " is out of the game, not enough chips to pay the ANTE"); // if not enough to pay the ANTE then they are not added to the keep list
                    if (gui != null) gui.log(player.getName() + " is out of the game, they do not have enough chips to pay the ANTE");
                    refreshScreen();
                }
            }
            players = keep; // set players to be = to the new list of players that can continue playing on 


            // Check if every player is out but me:
            if (players.size() == 1)    // this works as I pass the test above (having enough chips to play on) but the bots dont
            {
                System.out.println("You Win! Every bot is out of chips!");
                System.out.println("Your ending chips: " + player1User.getChips());
                return;
            }



            playHand(); // loop for the actual game and gameplay
            


            //TESTING
            for (Player player : players)
            {
                System.out.println(player.getName() + ": " + player.getChips() + " chips");
            }



            // The below loop was used in the terminal build for the project - it allows user to play on again if they want, or end their game now

            // while (true)
            // {
            //     System.out.println("Play another hand Y/N: ");
                
            //     String playAgain = scanner.nextLine().toLowerCase();

                
                
            //     if (playAgain.equals("y"))
            //     {
            //         break;    
            //     }
            //     else if (playAgain.equals("n"))
            //     {
            //         return;    
            //     }
            //     else
            //     {
            //         System.out.println("Please type y or n");
            //     }
            // }



            // Gui approach.

            int playAgain = gui.askChoice("Play on? ", new String[] {"1. yes", "2. No"});


            if (playAgain == 0)
            {
                continue;
            }
            else
            {
                return;
            }


        }
    }// Game()







    // This all used to live inside of Game() - but to make the actual game play part replayable, makes sense to put it all in another method so we can call when we want to do a new round.
    // What remains inside of Game() is the setup part which only needs to run once 
    public void playHand()
    {

        currentBet = 0;

        deck.resetDeck();


        for (Player player : players)
        {
            player.getHand().clearHand();
            player.resetFoldStatus();
            player.resetBetThisRound();  
            player.setLastAction(""); 
        }
        table.clearHand();


        // CHIP TEST - make sure we havent lost any
        int chipTest = 0;
        for (Player player : players)
        {
            chipTest += player.getChips();
        }
        System.out.println(chipTest);


        // Taking money for all players entering the game (Ante: cost of entering the game)
        for (Player player : players)
        {
            if (player.removeChips(ANTE))
            {
                pot += ANTE;
            }
            else
            {
                System.out.println(player.getName() + " doesnt have enough chips, they only have " + player.getChips());
                System.out.println("They are folding");
                fold(player);
            }
        }








        // Deal 2 cards to each made player
        for (int i = 0; i < 2; i++) // loops over each player twice
        {
            for (int j = 0; j < players.size(); j++ )
            {
                DealToPlayer(players.get(j).getHand(), 1);  // Deal 1 card each loop over each player
                refreshScreen();
                pause(500);
                refreshScreen();
            }
        }

        refreshScreen(); // update GUI showing new cards




        // setting up the game
        System.out.println("User's hand");
        player1Hand.showHand();

        System.out.println("--------------------");



        refreshScreen();
        bettingRound();


        if (handIsOver())   // This functions checks to see if there is only 1 player left (if people have folded inside of the betting round)
        {
            return; // If only 1 player left, they get paid the pot, and this round ends 
        }

        // this is to check how many players are left (Who hasnt folded yet) - there needs to be atleast 2 players left in the game to continue player


        DealToTable(3);     // Total on table - 3
        // Table has been set up - table reveals 3 cards after players choose what they want to do
        System.out.println("Table: ");
        table.showHand();
        refreshScreen();


        refreshScreen();
        bettingRound(); // Enter the betting stage where player and bots can choose their actions

        if (handIsOver())
        {
            return;
        }


        DealToTable(1);     // Total on table now 4
        System.out.println("Table: ");
        table.showHand();
        refreshScreen();



        refreshScreen();
        bettingRound();

        if (handIsOver())
        {
            return;
        }




        DealToTable(1); // Total on table now 5
        System.out.println("Table: ");
        table.showHand();
        refreshScreen();



        // Final decision round - table has 5 cards on it, and players that are still in and havent folded yet get to make one more decision.
        refreshScreen();
        bettingRound();


        if (handIsOver())
        {
            return;
        }






        System.out.println("Tables final hand: ");  // Revealing the final hand of the table (TEST)
        if (gui != null) gui.log("Table fully revealed");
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

            // show this player's cards and hand ← add this
            System.out.println(player.getName() + ":");
            player.getHand().showHand();
            System.out.println("→ " + result.getHandRank() + " " + result.getTieBreakValues());
            System.out.println();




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
        System.out.println("Hand Over!");
        System.out.println("------------");



        if (winners.size() > 1)
        {
            int splitPot = pot / winners.size();    // If more than one winner, split the pot betewen however many winners there are

            System.out.println("Split pot between: ");

            for (Player player : winners)
            {
                player.addChips(splitPot);  
                System.out.println(player.getName() + " With a hand of : " + bestResult.getHandRank());
                if (gui != null) gui.log(player.getName() + " With a hand of : " + bestResult.getHandRank());
                System.out.println();    
            }
            // this is outside the loop as it only needs to happen once (for first person added to winners list)
            winners.get(0).addChips(pot % winners.size());    // If pot is 33 and 2 winners 33/2 = 16.5, modulo function means we get remainder 1, give this to first winner added to winners arraylist
        }
        else
        {
            for (Player player : winners)
            {
                player.addChips(pot);
                System.out.println(player.getName() + " Wins with a hand of : " + bestResult.getHandRank()); 
                if (gui != null) gui.log(player.getName() + " Wins with a hand of : " + bestResult.getHandRank());
                System.out.println();  
            }
            System.out.println("------------");
        }
        pot = 0;    // Resetting the pot after the game


        refreshScreen(); // to update chips of bots / player after winning and pot reset

        // reveal all cards for players that havent folded

        for (Player player : players)
        {
            if (player.getName().equals("Player1User"))
            {
                continue;
            }

            if (player.checkIfFolded() == false)
            {
                gui.setBotCards(player.getName(), player.getHand().getHand(), true);  

            }
        }



        pause(1000);    // pause for 3 seconds after all cards and chips revealed.

        // show each winner's full 7 cards (2 hole cards + 5 table cards) with their hand name
        for (Player player : winners)
        {
            ArrayList<Card> allCards = new ArrayList<>(player.getHand().getHand());    // copy the winner's 2 cards
            allCards.addAll(table.getHand());                                          // add the 5 table cards

            gui.showWinner(player.getName() + " wins with a " + bestResult.getHandRank() + "!", allCards);
        }




        // Chips test to make none were lost:

        chipTest = 0;
        for (Player player : players)
        {
            chipTest += player.getChips();
        }
        System.out.println(chipTest);

        System.out.println("Users chips: " + player1User.getChips());
        
        if (gui != null) gui.log("---------- New Hand ----------");
    }// playHand()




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
    public void EvaluateDecision(String user_decision, Player player, int owed)
    {
        switch (user_decision) {
            case "1":
                check(player);
                break;
            case "2":
                raise(player, owed, askRaiseAmount(player, owed));
                break;
            case "3":
                fold(player);
                break;
            case "4":
                call(player, owed);
                break;
            case "5":
                raise(player, owed, askRaiseAmount(player, owed));
                break;
            case "6":
                fold(player);
                break;


            default:
                System.out.println("Invalid choice");
                break;
        }
    }


    // helper function for evaluate decision
    public void check(Player player)
    {
        System.out.println(player.getName() + " checks");   // to terminal
        if (gui != null) gui.log(player.getName() + " checks"); // to gui
        player.markActed(); // marks that the player has done something this round
        player.setLastAction("Checks");
    }


    // helper function for evaluate decision
    public void call(Player player, int owed)
    {
        if (player.putInChips(owed))    // if they have the available chips to match the bet
        {
            System.out.println(player.getName() + " calls (" + owed + ")");     // print to terminal
            if (gui != null) gui.log(player.getName() + " calls (" + owed + ")");    // print to gui
            player.markActed(); // marks that the player has done something this round

            pot += owed;

            player.setLastAction("Calls");
        }
    }

    // helper function for evaluate decition
    public void raise(Player player, int owed, int raiseAmount)
    {
        int chipsToAdd = owed + raiseAmount;

        if (player.putInChips(chipsToAdd))
        {
            pot += chipsToAdd;
            currentBet += raiseAmount;
            player.markActed();
            player.setLastAction("Raises");
            for (Player p : players)
            {
                if (p.checkIfFolded())
                {
                    continue;    
                }
                if (p == player)
                {
                    continue;    
                }
                else
                {
                    p.resetHasActed();
                }
            }
            System.out.println(player.getName() + " raises by: " + raiseAmount);    // print to terminal
            if (gui != null) gui.log(player.getName() + " raises by: " + raiseAmount);   // print to gui
        }
    }

    // helper function for evaluate decision
    public void fold(Player player)
    {
        System.out.println(player.getName() + " folds");    // print to terminal
        if (gui != null) gui.log(player.getName() + " folds");   // print to gui
        player.playerFolded();  // marks that the player has done something this round 
        player.setLastAction("Folds");
    }  




    // method that asks the player how much they want to raise by, when they have chosen to raise
    public int askRaiseAmount(Player player, int owed)
    {
        while (true)
        {
            System.out.println("You currently have: " + player.getChips() + ", calling costs: " + owed + ".");
            System.out.println("Raise by how much: ");

            String input = scanner.nextLine();

            int raiseAmount = 0;    // defined inside the loop so it sets to 0 each time until valid input

            // Exception handling, incase they enter a non int, or value that cannot be parsed into an int
            try 
            {
                raiseAmount = Integer.parseInt(input); // if this works it moves onto next steps
            }
            catch (NumberFormatException e) // if doesnt work due to this error message here, gets handled below:
            {
                System.out.println("Invalid number, please enter an integer");
                continue; // basically says - go back to the top of the while loop and start again
            }
            
            // handling numbers that cannot work:
            if (raiseAmount <= 0)   // if trying to raise by 0 or less than, or cannot affort to raise by that much, skip this try
            {
                System.out.println("Amount you are trying to raise must be greater than 0, try again.");
                continue;
            }
            else if (owed + raiseAmount > player.getChips())
            {
                System.out.println("You do not have enough chips to raise this amount.");
                continue;
            }
            else
            {
                return raiseAmount; // if all works and passes, return this int amount
            }
        }
    }


     



    // This simplifies printing out the decision menu for the user / player to choose an option from. Used in bettingRound
    public String DecisionTime(Player player, int owed)
    {
        while (true)
        {
          
            List<String> validChoices;  // creates a list, the list will be populated depending on which branch we enter.

            if (owed == 0)
            {
                System.out.println("1. Check   2. Bet   3. Fold");
                validChoices = List.of("1", "2", "3");  // entered this branch, list will be made up of these choices
            }
            else if (owed > player.getChips())  // if someone has raised, but this player cant match that current call, they auto fold
            {
                System.out.println("You can't afford to call " + owed + " (you have " + player.getChips() + ")");
                System.out.println("6. Fold");
                validChoices = List.of("6");
            }
            else
            {
                System.out.println("4. Call (" + owed + ")   5. Raise   6. Fold");
                validChoices = List.of("4", "5", "6");  // entered this branch, list will be made up of these choices
            }

            String choice = scanner.nextLine(); // read the user input

            if (validChoices.contains(choice))  // check if the users input is in the list of valid choices
            {
                return choice;    
            }
            else    // if not then re-loop until valid choice made.
            {
                System.out.println("Invalid choice, try again.");
            }        
        }
    }




    // this further simplified the decision making part of the game - for easy bots, they always choose to check / stick
    // brings up menu for player to choose what they want to do
    public void bettingRound()
    {
        // Reset this for new round, because no one has bet yet this round (if someone calls, the other players either need to match or raise higher)
        currentBet = 0;

        // loop over each player resetting each status that matters here
        for (Player player : players)
        {
            player.resetBetThisRound(); 
            player.resetHasActed();    
        }

        // keep going around the table until the round is finished 

        // while the game is valid - round still going, and atleast 2 players still in
        while (!isRoundFinished() && countPlayersStillIn() >= 2)
        {
            
            for (Player player : players)
            {

                // Skip anyone who doesnt need a turn
                if (player.checkIfFolded())
                {
                    continue;   
                }
                if (player.checkIfActed() && player.getBetThisRound() == currentBet)
                {
                    continue;   // if they have made a choice and if they have matched the current bet, skip them / move onto next players
                }


                int owed = currentBet - player.getBetThisRound();   // if someone has raised, we need to work out how much other players need to call (match)

                // If they are a bot, pre-made decisisions (for now / easy bot, harder bots will make their own decisions)
                if (player.getName().contains("Bot"))
                {
                    BotDecision decision = botBrain.decide(player, owed, pot, table);
                    doBotDecision(player, owed, decision);
                    refreshScreen();
                    pause(1000); // pause for 1 second
                }
                else    // if not a bot (user) - ask them to make their own decisions
                {   
                    // EvaluateDecision(DecisionTime(player, owed), player, owed);  // this is the old code for when it ran in terminal
                    doUserDecision(player, owed); // This is the new code as it now runs inside of window
                    refreshScreen();
                }


                if (countPlayersStillIn() == 1)
                {
                    break;
                }
                // ^ This is for the sequence that: if inside of betting round, it find that there is only 1 player left, then it exits straight away, in GameFlow, 
                // right after betting round it checks if the hand is over HandIsOver(), and if it is, it pays the final winner, announces it, and this game round ends 

            }
        }
    }// bettingRound()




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


    // This method is used after the bettingRound
    public boolean handIsOver()
    {
        if (countPlayersStillIn() == 1)
        {
            Player winner = findWinningPlayer();

            System.out.println("Winner is: " + winner.getName() + "! Winning " + pot + "!");
            if (gui != null) gui.log("Winner is: " + winner.getName() + "! Winning " + pot + "!");

            winner.addChips(pot);

            pot = 0;
            refreshScreen();
            return true;    // if 1 player is left, they get paid and this returns true. in the check in GameFlow if this returns true, the round is over
        }
        else
        {
            return false;   // if more than 1 player left, game carries on and it doesnt Exit GameFlow
        }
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




    // This method checks if the betting round can finish 
    public boolean isRoundFinished()
    {
        for (Player player : players)
        {
            if (player.checkIfFolded()) // if player is folded - skip them theyre not involved in the betting round
            {
                continue;    
            }    
            else    // if not folded
            {
                if (!player.checkIfActed()) 
                {
                    return false;   // if they havent acted - dont end betting round yet
                }


                if (player.getBetThisRound() != currentBet)
                {
                    return false;   // if they havent matched the current bet (called (matched) or raised againt to bet even more) - dont end betting round yet
                }
            }
        }
        return true;    // if they havent folded, have acted, and have met the bet required, then it can end
    }   
    



    // This method looks at BotDecision's decision using decision.getAction(), this got its action from EasyBosy.java, the decision making part

    // This method also only looks at the decision.getAction and checks that it is legal (another layer of security), for example the Insane bot could choose to do something that it cant
    // This switch statement of if else stops that from happening if it cant.
    public void doBotDecision(Player player, int owed, BotDecision decision)
    {
        switch (decision.getAction())   // gets CHECK FOLD RAISE CALL
        {
            case CHECK:
                if (owed == 0)  // if doesnt owe anything (no one has called)
                {
                    check(player);
                }
                else if (owed <= player.getChips()) // if someone has called and I now need to match
                {
                    call(player, owed);
                }
                else
                {
                    fold(player);   // if bot cant match what they've called, the bot folds
                }
                break;
            case CALL:
                if (owed == 0)
                {
                    check(player);    
                }
                else if (owed <= player.getChips())
                {
                    call(player, owed);
                }
                else
                {
                    fold(player);
                }
                break;
            case RAISE:
                int amount = decision.getAmount(); // how much the bot wants to raise
                if (amount > 0 && owed + amount <= player.getChips())   // if they want to raise by > 0, and they can afford it, raise it
                {
                    raise(player, owed, amount);    
                }   
                else if (owed == 0) // if they cant do what theyve just asked above, auto check
                {
                    check(player);    
                }
                else if (owed <= player.getChips()) // If their raise was invalid, and they need to call, call
                {
                    call(player, owed);    
                }
                else
                {
                    fold(player);   // if they cant raise, cant check because they need to call, and cant call because they dont have enough, they auto fold
                }
                break;
            case FOLD:
                fold(player);
                break;
        }
    }   // This function looks as the action given from BotDecision inside of the EasyBot or MediumBot. and just verifies that its valid.





    // helper methods for GUi implementation


    // This method replaced the old evaluateDecision(DecitionTime) from bettingRound
    public void doUserDecision(Player player, int owed)
    {
        gui.enableActions(owed, player.getChips()); // this turns on the valid actions available inside of PokerGUI


        String action = gui.waitForAction();

        switch (action)
        {
            case "CHECK":
                check(player);
                break;
            case "CALL":
                call(player, owed);
                break;
            case "FOLD":
                fold(player);
                break;
            default:
                // anything that isn't CHECK/CALL/FOLD is a raise, e.g. "RAISE 30"
                String[] parts = action.split(" ");          // "RAISE 30" → ["RAISE", "30"]
                int raiseAmount = Integer.parseInt(parts[1]); // parts[1] is "30" → the int 30
                raise(player, owed, raiseAmount);
                break;
        }
    }


    // method is for debugging / seeing whats happening in the window log in the GUI:
    // Shows a message in the console AND the GUI's game log
    public void say(String message)
    {
        System.out.println(message);
        if (gui != null) gui.log(message);
    }

    // small helper function incase pause doesnt work, so it doesnt break
    // adds a small delay between bot decisions
    public void pause(int milliseconds)
    {
        try
        {
            Thread.sleep(milliseconds);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }

    // updates the gui with what the player has done, and their cards, or if they have folded etc (bots actions update in GUI)
    public void refreshScreen()
    {
        if (gui == null)    // for testing, if the gui is not ran / opened, then return, as dont need to refresh the screen / gui
        {
            return;    
        }

        gui.updatePot(pot);
        gui.updateCommunityCards(table.getHand());
        gui.updateUser(player1Hand.getHand(), player1User.getChips());

        for (Player player : players)
        {
            // Skipping the user, since their area was already updated above
            if (player.getName().equals("Player1User"))  // if not a bot, continue onto next player
            {
                continue;    
            }

            // Update this bot's chips
            gui.updateBot(player.getName(), player.getChips(), player.getLastAction());

            // updates hte bots cards, if the bot folds, replace their cards with an empty list - hiding their cards
            if (player.checkIfFolded() == true) 
            {
                gui.setBotCards(player.getName(), List.of(), false);    // List.of() gives an empty list, we need to do this because its set to take a list as param
            }
            else    // if the bot hasnt folded (start of new round, or their cards update (dealt 1 at a time))
            {
                gui.setBotCards(player.getName(), player.getHand().getHand(), false);
            }
        }
    }
}
