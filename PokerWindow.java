package Poker_Project;

import javax.swing.*;
import java.awt.*;

public class PokerWindow
{
    // ---------- card image settings (fields: outside every method, inside the class) ----------
    private static final int CARD_WIDTH = 100;
    private static final int CARD_HEIGHT = 120;
    private static final String CARD_FOLDER = "CardArt/cards/";


    public static void main(String[] args)
    {
        // quick tests – print to the terminal
        System.out.println(getCardFileName(new Card(Rank.Ace, Suit.Spades)));
        System.out.println(getCardFileName(new Card(Rank.Seven, Suit.Hearts)));
        System.out.println(getCardFileName(new Card(Rank.Ten, Suit.Clubs)));

        // Swing must be set up on its own special thread (the Event Dispatch Thread)
        SwingUtilities.invokeLater(() ->
        {
            final int MIN_BET = 10;
            final int MAX_BET = 990;    // in the real game this will be: chips - owed

            JFrame frame = new JFrame("Texas Hold'em");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);

            // ---------- top text ----------
            JLabel label = new JLabel("Pot: 0", SwingConstants.CENTER);
            frame.add(label, BorderLayout.NORTH);

            // ---------- cards in the middle ----------
            JPanel tablePanel = new JPanel();
            tablePanel.add(makeCardLabel(new Card(Rank.Ace, Suit.Spades)));
            tablePanel.add(makeCardLabel(new Card(Rank.Ten, Suit.Hearts)));
            tablePanel.add(makeCardLabel(new Card(Rank.King, Suit.Diamonds)));
            tablePanel.add(makeCardBackLabel());
            frame.add(tablePanel, BorderLayout.CENTER);


            // ---------- bet amount picker (hidden until Bet is clicked) ----------
            int[] betAmount = {MIN_BET};
            JLabel amountLabel = new JLabel(String.valueOf(MIN_BET));

            JButton downBig = new JButton("<<");
            JButton down = new JButton("<");
            JButton up = new JButton(">");
            JButton upBig = new JButton(">>");
            JButton confirmButton = new JButton("Confirm");

            downBig.addActionListener(e ->
            {
                betAmount[0] = Math.max(betAmount[0] - 100, MIN_BET);
                amountLabel.setText(String.valueOf(betAmount[0]));
            });
            down.addActionListener(e ->
            {
                betAmount[0] = Math.max(betAmount[0] - 10, MIN_BET);
                amountLabel.setText(String.valueOf(betAmount[0]));
            });
            up.addActionListener(e ->
            {
                betAmount[0] = Math.min(betAmount[0] + 10, MAX_BET);
                amountLabel.setText(String.valueOf(betAmount[0]));
            });
            upBig.addActionListener(e ->
            {
                betAmount[0] = Math.min(betAmount[0] + 100, MAX_BET);
                amountLabel.setText(String.valueOf(betAmount[0]));
            });

            JPanel betPanel = new JPanel();
            betPanel.add(downBig);
            betPanel.add(down);
            betPanel.add(amountLabel);
            betPanel.add(up);
            betPanel.add(upBig);
            betPanel.add(confirmButton);
            betPanel.setVisible(false);


            // ---------- action buttons ----------
            JButton checkButton = new JButton("Check");
            JButton betButton = new JButton("Bet");
            JButton foldButton = new JButton("Fold");

            checkButton.addActionListener(e ->
            {
                label.setText("You clicked Check!");
                betPanel.setVisible(false);
            });
            betButton.addActionListener(e ->
            {
                betPanel.setVisible(!betPanel.isVisible());
            });
            foldButton.addActionListener(e ->
            {
                label.setText("You clicked Fold!");
                betPanel.setVisible(false);
            });
            confirmButton.addActionListener(e ->
            {
                label.setText("You bet " + betAmount[0] + "!");
                betPanel.setVisible(false);
            });


            // ---------- bottom row ----------
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(checkButton);
            buttonPanel.add(betButton);
            buttonPanel.add(foldButton);
            buttonPanel.add(betPanel);
            frame.add(buttonPanel, BorderLayout.SOUTH);

            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);   // fullscreen
            frame.setVisible(true);     // always last
        });
    }


    // ---------- helper methods (beside main, not inside it) ----------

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
            case 11:
                cardRank = "J";
                break;
            case 12:
                cardRank = "Q";
                break;
            case 13:
                cardRank = "K";
                break;
            case 14:
                cardRank = "A";
                break;
        }

        return "card_" + cardSuit + "_" + cardRank + ".png";
    }

    // Loads a card image from disk and scales it to card size
    public static ImageIcon loadCardImage(String fileName)
    {
        ImageIcon original = new ImageIcon(CARD_FOLDER + fileName);
        Image scaled = original.getImage().getScaledInstance(CARD_WIDTH, CARD_HEIGHT, Image.SCALE_REPLICATE);
        return new ImageIcon(scaled);
    }

    // Card → something you can put on screen
    public static JLabel makeCardLabel(Card card)
    {
        return new JLabel(loadCardImage(getCardFileName(card)));
    }

    // The face-down card
    public static JLabel makeCardBackLabel()
    {
        return new JLabel(loadCardImage("card_back.png"));
    }
}