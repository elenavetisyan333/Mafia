package game.player;

import game.Game;

/**
 * Represents the "Sherif" role in the game, a specialized type of {@link Player}.
 * <p>
 * The Sherif has the ability to identify the {@link Don}.
 * </p>
 */
public class Sherif extends Player {

    // Indicates whether the Sherif's message is visible.
    private boolean messageVisibility;

    // Constructors

    /**
     * no-arg constructor.
     * Initializes a new Sherif player with a unique number and hidden message.
     */
    public Sherif() {
        super();
        messageVisibility = false;
    }

    /**
     * Constructs a Sherif player with a specified number and hidden message.
     *
     * @param number the player's number
     */
    public Sherif(int number) {
        super(number);
        messageVisibility = false;
    }

    // Setters and Getters

    /**
     * Toggles the visibility of the Sherif's message.
     */
    public void setMessageVisibility() {
        messageVisibility = !messageVisibility;
    }

    private boolean getMessageVisibility() {
        return messageVisibility;
    }

    // Functionality

    /**
     * Attempts to determine whether a given player is the {@link Don}.
     *
     * @param playerNumber the index of the player to be checked
     * @param players      the array of all players
     * @return {@code true} if the player is a Don, {@code false} otherwise
     */
    public boolean findDon(int playerNumber, Player[] players) {
        return players[playerNumber] instanceof Don;
    }

    /**
     * Returns a string representation of the Sherif player, including inherited attributes.
     *
     * @return formatted string
     */
    @Override
    public String toString() {
        return "Sherif: " + super.toString();
    }
}
