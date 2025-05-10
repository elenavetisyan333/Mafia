package game;

import game.player.*;

import java.util.*;

/**
 * Represents a game session of Mafia-style role-playing game.
 * Manages game state, player roles, day/night phases, and mafia voting mechanics.
 * Implements Cloneable to support game state duplication.
 */
public class Game implements Cloneable {
    private int nights;
    private int redsNumber;
    private int blacksNumber;
    private Player[] players;
    private int talkingTurn;
    private int gameCode;
    /**
     * Indicates whether it is currently the night phase of the game.
     * By default, the game starts in the night phase.
     */
    public boolean isNight = true;
    /**
     * Indicates whether it is the first night phase of the game.
     */
    public boolean isFirstNight = true;

    private Set<Integer> mafiaPlayers = new HashSet<>();
    private Map<Integer, Integer> mafiaVotes = new HashMap<>();

    /**
     * no-arg constructor that initializes the game with a predefined number of players and roles.
     * Sets default values for the number of reds, blacks, and other game attributes.
     */
    public Game() {
        nights = 0;
        redsNumber = 7;
        blacksNumber = 3;
        players = new Player[10];
        for (int i = 0; i < players.length; i++) {
            players[i] = new Player(i);
        }
        talkingTurn = 0;
    }

    /**
     * Constructor that initializes the game with a specific number of players and blacks.
     * The number of reds is automatically calculated.
     *
     * @param playersNumber the total number of players in the game
     * @param blacksNumber  the number of mafia (black) players in the game
     */
    public Game(int playersNumber, int blacksNumber) {
        nights = 0;
        redsNumber = playersNumber - blacksNumber;
        this.blacksNumber = blacksNumber;
        players = new Player[playersNumber];
        for (int i = 0; i < players.length; i++) {
            players[i] = null;
        }
        talkingTurn = 0;
    }

    /**
     * Sets the players array for the game.
     *
     * @param players the array of players to be set
     */
    public void setPlayers(Player[] players) {
        this.players = players;
    }

    /**
     * Gets the current array of players in the game.
     *
     * @return the array of players
     */
    public Player[] getPlayers() {
        return players;
    }

    /**
     * Sets the talking turn for the game.
     *
     * @param talkingTurn the talking turn to be set
     */
    public void setTalkingTurn(int talkingTurn) {
        this.talkingTurn = talkingTurn;
    }

    /**
     * Gets the current talking turn in the game.
     *
     * @return the talking turn
     */
    public int getTalkingTurn() {
        return talkingTurn;
    }

    /**
     * Sets the game code for the game.
     *
     * @param gameCode the game code to be set
     */
    public void setGameCode(int gameCode) {
        this.gameCode = gameCode;
    }

    /**
     * Gets the game code for the game.
     *
     * @return the game code
     */
    public int getGameCode() {
        return gameCode;
    }

    /**
     * Distributes roles among the players in the game, randomly assigning them to different roles such as
     * Sheriff, Don, Black, or Player.
     */
    public void distributeRoles() {
        ArrayList<Player> activePlayers = new ArrayList<>();
        for (Player p : players) {
            if (p != null) activePlayers.add(p);
        }

        Collections.shuffle(activePlayers, new Random());

        int total = activePlayers.size();
        int blackCount = Math.max(1, total / 3);
        int redCount = total - blackCount - 1;

        for (int i = 0; i < total; i++) {
            int num = activePlayers.get(i).getNumber();

            if (i == 0) {
                players[num] = new Sherif(num);
            } else if (i <= redCount) {
                players[num] = new Player(num);
            } else if (i < total - 1) {
                players[num] = new Black(num);
                mafiaPlayers.add(num);
            } else {
                players[num] = new Don(num);
                mafiaPlayers.add(num);
            }
        }
    }

    /**
     * Checks the role of the player at a given index.
     *
     * @param index the index of the player
     * @return the role of the player as a String
     */
    public String checkRole(int index) {
        if (players[index] instanceof Sherif) return "Sherif";
        if (players[index] instanceof Don) return "Don";
        if (players[index] instanceof Black) return "Black";
        return "Player";
    }

    /**
     * Checks if it is currently night phase in the game.
     *
     * @return true if it is night phase, false otherwise
     */
    public boolean isNight() {
        return isNight;
    }

    /**
     * Checks if it is the first night phase in the game.
     *
     * @return true if it is the first night, false otherwise
     */
    public boolean isFirstNight() {
        return isFirstNight;
    }

    /**
     * Starts the day phase of the game, setting it to daytime and clearing any votes from the mafia.
     */
    public void startDayPhase() {
        isNight = false;
        isFirstNight = false;
        mafiaVotes.clear();
    }

    /**
     * Starts the night phase of the game, setting it to night and clearing any votes from the mafia.
     */
    public void startNightPhase() {
        isNight = true;
        mafiaVotes.clear();
    }

    /**
     * Checks if the player at a given index is a mafia player.
     *
     * @param playerIndex the index of the player
     * @return true if the player is a mafia player, false otherwise
     */
    public boolean isMafia(int playerIndex) {
        return mafiaPlayers.contains(playerIndex);
    }

    /**
     * Registers a mafia player's vote for a target player.
     *
     * @param mafiaPlayer the index of the mafia player voting
     * @param target      the index of the target player being voted for
     * @return true if the vote was successfully registered, false otherwise
     */
    public boolean registerMafiaVote(int mafiaPlayer, int target) {
        if (!isMafia(mafiaPlayer)) return false;
        if (mafiaVotes.containsKey(mafiaPlayer)) return false;
        mafiaVotes.put(mafiaPlayer, target);
        return true;
    }

    /**
     * Checks if there is a unanimous vote among the mafia players.
     *
     * @return the index of the target player if there is a unanimous vote, null otherwise
     */
    public Integer checkUnanimousVote() {
        if (mafiaVotes.size() < mafiaPlayers.size()) return null;

        int vote = -1;
        for (int v : mafiaVotes.values()) {
            if (vote == -1) vote = v;
            else if (vote != v) return null;
        }
        return vote;
    }

    /**
     * Gets the set of mafia player indices.
     *
     * @return the set of mafia player indices
     */
    public Set<Integer> getMafiaPlayers() {
        return mafiaPlayers;
    }

    /**
     * Gets the map of mafia votes where the key is the mafia player's index and the value is the target player's index.
     *
     * @return the map of mafia votes
     */
    public Map<Integer, Integer> getMafiaVotes() {
        return mafiaVotes;
    }
}
