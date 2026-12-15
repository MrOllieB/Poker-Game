package Poker_Project.ui;

import Poker_Project.cards.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.HashMap;

// This class is the game window (the screen)
// it doesnt make any poker decisions itself, GameFlow tells it what to show, and it sends the users button clicks back to GameFlow
public class PokerGUI
{
    // the 2 greens I use for the table
    private static final Color TABLE_GREEN = new Color(20, 100, 50);
    private static final Color DARK_GREEN = new Color(10, 70, 35);

    private JFrame frame;   // the actual window

    // the bots go along the top of the screen
    private JPanel botsPanel;
    // each bot has its own chips label, action label and card area
    // I store them in HashMaps using the bots name as the key, so I can find the right box with e.g. botChipsLabels.get("Bot2")
    private HashMap<String, JLabel> botChipsLabels = new HashMap<>();
    private HashMap<String, JLabel> botActionLabels = new HashMap<>();
    private HashMap<String, JPanel> botCardPanels = new HashMap<>();

    // the middle of the table, the pot and the table cards
    private JLabel potLabel;
    private JPanel communityPanel;

    // the bottom of the screen, the users cards, chips and buttons
    private JPanel userCardsPanel;
    private JLabel userChipsLabel;

    private JButton checkCallButton;
    private JButton betRaiseButton;
    private JButton foldButton;
    private JPanel betPanel;        // the hidden bit with the << < amount > >> buttons
    private JLabel amountLabel;

    // numbers for the bet picker, these change every turn depending on how many chips the user has
    private int betAmount = 10;
    private int betMin = 10;
    private int betMax = 0;
    private int currentOwed = 0;

    // the game log down the right hand side
    private JTextArea logArea;

    // this is the "mailbox", when the user clicks a button the choice gets put in here,
    // and GameFlow waits until something lands in it, then takes it out and carries on
    private BlockingQueue<String> actionQueue = new LinkedBlockingQueue<>();


    public PokerGUI()
    {
        // the window has to be built on Swing's own thread
        // invokeAndWait means build it on that thread, and wait until it's finished before carrying on
        try
        {
            SwingUtilities.invokeAndWait(this::buildWindow);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }


    // builds the whole window once at the start, the table layout, log, buttons etc
    private void buildWindow()
    {
        frame = new JFrame("Texas Hold'em");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // closing the window ends the program
        frame.setSize(1400, 900);

        // top of the screen, where the bot boxes go (they get added later in setupBots)
        botsPanel = new JPanel();
        botsPanel.setBackground(DARK_GREEN);
        frame.add(botsPanel, BorderLayout.NORTH);

        // middle of the screen, the pot text with the table cards underneath it
        potLabel = whiteLabel("Pot: 0", 26);
        potLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        communityPanel = new JPanel();
        communityPanel.setOpaque(false);    // see through, so the green table shows behind the cards

        // stacks the pot text on top of the cards (Y_AXIS = top to bottom)
        JPanel middleStack = new JPanel();
        middleStack.setLayout(new BoxLayout(middleStack, BoxLayout.Y_AXIS));
        middleStack.setOpaque(false);
        middleStack.add(potLabel);
        middleStack.add(communityPanel);

        // GridBagLayout with no settings just puts whatever's inside it in the middle
        JPanel centrePanel = new JPanel(new GridBagLayout());
        centrePanel.setBackground(TABLE_GREEN);
        centrePanel.add(middleStack);
        frame.add(centrePanel, BorderLayout.CENTER);

        // bottom of the screen, my cards, my chips, then the buttons underneath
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

        // right side, the game log (this replaced all the printing in the terminal)
        logArea = new JTextArea(20, 28);
        logArea.setEditable(false);     // you can read it but not type in it
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        logArea.setBackground(new Color(5, 50, 25));            // a darker green than the table
        logArea.setForeground(Color.RED);                       // text colour
        logArea.setFont(logArea.getFont().deriveFont(18f));     // bigger text, the f is because deriveFont needs a float
        logArea.setMargin(new Insets(8, 8, 8, 8));              // little gap so the text isnt touching the edges

        frame.add(new JScrollPane(logArea), BorderLayout.EAST);     // JScrollPane gives it a scroll bar when it fills up

        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);  // full screen
        frame.setVisible(true);                         // always last, build everything first then show it
    }


