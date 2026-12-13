package Poker_Project.bots;

import Poker_Project.cards.*;
import Poker_Project.game.*;

public interface BotStrategy
{

    BotDecision decide(Player bot, int owed, int pot, Hands table);
    // doesnt need to be: public BotDecision decide() - an interface is already public, thats why it looks weird
}






/* Notes on why I'm using an interface, and why it helps for design and safety for the code...

(in GameFlow)
BotStrategy botBrain - a variable that can hold any bot that implements BotStrategy (interface)

so botBrain = new EasyBot() .. or new MediumBot() puts a specific bot (decision making process) into that variable 

because that bot is now put into that variable, it must implement that interface, and must implement the method decide

as it must do these things. botBrain.decide() will always work, and will always give back a BotDecision (the method in the interface has return type BotDecision), whichever bot it is



also allows me to code the bots decision making separately, can easily change out which one is being usedd


So using the interface basically means that no matter which bot I use, I know that it will always have to implement decide, which means it must return a BotDecision - we need it to play the game.
*/