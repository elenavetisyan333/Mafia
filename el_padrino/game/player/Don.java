package game.player;

/**
 * Represents the "Don" role in the game, a specialized type of {@link Black}.
 * <p>
 * The Don has the ability to attempt to identify the {@link Sherif} among the players.
 * </p>
 */
public class Don extends Black {

    // Constructors

    /**
     * no-arg constructor.
     * Initializes a new Don player with a unique number.
     */
    public Don() {
        super();
    }

    /**
     * Constructs a Don player with a specified number.
     *
     * @param number the player's number
     */
    public Don(int number) {
        super(number);
    }

    // Functionality

    /**
     * Attempts to determine whether a given player is the {@link Sherif}.
     *
     * @param playerNumber the index of the player to be checked
     * @param players      the array of all players
     * @return {@code true} if the player is a Sherif, {@code false} otherwise
     */
    public boolean findSherif(int playerNumber, Player[] players) {
        return players[playerNumber] instanceof Sherif;
    }

    /**
     * Returns a string representation of the Don player, including inherited attributes.
     *
     * @return formatted string
     */
    @Override
    public String toString() {
        return "Don: " + super.toString();
    }
}
