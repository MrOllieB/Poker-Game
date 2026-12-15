package Poker_Project.tests;

import Poker_Project.bots.*;
import Poker_Project.cards.*;
import Poker_Project.game.*;
import java.io.OutputStream;
import java.io.PrintStream;

// This file tests doBotDecision (I call it the referee)
// it checks legal moves go through as normal, and illegal moves get swapped for the closest legal one
// every bot starts with 100 chips, so chips + bet should always add back up to 100 (no chips made or lost)
// TC-012 = R01 - R04 (legal moves), TC-013 = R05 - R13 (illegal moves)
public class RefereeTests
{
    static int passed = 0;
    static int failed = 0;
    static final int START = 100;

    public static void main(String[] args)
    {
        System.out.println("ID\tTest\tExpected\tActual\tResult");

        // TC-012: legal moves, these should happen exactly how the bot asked
        check("R01", "Legal CHECK (owes 0)",
                act(0, Action.CHECK, 0), "chips=100 bet=0 acted=true folded=false");
        check("R02", "Legal CALL 40",
                act(40, Action.CALL, 0), "chips=60 bet=40 acted=true folded=false");
        check("R03", "Legal RAISE 20 when owing 10 (puts in 30)",
                act(10, Action.RAISE, 20), "chips=70 bet=30 acted=true folded=false");
        check("R04", "FOLD",
                act(10, Action.FOLD, 0), "chips=100 bet=0 acted=false folded=true");

        // TC-013: illegal moves on purpose, doBotDecision should fix them
        check("R05", "ILLEGAL: CHECK while owing 30 -> should become CALL",
                act(30, Action.CHECK, 0), "chips=70 bet=30 acted=true folded=false");
        check("R06", "ILLEGAL: CHECK while owing 150 (can't afford) -> FOLD",
                act(150, Action.CHECK, 0), "chips=100 bet=0 acted=false folded=true");
        check("R07", "ILLEGAL: CALL with nothing owed -> CHECK",
                act(0, Action.CALL, 0), "chips=100 bet=0 acted=true folded=false");
        check("R08", "ILLEGAL: CALL 150 with only 100 chips -> FOLD",
                act(150, Action.CALL, 0), "chips=100 bet=0 acted=false folded=true");
        check("R09", "ILLEGAL: RAISE 5000 with 100 chips (owes 10) -> CALL",
                act(10, Action.RAISE, 5000), "chips=90 bet=10 acted=true folded=false");
        check("R10", "ILLEGAL: RAISE 0 (owes 0) -> CHECK",
                act(0, Action.RAISE, 0), "chips=100 bet=0 acted=true folded=false");
        check("R11", "ILLEGAL: RAISE -50 (negative raise) -> CHECK",
                act(0, Action.RAISE, -50), "chips=100 bet=0 acted=true folded=false");
        check("R12", "ILLEGAL: RAISE 500 when owing 150 with 100 chips -> FOLD",
                act(150, Action.RAISE, 500), "chips=100 bet=0 acted=false folded=true");
        // owes all 100 so it cant raise, it should just call and go all in
        check("R13", "Edge: RAISE when owing exactly all chips -> CALL (all-in)",
                act(100, Action.RAISE, 50), "chips=0 bet=100 acted=true folded=false");

        System.out.println();
        System.out.println("Passed: " + passed + " / " + (passed + failed));
    }


    // makes a new 100 chip bot, gives it one decision, runs it through doBotDecision, then gives the bot back so I can check it
    static Player act(int owed, Action action, int amount)
    {
        GameFlow game = new GameFlow(null);     // no gui in tests, this is why I needed the gui != null checks in GameFlow
        Player bot = new Player("TestBot", new Hands(new Deck()), START);
        BotDecision decision = new BotDecision(action, amount);

        runQuietly(() -> game.doBotDecision(bot, owed, decision));
        return bot;
    }

    // turns the bots chips, bet, acted and folded into one line of text so I can compare it
    static String state(Player bot)
    {
        return "chips=" + bot.getChips() + " bet=" + bot.getBetThisRound()
                + " acted=" + bot.checkIfActed() + " folded=" + bot.checkIfFolded();
    }

    static void check(String id, String description, Player bot, String expected)
    {
        String actual = state(bot);
        boolean pass = expected.equals(actual);

        if (pass) passed++;
        else failed++;

        System.out.println(id + "\t" + description + "\t" + expected + "\t" + actual + "\t" + (pass ? "PASS" : "FAIL"));
    }

    // check(), call() etc. all print stuff like "TestBot calls (40)", which messes up my test output
    // so this turns printing off, runs the code, then turns it back on
    // finally means it ALWAYS turns printing back on, even if the code crashes
    static void runQuietly(Runnable code)
    {
        PrintStream original = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try
        {
            code.run();
        }
        finally
        {
            System.setOut(original);
        }
    }
}