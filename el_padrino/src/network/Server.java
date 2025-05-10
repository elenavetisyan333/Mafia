package src.network;

import game.Game;
import game.player.*;

import java.io.*;
import java.net.*;
import java.util.*;
/**
 * Server class responsible for managing the Mafia game's server-side logic.
 * It handles client connections, role distribution, game state (day/night phases),
 * player communication, and voting mechanisms.
 */
public class Server {
    private ServerSocket serverSocket;

    //Stores PrintWriters for all connected clients for broadcasting messages.
    private final List<PrintWriter> clientWriters = Collections.synchronizedList(new ArrayList<>());

    //Maps each client writer to their chosen username.
    private final Map<PrintWriter, String> playerNames = Collections.synchronizedMap(new HashMap<>());

    //Maps each client writer to their player index in the game.
    private final Map<PrintWriter, Integer> playerIndexes = Collections.synchronizedMap(new HashMap<>());

    //Stores votes cast during the day phase: voter index → target index.
    private final Map<Integer, Integer> dayVotes = new HashMap<>();

    //Stores mafia votes during the night phase: mafia index → target index.
    private final Map<Integer, Integer> mafiaVotes = new HashMap<>();

    // Number of players expected to join before the game starts.
    private int expectedPlayerCount = 4;

    //Instance of the Game object that manages roles and game state.
    private Game game;

    /**
     * Sets the number of players required to start the game.
     * @param count the number of players
     */
    public void setExpectedPlayerCount(int count) {
        this.expectedPlayerCount = count;
    }

