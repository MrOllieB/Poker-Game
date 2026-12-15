package Poker_Project.tests;

import Poker_Project.bots.*;
import Poker_Project.cards.*;
import Poker_Project.game.*;
import java.util.ArrayList;

// This file checks the bots can NEVER pick an illegal move, even in awkward spots
// each situation runs 1000 times with new random cards, because the easy bot is random so a bug might only show up every now and then
// TC-010 = B01 - B09
public class BotTests
{
    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args)
    {
        System.out.println("ID\tTest\tExpected\tActual\tResult");

        // easy bot
        // the numbers are: chips, how much it owes, the pot, how many table cards
        edgeCase("B01", "Easy: owes exactly all its chips (can call, can't raise)", new EasyBot(), 50, 50, 100, 3);
        edgeCase("B02", "Easy: has 0 chips and owes nothing (already all-in)", new EasyBot(), 0, 0, 100, 3);
        edgeCase("B03", "Easy: owes more than it has (must fold)", new EasyBot(), 30, 100, 200, 3);
        edgeCase("B04", "Easy: normal situation (1000 chips, owes 20)", new EasyBot(), 1000, 20, 100, 3);

        // medium bot
        edgeCase("B05", "Medium: owes exactly all its chips", new MediumBot(), 50, 50, 100, 3);
        edgeCase("B06", "Medium: 0 chips, owes nothing, pre-flop", new MediumBot(), 0, 0, 60, 0);
        edgeCase("B07", "Medium: owes more than it has", new MediumBot(), 30, 100, 200, 4);
        // pot of 1 means pot / 2 = 0, so this checks it never tries to raise by 0
        edgeCase("B08", "Medium: pot of 1 (pot/2 = 0, so a raise of 0 must never happen)", new MediumBot(), 1000, 0, 1, 3);
        edgeCase("B09", "Medium: pre-flop, no table cards", new MediumBot(), 1000, 10, 60, 0);

        System.out.println();
        System.out.println("Passed: " + passed + " / " + (passed + failed));
    }


    // the rules for what counts as a legal move
    // returns null if the move is fine, or a short reason if its illegal
    static String whyIllegal(BotDecision decision, int owed, int chips)
    {
        Action action = decision.getAction();
        int amount = decision.getAmount();

        if (action == Action.CHECK && owed > 0)
        {
            return "CHECK while owing " + owed;     // cant check if you owe something
        }
        if (action == Action.CALL && owed == 0)
        {
            return "CALL with nothing owed";        // nothing to call
        }
        if (action == Action.CALL && owed > chips)
        {
            return "CALL " + owed + " with only " + chips + " chips";   // cant afford it
        }
        if (action == Action.RAISE && amount <= 0)
        {
            return "RAISE of " + amount;            // raise has to be more than 0
        }
        if (action == Action.RAISE && owed + amount > chips)
        {
            return "RAISE " + amount + " + owed " + owed + " > chips " + chips;     // cant afford the raise
        }
        return null;    // fold is always fine, so if it gets here the move is legal
    }


    // makes a bot with the chips I want and deals it 2 random cards, plus a table with however many cards I want
    // everything comes from one new shuffled deck so no cards get repeated
    // I return both the bot and the table in an Object array because a method can only return one thing
    static Object[] makeSituation(int chips, int tableCards)
    {
        Deck deck = new Deck();
        Player bot = new Player("TestBot", new Hands(deck), chips);
        bot.getHand().DealCard(2);

        Hands table = new Hands(deck);
        if (tableCards > 0)
        {
            table.DealCard(tableCards);
        }
        return new Object[] {bot, table};
    }


    // runs the same awkward situation 1000 times (new random cards each time) and counts any illegal moves or crashes
    static void edgeCase(String id, String description, BotStrategy brain, int chips, int owed, int pot, int tableCards)
    {
        int illegal = 0;
        int crashes = 0;
        String firstProblem = "";

        // keeps count of how many times it picked each move (CHECK, CALL, RAISE, FOLD)
        int[] actionCounts = new int[Action.values().length];

        for (int i = 0; i < 1000; i++)
        {
            Object[] situation = makeSituation(chips, tableCards);
            Player bot = (Player) situation[0];
            Hands table = (Hands) situation[1];

            try
            {
                BotDecision decision = brain.decide(bot, owed, pot, table);
                actionCounts[decision.getAction().ordinal()]++;

                String problem = whyIllegal(decision, owed, bot.getChips());
                if (problem != null)
                {
                    illegal++;
                    if (firstProblem.isEmpty()) firstProblem = " e.g. " + problem;    // only save the first one so the output doesnt get huge
                }
            }
            catch (Exception e)
            {
                crashes++;
                if (firstProblem.isEmpty()) firstProblem = " e.g. CRASH " + e;
            }
        }

        report(id, description, illegal, crashes, 1000, actionCounts, firstProblem);
    }


    // prints the result line, including what moves the bot actually picked e.g. CHECK=700 RAISE=300
    static void report(String id, String description, int illegal, int crashes, int runs, int[] actionCounts, String firstProblem)
    {
        ArrayList<String> seen = new ArrayList<>();
        for (Action action : Action.values())
        {
            if (actionCounts[action.ordinal()] > 0)
            {
                seen.add(action + "=" + actionCounts[action.ordinal()]);
            }
        }

        // only passes if there were no illegal moves AND no crashes
        boolean pass = (illegal == 0 && crashes == 0);
        if (pass) passed++;
        else failed++;

        String actual = illegal + " illegal, " + crashes + " crashes in " + runs + " runs (" + String.join(" ", seen) + ")" + firstProblem;
        System.out.println(id + "\t" + description + "\t0 illegal, 0 crashes\t" + actual + "\t" + (pass ? "PASS" : "FAIL"));
    }
}