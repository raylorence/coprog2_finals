import java.io.*;
import java.util.Scanner;

/**
 * Client Menu class for the DLSL Hotel Reservation System.
 * This class handles all client-related operations including login, registration,
 * making reservations, viewing reservations, and requesting cancellations.
 */
public class client_menu {

    // Scanner for user input in the client menu
    private static final Scanner clientMenu_scanner = new Scanner(System.in);

    // Variables to store logged-in client information
    public static String logged_clientID;   // Stores the ID of the currently logged-in client
    public static String logged_PIN;        // Stores the PIN of the currently logged-in client
    public static String logged_clientName; // Stores the name of the currently logged-in client

    // Constants for file paths
    private static final String RESERVE_FILE = "RESERVE.txt";       // Stores reservation information
    static final String CANCELLED_FILE = "CANCELLED.txt";           // Stores cancelled reservation information
    private static final String CHECK_IN_FILE = "CHECKED_IN.txt";   // Stores checked-in guest information

    /**
     * Main method for testing the client menu independently
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        clientMenu(false);
    }

    /**
     * Displays the client menu and handles user navigation
     * 
     * @param isClientLogin Boolean flag indicating whether a client is currently logged in
     */
    public static void clientMenu(boolean isClientLogin) {
        System.out.println("\n=== Client Menu ===");
        byte option = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                // Display menu options
                System.out.println("1. Login");
                System.out.println("2. Register");
                System.out.println("3. Make Reservation");
                System.out.println("4. View Reservations");
                System.out.println("5. Request Cancellation of Reservation");
                System.out.println("6. Exit to Main Menu");
                System.out.print("Select option: ");

                // Get user input and validate
                option = clientMenu_scanner.nextByte();
                clientMenu_scanner.nextLine(); // Clear the buffer to prevent input issues

                if (option > 6 || option < 1) {
                    System.out.println("Please enter a valid option (1-6)!");
                    continue; // Try again
                }

                // Check if user is trying to login while already logged in
                if (option == 1 && isClientLogin) {
                    alreadyLoggedIn(); // Displays message that client is already logged in
                    return; // Return to prevent further processing
                }

                validInput = true; // Valid input received
            } catch (Exception e) {
                System.out.println("Please enter a valid option (1-6)!");
                clientMenu_scanner.nextLine(); // Clear the buffer to prevent input issues
            }
        }

        // Process user selection
        switch (option) {
            case 1: { // Client login
                boolean log_in = client_login.clientLogin();
                clientMenu(log_in);
                break;
            }
            case 2: { // Client registration
                client_register.clientRegistration();
                boolean log_in = loginWithNewAccount();
                clientMenu(log_in);
                break;
            }
            case 3: { // Create reservation
                if (isClientLogin) {
                    reserve_creation.reserveCreation(false);
                    clientMenu(isClientLogin);
                }
                else { // Client is not logged in
                    System.out.println("You must be logged in to make a reservation!");
                    System.out.println("Please login or register first.");
                    clientMenu(false);
                }
                break;
            }
            case 4: { // View reservations
                if (isClientLogin) {
                    hotel_staff_functions.viewClientReservations(logged_clientID, false);
                    System.out.println("\nPress Enter to continue...");
                    clientMenu_scanner.nextLine(); // Wait for user to press Enter
                    clientMenu(isClientLogin);
                }
                else {
                    System.out.println("You must be logged in to view reservations!");
                    System.out.println("Please login or register first.");
                    clientMenu(false);
                }
                break;
            }
            case 5: { // Request cancellation of reservation
                if (isClientLogin) {
                    clientCancellationRequest();
                    System.out.println("\nPress Enter to continue...");
                    clientMenu_scanner.nextLine(); // Wait for user to press Enter
                    clientMenu(isClientLogin);
                }
                else {
                    System.out.println("You must be logged in to request cancellation!");
                    System.out.println("Please login or register first.");
                    clientMenu(false);
                }
                break;
            }

            case 6: { // Exit to main menu
                System.out.println("Returning to main menu...");
                return;
            }

            default: { // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter a number between 1 and 6.");
                clientMenu(isClientLogin);
                break;
            }
        }

    }


    /**
     * Handles client requests for reservation cancellation
     * This method allows clients to request cancellation for their reservations
     * by providing the transaction ID and confirming with their PIN.
     */
    public static void clientCancellationRequest() {
        System.out.println("\n-----------------------------");
        System.out.println("== Cancellation Request ==");
        System.out.println();

        // Display client's reservations to help them identify the transaction ID
        hotel_staff_functions.viewClientReservations(logged_clientID, false);

        // Get transaction ID from user
        System.out.print("Enter the Transaction ID you want to request for cancellation (or type 'exit' to cancel): ");
        String transIdReq = clientMenu_scanner.nextLine().trim();

        // Allow user to exit the cancellation process
        if (transIdReq.equalsIgnoreCase("exit")) {
            System.out.println("Cancellation request aborted.");
            return;
        }

        // Validate transaction ID format (should start with TR)
        if (!transIdReq.startsWith("TR")) {
            System.out.println("Invalid Transaction ID format. Transaction IDs start with 'TR'.");
            return;
        }

        // Confirm cancellation request
        System.out.print("Are you sure you want to send cancellation request for Transaction ID " + transIdReq + "? (Y/N): ");
        String confirmation = clientMenu_scanner.nextLine().trim().toLowerCase();

        // Process based on confirmation
        if (confirmation.equals("y")) {
            // Verify user identity with PIN
            System.out.print("Enter PIN for confirmation: ");
            String confirmationPin = clientMenu_scanner.nextLine().trim();

            // Validate PIN
            if (confirmationPin.equals(logged_PIN)) {
                try {
                    // Read the entire RESERVE.txt file
                    File reserveFile = new File(RESERVE_FILE);
                    Scanner fileScanner = new Scanner(reserveFile);
                    StringBuilder updatedContent = new StringBuilder();

                    // Flags to track reservation status
                    boolean foundTransaction = false;  // Found matching Transaction ID
                    boolean foundClient = false;       // Found matching Client ID
                    boolean isCheckedIn = false;       // Reservation is checked-in
                    boolean reservationIsCheckedIn = false; // Found reservation is checked in
                    StringBuilder currentBlock = new StringBuilder(); // Current reservation block

                    // Read RESERVE.txt line by line
                    while (fileScanner.hasNextLine()) {
                        String line = fileScanner.nextLine();
                        currentBlock.append(line).append("\n");

                        // Check if current line contains the Transaction ID we're looking for
                        if (line.contains("Transaction ID: " + transIdReq)) {
                            foundTransaction = true;
                        }

                        // Check if current line contains the Client ID we're looking for
                        if (line.contains("Client ID: " + logged_clientID)) {
                            foundClient = true;
                        }

                        // Check if reservation is already checked-in
                        if (line.contains("Guest Checked-In")) {
                            isCheckedIn = true;
                        }

                        // End of a reservation block is marked by a line of equal signs
                        if (line.contains("========================================================")) {
                            // Check if this reservation matches both Transaction ID and Client ID
                            boolean foundReservation = foundTransaction && foundClient;
                            if (foundReservation) {
                                // Check if reservation is already checked-in
                                if (isCheckedIn) {
                                    System.out.println("Reservation is checked in. Please contact the manager for cancellation.");
                                    // Add the unmodified block to the updated content
                                    updatedContent.append(currentBlock);
                                    // Set flag to indicate that the found reservation is checked in
                                    reservationIsCheckedIn = true;
                                    break;
                                } else {
                                    // Check if reservation already has a cancellation request
                                    if (currentBlock.toString().contains("Request for Cancellation")) {
                                        System.out.println("This reservation already has a cancellation request pending.");
                                        updatedContent.append(currentBlock);
                                    } else {
                                        // Add cancellation request to the reservation
                                        String blockText = currentBlock.toString();
                                        blockText = blockText.replace(
                                                "========================================================",
                                                "Request for Cancellation\n========================================================"
                                        );

                                        // Add the modified block to the updated content
                                        updatedContent.append(blockText);

                                        System.out.println("Your cancellation request has been submitted.");
                                        System.out.println("A hotel manager will review your request.");
                                    }
                                }

                                // Reset for next block
                                currentBlock.setLength(0);
                                foundTransaction = false;
                                foundClient = false;
                                isCheckedIn = false;
                            } else {
                                // Add the unmodified block to the updated content
                                updatedContent.append(currentBlock);

                                // Reset for next block
                                currentBlock.setLength(0);
                                foundTransaction = false;
                                foundClient = false;
                                isCheckedIn = false;
                            }
                        }
                    }

                    // Write the updated content back to RESERVE.txt
                    try (FileWriter writer = new FileWriter(RESERVE_FILE)) {
                        writer.write(updatedContent.toString());
                    }

                    fileScanner.close();

                    // Check if we found the reservation
                    if (!foundTransaction || !foundClient) {
                        System.out.println("Transaction ID not found in your reservations.");
                        System.out.println("Please check the Transaction ID and try again.");
                        return;
                    }

                    // Skip CHECKED_IN.txt processing if the reservation is checked in
                    if (reservationIsCheckedIn) {
                        return;
                    }

                    // Check CHECKED_IN.txt to see if the reservation exists there
                    {
                        File checkedInFile = new File(CHECK_IN_FILE);

                        // Only process CHECKED_IN.txt if it exists
                        if (checkedInFile.exists()) {
                            try {
                                Scanner checkedInScanner = new Scanner(checkedInFile);
                                StringBuilder updatedCheckedInContent = new StringBuilder();

                                // Flags to track reservation in CHECKED_IN.txt
                                boolean foundCheckedInTransaction = false;
                                boolean foundCheckedInClient = false;
                                boolean foundCheckedInReservation = false;
                                StringBuilder checkedInBlock = new StringBuilder();

                                // Read CHECKED_IN.txt line by line
                                while (checkedInScanner.hasNextLine()) {
                                    String checkedInLine = checkedInScanner.nextLine();
                                    checkedInBlock.append(checkedInLine).append("\n");

                                    // Check if current line contains the Transaction ID we're looking for
                                    if (checkedInLine.contains("Transaction ID: " + transIdReq)) {
                                        foundCheckedInTransaction = true;
                                    }

                                    // Check if current line contains the Client ID we're looking for
                                    if (checkedInLine.contains("Client ID: " + logged_clientID)) {
                                        foundCheckedInClient = true;
                                    }

                                    // End of a reservation block is marked by a line of equal signs
                                    if (checkedInLine.contains("========================================================")) {
                                        // If this block matches our Transaction ID and Client ID, add cancellation request
                                        if (foundCheckedInTransaction && foundCheckedInClient) {
                                            // Check if reservation already has a cancellation request
                                            if (checkedInBlock.toString().contains("Request for Cancellation")) {
                                                System.out.println("This checked-in reservation already has a cancellation request pending.");
                                                updatedCheckedInContent.append(checkedInBlock);
                                            } else {
                                                foundCheckedInReservation = true;
                                                String blockText = checkedInBlock.toString();
                                                blockText = blockText.replace(
                                                        "========================================================",
                                                        "Request for Cancellation\n========================================================"
                                                );
                                                updatedCheckedInContent.append(blockText);
                                            }
                                        } else {
                                            // Otherwise, keep this reservation unchanged
                                            updatedCheckedInContent.append(checkedInBlock);
                                        }

                                        // Reset for next block
                                        checkedInBlock.setLength(0);
                                        foundCheckedInTransaction = false;
                                        foundCheckedInClient = false;
                                    }
                                }

                                // Write the updated content back to CHECKED_IN.txt
                                try (FileWriter checkedInWriter = new FileWriter(CHECK_IN_FILE)) {
                                    checkedInWriter.write(updatedCheckedInContent.toString());
                                }

                                checkedInScanner.close();

                                if (foundCheckedInReservation) {
                                    System.out.println("Cancellation request also added to checked-in record.");
                                }
                            } catch (IOException e) {
                                System.out.println("Error processing CHECKED_IN.txt. Cancellation request added to RESERVE.txt only.");
                                System.out.println("Error details: " + e.getMessage());
                            }
                        }
                    }

                } catch (IOException e) {
                    System.out.println("Error processing your request. Please try again!");
                    System.out.println("Error details: " + e.getMessage());
                }
            } else {
                System.out.println("Incorrect PIN. Cancellation request aborted for security reasons.");
            }
        } else if (confirmation.equals("n")) {
            System.out.println("Cancellation request aborted.");
        } else {
            System.out.println("Invalid input. Cancellation request aborted.");
        }
    }

    /**
     * Displays a message to the client that they are already logged in
     * and asks if they want to log out
     */
    public static void alreadyLoggedIn() {
        System.out.println("You are already logged in as " + logged_clientName + "!");
        System.out.print("Do you want to log out? (Y/N): ");

        try {
            String input = clientMenu_scanner.next().toLowerCase().trim();
            clientMenu_scanner.nextLine(); // Clear the buffer

            if (input.isEmpty()) {
                System.out.println("Please enter Y or N!");
                alreadyLoggedIn();
                return;
            }

            char log_outChoice = input.charAt(0);

            switch (log_outChoice) {
                case 'y': {
                    double_checkLogout();
                    break; // Add break to prevent fall-through
                }
                case 'n': {
                    clientMenu(true);
                    break; // Add break to prevent fall-through
                }
                default: {
                    System.out.println("Please enter a valid option (Y/N)!");
                    alreadyLoggedIn();
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Please enter Y or N!");
            clientMenu_scanner.nextLine(); // Clear the buffer
            alreadyLoggedIn();
        }
    }

    /**
     * Double checks if the user wants to log out
     * Provides a confirmation step to prevent accidental logout
     */
    public static void double_checkLogout() {
        System.out.print("Are you sure you want to log out? (Y/N): ");

        try {
            String input = clientMenu_scanner.next().toLowerCase().trim();
            clientMenu_scanner.nextLine(); // Clear the buffer

            if (input.isEmpty()) {
                System.out.println("Please enter Y or N!");
                double_checkLogout();
                return;
            }

            char log_outChoice2 = input.charAt(0);

            switch (log_outChoice2) {
                case 'y': {
                    System.out.println("Logging out...");
                    // Clear logged-in user information
                    logged_clientID = null;
                    logged_PIN = null;
                    logged_clientName = null;
                    clientMenu(false);
                    break; // Add break to prevent fall-through
                }
                case 'n': {
                    System.out.println("Logout cancelled.");
                    clientMenu(true);
                    break; // Add break to prevent fall-through
                }
                default: {
                    System.out.println("Please enter a valid option (Y/N)!");
                    double_checkLogout();
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Please enter Y or N!");
            clientMenu_scanner.nextLine(); // Clear the buffer
            double_checkLogout();
        }
    }

    /**
     * Asks the client if they want to log in with their newly created account
     * 
     * @return boolean True if client wants to login, false otherwise
     */
    public static boolean loginWithNewAccount() {
        String input;
        char log_inChoice;

        while (true) {
            try {
                System.out.print("\nLogin with new account? (Y/N): ");
                input = clientMenu_scanner.next().toLowerCase().trim();
                clientMenu_scanner.nextLine(); // Clear the buffer

                if (input.isEmpty()) {
                    System.out.println("Please enter Y or N!");
                    continue;
                }

                log_inChoice = input.charAt(0);

                if (log_inChoice == 'y' || log_inChoice == 'n') {
                    break;
                } else {
                    System.out.println("Please enter a valid option (Y/N)!");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter Y or N!");
                clientMenu_scanner.nextLine(); // Clear the buffer
            }
        }

        // Process user choice
        if (log_inChoice == 'y') {
            System.out.println("Proceeding to login...");
            return client_login.clientLogin(); // Return actual login result
        } else {
            System.out.println("Returning to client menu...");
            return false;
        }
    }
}
