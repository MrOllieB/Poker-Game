package Poker_Project.bots;

import Poker_Project.cards.*;
import Poker_Project.game.*;

import java.util.Random;


// This bot is the easiest difficulty - it makes its decisions based on a random roll and percentages.



public class EasyBot implements BotStrategy
{

    Random random = new Random();




    public BotDecision decide(Player bot, int owed, int pot, Hands table)
    {
        int roll = random.nextInt(100); // fetches me a random int between 0 - 99 (from 0, up to but not including the number in the brackets)

        // logic for raise amount if bot wants to raise:
        int maxRaise = bot.getChips() - owed;
        int raiseBy = 0;
        if (maxRaise > 0)
        {
            int cap = Math.min(50, maxRaise);   // See which is smaller - if they only have 30 chips, they can choose a random number between 1-30 to raise, else if they have more, limit it to 1 - 50  
            raiseBy = random.nextInt(1, cap + 1);   // cap + 1 to that it includes that number, if it was cap = 40, it would be up to 39
        }


        if (owed == 0)  // if no one has raised, bot can either check or call
        {
            if (roll < 70)  // 70%
            {
                return new BotDecision(Action.CHECK, 0);
            }
            else
            {
                if (raiseBy > 0)
                {
                    return new BotDecision(Action.RAISE, raiseBy);    
                }
                else    // only runs if the bot has 0 chips - because the raiseBy logic and ranges for random means it alway within the bots range of chips it has
                {
                    return new BotDecision(Action.CHECK, 0);
                }
            }
        }
        else if (owed <= bot.getChips()) // If someone has bet/raised, the bot owes chips, it has a 15% chance to raise it by more than the call, it has a 25% chance to fold, and a 60% chance to Call (match it)
        {
            if (roll < 15) // 15%
            {
                if (raiseBy > 0)
                {
                    return new BotDecision(Action.RAISE, raiseBy); //30% chance to raise, then raise between 1 - 50
                }
                else
                {
                    return new BotDecision(Action.CALL, owed); // This branch runs when the bot has exactly enough to call and nothing left over
                }
            }
            else if (roll < 40)  // 25% (from 15 to 40 is 25 difference, os has 25% chance to land here)
            {
                return new BotDecision(Action.FOLD, 0);    
            }
            else
            {
                return new BotDecision(Action.CALL, owed);
            }  
        }
        else   // if owed > bot.getChips() (if bot cant afford to raise)
        {
            return new BotDecision(Action.FOLD, 0);
        }
    }
}
