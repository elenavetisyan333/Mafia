package user;
import java.io.*;

/**
 * The <code>User</code> class represents a user in the system with unique identification, authentication credentials,
 * and point-based tracking capabilities. The class handles user creation, persistence of
 * the last used ID, and basic user information management.
 */
public class User{
    //Instance variables
    /**
     * The total <code>int</code> number of users created, initialized from a file storing the last ID used.
     */
    public static int USERS_NUMBER = getLastUserId();

    /**
     * The unique <code>String</code> identifier of the user.
     */
    public final String ID;

    private String password;
    private String name;
    private int points;

    //Constructors

    /**
     * Constructs a newly allocated <code>User</code> object
     */
    public User(){
        USERS_NUMBER++;
        ID = USERS_NUMBER + "";
        setLastUserId(USERS_NUMBER);
        password = "12345678";
        name = "User-" + ID;
        points = 0;
    }

    /**
     * Constructs a newly allocated <code>Puzzle15Array</code> object
     * from the specified <code>String</code> format
     *
     * @param format    the string representing the puzzle's configuration
     */

    /**
     * Constructs a newly allocated <code>Puzzle15Array</code> object
     * from the specified <code>String</code> name, <code>String</code> password, and <code>boolean</code> creatingAccount
     *
     * @param name The user's name
     * @param password The user's password
     * @param creatingAccount Flag indicating whether this is a new account creation
     */
    public User(String name, String password, boolean creatingAccount){
        if(creatingAccount){
            USERS_NUMBER++;
            setLastUserId(USERS_NUMBER);
        }
        ID = USERS_NUMBER + "";
        this.password = password;
        this.name = name;
        points = 0;
    }

    /**
     * Constructs a newly allocated <code>User</code> object that
     * represents the same user as the argument. The new user will have
     * the same properties as the argument.
     *
     * @param that  a <code>User</code> object
     */
    public User(User that){
        this.ID = that.ID;
        this.password = that.password;
        this.name = that.name;
        this.points = that.points;
    }


    //Setters and Getters

    /**
     * Sets the user's display name.
     *
     * @param name The new display name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the <code>String</code> name of the user
     * @return      the <code>String</code> name of the user
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the user's accumulated points.
     *
     * @param points The new point value
     */
    public void setPoints(int points) {
        this.points = points;
    }

    /**
     * Retrieves the user's accumulated points.
     *
     * @return Current point total
     */
    public int getPoints() {
        return points;
    }

    /**
     * Updates the user's authentication password.
     *
     * @param password The new password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    private String getPassword() {
        return password;
    }


    /**
     * Generates a string representation of the user in pipe-delimited format.
     *
     * @return String containing ID, name, password, and points separated by pipes
     */
    public String toString() {
        return ID + "|" + name + "|" + password + "|" + points;
    }


    private static int getLastUserId() {
        try (BufferedReader reader = new BufferedReader(new FileReader("last_id.txt"))) {
            String line = reader.readLine();
            if(line != null)
                return Integer.parseInt(line);
            else
                return 0;
        } catch (IOException e) {
            return 0;
        }
    }

    private static void setLastUserId(int id) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("last_id.txt"))) {
            writer.write(String.valueOf(id));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

}