package Poker_Project.bots;

import Poker_Project.cards.*;
import Poker_Project.game.*;
import Poker_Project.evaluation.*;


import java.util.ArrayList;


// This bot is medium difficulty, there is some logic to its decisions based on the strength of its hands
// The easy bot could have a high chance of winning (Strong hand) but could randomly fold, depending on the randomness.



public class MediumBot implements BotStrategy
{
    private final static boolean DEBUG = true;


    public BotDecision decide(Player bot, int owed, int pot, Hands table)
    {
        HandStrength strength = getStrength(bot, table);
        if (DEBUG)
        {
            System.out.println("[DEBUG] " + bot.getName() + " → " + strength + ", owes " + owed);
            bot.getHand().showHand();
        }

        int raiseAmount = safeRaise(bot, owed, pot / 2);


        if (owed == 0)  // if no one has raised, bot can either check or raise
        {
            if (strength == HandStrength.STRONG) 
            {
                if (bot.getBetThisRound() == 0) 
                {
                    if (raiseAmount > 0)
                    {
                        return new BotDecision(Action.RAISE, raiseAmount);    // if the hand is strong, will probably raise
                    }
                    else
                    {
                        return new BotDecision(Action.CHECK, 0);
                    } 
                }
                else
                {
                    return new BotDecision(Action.CHECK, 0);
                }
            }
            else if (strength == HandStrength.MEDIUM)
            {
                return new BotDecision(Action.CHECK, 0);
            }
            else
            {
                return  new BotDecision(Action.CHECK, 0);
            }
        }
        else if (owed <= bot.getChips()) 
        {
            if (strength == HandStrength.STRONG)
            {
                if (bot.getBetThisRound() == 0)
                {
                    if (raiseAmount > 0)
                    {
                        return new BotDecision(Action.RAISE, raiseAmount);  // if we dont check that bet this round == 0, if 2 bots have Strong hands, they can get stuck in a loop of raising until one bot is all in
                    }
                    else
                    {
                        return new BotDecision(Action.CALL, owed);
                    }
                }
                else
                {
                    return new BotDecision(Action.CALL, owed);
                }
            }
            else if (strength == HandStrength.MEDIUM)
            {
                if (owed > pot / 2)
                {
                    return new BotDecision(Action.FOLD, 0);    
                }
                else
                {
                    return new BotDecision(Action.CALL, owed);
                }
            }
            else    // weak hand - fold
            {
                if (owed <= bot.getChips() / 10)
                {
                    return new BotDecision(Action.CALL, owed);  
                }
                else
                {
                    return new BotDecision(Action.FOLD, 0);
                }
            }
        }
        else   // if owed > bot.getChips() (if bot cant afford to raise)
        {
            return new BotDecision(Action.FOLD, 0);
        }
    }


    // helper function - in the above decide(), the bot might want to raise by pot / 2, but we need to check if they have enough or not
    private int safeRaise(Player bot, int owed, int wanted)
    {
        int maxRaise = bot.getChips() - owed; // the max it could possibly raise

        int amount = Math.min(wanted, maxRaise); // find out which is lower between what it wanted to raise, and the max it can
        // min wanted, as if maxRaise if only 50 (only have a few chips left), then they cant raise by wanted

        return Math.max(amount, 0);
    }





    // flop = the table revealing its 3 cards. The bot needs to know whether to fold straight away, or to bet more based on how good its first few cards are
    // So this method is returning a score based on how good it thinks its pre-flop hand is (2 cards)
    private int preFlopScore(Player bot)
    {
        Hands hand = bot.getHand();

        Card card1 = hand.getHand().get(0); // first card in hand
        Card card2 = hand.getHand().get(1); // second card in hand

        int cardRank1 = card1.getRank().getValue();
        int cardRank2 = card2.getRank().getValue();

        if (cardRank1 == cardRank2)   // if the 2 cards it starts on is a pair (this is strong), return a high score
        {
            return cardRank1 * 2;   // the only early exit (strongest combo of 2 cards)
        }
        
        
        // Find value of highest scoring card
        int score = Math.max(cardRank1, cardRank2);


        // if theyre suited, increase score
        if (card1.getSuit() == card2.getSuit())
        {
            score += 2;
        }

        // Find out if a straight is close or not
        int gap = Math.abs(cardRank1 - cardRank2) - 1;  // Math.abs returns how far the value is from 0 (basically the difference between 2 cards, ignoring the '-' if there is one)
                                                        // For example, if card1 value was 2, card2 value was 5, 2 - 5 = -3, but absolute returns 3. : this is the difference between the 2 cards (gap)

        // ^ the -1 is there becaues: GAP is how many ranks are missign in between, 4 -> 5, no gap, one leads straight into the other. thats why there is gap -1
        
        if (gap == 0)   // if card 1 value leads into card 2 value (or vice verca) there is no rank missing inbetween
        {
            score += 1;
        }
        else if (gap == 1)  // if there is only 1 rank missing inbetween them (6, 8) missing 7
        {
            score -= 1;    
        }
        else if (gap == 2)
        {
            score -= 2;    
        }
        else if (gap == 3)  // if there are 2 ranks missing inbetween them (2, 5) missing 3, 4
        {
            score -= 4;    
        }
        else
        {
            score -= 5;    
        }

        return score;

    }



    private HandStrength getStrength(Player bot, Hands table)
    {
        if (table.getHand().size() == 0)    // pre-flop, deciding the strength of the first 2 cards the bot gets
        {
            int score = preFlopScore(bot);

            if (score >= 15)    // if the first 2 cards are pairs, or suited, or good (based on the preFlopScore methods logic) return a good hands score - the bot can use this to make a decision on what they want to do next
            {
                return HandStrength.STRONG;
            }
            else if (score >= 10)
            {
                return HandStrength.MEDIUM;    
            }
            else
            {
                return HandStrength.WEAK;
            }
        }
        else    // if we are not in the pre-flop stage - after the tabe has revealed its first 3 cards.
        {
            HandDetection detector = new HandDetection(); // so I can use evaluateHands method

            HandResult result = detector.evaluateHands(bot.getHand(), table); // returns a HandResult type, which stores a HandRank, and tieBreakValues

            HandRank rank = result.getHandRank();

            // HandRank will either be onePair, fourOfAKind, etc etc, we can use .ordinal to figure out where in the list it is, and how storng it is
            // Then with the ordinal ranks, we can give it either STRONG, MEDIUM, WEAK


            if (rank == HandRank.HighCard)// HighCard
            {
                return HandStrength.WEAK;
            }
            else if (rank.ordinal() > HandRank.ThreeOfAKind.ordinal())    // 6 == three of a kind, > 6 is twoPair, onePair, highCard - we cant get high card as thats sorted in the branch above
            {
                return HandStrength.MEDIUM;
            }
            else
            {
                return HandStrength.STRONG;
            }




        }
    }
}
