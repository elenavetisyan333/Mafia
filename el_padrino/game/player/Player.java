package game.player;

import java.io.Serializable;

/**
 * Represents a player in the game with attributes such as number, voting state,
 * remarks (penalties), speaking ability, and status (alive or dead).
 * <p>
 * This class implements {@code Serializable} and {@code Cloneable} interfaces,
 * enabling object cloning and serialization.
 * </p>
 */
public class Player implements Cloneable, Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Static counter to track the total number of players created.
     */
    public static int PLAYERS_NUMBER;

    // Instance variables

    // Unique player number.
    private int number;

    // Number of remarks or penalties the player has received.
    private int remarksNumber;

    // Indicates whether the player can speak during discussions.
    private boolean canSpeak = true;

    //Indicates whether the player is currently alive in the game.
    private boolean isAlive;

    // Number of votes received by the player.
    private int voteNumber;

    //Optional message sent by the player (e.g., last words, role hint).
    private String message;

    // Constructors

    /**
     * Creates a new Player with the specified number.
     *
     * @param number the player's assigned number
     */
    public Player(int number) {
        PLAYERS_NUMBER++;
        this.number = number;
        isAlive = true;
        remarksNumber = 0;
        voteNumber = 0;
        message = null;
    }

    /**
     * Creates a new Player with an auto-incremented number.
     */
    public Player() {
        PLAYERS_NUMBER++;
        number = PLAYERS_NUMBER - 1;
        isAlive = true;
        remarksNumber = 0;
        voteNumber = 0;
        message = null;
    }

    /**
     * Copy constructor. Creates a new Player object with the same attributes as the given one.
     *
     * @param that the player to copy
     */
    public Player(Player that) {
        PLAYERS_NUMBER++;
        this.number = that.number;
        this.isAlive = that.isAlive;
        this.remarksNumber = that.remarksNumber;
        this.voteNumber = that.voteNumber;
        this.message = that.message;
    }

    /**
     * Creates and returns a clone of this player.
     *
     * @return a cloned Player object
     */
    @Override
    public Player clone() {
        try {
            return (Player) super.clone();
        } catch (CloneNotSupportedException e) {
            return null; // Should never occur
        }
    }

    // Getters and Setters

    /** @return the player's number */
    public int getNumber() {
        return number;
    }

    /** @param number sets the player's number */
    public void setNumber(int number) {
        this.number = number;
    }

    /**
     * Sets the number of remarks for the player.
     * <p>If remarks reach 2, the player can no longer speak.
     * If remarks reach 3 or more, the player is eliminated.</p>
     *
     * @param remarksNumber number of remarks to set
     */
    public void setRemarksNumber(int remarksNumber) {
        this.remarksNumber = remarksNumber;
        if (remarksNumber == 2) setCanSpeak(false);
        else if (remarksNumber >= 3) setIsAlive(false);
    }

    /** @return number of remarks the player has received */
    public int getRemarksNumber() {
        return remarksNumber;
    }

    /** @param voteNumber number of votes to assign */
    public void setVoteNumber(int voteNumber) {
        this.voteNumber = voteNumber;
    }

    /** @return number of votes the player has received */
    public int getVoteNumber() {
        return voteNumber;
    }

    /** @param isAlive sets whether the player is alive */
    public void setIsAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    /** @return true if the player is alive */
    public boolean isAlive() {
        return isAlive;
    }

    /** @param canSpeak sets whether the player can speak */
    public void setCanSpeak(boolean canSpeak) {
        this.canSpeak = canSpeak;
    }

    /** @return true if the player can speak */
    public
    boolean canSpeak() {
        return canSpeak;
    }

    /** @return a string representation of the player */
    @Override
    public String toString() {
        return "Player #" + number +
                " {Alive: " + isAlive +
                ", Can Speak: " + canSpeak +
                ", Remarks: " + remarksNumber +
                ", Votes: " + voteNumber +
                ", Message: " + (message != null ? message : "None") + "}";
    }
}