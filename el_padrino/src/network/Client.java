package src.network;

import gui.GameWindow;
import gui.WaitingList;

import javax.swing.*;
import java.io.*;
import java.net.*;

/**
 * Handles the client's connection to the game server.
 */
public class Client {

    /**
     * Tracks the number of connected players (used for display or tracking purposes).
     */
    public static int connectedPlayers = 1;

    /**
     * Output stream used to send messages to the server.
     */
    public static PrintWriter out;

    /**
     * Starts the client connection to the server using a given world code and username.
     *
     * @param worldCode the last segment of the local IP address (used to form the server IP)
     * @param username  the name entered by the user
     */
    public void start(int worldCode, String username) {
        // Constructs server IP based on local IP
        String localIP = IPAdress.getPrivateIP();
        String serverIP = localIP.substring(0, localIP.lastIndexOf(".") + 1) + worldCode;
        int port = 1234;

        try (
                Socket socket = new Socket(serverIP, port);
                BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter output = new PrintWriter(socket.getOutputStream(), true)
        ) {
            out = output;

            // Send username to the server
            output.println("USERNAME:" + username);

            String serverResponse;

            // Main listening loop
            while ((serverResponse = input.readLine()) != null) {

                if (serverResponse.startsWith("CONNECTED_PLAYERS:")) {
                    continue; // Used for server-side logic
                }

                // Game start signal and role initialization
                else if (serverResponse.contains("|")) {
                    String[] parts = serverResponse.split("\\|");
                    final int index = Integer.parseInt(parts[0]);
                    final String myRole = parts[1];
                    final String[] roleList = parts[2].split(",");

                    SwingUtilities.invokeLater(() -> {
                        GameWindow window = new GameWindow();
                        window.startFromRoleData(index, myRole, roleList);
                    });
                    continue;
                }

                // Night phase settings (chat and role-specific actions)
                else if (serverResponse.startsWith("NIGHT_CHAT:")) {
                    boolean mafia = serverResponse.endsWith("true");
                    SwingUtilities.invokeLater(() -> {
                        GameWindow.setChatEnabled(mafia);
                        GameWindow.setMafiaVotingEnabled(mafia);
                        GameWindow.setSherifCheckEnabled(true);
                    });
                }

                // Mafia's night voting phase
                else if (serverResponse.equals("ENABLE_MAFIA_VOTING")) {
                    SwingUtilities.invokeLater(() -> {
                        GameWindow.setSherifCheckEnabled(false);
                        GameWindow.setMafiaVotingEnabled(true);
                    });
                }

                // Disable Sherif's action
                else if (serverResponse.equals("DISABLE_SHERIF")) {
                    SwingUtilities.invokeLater(() -> {
                        GameWindow.setSherifCheckEnabled(false);
                    });
                }

                // Clear chat between phases
                else if (serverResponse.equals("CLEAR_CHAT")) {
                    SwingUtilities.invokeLater(GameWindow::clearChat);
                }

                // Start day phase
                else if (serverResponse.equals("DAY_START")) {
                    SwingUtilities.invokeLater(() -> {
                        GameWindow.setChatEnabled(true);
                        GameWindow.enableVoting();
                    });
                }

                // Player elimination
                else if (serverResponse.startsWith("ELIMINATED:")) {
                    int index = Integer.parseInt(serverResponse.substring("ELIMINATED:".length()));
                    SwingUtilities.invokeLater(() -> GameWindow.eliminatePlayer(index));
                }

                // Append chat message
                else if (serverResponse.startsWith("CHAT:")) {
                    String msg = serverResponse.substring("CHAT:".length());
                    SwingUtilities.invokeLater(() -> GameWindow.appendMessage(msg));
                }

                // Add a new player to the waiting list
                else if (serverResponse.startsWith("NEW_PLAYER:")) {
                    String newName = serverResponse.substring("NEW_PLAYER:".length());
                    SwingUtilities.invokeLater(() -> WaitingList.addPlayerToAll(newName));
                }

                // End game with winner announcement
                else if (serverResponse.startsWith("GAME_OVER:")) {
                    String winner = serverResponse.split(":")[1];
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null, "🎉 Game Over! " + winner + "s win!");
                        System.exit(0);
                    });
                }

                // Display Sherif's check result
                else if (serverResponse.startsWith("SHERIF_RESULT:")) {
                    String[] parts = serverResponse.split(":");
                    int targetIndex = Integer.parseInt(parts[1]);
                    String role = parts[2];
                    SwingUtilities.invokeLater(() -> GameWindow.showSherifResult(targetIndex, role));
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("❌ Connection failed: " + e.getMessage());
        }
    }
}