    // makes the action buttons and the hidden bet picker (this started off as my test window code)
    private JPanel buildButtonPanel()
    {
        checkCallButton = new JButton("Check");
        betRaiseButton = new JButton("Bet");
        foldButton = new JButton("Fold");

        // this one button does 2 jobs, it says "Check" if nothing is owed and "Call 30" (or whatever) if something is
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
        betRaiseButton.addActionListener(e -> betPanel.setVisible(!betPanel.isVisible()));     // opens / closes the bet picker
        foldButton.addActionListener(e -> sendAction("FOLD"));

        // the bet picker, << and >> jump by 100, < and > go up or down by 10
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
        confirmButton.addActionListener(e -> sendAction("RAISE " + betAmount));    // sends e.g. "RAISE 50", GameFlow splits the number back out

        // all the picker bits go in their own panel so I can show / hide them all at once
        betPanel = new JPanel();
        betPanel.add(downBig);
        betPanel.add(down);
        betPanel.add(amountLabel);
        betPanel.add(up);
        betPanel.add(upBig);
        betPanel.add(confirmButton);
        betPanel.setVisible(false);     // hidden until Bet is clicked

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(checkCallButton);
        buttonPanel.add(betRaiseButton);
        buttonPanel.add(foldButton);
        buttonPanel.add(betPanel);      // a panel inside a panel

        setButtonsEnabled(false);   // nothing can be clicked until it's the users turn
        return buttonPanel;
    }


    // these next few are small helpers that the buttons use

    // changes the bet amount but keeps it between the min and max
    // Math.min stops it going over the max, Math.max stops it going under the min
    private void changeBet(int change)
    {
        betAmount = Math.max(betMin, Math.min(betAmount + change, betMax));
        amountLabel.setText(String.valueOf(betAmount));
    }

    // puts the users choice in the mailbox for GameFlow, then greys out the buttons until their next turn
    private void sendAction(String action)
    {
        actionQueue.offer(action);
        betPanel.setVisible(false);
        setButtonsEnabled(false);
    }

    // turns all 3 buttons on or off at once
    private void setButtonsEnabled(boolean enabled)
    {
        checkCallButton.setEnabled(enabled);
        betRaiseButton.setEnabled(enabled);
        foldButton.setEnabled(enabled);
    }

    // quick way to make white text at whatever size I want, so I dont repeat the same 3 lines everywhere
    private JLabel whiteLabel(String text, int fontSize)
    {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(label.getFont().deriveFont((float) fontSize));
        return label;
    }


    // everything below here is what GameFlow calls to update the screen
    // GameFlow runs on a different thread to the window, so each one uses invokeLater to hand the job over to Swing's thread
    // (only Swing's thread is allowed to change things on the screen)

    // makes a box for each bot at the top of the screen, only gets called once at the start
    public void setupBots(List<String> botNames)
    {
        SwingUtilities.invokeLater(() ->
        {
            for (String name : botNames)
            {
                // the box for one bot: name, chips, cards, then what it last did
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

                // save the parts I'll need to change later, using the bots name so I can find them again
                botChipsLabels.put(name, chipsLabel);
                botActionLabels.put(name, actionLabel);
                botCardPanels.put(name, cardPanel);
            }
            botsPanel.revalidate();     // tells Swing the layout has changed
            botsPanel.repaint();        // and to redraw it
        });
    }

    // updates a bots chips and what it last did, e.g. updateBot("Bot1", 950, "Calls")
    public void updateBot(String botName, int chips, String lastAction)
    {
        SwingUtilities.invokeLater(() ->
        {
            botChipsLabels.get(botName).setText("Chips: " + chips);
            botActionLabels.get(botName).setText(lastAction);
        });
    }

