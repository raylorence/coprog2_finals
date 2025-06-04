import java.util.*;
import java.io.*;

/**
 * Main class for the DLSL Hotel Reservation System.
 * This class serves as the entry point for the application and provides the main menu
 * for users to navigate to different parts of the system.
 */
public class finals_c1a_cabauatan_candelaria_vivas {
    // Constants for file paths used throughout the application
    public static final String CLIENT_FILE = "CLIENT.txt";         // Stores client information
    public static final String RESERVE_FILE = "RESERVE.txt";       // Stores reservation information
    public static final String CHECKED_IN_FILE = "CHECKED_IN.txt"; // Stores checked-in guest information
    public static final String CANCELLED_FILE = "CANCELLED.txt";   // Stores cancelled reservation information
    public static final String HOTEL_STAFF_FILE = "HOTEL_STAFF.txt"; // Stores hotel staff information

    // Scanner for user input in the main menu
    public static Scanner mainMenu_scanner = new Scanner(System.in);

    /**
     * Main method - entry point of the application
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        homeMenu();
    }

    /**
     * Displays the home menu and handles user navigation
     * This is the main navigation hub of the application
     */
    public static void homeMenu() {
        // Initialize necessary files before starting
        initializeFiles();

        System.out.println("=== DLSL Hotel Reservation System ===");

        byte userType = 0;
        do {
            try {
                // Display menu options
                System.out.println("1. Client");
                System.out.println("2. Hotel Staff");
                System.out.println("3. Exit");
                System.out.print("Select user type: ");

                // Get user input and validate
                userType = mainMenu_scanner.nextByte();
                mainMenu_scanner.nextLine(); // Clear the buffer to prevent input issues

                if (userType > 3 || userType < 1) {
                    System.out.println("Please enter a valid option (1-3)!");
                }
            }
            catch (InputMismatchException e) {
                System.out.println("Please enter a valid option (1-3)!");
                mainMenu_scanner.nextLine(); // Clear the buffer to prevent input issues
            }

        } while(userType > 3 || userType < 1);

        // Process user selection
        switch (userType) {
            case 1: { // Client Menu
                client_menu.clientMenu(false);
                homeMenu(); // Return to home menu after client operations
                break;
            }

            case 2: { // Hotel Staff Menu
                hotel_staff_functions.staffLoginMenu();
                homeMenu(); // Return to home menu after staff operations
                break;
            }

            case 3: { // Exit Program
                exitProgram();
                break;
            }
        }
    }

    /**
     * Initializes all necessary files for the application
     * Creates the files if they don't exist
     */
    public static void initializeFiles() {
        try {
            // Create files if they don't exist
            new File(CLIENT_FILE).createNewFile();
            new File(RESERVE_FILE).createNewFile();
            new File(CHECKED_IN_FILE).createNewFile();
            new File(CANCELLED_FILE).createNewFile();
            new File(HOTEL_STAFF_FILE).createNewFile();
        } catch (IOException e) {
            System.out.println("Error initializing files: " + e.getMessage());
        }
    }

    /**
     * Handles the exit process with confirmation
     * Asks the user to confirm before exiting the application
     */
    private static void exitProgram() {
        char answer;
        while (true) {
            System.out.print("Are you sure you want to exit? (Y/N): ");
            try {
                String input = mainMenu_scanner.next().toLowerCase();
                if (input.isEmpty()) {
                    System.out.println("Please enter Y or N!");
                    continue;
                }
                answer = input.charAt(0);

                if (answer == 'y' || answer == 'n') {
                    break;
                }
                else {
                    System.out.println("Please enter Y or N!");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter Y or N!");
                mainMenu_scanner.nextLine(); // Clear the buffer
            }
        }

        // Process the user's choice
        if (answer == 'y') {
            System.out.println("Thank you for using DLSL Hotel Reservation System!");
            System.exit(0);
        }
        else {
            homeMenu(); // Return to home menu if user decides not to exit
        }
    }
}
