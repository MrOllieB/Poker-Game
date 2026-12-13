package Poker_Project.ui;

import Poker_Project.cards.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.HashMap;

public class PokerGUI
{
    private static final Color TABLE_GREEN = new Color(20, 100, 50);
    private static final Color DARK_GREEN = new Color(10, 70, 35);

    private JFrame frame;

    // ---------- bots (top) ----------
    private JPanel botsPanel;
    // one entry per bot, in the same order: index 0 = Bot1, index 1 = Bot2 ...
    private HashMap<String, JLabel> botChipsLabels = new HashMap<>();
    private HashMap<String, JLabel> botActionLabels = new HashMap<>();
    private HashMap<String, JPanel> botCardPanels = new HashMap<>();

    // ---------- table (middle) ----------
    private JLabel potLabel;
    private JPanel communityPanel;

    // ---------- user (bottom) ----------
    private JPanel userCardsPanel;
    private JLabel userChipsLabel;

    private JButton checkCallButton;
    private JButton betRaiseButton;
    private JButton foldButton;
    private JPanel betPanel;
    private JLabel amountLabel;

    private int betAmount = 10;
    private int betMin = 10;
    private int betMax = 0;
    private int currentOwed = 0;

    // ---------- log (right) ----------
    private JTextArea logArea;

    // ---------- the mailbox: buttons put choices in, GameFlow takes them out ----------
    private BlockingQueue<String> actionQueue = new LinkedBlockingQueue<>();


    public PokerGUI()
    {
        // build the window ON Swing's thread, and wait until it's finished building
        try
        {
            SwingUtilities.invokeAndWait(this::buildWindow);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }


    // =====================================================================
    //  BUILDING THE WINDOW (runs once)
    // =====================================================================

    private void buildWindow()
    {
        frame = new JFrame("Texas Hold'em");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 900);

        // ---------- TOP: bots ----------
        botsPanel = new JPanel();
        botsPanel.setBackground(DARK_GREEN);
        frame.add(botsPanel, BorderLayout.NORTH);

        // ---------- MIDDLE: pot + community cards ----------
        potLabel = whiteLabel("Pot: 0", 26);
        potLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        communityPanel = new JPanel();
        communityPanel.setOpaque(false);    // see-through, so the green shows behind it

        JPanel middleStack = new JPanel();
        middleStack.setLayout(new BoxLayout(middleStack, BoxLayout.Y_AXIS));   // stack top-to-bottom
        middleStack.setOpaque(false);
        middleStack.add(potLabel);
        middleStack.add(communityPanel);

        JPanel centrePanel = new JPanel(new GridBagLayout());   // GridBagLayout with no settings = centres what's inside
        centrePanel.setBackground(TABLE_GREEN);
        centrePanel.add(middleStack);
        frame.add(centrePanel, BorderLayout.CENTER);

        // ---------- BOTTOM: your cards, chips and buttons ----------
        userCardsPanel = new JPanel();
        userCardsPanel.setOpaque(false);

        userChipsLabel = whiteLabel("Your chips: 0", 18);
        userChipsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(DARK_GREEN);
        userPanel.add(userCardsPanel);
        userPanel.add(userChipsLabel);
        userPanel.add(buildButtonPanel());
        frame.add(userPanel, BorderLayout.SOUTH);

        // ---------- RIGHT: game log ----------
        logArea = new JTextArea(20, 28);
        logArea.setEditable(false);     // the player can read it but not type in it
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        logArea.setBackground(new Color(5, 50, 25));            // darker green than the table
        logArea.setForeground(Color.RED);                       // text colour
        logArea.setFont(logArea.getFont().deriveFont(18f));     // bigger text (18pt)
        logArea.setMargin(new Insets(8, 8, 8, 8));              // padding so text isn't against the edge

        frame.add(new JScrollPane(logArea), BorderLayout.EAST);     // JScrollPane adds scroll bars

        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
    }


    // The action buttons + the hidden bet picker (your test-window code, now using fields)
    private JPanel buildButtonPanel()
    {
        checkCallButton = new JButton("Check");
        betRaiseButton = new JButton("Bet");
        foldButton = new JButton("Fold");

        // one button does both jobs: says "Check" when nothing is owed, "Call 30" when something is
        checkCallButton.addActionListener(e ->
        {
            if (currentOwed == 0)
            {
                sendAction("CHECK");
            }
            else
            {
                sendAction("CALL");
            }
        });
        betRaiseButton.addActionListener(e -> betPanel.setVisible(!betPanel.isVisible()));
        foldButton.addActionListener(e -> sendAction("FOLD"));

        // ---- bet picker ----
        amountLabel = new JLabel(String.valueOf(betAmount));
        JButton downBig = new JButton("<<");
        JButton down = new JButton("<");
        JButton up = new JButton(">");
        JButton upBig = new JButton(">>");
        JButton confirmButton = new JButton("Confirm");

        downBig.addActionListener(e -> changeBet(-100));
        down.addActionListener(e -> changeBet(-10));
        up.addActionListener(e -> changeBet(10));
        upBig.addActionListener(e -> changeBet(100));
        confirmButton.addActionListener(e -> sendAction("RAISE " + betAmount));

        betPanel = new JPanel();
        betPanel.add(downBig);
        betPanel.add(down);
        betPanel.add(amountLabel);
        betPanel.add(up);
        betPanel.add(upBig);
        betPanel.add(confirmButton);
        betPanel.setVisible(false);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(checkCallButton);
        buttonPanel.add(betRaiseButton);
        buttonPanel.add(foldButton);
        buttonPanel.add(betPanel);

        setButtonsEnabled(false);   // nothing clickable until it's your turn
        return buttonPanel;
    }