    // shows a bots cards, faceUp = false during the hand (card backs), true at the showdown
    // if the list is empty (List.of()) nothing gets drawn, thats how folded bots lose their cards
    public void setBotCards(String botName, List<Card> cards, boolean faceUp)
    {
        List<Card> copy = new ArrayList<>(cards);   // copy the list so if GameFlow changes its list while this is drawing it doesnt mess up
        SwingUtilities.invokeLater(() ->
        {
            JPanel panel = botCardPanels.get(botName);
            panel.removeAll();      // clear the old cards first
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

    // shows the table cards in the middle (0, 3, 4 or 5 of them)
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

    // shows my 2 cards and how many chips I've got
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

    // adds a line to the game log on the right (this is what replaced System.out.println)
    public void log(String message)
    {
        SwingUtilities.invokeLater(() ->
        {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());    // scrolls down to the newest line
        });
    }

    // turns the buttons on for the users turn, with the right text and bet limits
    // this replaced the validChoices list I had in DecisionTime, same 3 situations but using buttons instead
    public void enableActions(int owed, int chips)
    {
        SwingUtilities.invokeLater(() ->
        {
            currentOwed = owed;
            betMax = chips - owed;          // most they can raise by is whatever's left after calling
            betMin = Math.min(10, betMax);
            betAmount = betMin;
            amountLabel.setText(String.valueOf(betAmount));

            foldButton.setEnabled(true);    // you can always fold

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
                checkCallButton.setEnabled(false);      // greyed out because they cant afford it
            }

            if (owed == 0)
            {
                betRaiseButton.setText("Bet");
            }
            else
            {
                betRaiseButton.setText("Raise");
            }
            betRaiseButton.setEnabled(betMax > 0);      // only if they've got chips left over to raise with
        });
    }

    // GameFlow calls this and waits here until the user clicks something
    // it gives back "CHECK", "CALL", "FOLD", or "RAISE 50" (or whatever amount)
    public String waitForAction()
    {
        try
        {
            return actionQueue.take();      // take() pauses until something is put in the mailbox
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            return "FOLD";
        }
    }


    // this main is just for testing the window with fake data, run it with: java PokerGUI.java
    // the real game starts from Poker.java
    public static void main(String[] args)
    {
        PokerGUI gui = new PokerGUI();

        gui.setupBots(List.of("Bot1", "Bot2", "Bot3"));
        gui.updateBot("Bot1", 950, "calls 30");
        gui.updateBot("Bot2", 1020, "raises 30");
        gui.updateBot("Bot3", 990, "folds");

        List<Card> fakeBotCards = List.of(new Card(Rank.Two, Suit.Clubs), new Card(Rank.Three, Suit.Clubs));
        gui.setBotCards("Bot1", fakeBotCards, false);    // face down
        gui.setBotCards("Bot2", fakeBotCards, true);     // face up, like at the showdown
        gui.setBotCards("Bot3", List.of(), false);       // folded so no cards

        gui.updatePot(150);
        gui.updateCommunityCards(List.of(
            new Card(Rank.Ace, Suit.Spades),
            new Card(Rank.Ten, Suit.Hearts),
            new Card(Rank.King, Suit.Diamonds)));

        gui.updateUser(List.of(new Card(Rank.Queen, Suit.Hearts), new Card(Rank.Jack, Suit.Hearts)), 870);
        gui.log("Welcome to Texas Hold'em!");

        // pretend it's my turn and I owe 30
        gui.enableActions(30, 870);
        String choice = gui.waitForAction();        // waits here until I click a button
        gui.log("You chose: " + choice);
    }


    // shows a pop up with a question and some buttons, waits for a click, then gives back which button was clicked (0, 1, 2...)
    // e.g. askChoice("Difficulty?", new String[] {"Easy", "Medium", "Insane"}) gives back 0, 1 or 2
    public int askChoice(String question, String[] options)
    {
        int[] result = {-1};    // array so the lambda below is allowed to change it
        while (result[0] == -1)     // -1 means they closed the pop up without picking, so ask again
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


    // after the hand is over this shows a pop up with the winners full hand (their 2 cards + the 5 table cards) and the HandRank name
    // the game waits until OK is clicked before starting the next hand
    public void showWinner(String headline, List<Card> cards)
    {
        List<Card> copy = new ArrayList<>(cards);   // copy for the same reason as setBotCards

        try
        {
            SwingUtilities.invokeAndWait(() ->
            {
                // the text at the top, e.g. "Bot3 wins with a Flush!"
                JLabel text = new JLabel(headline);
                text.setFont(text.getFont().deriveFont(22f));
                text.setAlignmentX(Component.CENTER_ALIGNMENT);

                // all the card pictures in a row underneath
                JPanel cardRow = new JPanel();
                for (Card card : copy)
                {
                    cardRow.add(CardImages.makeCardLabel(card));
                }

                // puts the text on top and the cards underneath
                JPanel content = new JPanel();
                content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
                content.add(text);
                content.add(cardRow);

                // a pop up can show a whole panel, not just text, thats how the card pictures go in it
                JOptionPane.showMessageDialog(frame, content, "Hand Over", JOptionPane.PLAIN_MESSAGE);
            });
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

}
