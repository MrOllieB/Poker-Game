package Poker_Project.game;

import Poker_Project.cards.*;

public class Player
{
    private final String name;  // wont change once made
    private final Hands hand;   // wont change one dealt
    private int chips;
    private boolean hasFolded = false;
    private boolean hasActed = false;
    private int betThisRound;
    private String lastAction;


    public Player(String name, Hands hand, int chips)
    {
        this.name = name;
        this.hand = hand;
        this.chips = chips;
    }




    // Setter methods

    // method to say they have folded
    public void playerFolded()
    {
        hasFolded = true;
    }

    public void resetFoldStatus()
    {
        hasFolded = false;
    }

    public void addChips(int chipsToAdd)
    {
        if (chipsToAdd > 0)
        {
            this.chips += chipsToAdd;
        }
    }


    public boolean removeChips(int chipsToRemove)
    {
        
        if (chipsToRemove <= 0 || chipsToRemove > this.chips)   // if asking to remove a number less than 0, or dont have enough, return false, didnt work
        {
            return false;
        }
        else
        {
            this.chips -= chipsToRemove;    // If they have enough, and input number to remove is > 0, perform the deduction. 
            return true;
        }
    }
    

    public boolean putInChips(int amount)
    {
        if (removeChips(amount))    // re using the function directly above, as it returns true or false whether the action can be completed or not 
        {
            betThisRound += amount;
            return true;    
        }
        else
        {
            return false;
        }
    }



    public void resetBetThisRound()
    {
        betThisRound = 0;
    }



    public void markActed()
    {
        this.hasActed = true;
    }



    public void resetHasActed()
    {
        this.hasActed = false;
    }


    public void setLastAction(String action)
    {
        this.lastAction = action;
    }






    // Getter methods

    public String getName()
    {
        return this.name;
    }

    public Hands getHand()
    {
        return this.hand;
    }

    public int getChips()
    {
        return this.chips;
    }

    public boolean checkIfFolded()
    {
        return this.hasFolded;
    }


    public boolean checkIfActed()
    {
        return this.hasActed;
    }


    public int getBetThisRound()
    {
        return this.betThisRound;
    }

    public String getLastAction()
    {
        return this.lastAction;
    }

}
