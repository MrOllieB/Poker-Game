package Poker_Project.bots;

public class BotDecision
{
    private final Action action;
    private final int amount;



    public BotDecision(Action action, int amount)
    {
        this.action = action;
        this.amount = amount;
    }





    

    // Getters

    public Action getAction()
    {
        return this.action;
    }

    public int getAmount()
    {
        return this.amount;
    }
}
