# Poker-Game

This is a Texas Hold'em style of Poker.

it allows the user to play against up to 5 bots on Easy or Medium difficulty.

Easy bot makes its decisions based on random numbers and % chance (E.g: At some points it could be more likely to Fold rather than Calling).

Medium bot can determine its own hand strength and work out a game plan and act based on that (E.g: if it knows it has a strong hand, it can Bet more, or if someone else raises, it will call or raise further).

The game works on a loop, allowing users to play multiple rounds as long as they have enough chips.

The decision making round (in between table being dealt cards) are also on a loop, making sure all players / bots have acted, and if someone has bet more, others need to respond before moving on.

To run the game: java Poker.java

The user is named "Player1User" and they have the first decision to kick off the round.