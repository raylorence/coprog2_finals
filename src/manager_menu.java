import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Manager Menu class for the DLSL Hotel Reservation System.
 * This class provides functionality for hotel managers, including all receptionist capabilities
 * plus the ability to cancel reservations.
 */
public class manager_menu {

    // Constants for file paths
    static final String CLIENT_FILE = "CLIENT.txt";         // Stores client information
    static final String RESERVATION_FILE = "RESERVATION.txt"; // Legacy file name (not used)
    static final String CHECK_IN_FILE = "CHECKED_IN.txt";   // Stores checked-in guest information
    static final String CANCELLED_FILE = "CANCELLED.txt";   // Stores cancelled reservation information
    static final String RESERVE_FILE = "RESERVE.txt";       // Stores reservation information

    // Scanner for user input in the manager menu
    private static final Scanner manager_scanner = new Scanner(System.in);

    /**
     * Main method for testing the manager menu independently
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        managerMenu();
    }

    /**
     * Displays the manager menu and handles user navigation
     * Provides options for viewing client information, managing reservations,
     * and cancelling reservations
     */
    public static void managerMenu() {
        try {
            byte option = 0;
            boolean validInput = false;

            // Display menu and get user selection with input validation
            while (!validInput) {
                try {
                    System.out.println("\n=== Manager Menu ===");
                    System.out.println("1. View Client Information");
                    System.out.println("2. View Reservation Records");
                    System.out.println("3. View Checked-In Reservations");
                    System.out.println("4. Sort Reservations by Date");
                    System.out.println("5. Filter Reservations with Remaining Balance");
                    System.out.println("6. Check-In Guest");
                    System.out.println("7. Register a Client");
                    System.out.println("8. Create a Reservation for a Client");
                    System.out.println("9. Cancel a Reservation for a Client");
                    System.out.println("0. Exit to Main Menu");
                    System.out.print("Select option: ");

                    option = manager_scanner.nextByte(); 
                    manager_scanner.nextLine(); // clear buffer
                    System.out.println();

                    if (option > 9 || option < 0) {
                        System.out.println("Please enter a valid option (0-9)!");
                        continue;
                    }

                    validInput = true; // Valid input received
                } catch (Exception e) {
                    System.out.println("Please enter a valid option (0-9)!");
                    manager_scanner.nextLine(); // clear buffer
                }
            }

            // Process user selection
            try {
                switch (option) {
                    case 0: { // Exit to main menu
                        System.out.println("Returning to main menu...");
                        return;
                    }
                    case 1: { // View client information
                        hotel_staff_functions.viewClientInfoMenu();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 2: { // View reservation records
                        hotel_staff_functions.viewReservationMenu();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 3: { // View checked-in reservations
                        hotel_staff_functions.viewCheckedInMenu();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 4: { // Sort reservations by date
                        hotel_staff_functions.sortReservationsByDate();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 5: { // Filter reservations with balance
                        hotel_staff_functions.filterReservationsWithBalance();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 6: { // Check-in guest
                        hotel_staff_functions.checkInGuest();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 7: { // Register a client
                        client_register.clientRegistration();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 8: { // Create a reservation for a client
                        reserve_creation.reserveCreation(true);
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    case 9: { // Cancel a reservation for a client
                        cancelReservation();
                        System.out.println("\nPress Enter to continue to menu...");
                        manager_scanner.nextLine();
                        managerMenu(); // Return to manager menu
                        break;
                    }
                    default: { // Should never reach here due to input validation
                        System.out.println("Invalid option! Please enter a number between 0 and 9.");
                        managerMenu(); // Return to manager menu
                        break;
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                manager_scanner.nextLine(); // Clear the buffer
                managerMenu(); // Return to manager menu
            }
        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
            System.err.println("Please check if all required files exist and are accessible.");
        }
    }

    /**
     * Cancels a reservation based on Transaction ID and Client ID
     * 
     * This method performs the following operations:
     * 1. Asks the user for Transaction ID and Client ID to identify the reservation
     * 2. Searches for the reservation in RESERVE.txt
     * 3. Handles different scenarios:
     *    - If reservation has a cancellation request: automatically proceeds with cancellation
     *    - If reservation is checked-in: displays a warning and asks for confirmation
     *    - If reservation has neither: displays a warning and asks for confirmation
     * 4. If cancellation is confirmed:
     *    - Adds a cancellation status to the reservation
     *    - Moves the reservation to CANCELLED.txt
     *    - Removes the reservation from RESERVE.txt
     *    - If checked-in, also removes from CHECKED_IN.txt
     * 
     * @throws IOException If there's an error reading from or writing to files
     */
    public static void cancelReservation() throws IOException {
        System.out.println("\n=== Cancel Reservation ===");

        // Get Transaction ID from user with validation
        System.out.print("Enter Transaction ID (or type 'exit' to cancel): ");
        String transactionId = manager_scanner.nextLine().trim();

        // Allow user to exit the cancellation process
        if (transactionId.equalsIgnoreCase("exit")) {
            System.out.println("Cancellation process aborted.");
            return;
        }

        // Validate transaction ID format (should start with TR)
        if (!transactionId.startsWith("TR")) {
            System.out.println("Invalid Transaction ID format. Transaction IDs start with 'TR'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = manager_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                cancelReservation(); // Retry cancellation
            }
            return;
        }

        // Get Client ID from user with validation
        System.out.print("Enter Client ID (or type 'exit' to cancel): ");
        String clientId = manager_scanner.nextLine().trim();

        // Allow user to exit the cancellation process
        if (clientId.equalsIgnoreCase("exit")) {
            System.out.println("Cancellation process aborted.");
            return;
        }

        // Validate client ID format (should start with CL)
        if (!clientId.startsWith("CL")) {
            System.out.println("Invalid Client ID format. Client IDs start with 'CL'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = manager_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                cancelReservation(); // Retry cancellation
            }
            return;
        }

        try {
            // Open RESERVE.txt file for reading
            File file = new File(RESERVE_FILE);
            Scanner fileScanner = new Scanner(file);
            StringBuilder updatedContent = new StringBuilder(); // Will hold updated content of RESERVE.txt

            // Flags to track reservation status
            boolean foundTransaction = false; // Found matching Transaction ID
            boolean foundClient = false;      // Found matching Client ID
            boolean foundReservation = false; // Found reservation with both matching IDs
            boolean hasCancellationRequest = false; // Reservation has cancellation request
            boolean isCheckedIn = false;      // Reservation is checked-in
            StringBuilder currentBlock = new StringBuilder(); // Current reservation block being processed

            // Read RESERVE.txt line by line
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                currentBlock.append(line).append("\n"); // Add current line to the block being processed

                // Check if current line contains the Transaction ID we're looking for
                if (line.contains("Transaction ID: " + transactionId)) {
                    foundTransaction = true;
                }

                // Check if current line contains the Client ID we're looking for
                if (line.contains("Client ID: " + clientId)) {
                    foundClient = true;
                }

                // Check if reservation has a cancellation request
                if (line.contains("Request for Cancellation")) {
                    hasCancellationRequest = true;
                }

                // Check if reservation is already checked-in
                if (line.contains("Guest Checked-In")) {
                    isCheckedIn = true;
                }

                // End of a reservation block is marked by a line of equal signs
                if (line.contains("========================================================")) {
                    String blockText = currentBlock.toString(); // Complete reservation block

                    // Check if this reservation matches both Transaction ID and Client ID
                    if (foundTransaction && foundClient) {
                        foundReservation = true; // Mark that we found the reservation we're looking for

                        // SCENARIO 1: If reservation has a cancellation request, proceed with cancellation automatically
                        if (hasCancellationRequest) {
                            System.out.println("Reservation has a cancellation request. Proceeding with cancellation.");

                            // Add cancellation status to the reservation by replacing the closing line
                            // This adds "Status: Reservation Cancelled" before the line of equal signs
                            blockText = blockText.replace(
                                    "========================================================",
                                    "Status: Reservation Cancelled\n========================================================"
                            );

                            // Remove the starting line separator to match CANCELLED.txt format
                            if (blockText.startsWith("========================================================\n")) {
                                blockText = blockText.substring("========================================================\n".length());
                            }

                            // Write the modified reservation to CANCELLED.txt (append mode)
                            try (FileWriter cancelledWriter = new FileWriter(CANCELLED_FILE, true)) {
                                cancelledWriter.write(blockText);
                                System.out.println("Reservation moved to CANCELLED.txt");
                            } catch (IOException e) {
                                System.out.println("Error writing to CANCELLED.txt: " + e.getMessage());
                            }

                            // Skip adding this reservation to the updated RESERVE.txt content
                            // This effectively removes it from RESERVE.txt
                            currentBlock.setLength(0); // Clear the current block
                            // Reset all flags for next block
                            foundTransaction = false;
                            foundClient = false;
                            hasCancellationRequest = false;
                            isCheckedIn = false;
                            continue; // Skip to next iteration (don't add this reservation to updatedContent)
                        }
                        // SCENARIO 2: If reservation is checked-in, display warning and ask for confirmation
                        else if (isCheckedIn) {
                            // Since cancelling a checked-in reservation is unusual, warn the user and ask for confirmation
                            System.out.println("WARNING: This reservation is already checked-in.");
                            System.out.print("Do you still want to cancel this reservation? (Y/N): ");
                            String confirm = manager_scanner.nextLine().trim().toLowerCase();

                            // Only proceed if user confirms with 'y'
                            if (confirm.equals("y")) {
                                // Add cancellation status to the reservation by replacing the closing line
                                // This adds "Status: Reservation Cancelled" before the line of equal signs
                                blockText = blockText.replace(
                                        "========================================================",
                                        "Status: Reservation Cancelled\n========================================================"
                                );

                                // Remove the starting line separator to match CANCELLED.txt format
                                if (blockText.startsWith("========================================================\n")) {
                                    blockText = blockText.substring("========================================================\n".length());
                                }

                                // Write the modified reservation to CANCELLED.txt (append mode)
                                try (FileWriter cancelledWriter = new FileWriter(CANCELLED_FILE, true)) {
                                    cancelledWriter.write(blockText);
                                    System.out.println("Reservation moved to CANCELLED.txt");
                                } catch (IOException e) {
                                    System.out.println("Error writing to CANCELLED.txt: " + e.getMessage());
                                }

                                // If reservation is checked-in, also remove it from CHECKED_IN.txt
                                try {
                                    // Open CHECKED_IN.txt file for reading
                                    File checkedInFile = new File(CHECK_IN_FILE);
                                    Scanner checkedInScanner = new Scanner(checkedInFile);
                                    StringBuilder updatedCheckedInContent = new StringBuilder(); // Will hold updated content without the cancelled reservation

                                    // Flags to track reservation in CHECKED_IN.txt
                                    boolean foundCheckedInTransaction = false; // Found matching Transaction ID
                                    boolean foundCheckedInClient = false;      // Found matching Client ID
                                    StringBuilder checkedInBlock = new StringBuilder(); // Current reservation block being processed

                                    // Read CHECKED_IN.txt line by line
                                    while (checkedInScanner.hasNextLine()) {
                                        String checkedInLine = checkedInScanner.nextLine();
                                        checkedInBlock.append(checkedInLine).append("\n"); // Add current line to the block being processed

                                        // Check if current line contains the Transaction ID we're looking for
                                        if (checkedInLine.contains("Transaction ID: " + transactionId)) {
                                            foundCheckedInTransaction = true;
                                        }

                                        // Check if current line contains the Client ID we're looking for
                                        if (checkedInLine.contains("Client ID: " + clientId)) {
                                            foundCheckedInClient = true;
                                        }

                                        // End of a reservation block is marked by a line of equal signs
                                        if (checkedInLine.contains("========================================================")) {
                                            // If this block matches our Transaction ID and Client ID, skip it (don't add to updatedCheckedInContent)
                                            if (foundCheckedInTransaction && foundCheckedInClient) {
                                                System.out.println("Reservation removed from CHECKED_IN.txt");
                                            } else {
                                                // Otherwise, keep this reservation in the updated content
                                                updatedCheckedInContent.append(checkedInBlock);
                                            }

                                            // Reset for next block
                                            checkedInBlock.setLength(0);
                                            foundCheckedInTransaction = false;
                                            foundCheckedInClient = false;
                                        }
                                    }

                                    // Write the updated content back to CHECKED_IN.txt (without the cancelled reservation)
                                    try (FileWriter checkedInWriter = new FileWriter(CHECK_IN_FILE)) {
                                        checkedInWriter.write(updatedCheckedInContent.toString());
                                    }

                                    checkedInScanner.close();
                                } catch (IOException e) {
                                    // Handle errors when updating CHECKED_IN.txt
                                    System.out.println("Error updating CHECKED_IN.txt: " + e.getMessage());
                                }

                                // Skip adding this reservation to the updated content
                                currentBlock.setLength(0);
                                foundTransaction = false;
                                foundClient = false;
                                hasCancellationRequest = false;
                                isCheckedIn = false;
                                continue;
                            } else {
                                System.out.println("Cancellation aborted.");
                            }
                        }
                        // SCENARIO 3: If reservation is not checked-in and has no cancellation request
                        else {
                            // Since there's no cancellation request, warn the user and ask for confirmation
                            System.out.println("WARNING: This reservation does not have a cancellation request.");
                            System.out.print("Do you still want to cancel this reservation? (Y/N): ");
                            String confirm = manager_scanner.nextLine().trim().toLowerCase();

                            // Only proceed if user confirms with 'y'
                            if (confirm.equals("y")) {
                                // Add cancellation status to the reservation by replacing the closing line
                                // This adds "Status: Reservation Cancelled" before the line of equal signs
                                blockText = blockText.replace(
                                        "========================================================",
                                        "Status: Reservation Cancelled\n========================================================"
                                );

                                // Remove the starting line separator to match CANCELLED.txt format
                                if (blockText.startsWith("========================================================\n")) {
                                    blockText = blockText.substring("========================================================\n".length());
                                }

                                // Write the modified reservation to CANCELLED.txt (append mode)
                                try (FileWriter cancelledWriter = new FileWriter(CANCELLED_FILE, true)) {
                                    cancelledWriter.write(blockText);
                                    System.out.println("Reservation moved to CANCELLED.txt");
                                } catch (IOException e) {
                                    System.out.println("Error writing to CANCELLED.txt: " + e.getMessage());
                                }

                                // Skip adding this reservation to the updated RESERVE.txt content
                                // This effectively removes it from RESERVE.txt
                                currentBlock.setLength(0); // Clear the current block
                                // Reset all flags for next block
                                foundTransaction = false;
                                foundClient = false;
                                hasCancellationRequest = false;
                                isCheckedIn = false;
                                continue; // Skip to next iteration (don't add this reservation to updatedContent)
                            } else {
                                // If user doesn't confirm, abort the cancellation
                                System.out.println("Cancellation aborted.");
                            }
                        }
                    }

                    // Add the current block to the updated content (for reservations that aren't being cancelled)
                    updatedContent.append(blockText);

                    // Reset for next block
                    currentBlock.setLength(0);
                    foundTransaction = false;
                    foundClient = false;
                    hasCancellationRequest = false;
                    isCheckedIn = false;
                }
            }

            // Write the updated content back to RESERVE.txt (without the cancelled reservation)
            try (FileWriter writer = new FileWriter(RESERVE_FILE)) {
                writer.write(updatedContent.toString());
            }

            // Close the file scanner
            fileScanner.close();

            // If no reservation was found with the provided IDs, inform the user
            if (!foundReservation) {
                System.out.println("No reservation found with the provided Transaction ID and Client ID.");

                // Offer to search for the reservation
                System.out.print("Would you like to search for reservations? (Y/N): ");
                String searchReservation = manager_scanner.nextLine().trim().toLowerCase();
                if (searchReservation.equals("y")) {
                    hotel_staff_functions.viewReservationMenu();
                }
            }
        } catch (IOException e) {
            // Handle any errors that occur during file operations
            System.out.println("Error processing cancellation: " + e.getMessage());
            System.out.println("Please check if all required files exist and are accessible.");
        }
    }
}
