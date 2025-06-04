import java.io.*;
import java.util.*;

/**
 * Client Login class for the DLSL Hotel Reservation System.
 * This class handles client authentication, verifying credentials against the client database.
 */
public class client_login {

    // Constants and variables
    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE; // Path to client database file
    private static final Scanner client_login_scanner = new Scanner(System.in); // Scanner for user input
    public static String pin; // Stores PIN temporarily

    /**
     * Main method for testing the client login independently
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        boolean login = loginMenu();
        System.out.println("Login status: " + (login ? "Successful" : "Failed"));
    }

    /**
     * Displays the login menu and handles user navigation
     * 
     * @return boolean True if login is successful, false otherwise
     */
    public static boolean loginMenu() {
        byte choice = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                // Display menu options
                System.out.println("\n=== Client Login Menu ===");
                System.out.println("1. Login");
                System.out.println("2. Exit to client menu");
                System.out.print("Select option: ");

                // Get user input and validate
                choice = client_login_scanner.nextByte();
                client_login_scanner.nextLine(); // Clear the buffer to prevent input issues

                if (choice > 2 || choice < 1) {
                    System.out.println("Please enter a valid option (1-2)!");
                    continue; // Try again
                }

                validInput = true; // Valid input received
            } catch (Exception e) {
                System.out.println("Please enter a valid option (1-2)!");
                client_login_scanner.nextLine(); // Clear the buffer to prevent input issues
            }
        }

        // Process user selection
        switch (choice) {
            case 1: // Attempt login
                return clientLogin();
            case 2: // Return to client menu
                System.out.println("Returning to client menu...");
                return false;
            default: // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter 1 or 2.");
                return loginMenu();
        }
    }

    /**
     * Handles the client login process
     * Prompts for client ID and PIN, then authenticates against the client database
     * 
     * @return boolean True if login is successful, false otherwise
     */
    public static boolean clientLogin() {
        System.out.println("\n=== Client Login ===");

        // Get client ID
        System.out.print("Enter Client ID (or type 'exit' to cancel): ");
        String clientId = client_login_scanner.nextLine().trim();

        // Allow user to exit the login process
        if (clientId.equalsIgnoreCase("exit")) {
            System.out.println("Login cancelled.");
            return false;
        }

        // Validate client ID format (should start with CL)
        if (!clientId.startsWith("CL")) {
            System.out.println("Invalid Client ID format. Client IDs start with 'CL'.");
            System.out.println("Please try again or register if you don't have an account.");
            return false;
        }

        // Get PIN
        System.out.print("Enter PIN (or type 'exit' to cancel): ");
        String pin = client_login_scanner.nextLine().trim();

        // Allow user to exit the login process
        if (pin.equalsIgnoreCase("exit")) {
            System.out.println("Login cancelled.");
            return false;
        }

        // Validate PIN format (should be 6 digits)
        if (!pin.matches("\\d{6}")) {
            System.out.println("Invalid PIN format. PIN should be 6 digits.");
            System.out.println("Please try again or contact support if you forgot your PIN.");
            return false;
        }

        // Authenticate client
        if (authenticate(clientId, pin)) {
            String client_name = getClientName(clientId);
            System.out.println("\nLogin successful! Welcome, " + client_name);
            client_menu.logged_clientName = client_name; // Store client name for access elsewhere
            return true; // Login successful
        } else {
            System.out.println("\nInvalid Client ID or PIN. Please try again.");
            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = client_login_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                return clientLogin(); // Retry login
            }
            return false; // Return to menu
        }
    }

    /**
     * Authenticates the client by checking if the provided credentials match the stored data
     * 
     * @param clientId The client ID to authenticate
     * @param pin The PIN to authenticate
     * @return boolean True if authentication is successful, false otherwise
     */
    public static boolean authenticate(String clientId, String pin) {
        try (Scanner fileScanner = new Scanner(new File(CLIENT_FILE))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.startsWith("Client ID: " + clientId)) {
                    // Found the client, now check PIN
                    while (fileScanner.hasNextLine()) {
                        String nextLine = fileScanner.nextLine();
                        if (nextLine.startsWith("PIN: ")) {
                            String storedPin = nextLine.substring(5).trim();
                            if (pin.equals(storedPin)) {
                                // Store client information in client_menu for access elsewhere
                                client_menu.logged_clientID = clientId;
                                client_menu.logged_PIN = pin;
                            }
                            return pin.equals(storedPin);
                        }
                        if (nextLine.startsWith("--------------------------")) {
                            break; // End of client record
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Client database not found.");
            System.out.println("Error details: " + e.getMessage());
        }
        return false;
    }

    /**
     * Retrieves the name of the client with the given client ID
     * 
     * @param clientId The client ID to look up
     * @return String The client's name, or "Guest" if not found
     */
    public static String getClientName(String clientId) {
        try (Scanner fileScanner = new Scanner(new File(CLIENT_FILE))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.startsWith("Client ID: " + clientId)) {
                    // Get the next line which contains the name
                    if (fileScanner.hasNextLine()) {
                        String nameLine = fileScanner.nextLine();
                        if (nameLine.startsWith("Name: ")) {
                            return nameLine.substring(6).trim();
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Client database not found.");
            System.out.println("Error details: " + e.getMessage());
        }
        return "Guest";
    }
}
