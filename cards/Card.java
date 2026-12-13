package Poker_Project.cards;

public class Card
{
    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit)  // used inside of Deck class, when making the 52 cards, we pass in r and s for rank and suite.
    {
        this.suit = suit;
        this.rank = rank;
    }

    public String getDisplayName()      // get display name method for encapsulation, can be used anywhere, but suit and rank cannot as they are private and final
    {
        return rank.name() + " of " + suit.name();
    }


    public Rank getRank()
    {
        return this.rank;
    }

    public Suit getSuit()
    {
        return this.suit;
    }

}