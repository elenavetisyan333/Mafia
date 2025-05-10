package game.player;

/**
 * Represents a player with the "Black" role in the game.
 * <p>
 * A Black player can vote to eliminate other players
 * </p>
 * Inherits all attributes and behaviors from {@link Player}.
 */
public class Black extends Player {

    // Indicates whether the Black player's message is visible.
    private boolean messageVisibility;

    // Constructors

    /**
     * no-arg constructor.
     * Initializes a new Black player with a unique number and hidden message.
     */
    public Black() {
        super();
        messageVisibility = false;
    }

    /**
     * Initializes a new Black player with a given number and hidden message.
     *
     * @param number the player's number
     */
    public Black(int number) {
        super(number);
        messageVisibility = false;
    }

    // Setters and Getters

    /**
     * Toggles the visibility of the player's message.
     */
    public void setMessageVisibility() {
        messageVisibility = !messageVisibility;
    }

    private boolean getMessageVisibility() {
        return messageVisibility;
    }

    // Functionality

    /**
     * Increases the vote count of another player, representing an attempt to eliminate them.
     * <p>
     * The Black player cannot vote for themselves or for a player who is already dead.
     * </p>
     *
     * @param playerNumber the index of the player to be voted against
     * @param players      the array of all players in the game
     */
    public void killPlayer(int playerNumber, Player[] players) {
        // Prevent self-voting and only target alive players within bounds
        if (playerNumber >= 0 && playerNumber < players.length &&
                players[playerNumber].isAlive() &&
                playerNumber != this.getNumber()) {
            players[playerNumber].setVoteNumber(players[playerNumber].getVoteNumber() + 1);
        }
    }

    /**
     * Returns a string representation of the Black player, including inherited attributes.
     *
     * @return formatted string
     */
    @Override
    public String toString() {
        return "Black: " + super.toString();
    }
}
