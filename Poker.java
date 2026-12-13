package Poker_Project;

import Poker_Project.game.*;
import Poker_Project.ui.*;

public class Poker
{
    public static void main(String[] args)
    {
        System.out.println("Starting Game");


        PokerGUI gui = new PokerGUI();  // This makes a new instance of PokerGUI (the window the game runs inside of)
        GameFlow game = new GameFlow(gui);  // we are passing this instance into the constructor inside of GameFlow, which assigns it to itself (this.gui = gui)

        game.Game();    // then this line runs the actual game (Game() is where the whole game logic runs, found inside of GameFLow())

        
        System.exit(0);

    }
}
