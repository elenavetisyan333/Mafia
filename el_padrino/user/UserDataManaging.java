package user;

import java.io.*;
import java.util.*;

/**
 * Class for managing user's data
 */
public class UserDataManaging {
    private static final String PATH_TO_DATA = "usersInfo.txt";

    /**
     * Saves the user's data to a file.
     * If the user already exists, a LogInRegisterException is thrown.
     *
     * @param user The user whose data is to be saved.
     * @throws LogInRegisterException If the user already exists.
     */
    public static void saveUser(User user) throws LogInRegisterException {
        if (userExists(user.getName()))
            throw new LogInRegisterException("User already exists");
        try{
            BufferedWriter w = new BufferedWriter(new FileWriter(PATH_TO_DATA, true));
            w.write(user.toString());
            w.newLine();
            w.close();
        } catch (IOException e) {
            System.out.println("no data found. Sorry...");
            System.exit(0);
        }
    }

    /**
     * Attempts to log in a user by verifying their username and password.
     * If the username or password is incorrect, a LogInRegisterException is thrown.
     *
     * @param name The username of the user attempting to log in.
     * @param password The password of the user attempting to log in.
     * @throws LogInRegisterException If the username or password is incorrect.
     */
    public static void logIn(String name, String password) throws LogInRegisterException {
        try {
            BufferedReader r = new BufferedReader(new FileReader(PATH_TO_DATA));
            String line;
            while ((line = r.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 4) {
                    if (data[1].equals(name))
                        if(data[2].equals(password))
                            return;
                        else
                            throw new LogInRegisterException("Wrong password");
                }
            }
            throw new LogInRegisterException("User not found. Wrong username");
        } catch (IOException e) {
            System.out.println(e.getMessage());
            throw new LogInRegisterException("Data not found");
        }
    }

    /**
     * Checks if a user already exists in the data file.
     *
     * @param name The username to check.
     * @return true if the user exists, false otherwise.
     */
    public static boolean userExists(String name) {
        try {
            BufferedReader r = new BufferedReader(new FileReader(PATH_TO_DATA));
            String line;
            while ((line = r.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 4 && data[1].equals(name)) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