    /**
     * Starts the server on the specified port. Accepts client connections and
     * spawns a new thread to handle each client.
     * @param port the port number to bind the server to
     */
    public void start(int port) {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("✅ Server started on port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                PrintWriter writer = new PrintWriter(client.getOutputStream(), true);
                clientWriters.add(writer);

                writer.println("ROOM_ACTIVE");
                writer.println("CONNECTED_PLAYERS: " + clientWriters.size());

                new Thread(new ClientHandler(client, writer)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Inner class to handle individual client communication in a separate thread.
    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final PrintWriter out;

        //Constructs a ClientHandler for a specific client socket and output stream.
        ClientHandler(Socket socket, PrintWriter out) {
            this.socket = socket;
            this.out = out;
        }

        /**
         * Main run method that listens to client messages and processes game commands.
         */
        public void run() {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String inputLine;
                while ((inputLine = reader.readLine()) != null) {

                    // Handle player username registration
                    if (inputLine.startsWith("USERNAME:")) {
                        String username = inputLine.substring("USERNAME:".length()).trim();
                        int index = clientWriters.indexOf(out);
                        playerNames.put(out, username);
                        playerIndexes.put(out, index);
                        broadcast("NEW_PLAYER:" + username);

                        if (playerNames.size() == expectedPlayerCount) {
                            startGame();
                        }
                    }

                    // Handle general chat messages
                    else if (inputLine.startsWith("CHAT:")) {
                        String username = playerNames.get(out);
                        String message = inputLine.substring("CHAT:".length()).trim();
                        broadcast("CHAT:" + username + ": " + message);
                    }

                    // Handle voting during the day phase
                    else if (inputLine.startsWith("VOTE:")) {
                        int target = Integer.parseInt(inputLine.substring("VOTE:".length()).trim());
                        int voter = playerIndexes.get(out);
                        synchronized (dayVotes) {
                            dayVotes.put(voter, target);
                            if (dayVotes.size() == expectedPlayerCount) {
                                countVotesAndEliminate();
                            }
                        }
                    }

                    // Handle mafia voting during the night phase
                    else if (inputLine.startsWith("MAFIA_VOTE:")) {
                        int target = Integer.parseInt(inputLine.substring("MAFIA_VOTE:".length()).trim());
                        int mafia = playerIndexes.get(out);
                        synchronized (mafiaVotes) {
                            mafiaVotes.put(mafia, target);
                            if (mafiaVotes.size() == game.getMafiaPlayers().size()) {
                                checkUnanimousMafiaVote();
                            }
                        }
                    }

                    // Handle sheriff role check at night
                    else if (inputLine.startsWith("SHERIF_CHECK:")) {
                        int target = Integer.parseInt(inputLine.substring("SHERIF_CHECK:".length()).trim());
                        int sender = playerIndexes.get(out);
                        Player[] players = game.getPlayers();
                        if (players[sender] instanceof Sherif) {
                            String roleName = game.checkRole(target);
                            out.println("SHERIF_RESULT:" + target + ":" + roleName);
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                clientWriters.remove(out);
                playerNames.remove(out);
                playerIndexes.remove(out);
                broadcast("CONNECTED_PLAYERS: " + clientWriters.size());
            }
        }
    }

    // Initializes the game, assigns roles, and notifies all players of their roles.
    private void startGame() {
        game = new Game(expectedPlayerCount, expectedPlayerCount / 3);
        Player[] players = new Player[expectedPlayerCount];
        for (int i = 0; i < expectedPlayerCount; i++) players[i] = new Player(i);
        game.setPlayers(players);
        game.distributeRoles();

        String[] roleList = new String[expectedPlayerCount];
        for (int i = 0; i < expectedPlayerCount; i++) roleList[i] = game.checkRole(i);

        for (PrintWriter writer : clientWriters) {
            int index = playerIndexes.get(writer);
            writer.println(index + "|" + roleList[index] + "|" + String.join(",", roleList));
        }

        startNightPhase();
    }

    //Starts the night phase, enables night chat for mafia, and waits 30 seconds for mafia votes.
    private void startNightPhase() {
        game.startNightPhase();
        mafiaVotes.clear();

        int i = 0;
        for (PrintWriter writer : clientWriters) {
            if (game.getMafiaPlayers().contains(i)) {
                writer.println("NIGHT_CHAT:true");
            } else {
                writer.println("NIGHT_CHAT:false");
            }
            i++;
        }

        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                checkUnanimousMafiaVote();
                broadcast("CLEAR_CHAT");
            }
        }, 30_000); // 30 seconds
    }

    /* Checks if all mafia members unanimously voted for the same target.
    If so, eliminates the player and transitions to the day phase. */
    private void checkUnanimousMafiaVote() {
        Map<Integer, Integer> voteCounts = new HashMap<>();
        for (int vote : mafiaVotes.values()) {
            voteCounts.put(vote, voteCounts.getOrDefault(vote, 0) + 1);
        }

        if (voteCounts.size() == 1) {
            int victim = mafiaVotes.values().iterator().next();
            game.getPlayers()[victim].setIsAlive(false);
            broadcast("ELIMINATED:" + victim);
            checkWinCondition();
        }

        startDayPhase();
    }

    // Starts the day phase and notifies all clients.
    private void startDayPhase() {
        game.startDayPhase();
        dayVotes.clear();

        for (PrintWriter writer : clientWriters) writer.println("DAY_START");
    }

    //Counts day votes, eliminates the player with the most votes, and checks win conditions.
    private void countVotesAndEliminate() {
        Map<Integer, Integer> voteCount = new HashMap<>();
        for (int votedFor : dayVotes.values()) {
            voteCount.put(votedFor, voteCount.getOrDefault(votedFor, 0) + 1);
        }

        int maxVotes = 0, eliminated = -1;
        for (Map.Entry<Integer, Integer> entry : voteCount.entrySet()) {
            if (entry.getValue() > maxVotes) {
                maxVotes = entry.getValue();
                eliminated = entry.getKey();
            }
        }

        if (eliminated != -1) {
            game.getPlayers()[eliminated].setIsAlive(false);
            broadcast("ELIMINATED:" + eliminated);
            checkWinCondition();
        }

        dayVotes.clear();
        startNightPhase();
    }

    //Checks if the game has reached a win condition and announces the winner.
    private void checkWinCondition() {
        int red = 0, black = 0;
        for (Player p : game.getPlayers()) {
            if (!p.isAlive()) continue;
            if (p instanceof Don || p instanceof Black) black++;
            else red++;
        }

        if (black == 0) broadcast("GAME_OVER:Red");
        else if (red <= black) broadcast("GAME_OVER:Black");
    }

    //Sends a message to all connected clients.
    private void broadcast(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
    }
}
