package Poker_Project.ui;

import Poker_Project.cards.*;

import javax.swing.*;
import java.awt.*;

// Everything to do with turning a Card into a picture
public class CardImages
{
    public static final int CARD_WIDTH = 100;
    public static final int CARD_HEIGHT = 120;
    private static final String CARD_FOLDER = "CardArt/cards/";

    // Card → file name, e.g. Ace of Spades → "card_spades_A.png"
    public static String getCardFileName(Card card)
    {
        String cardSuit = card.getSuit().name().toLowerCase();
        int cardRankInt = card.getRank().getValue();
        String cardRank = "";

        if (cardRankInt < 10)
        {
            cardRank = "0" + cardRankInt;
        }
        else if (cardRankInt == 10)
        {
            cardRank = "10";
        }

        switch (cardRankInt)
        {
            case 11: cardRank = "J"; break;
            case 12: cardRank = "Q"; break;
            case 13: cardRank = "K"; break;
            case 14: cardRank = "A"; break;
        }

        return "card_" + cardSuit + "_" + cardRank + ".png";
    }

    public static ImageIcon loadCardImage(String fileName)
    {
        ImageIcon original = new ImageIcon(CARD_FOLDER + fileName);
        Image scaled = original.getImage().getScaledInstance(CARD_WIDTH, CARD_HEIGHT, Image.SCALE_REPLICATE);
        return new ImageIcon(scaled);
    }

    public static JLabel makeCardLabel(Card card)
    {
        return new JLabel(loadCardImage(getCardFileName(card)));
    }

    public static JLabel makeCardBackLabel()
    {
        return new JLabel(loadCardImage("card_back.png"));
    }
}