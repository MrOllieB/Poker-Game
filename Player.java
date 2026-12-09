package Poker_Project;

public class Player
{
    private final String name;  // wont change once made
    private final Hands hand;   // wont change one dealt
    private int chips;
    private boolean hasFolded = false;


    Player(String name, Hands hand, int chips)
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

}
