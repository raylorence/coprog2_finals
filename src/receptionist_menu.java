import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Receptionist Menu class for the DLSL Hotel Reservation System.
 * This class provides functionality for hotel receptionists, including viewing client information,
 * managing reservations, and checking in guests.
 */
public class receptionist_menu {

    // Constants for file paths
    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE; // Stores client information
    private static final String RESERVE_FILE = "RESERVE.txt";       // Stores reservation information
    private static final String CHECKED_IN_FILE = "CHECKED_IN.txt"; // Stores checked-in guest information

    // Scanner for user input in the receptionist menu
    private static final Scanner receptionist_scanner = new Scanner(System.in);

    /**
     * Displays the receptionist menu and handles user navigation
     * Provides options for viewing client information, managing reservations,
     * and checking in guests
     */
    public static void receptionistMenu() {
        System.out.println("\n=== Receptionist Menu ===");

        byte option = 0;
        boolean validInput = false;

        // Display menu and get user selection with input validation
        while (!validInput) {
            try {
                System.out.println("1. View Client Information");
                System.out.println("2. View Reservation Records");
                System.out.println("3. View Checked-In Reservations");
                System.out.println("4. Sort Reservations by Date");
                System.out.println("5. Filter Reservations with Remaining Balance");
                System.out.println("6. Check-In Guest");
                System.out.println("7. Register a Client");
                System.out.println("8. Create a Reservation for a Client");
                System.out.println("9. Exit to Main Menu");
                System.out.print("Select option: ");

                option = receptionist_scanner.nextByte(); 
                receptionist_scanner.nextLine(); // Clear the buffer
                System.out.println();

                if (option > 9 || option < 1) {
                    System.out.println("Please enter a valid option (1-9)!");
                    continue;
                }

                validInput = true; // Valid input received
            } catch (Exception e) {
                System.out.println("Please enter a valid option (1-9)!");
                receptionist_scanner.nextLine(); // Clear the buffer
            }
        }

        // Process user selection
        switch (option) {
            case 1: { // View client information
                hotel_staff_functions.viewClientInfoMenu();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 2: { // View reservation records
                hotel_staff_functions.viewReservationMenu();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 3: { // View checked-in reservations
                hotel_staff_functions.viewCheckedInMenu();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 4: { // Sort reservations by date
                sortReservationsByDate();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 5: { // Filter reservations with balance
                filterReservationsWithBalance();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 6: { // Check-in guest
                hotel_staff_functions.checkInGuest();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 7: { // Register a client
                client_register.clientRegistration();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 8: { // Create a reservation for a client
                reserve_creation.reserveCreation(true);
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 9: { // Exit to main menu
                System.out.println("Returning to main menu...");
                return; // Return to main menu
            }
            default: { // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter a number between 1 and 9.");
                receptionistMenu(); // Return to receptionist menu
                break;
            }
        }
    }

    /**
     * Reads client file and displays each client's data
     * Used for receptionist to view stored client personal details
     */
    public static void viewClientInformation() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CLIENT_FILE))) {
            System.out.println("\n=== CLIENT INFORMATION ===");
            String line;
            boolean newClient = true;
            int clientCount = 0;

            // Read the file line by line
            while ((line = reader.readLine()) != null) {
                // Check if line is a separator
                if (line.startsWith("--------------------------")) {
                    if (!newClient) {
                        System.out.println("------------------------------");
                    }
                    newClient = true;
                } else {
                    if (newClient) {
                        newClient = false;
                        clientCount++; // Count each client record
                    }
                    System.out.println(line);
                }
            }

            // Display total number of clients
            System.out.println("\nTotal clients: " + clientCount);

        } catch (IOException e) {
            System.err.println("Error reading the client file: " + e.getMessage());
            System.out.println("Please check if the CLIENT.txt file exists and is accessible.");
        }
    }

    /**
     * Reads and prints all reservation records from RESERVE.txt
     * This allows the receptionist to view the current list of reservations
     */
    public static void viewReservationRecords() {
        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println("\n=== RESERVATION RECORDS ===");

            String line;
            int reservationCount = 0;
            boolean inReservation = false;

            // Read the file line by line
            while ((line = reader.readLine()) != null) {
                // Count reservations by tracking the start of each reservation block
                if (line.contains("========================================================")) {
                    if (!inReservation) {
                        inReservation = true;
                        reservationCount++;
                    } else {
                        inReservation = false;
                    }
                }

                System.out.println(line);
            }

            // Display total number of reservations
            System.out.println("\nTotal reservations: " + reservationCount);

        } catch (IOException e) {
            System.out.println("Error reading reservation file: " + e.getMessage());
            System.out.println("Please check if the RESERVE.txt file exists and is accessible.");
        }
    }

    /**
     * Parses and sorts reservation records based on check-in date
     * Displays reservations in chronological order
     */
    public static void sortReservationsByDate() {
        String[] reservations = new String[100]; // Array to store reservation blocks
        int count = 0; // Counter for number of reservations

        try (BufferedReader br = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println("\nReading reservations from file...");

            String line;
            StringBuilder block = new StringBuilder();

            // Read the file and separate into reservation blocks
            while ((line = br.readLine()) != null) {
                if (line.contains("========================================================")) {
                    if (block.length() > 0) {
                        // End of a reservation block, store it
                        reservations[count++] = block.toString();
                    }
                    block.setLength(0); // Reset for next block
                } else {
                    block.append(line).append("\n");
                }
            }

            // Add the last block if there is one
            if (block.length() > 0) {
                reservations[count++] = block.toString();
            }

            if (count == 0) {
                System.out.println("No reservations found to sort.");
                return;
            }

            System.out.println("Found " + count + " reservations. Sorting by check-in date...");

        } catch (IOException e) {
            System.out.println("Error reading reservation file: " + e.getMessage());
            System.out.println("Please check if the RESERVE.txt file exists and is accessible.");
            return;
        }

        // Sort reservations by check-in date using bubble sort
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                try {
                    // Extract dates from reservation blocks
                    Date date1 = extractCheckInDate(reservations[j], sdf);
                    Date date2 = extractCheckInDate(reservations[j + 1], sdf);

                    // Compare dates and swap if needed
                    if (date1 != null && date2 != null && date1.after(date2)) {
                        String temp = reservations[j];
                        reservations[j] = reservations[j + 1];
                        reservations[j + 1] = temp;
                    }
                } catch (ParseException e) {
                    System.out.println("Error parsing date in reservation: " + e.getMessage());
                }
            }
        }

        // Display sorted reservations
        System.out.println();
        System.out.println("=== Sorted Reservations by Check-in Date ===");
        System.out.println();

        // Display each reservation with its check-in date
        for (int i = 0; i < count; i++) {
            try {
                Date checkInDate = extractCheckInDate(reservations[i], sdf);
                if (checkInDate != null) {
                    System.out.println("Check-in Date: " + sdf.format(checkInDate));
                }
            } catch (ParseException e) {
                System.out.println("Check-in Date: Unknown");
            }

            System.out.println(reservations[i]);
            System.out.println("========================================================");
        }

        System.out.println("\nTotal reservations sorted: " + count);
    }

    /**
     * Extracts the check-in date from a reservation block
     * 
     * @param reservation The reservation text block
     * @param sdf The SimpleDateFormat to use for parsing
     * @return Date object representing the check-in date, or null if not found
     * @throws ParseException If the date string cannot be parsed
     */
    private static Date extractCheckInDate(String reservation, SimpleDateFormat sdf) throws ParseException {
        String key = "Check-in Date: ";
        String[] lines = reservation.split("\n");

        for (String line : lines) {
            if (line.startsWith(key)) {
                String dateString = line.substring(key.length()).trim();
                try {
                    return sdf.parse(dateString);
                } catch (ParseException e) {
                    System.out.println("Warning: Invalid date format found: " + dateString);
                    throw e;
                }
            }
        }
        return null;
    }


    /**
     * Reads and prints all checked-in reservation records from CHECKED_IN.txt
     * This allows the receptionist to view the current list of checked-in guests
     */
    public static void viewCheckedInReservations() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CHECKED_IN_FILE))) {
            System.out.println("\n=== CHECKED-IN RESERVATIONS ===");
            System.out.println();

            String line;
            int checkedInCount = 0;
            boolean inReservation = false;

            // Read the file line by line
            while ((line = reader.readLine()) != null) {
                // Count checked-in reservations by tracking the start of each reservation block
                if (line.contains("========================================================")) {
                    if (!inReservation) {
                        inReservation = true;
                        checkedInCount++;
                    } else {
                        inReservation = false;
                    }
                }

                System.out.println(line);
            }

            // Display total number of checked-in reservations
            System.out.println("\nTotal checked-in reservations: " + checkedInCount);

        } catch (IOException e) {
            System.out.println("Error reading checked-in file: " + e.getMessage());
            System.out.println("The CHECKED_IN.txt file may not exist or be empty.");
            System.out.println("This is normal if no guests have checked in yet.");
        }
    }

    /**
     * Identifies and displays reservations with remaining balance
     * Helps staff identify guests who need to make payments upon check-in
     */
    public static void filterReservationsWithBalance() {
        String[] reservations = new String[100]; // Array to store reservation blocks
        double[] withBalances = new double[100]; // Array to store balance amounts
        int count = 0; // Counter for number of reservations with balance

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println();
            System.out.println("=== RESERVATIONS WITH BALANCE ===");
            System.out.println();

            StringBuilder block = new StringBuilder();
            String line;
            double balance = 0;
            boolean hasBalance = false;

            // Read the file and identify reservations with balance
            while ((line = reader.readLine()) != null) {
                block.append(line).append("\n");

                // Check if line contains balance information
                if (line.toLowerCase().contains("balance due upon check-in")) {
                    String[] parts = line.split(":");
                    if (parts.length == 2) {
                        try {
                            // Extract and parse the balance amount
                            String balanceStr = parts[1].replace("₱", "").replace(",", "").trim();
                            balance = Double.parseDouble(balanceStr);
                            hasBalance = true;
                        } catch (NumberFormatException e) {
                            System.out.println("Warning: Could not parse balance amount in line: " + line);
                            balance = 0;
                            hasBalance = true;
                        }
                    }
                }

                // End of a reservation block
                if (line.trim().startsWith("===") && block.toString().split("\n").length > 5) {
                    if (hasBalance) {
                        // Store reservation with balance
                        reservations[count] = block.toString();
                        withBalances[count] = balance;
                        count++;
                    }
                    // Reset for next block
                    block.setLength(0);
                    balance = 0;
                    hasBalance = false;
                }
            }

            // Display results
            if (count == 0) {
                System.out.println("No reservations with balances found.");
            } else {
                System.out.println("Found " + count + " reservations with remaining balance:");
                System.out.println();

                // Sort by balance amount (highest first)
                for (int i = 0; i < count - 1; i++) {
                    for (int j = 0; j < count - 1 - i; j++) {
                        if (withBalances[j] < withBalances[j + 1]) {
                            // Swap balances
                            double tempBalance = withBalances[j];
                            withBalances[j] = withBalances[j + 1];
                            withBalances[j + 1] = tempBalance;

                            // Swap reservations
                            String tempReservation = reservations[j];
                            reservations[j] = reservations[j + 1];
                            reservations[j + 1] = tempReservation;
                        }
                    }
                }

                // Display reservations with balance
                for (int i = 0; i < count; i++) {
                    System.out.println("Balance: ₱" + String.format("%.2f", withBalances[i]));
                    System.out.print(reservations[i]);
                    System.out.println("--------------------------------------------------------");
                }

                System.out.println("\nTotal reservations with balance: " + count);
            }
        } catch (IOException e) {
            System.out.println("Error reading reservation file: " + e.getMessage());
            System.out.println("Please check if the RESERVE.txt file exists and is accessible.");
        }
    }

    /**
     * Checks in a guest based on Transaction ID and Client ID
     * Updates the reservation status and copies it to CHECKED_IN.txt
     */
    public static void checkInGuest() {
        System.out.println("\n=== Check-In Guest ===");

        // Get Transaction ID from user with validation
        System.out.print("Enter Transaction ID (or type 'exit' to cancel): ");
        String transactionId = receptionist_scanner.nextLine().trim();

        // Allow user to exit the check-in process
        if (transactionId.equalsIgnoreCase("exit")) {
            System.out.println("Check-in cancelled.");
            return;
        }

        // Validate transaction ID format (should start with TR)
        if (!transactionId.startsWith("TR")) {
            System.out.println("Invalid Transaction ID format. Transaction IDs start with 'TR'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = receptionist_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                checkInGuest(); // Retry check-in
            }
            return;
        }

        // Get Client ID from user with validation
        System.out.print("Enter Client ID (or type 'exit' to cancel): ");
        String clientId = receptionist_scanner.nextLine().trim();

        // Allow user to exit the check-in process
        if (clientId.equalsIgnoreCase("exit")) {
            System.out.println("Check-in cancelled.");
            return;
        }

        // Validate client ID format (should start with CL)
        if (!clientId.startsWith("CL")) {
            System.out.println("Invalid Client ID format. Client IDs start with 'CL'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = receptionist_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                checkInGuest(); // Retry check-in
            }
            return;
        }

        try {
            // Open RESERVE.txt file for reading
            File file = new File(RESERVE_FILE);
            Scanner fileScanner = new Scanner(file);
            StringBuilder updatedContent = new StringBuilder();

            // Flags to track reservation status
            boolean foundTransaction = false; // Found matching Transaction ID
            boolean foundClient = false;      // Found matching Client ID
            boolean foundReservation = false; // Found reservation with both matching IDs
            boolean hasCancellationRequest = false; // Reservation has cancellation request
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

                // End of a reservation block is marked by a line of equal signs
                if (line.contains("========================================================")) {
                    String blockText = currentBlock.toString(); // Complete reservation block

                    // Check if this reservation matches both Transaction ID and Client ID
                    if (foundTransaction && foundClient) {
                        foundReservation = true; // Mark that we found the reservation we're looking for

                        // Check if reservation is already checked-in
                        if (blockText.contains("Guest Checked-In")) {
                            System.out.println("This guest has already been checked in.");
                        } 
                        // Check if reservation has a cancellation request
                        else if (hasCancellationRequest) {
                            System.out.println("This reservation has a cancellation request pending.");
                            System.out.print("Do you still want to check in this guest? (Y/N): ");
                            String confirm = receptionist_scanner.nextLine().trim().toLowerCase();

                            if (confirm.equals("y")) {
                                // Add check-in status to the reservation
                                blockText = blockText.replace(
                                        "========================================================",
                                        "Status: Guest Checked-In\n========================================================"
                                );
                                System.out.println("Guest successfully checked in despite cancellation request.");

                                // Copy to CHECKED_IN.txt
                                try (FileWriter checkedInWriter = new FileWriter(CHECKED_IN_FILE, true)) {
                                    checkedInWriter.write(blockText);
                                    System.out.println("Reservation copied to CHECKED_IN.txt");
                                } catch (IOException e) {
                                    System.out.println("Error writing to CHECKED_IN.txt: " + e.getMessage());
                                }
                            } else {
                                System.out.println("Check-in cancelled due to pending cancellation request.");
                            }
                        }
                        else {
                            // Add check-in status to the reservation
                            blockText = blockText.replace(
                                    "========================================================",
                                    "Status: Guest Checked-In\n========================================================"
                            );
                            System.out.println("Guest successfully checked in.");

                            // Copy to CHECKED_IN.txt
                            try (FileWriter checkedInWriter = new FileWriter(CHECKED_IN_FILE, true)) {
                                checkedInWriter.write(blockText);
                                System.out.println("Reservation copied to CHECKED_IN.txt");
                            } catch (IOException e) {
                                System.out.println("Error writing to CHECKED_IN.txt: " + e.getMessage());
                            }
                        }
                    }

                    // Add the block to the updated content
                    updatedContent.append(blockText);

                    // Reset for next block
                    currentBlock.setLength(0);
                    foundTransaction = false;
                    foundClient = false;
                    hasCancellationRequest = false;
                }
            }

            // Write the updated content back to RESERVE.txt
            try (FileWriter writer = new FileWriter(RESERVE_FILE)) {
                writer.write(updatedContent.toString());
            }

            fileScanner.close();

            // If no reservation was found, inform the user
            if (!foundReservation) {
                System.out.println("No reservation found with the provided Transaction ID and Client ID.");

                // Offer to search for the reservation
                System.out.print("Would you like to search for this reservation? (Y/N): ");
                String searchReservation = receptionist_scanner.nextLine().trim().toLowerCase();
                if (searchReservation.equals("y")) {
                    hotel_staff_functions.searchForReservation();
                }

                // Offer to check if client exists
                System.out.print("Would you like to check if this client exists? (Y/N): ");
                String checkClient = receptionist_scanner.nextLine().trim().toLowerCase();
                if (checkClient.equals("y")) {
                    hotel_staff_functions.viewClientInfo(clientId);
                }
            }
        } catch (IOException e) {
            System.out.println("Error processing check-in: " + e.getMessage());
            System.out.println("Please check if all required files exist and are accessible.");
        }
    }

    /**
     * Main method for testing the receptionist menu independently
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        receptionistMenu();
    }
}
