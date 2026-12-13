package Poker_Project.evaluation;

import java.util.ArrayList;

public class HandResult
{   
    // These values will be private so that they cant be changed from outside - but this means they need getters to print out the values
    private ArrayList<Integer> tieBreakValues;
    private HandRank handRank;
    

    HandResult(HandRank handRank, ArrayList<Integer> tieBreakValues)
    {
        this.handRank = handRank;
        this.tieBreakValues = tieBreakValues;
    }




    // Getters

    public HandRank getHandRank()
    {
        return this.handRank;
    }

    public ArrayList<Integer> getTieBreakValues()
    {
        return this.tieBreakValues;
    }

}
