package Poker_Project.tests;

import Poker_Project.cards.*;
import Poker_Project.game.*;

// This file tests the chip rules inside Player
// some tests are normal use, and some are me trying to break it on purpose (the BREAK ones)
// TC-007 = normal chip changes, TC-008 = trying to break it, TC-009 = fold / acted flags
public class PlayerTests
{
    static int passed = 0;
    static int failed = 0;
    static Deck deck = new Deck();

    public static void main(String[] args)
    {
        System.out.println("ID\tTest\tExpected\tActual\tResult");

        // removeChips
        // every test gets a fresh() player with 100 chips, so one test cant mess up the next one
        Player p = fresh();
        boolean ok = p.removeChips(30);
        check("P01", "Remove 30 of 100 chips", "true, chips=70", ok + ", chips=" + p.getChips());

        p = fresh();
        ok = p.removeChips(100);
        check("P02", "Remove exactly all chips (all-in)", "true, chips=0", ok + ", chips=" + p.getChips());

        p = fresh();
        ok = p.removeChips(101);
        check("P03", "BREAK: remove more chips than the player has", "false, chips=100", ok + ", chips=" + p.getChips());

        p = fresh();
        ok = p.removeChips(0);
        check("P04", "BREAK: remove 0 chips", "false, chips=100", ok + ", chips=" + p.getChips());

        // this is the sneaky one, 100 - (-50) would actually give them 150 chips if it wasnt blocked
        p = fresh();
        ok = p.removeChips(-50);
        check("P05", "BREAK: remove a negative amount (would secretly ADD chips)", "false, chips=100", ok + ", chips=" + p.getChips());

        // addChips
        p = fresh();
        p.addChips(50);
        check("P06", "Add 50 chips", "chips=150", "chips=" + p.getChips());

        p = fresh();
        p.addChips(-50);
        check("P07", "BREAK: add a negative amount (would secretly REMOVE chips)", "chips=100", "chips=" + p.getChips());

        p = fresh();
        p.addChips(0);
        check("P08", "Add 0 chips", "chips=100", "chips=" + p.getChips());

        // putInChips (betting), chips should go down and betThisRound should go up by the same amount
        p = fresh();
        ok = p.putInChips(40);
        check("P09", "Bet 40: chips go down, bet this round goes up", "true, chips=60, bet=40",
                ok + ", chips=" + p.getChips() + ", bet=" + p.getBetThisRound());

        // 2 bets in the same round should add together
        p = fresh();
        p.putInChips(20);
        p.putInChips(30);
        check("P10", "Two bets in one round add together (20 + 30)", "chips=50, bet=50",
                "chips=" + p.getChips() + ", bet=" + p.getBetThisRound());

        p = fresh();
        ok = p.putInChips(500);
        check("P11", "BREAK: bet more than the player has", "false, chips=100, bet=0",
                ok + ", chips=" + p.getChips() + ", bet=" + p.getBetThisRound());

        p = fresh();
        ok = p.putInChips(-10);
        check("P12", "BREAK: bet a negative amount", "false, chips=100, bet=0",
                ok + ", chips=" + p.getChips() + ", bet=" + p.getBetThisRound());

        // new betting round, the bet resets to 0 but the chips they spent are still gone
        p = fresh();
        p.putInChips(40);
        p.resetBetThisRound();
        check("P13", "New betting round: bet resets, chips stay spent", "chips=60, bet=0",
                "chips=" + p.getChips() + ", bet=" + p.getBetThisRound());

        // TC-009: fold and acted flags
        // save what it was after folding, then reset it and check again
        p = fresh();
        p.playerFolded();
        boolean afterFold = p.checkIfFolded();
        p.resetFoldStatus();
        check("P14", "Fold, then new hand resets fold status", "folded=true, then=false",
                "folded=" + afterFold + ", then=" + p.checkIfFolded());

        p = fresh();
        p.markActed();
        boolean afterAct = p.checkIfActed();
        p.resetHasActed();
        check("P15", "Mark acted, then reset (e.g. after someone raises)", "acted=true, then=false",
                "acted=" + afterAct + ", then=" + p.checkIfActed());

        System.out.println();
        System.out.println("Passed: " + passed + " / " + (passed + failed));
    }


    // makes a brand new player with 100 chips so every test starts off the same
    static Player fresh()
    {
        return new Player("TestPlayer", new Hands(deck), 100);
    }

    // compares what I expected with what actually happened (both written as text so one method works for everything)
    static void check(String id, String description, String expected, String actual)
    {
        boolean pass = expected.equals(actual);

        if (pass) passed++;
        else failed++;

        System.out.println(id + "\t" + description + "\t" + expected + "\t" + actual + "\t" + (pass ? "PASS" : "FAIL"));
    }
}