    // =====================================================================
    //  BUTTON HELPERS (run on Swing's thread, because buttons call them)
    // =====================================================================

    // the same Math.min / Math.max idea as your test window, but the limits change every turn
    private void changeBet(int change)
    {
        betAmount = Math.max(betMin, Math.min(betAmount + change, betMax));
        amountLabel.setText(String.valueOf(betAmount));
    }

    // puts the player's choice in the mailbox, then locks the buttons until their next turn
    private void sendAction(String action)
    {
        actionQueue.offer(action);
        betPanel.setVisible(false);
        setButtonsEnabled(false);
    }

    private void setButtonsEnabled(boolean enabled)
    {
        checkCallButton.setEnabled(enabled);
        betRaiseButton.setEnabled(enabled);
        foldButton.setEnabled(enabled);
    }

    private JLabel whiteLabel(String text, int fontSize)
    {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(label.getFont().deriveFont((float) fontSize));
        return label;
    }


    // =====================================================================
    //  PUBLIC METHODS – GameFlow will call these (from the game's background thread)
    //  Each one hands its work to Swing's thread with invokeLater
    // =====================================================================

    // Creates one box per bot. Call once at the start.
    public void setupBots(List<String> botNames)
    {
        SwingUtilities.invokeLater(() ->
        {
            for (String name : botNames)
            {
                JPanel box = new JPanel();
                box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
                box.setBackground(TABLE_GREEN);
                box.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));

                JLabel nameLabel = whiteLabel(name, 16);
                JLabel chipsLabel = whiteLabel("Chips: 0", 14);
                JLabel actionLabel = whiteLabel(" ", 14);
                JPanel cardPanel = new JPanel();
                cardPanel.setOpaque(false);

                box.add(nameLabel);
                box.add(chipsLabel);
                box.add(cardPanel);
                box.add(actionLabel);

                botsPanel.add(box);
                botChipsLabels.put(name, chipsLabel);
                botActionLabels.put(name, actionLabel);
                botCardPanels.put(name, cardPanel);
            }
            botsPanel.revalidate();     // tell Swing the layout has changed
            botsPanel.repaint();
        });
    }

    // Updates one bot's chips and what it last did, e.g. updateBot(0, 950, "calls 30")
    public void updateBot(String botName, int chips, String lastAction)
    {
        SwingUtilities.invokeLater(() ->
        {
            botChipsLabels.get(botName).setText("Chips: " + chips);
            botActionLabels.get(botName).setText(lastAction);
        });
    }

    // Shows a bot's cards: faceUp = false during the hand, true at the showdown
    // An empty list = no cards (e.g. after folding)
    public void setBotCards(String botName, List<Card> cards, boolean faceUp)
    {
        List<Card> copy = new ArrayList<>(cards);   // copy, so GameFlow changing its list can't affect us mid-draw
        SwingUtilities.invokeLater(() ->
        {
            JPanel panel = botCardPanels.get(botName);
            panel.removeAll();
            for (Card card : copy)
            {
                if (faceUp)
                {
                    panel.add(CardImages.makeCardLabel(card));
                }
                else
                {
                    panel.add(CardImages.makeCardBackLabel());
                }
            }
            panel.revalidate();
            panel.repaint();
        });
    }

    public void updateCommunityCards(List<Card> cards)
    {
        List<Card> copy = new ArrayList<>(cards);
        SwingUtilities.invokeLater(() ->
        {
            communityPanel.removeAll();
            for (Card card : copy)
            {
                communityPanel.add(CardImages.makeCardLabel(card));
            }
            communityPanel.revalidate();
            communityPanel.repaint();
        });
    }

    public void updatePot(int pot)
    {
        SwingUtilities.invokeLater(() -> potLabel.setText("Pot: " + pot));
    }

    public void updateUser(List<Card> cards, int chips)
    {
        List<Card> copy = new ArrayList<>(cards);
        SwingUtilities.invokeLater(() ->
        {
            userCardsPanel.removeAll();
            for (Card card : copy)
            {
                userCardsPanel.add(CardImages.makeCardLabel(card));
            }
            userChipsLabel.setText("Your chips: " + chips);
            userCardsPanel.revalidate();
            userCardsPanel.repaint();
        });
    }

    // Adds a line to the game log (this replaces System.out.println)
    public void log(String message)
    {
        SwingUtilities.invokeLater(() ->
        {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());    // auto-scroll to the bottom
        });
    }

    // Turns the buttons on for the user's turn, with the right labels and limits
    // (this replaces the validChoices logic in DecisionTime)
    public void enableActions(int owed, int chips)
    {
        SwingUtilities.invokeLater(() ->
        {
            currentOwed = owed;
            betMax = chips - owed;
            betMin = Math.min(10, betMax);
            betAmount = betMin;
            amountLabel.setText(String.valueOf(betAmount));

            foldButton.setEnabled(true);

            if (owed == 0)
            {
                checkCallButton.setText("Check");
                checkCallButton.setEnabled(true);
            }
            else if (owed <= chips)
            {
                checkCallButton.setText("Call " + owed);
                checkCallButton.setEnabled(true);
            }
            else
            {
                checkCallButton.setText("Call " + owed);
                checkCallButton.setEnabled(false);      // can't afford it
            }

            if (owed == 0)
            {
                betRaiseButton.setText("Bet");
            }
            else
            {
                betRaiseButton.setText("Raise");
            }
            betRaiseButton.setEnabled(betMax > 0);      // only if there's something left to raise with
        });
    }

    // GameFlow calls this and WAITS here until the user clicks something
    // Returns "CHECK", "CALL", "FOLD", or "RAISE 50"
    public String waitForAction()
    {
        try
        {
            return actionQueue.take();      // take() pauses this thread until something is in the mailbox
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            return "FOLD";
        }
    }


    // =====================================================================
    //  TEST WITH FAKE DATA – run: java PokerGUI.java
    // =====================================================================
    public static void main(String[] args)
    {
        PokerGUI gui = new PokerGUI();

        gui.setupBots(List.of("Bot1", "Bot2", "Bot3"));
        gui.updateBot("Bot1", 950, "calls 30");
        gui.updateBot("Bot2", 1020, "raises 30");
        gui.updateBot("Bot3", 990, "folds");

        List<Card> fakeBotCards = List.of(new Card(Rank.Two, Suit.Clubs), new Card(Rank.Three, Suit.Clubs));
        gui.setBotCards("Bot1", fakeBotCards, false);    // face down
        gui.setBotCards("Bot2", fakeBotCards, true);     // face up (like a showdown)
        gui.setBotCards("Bot3", List.of(), false);       // folded – no cards

        gui.updatePot(150);
        gui.updateCommunityCards(List.of(
            new Card(Rank.Ace, Suit.Spades),
            new Card(Rank.Ten, Suit.Hearts),
            new Card(Rank.King, Suit.Diamonds)));

        gui.updateUser(List.of(new Card(Rank.Queen, Suit.Hearts), new Card(Rank.Jack, Suit.Hearts)), 870);
        gui.log("Welcome to Texas Hold'em!");

        // pretend it's your turn and you owe 30
        gui.enableActions(30, 870);
        String choice = gui.waitForAction();        // the main thread waits here until you click
        gui.log("You chose: " + choice);
    }


    // Shows a pop-up question with buttons, waits for a click, returns the index of the button clicked
    // e.g. askChoice("Difficulty?", new String[] {"Easy", "Medium", "Insane"}) → 0, 1 or 2
    public int askChoice(String question, String[] options)
    {
        int[] result = {-1};
        while (result[0] == -1)     // -1 means the pop-up was closed without choosing, so ask again
        {
            try
            {
                SwingUtilities.invokeAndWait(() ->
                    result[0] = JOptionPane.showOptionDialog(frame, question, "Texas Hold'em",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                            null, options, options[0]));
            }
            catch (Exception e)
            {
                throw new RuntimeException(e);
            }
        }
        return result[0];
    }



    // After the hand is over and someone has won, this method prints out the winners full hand + table cards, with HandRank name
    public void showWinner(String headline, List<Card> cards)
    {
        List<Card> copy = new ArrayList<>(cards);   // copy, same reason as setBotCards

        try
        {
            SwingUtilities.invokeAndWait(() ->
            {
                // the headline text, e.g. "Bot3 wins with a Flush!"
                JLabel text = new JLabel(headline);
                text.setFont(text.getFont().deriveFont(22f));
                text.setAlignmentX(Component.CENTER_ALIGNMENT);

                // a row of card images underneath it
                JPanel cardRow = new JPanel();
                for (Card card : copy)
                {
                    cardRow.add(CardImages.makeCardLabel(card));
                }

                // stack the text above the cards
                JPanel content = new JPanel();
                content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
                content.add(text);
                content.add(cardRow);

                // a pop-up can show a whole panel, not just text
                JOptionPane.showMessageDialog(frame, content, "Hand Over", JOptionPane.PLAIN_MESSAGE);
            });
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

}