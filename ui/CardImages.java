package Poker_Project.ui;

import Poker_Project.cards.*;

import javax.swing.*;
import java.awt.*;

// This class turns a Card object into an actual picture I can put on the screen
// everything to do with the card images lives in here, so the rest of the GUI just asks for a card and gets a picture back
public class CardImages
{
    // how big every card gets drawn on screen (in pixels)
    public static final int CARD_WIDTH = 100;
    public static final int CARD_HEIGHT = 120;

    // where all the card pngs are kept
    private static final String CARD_FOLDER = "CardArt/cards/";

    // works out the file name for a card, e.g. Ace of Spades -> "card_spades_A.png"
    // the files are all named card_suit_rank.png so I just need to build that string
    public static String getCardFileName(Card card)
    {
        String cardSuit = card.getSuit().name().toLowerCase();  // .name() gives me "Spades", then lowercase so it matches the file ("spades")
        int cardRankInt = card.getRank().getValue();            // 2 - 14
        String cardRank = "";

        // number cards in the files have 2 digits, so 2 needs to be "02"
        if (cardRankInt < 10)
        {
            cardRank = "0" + cardRankInt;
        }
        else if (cardRankInt == 10)
        {
            cardRank = "10";    // 10 is already 2 digits so no 0 needed
        }

        // picture cards and the ace use a letter instead of a number in the file name
        switch (cardRankInt)
        {
            case 11: cardRank = "J"; break;
            case 12: cardRank = "Q"; break;
            case 13: cardRank = "K"; break;
            case 14: cardRank = "A"; break;
        }

        return "card_" + cardSuit + "_" + cardRank + ".png";
    }

    // loads the card picture from the folder and resizes it to my card size
    // SCALE_REPLICATE keeps the pixel art sharp, the smooth one made them go blurry
    public static ImageIcon loadCardImage(String fileName)
    {
        ImageIcon original = new ImageIcon(CARD_FOLDER + fileName);
        Image scaled = original.getImage().getScaledInstance(CARD_WIDTH, CARD_HEIGHT, Image.SCALE_REPLICATE);
        return new ImageIcon(scaled);
    }

    // gives back a JLabel showing the card, a JLabel can hold a picture instead of text
    // this is what the rest of the GUI calls whenever it wants to show a card face up
    public static JLabel makeCardLabel(Card card)
    {
        return new JLabel(loadCardImage(getCardFileName(card)));
    }

    // same thing but shows the back of the card (face down), used for the bots cards
    public static JLabel makeCardBackLabel()
    {
        return new JLabel(loadCardImage("card_back.png"));
    }
}