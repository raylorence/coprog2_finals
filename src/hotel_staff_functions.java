import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import java.util.InputMismatchException;

/**
 * Hotel Staff Functions class for the DLSL Hotel Reservation System.
 * This class handles all hotel staff operations including login, viewing client information,
 * managing reservations, and checking in guests.
 */
public class hotel_staff_functions {
    // Constants for file paths
    static final String CLIENT_FILE = "CLIENT.txt";         // Stores client information
    static final String CHECKED_IN_FILE = "CHECKED_IN.txt"; // Stores checked-in guest information
    static final String CANCELLED_FILE = "CANCELLED.txt";   // Stores cancelled reservation information
    static final String RESERVE_FILE = "RESERVE.txt";       // Stores reservation information
    static final String HOTEL_STAFF_FILE = "HOTEL_STAFF.txt"; // Stores hotel staff information

    // Scanner for user input in the staff functions
    private static final Scanner staff_scanner = new Scanner(System.in);

    // Variables to store logged-in staff information
    public static String logged_staffID;   // Stores the ID of the currently logged-in staff
    public static String logged_staffName; // Stores the name of the currently logged-in staff
    public static boolean isManager;       // Indicates whether the logged-in staff is a manager


    /**
     * Displays the menu for viewing client information
     * Allows staff to search for specific clients or view all clients
     */
    public static void viewClientInfoMenu() {
        byte option = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                // Display menu options
                System.out.println("\n=== View Client Information Menu ===");
                System.out.println("1. Search for Client");
                System.out.println("2. View All Clients");
                System.out.println("3. Return to Previous Menu");
                System.out.print("Select option: ");

                // Get user input and validate
                option = staff_scanner.nextByte();
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues

                if (option < 1 || option > 3) {
                    System.out.println("Please enter a valid option (1-3)!");
                    continue;
                }

                validInput = true; // Valid input received
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid option (1-3)!");
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues
            }
        }

        // Process user selection
        switch (option) {
            case 1: // Search for specific client
                searchForClient();
                break;
            case 2: // View all clients
                viewClientInformationList();
                break;
            case 3: // Return to previous menu
                System.out.println("Returning to previous menu...");
                return;
            default: // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter a number between 1 and 3.");
                viewClientInfoMenu();
                break;
        }
    }

    /**
     * Handles the process of searching for a specific client
     * Prompts for client ID and displays the client's information
     */
    private static void searchForClient() {
        System.out.print("Enter Client ID (or type 'exit' to cancel): ");
        String clientId = staff_scanner.nextLine().trim();

        // Allow user to exit the search process
        if (clientId.equalsIgnoreCase("exit")) {
            System.out.println("Search cancelled.");
            viewClientInfoMenu(); // Return to client info menu
            return;
        }

        // Validate client ID format (should start with CL)
        if (!clientId.startsWith("CL")) {
            System.out.println("Invalid Client ID format. Client IDs start with 'CL'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                searchForClient(); // Retry search
            } else {
                viewClientInfoMenu(); // Return to client info menu
            }
            return;
        }

        // Search for and display client information
        viewClientInfo(clientId);

        // Return to client info menu after viewing
        System.out.println("\nPress Enter to return to Client Information Menu...");
        staff_scanner.nextLine();
        viewClientInfoMenu();
    }

    /**
     * Reads CLIENT.txt and displays all client data
     * Used by staff to view a list of all registered clients
     */
    public static void viewClientInformationList() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CLIENT_FILE))) {
            System.out.println("\n=== CLIENT INFORMATION ===");
            String line;
            boolean isNewClient = true;
            int clientCount = 0;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("--------------------------")) {
                    if (!isNewClient) {
                        System.out.println("------------------------------");
                    }
                    isNewClient = true;
                } else {
                    if (isNewClient) {
                        isNewClient = false;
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

        // Return to client info menu after viewing
        System.out.println("\nPress Enter to return to Client Information Menu...");
        staff_scanner.nextLine();
        viewClientInfoMenu();
    }

    /**
     * Reads CLIENT.txt and displays a specific client's data based on their client ID
     * 
     * @param clientId The client ID to search for
     */
    public static void viewClientInfo(String clientId) {
        try (BufferedReader reader = new BufferedReader(new FileReader(CLIENT_FILE))) {
            String line;
            boolean found = false;
            System.out.println("\n--- Client Information for ID: " + clientId + " ---");

            while ((line = reader.readLine()) != null) {
                if (line.contains("Client ID: " + clientId)) {
                    found = true;
                    System.out.println(line); // Display client ID line

                    // Display all lines until the end of client record
                    while ((line = reader.readLine()) != null && !line.startsWith("--------------------------")) {
                        // Skip displaying PIN for security reasons if not manager
                        if (!isManager && line.startsWith("PIN: ")) {
                            System.out.println("PIN: ******** (hidden for security)");
                        } else {
                            System.out.println(line);
                        }
                    }
                    System.out.println(line); // Display the closing separator line
                    break;
                }
            }

            if (!found) {
                System.out.println("Client with ID " + clientId + " not found.");
                System.out.println("Please check the Client ID and try again.");
            }
        } catch (IOException e) {
            System.err.println("Error reading the client file: " + e.getMessage());
            System.out.println("Please check if the CLIENT.txt file exists and is accessible.");
        }
    }

    /**
     * Displays the menu for viewing reservation records
     * Allows staff to search for specific reservations, view a client's reservations,
     * or view all reservations
     */
    public static void viewReservationMenu() {
        byte option = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                // Display menu options
                System.out.println("\n=== View Reservation Records Menu ===");
                System.out.println("1. Search for Reservation by Transaction ID");
                System.out.println("2. View a Client's Reservations");
                System.out.println("3. View all Reservations");
                System.out.println("4. Return to Previous Menu");
                System.out.print("Select option: ");

                // Get user input and validate
                option = staff_scanner.nextByte();
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues

                if (option < 1 || option > 4) {
                    System.out.println("Please enter a valid option (1-4)!");
                    continue;
                }

                validInput = true; // Valid input received
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid option (1-4)!");
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues
            }
        }

        // Process user selection
        switch (option) {
            case 1: // Search for reservation by Transaction ID
                searchForReservation();
                break;
            case 2: // View a client's reservations
                viewClientReservations("", true);
                break;
            case 3: // View all reservations
                viewReservationRecords();
                break;
            case 4: // Return to previous menu
                System.out.println("Returning to previous menu...");
                return;
            default: // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter a number between 1 and 4.");
                viewReservationMenu();
                break;
        }

        // Return to reservation menu after viewing
        System.out.println("\nPress Enter to return to Reservation Records Menu...");
        staff_scanner.nextLine();
        viewReservationMenu();
    }

    /**
     * Searches for a reservation by Transaction ID
     * Displays the reservation details if found
     */
    public static void searchForReservation() {
        System.out.print("Enter Transaction ID to search (or type 'exit' to cancel): ");
        String transactionId = staff_scanner.nextLine().trim();

        // Allow user to exit the search process
        if (transactionId.equalsIgnoreCase("exit")) {
            System.out.println("Search cancelled.");
            return;
        }

        // Validate transaction ID format (should start with TR)
        if (!transactionId.startsWith("TR")) {
            System.out.println("Invalid Transaction ID format. Transaction IDs start with 'TR'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                searchForReservation(); // Retry search
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            StringBuilder reservationDetails = new StringBuilder();
            String line;
            int recordCount = 0;

            // Read the file line by line
            while ((line = reader.readLine()) != null) {
                reservationDetails.append(line).append("\n");

                // Check if current line contains the Transaction ID we're looking for
                if (line.contains("Transaction ID: " + transactionId)) {
                    recordCount++;
                }

                // End of a reservation block is marked by a line of equal signs
                if (line.contains("========================================================")) {
                    if (recordCount > 0) {
                        // Found the reservation, display it
                        System.out.println(recordCount + " record(s) found for Transaction ID: " + transactionId);
                        System.out.println();
                        System.out.println(reservationDetails.toString());
                        return;
                    }
                    // Reset for next block
                    reservationDetails.setLength(0);
                }
            }

            // If we get here, no reservation was found
            System.out.println("No reservation found with Transaction ID: " + transactionId);
            System.out.println("Please check the Transaction ID and try again.");

        } catch (IOException e) {
            System.out.println("Error reading reservation file: " + e.getMessage());
            System.out.println("Please check if the RESERVE.txt file exists and is accessible.");
        }
    }

    /**
     * Views all reservations for a specific client by Client ID
     * 
     * @param clientId The client ID to search for (if empty, will prompt for input)
     * @param staff Boolean indicating if this method is called by staff (true) or client (false)
     */
    public static void viewClientReservations(String clientId, boolean staff) {
        // If called by staff, prompt for client ID
        if (staff) {
            System.out.print("Please enter the Client ID to search for (or type 'exit' to cancel): ");
            clientId = staff_scanner.nextLine().trim();

            // Allow user to exit the search process
            if (clientId.equalsIgnoreCase("exit")) {
                System.out.println("Search cancelled.");
                return;
            }

            // Validate client ID format (should start with CL)
            if (!clientId.startsWith("CL")) {
                System.out.println("Invalid Client ID format. Client IDs start with 'CL'.");

                // Give user option to retry or return to menu
                System.out.print("Would you like to try again? (Y/N): ");
                String retry = staff_scanner.nextLine().trim().toLowerCase();
                if (retry.equals("y")) {
                    viewClientReservations("", true); // Retry search
                }
                return;
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            StringBuilder reservationDetails = new StringBuilder();
            String line;
            boolean foundReservation = false;
            int reservationCount = 0;

            // Read the file line by line
            while ((line = reader.readLine()) != null) {
                StringBuilder currentBlock = new StringBuilder();
                boolean foundInBlock = false;

                // Read until the end of the current reservation block
                do {
                    currentBlock.append(line).append("\n");

                    // Check if current line contains the Client ID we're looking for
                    if (line.contains("Client ID: " + clientId)) {
                        foundInBlock = true;
                    }

                    line = reader.readLine();
                } while (line != null && !line.contains("========================================================"));

                // If this block contains the client ID, add it to the results
                if (foundInBlock) {
                    foundReservation = true;
                    reservationCount++;
                    reservationDetails.append(currentBlock.toString());

                    // Add the closing line if we reached the end of the block
                    if (line != null) {
                        reservationDetails.append(line).append("\n");
                    }
                }
            }

            // Display results
            if (foundReservation) {
                System.out.println();
                System.out.println("=== RESERVATIONS FOUND FOR CLIENT ID: " + clientId + " ===");
                System.out.println("Total reservations: " + reservationCount);
                System.out.println();
                System.out.println(reservationDetails.toString());
            } else {
                System.out.println("No reservations found with Client ID: " + clientId);

                // If called by staff, offer to check if client exists
                if (staff) {
                    System.out.print("Would you like to check if this client exists? (Y/N): ");
                    String checkClient = staff_scanner.nextLine().trim().toLowerCase();
                    if (checkClient.equals("y")) {
                        viewClientInfo(clientId);
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading reservation file: " + e.getMessage());
            System.out.println("Please check if the RESERVE.txt file exists and is accessible.");
        }
    }

    /**
     * Reads and prints all reservation records from RESERVE.txt
     * Displays a count of total reservations
     */
    public static void viewReservationRecords() {
        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println();
            System.out.println("=== RESERVATION RECORDS ===");
            System.out.println();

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
     * Main method for testing the hotel staff functions independently
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        staffLoginMenu();
    }

    /**
     * Displays the hotel staff login menu and handles user navigation
     * 
     * @return boolean True if login is successful, false otherwise
     */
    public static boolean staffLoginMenu() {
        byte choice = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                // Display menu options
                System.out.println("\n=== Hotel Staff Login Menu ===");
                System.out.println("1. Login");
                System.out.println("2. Return to Main Menu");
                System.out.print("Select option: ");

                // Get user input and validate
                choice = staff_scanner.nextByte();
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues

                if (choice > 2 || choice < 1) {
                    System.out.println("Please enter a valid option (1-2)!");
                    continue; // Try again
                }

                validInput = true; // Valid input received
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid option (1-2)!");
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues
            }
        }

        // Process user selection
        switch (choice) {
            case 1: // Attempt login
                return staffLogin();
            case 2: // Return to main menu
                System.out.println("Returning to main menu...");
                return false;
            default: // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter 1 or 2.");
                return staffLoginMenu();
        }
    }

    /**
     * Handles the staff login process
     * Prompts for staff ID and PIN, then authenticates against the staff database
     * 
     * @return boolean True if login is successful, false otherwise
     */
    public static boolean staffLogin() {
        System.out.println("\n=== Staff Login ===");

        // Get staff ID
        System.out.print("Enter Staff ID (or type 'exit' to cancel): ");
        String staffId = staff_scanner.nextLine().trim();

        // Allow user to exit the login process
        if (staffId.equalsIgnoreCase("exit")) {
            System.out.println("Login cancelled.");
            return false;
        }

        // Validate staff ID format (should start with ST)
        if (!staffId.startsWith("ST")) {
            System.out.println("Invalid Staff ID format. Staff IDs start with 'ST'.");
            System.out.println("Please try again or contact system administrator.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                return staffLogin(); // Retry login
            }
            return false; // Return to menu
        }

        // Get PIN
        System.out.print("Enter PIN (or type 'exit' to cancel): ");
        String pin = staff_scanner.nextLine().trim();

        // Allow user to exit the login process
        if (pin.equalsIgnoreCase("exit")) {
            System.out.println("Login cancelled.");
            return false;
        }

        // Validate PIN format (should be 4 digits)
        if (!pin.matches("\\d{4}")) {
            System.out.println("Invalid PIN format. Staff PIN should be 4 digits.");
            System.out.println("Please try again or contact system administrator.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                return staffLogin(); // Retry login
            }
            return false; // Return to menu
        }

        // Authenticate staff
        if (authenticateStaff(staffId, pin)) {
            String staffName = getStaffName(staffId);
            System.out.println("\nLogin successful! Welcome, " + staffName);

            // Direct to appropriate menu based on manager status
            if (isManager) {
                System.out.println("Accessing Manager Menu...");
                manager_menu.managerMenu();
            } else {
                System.out.println("Accessing Receptionist Menu...");
                receptionist_menu.receptionistMenu();
            }
            return true;
        } else {
            System.out.println("\nInvalid Staff ID or PIN. Please try again.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                return staffLogin(); // Retry login
            }
            return false; // Return to menu
        }
    }

    /**
     * Authenticates the staff by checking if the provided credentials match the stored data
     * 
     * @param staffId The staff ID to authenticate
     * @param pin The PIN to authenticate
     * @return boolean True if authentication is successful, false otherwise
     */
    public static boolean authenticateStaff(String staffId, String pin) {
        try (Scanner fileScanner = new Scanner(new File(HOTEL_STAFF_FILE))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.startsWith("Staff ID: " + staffId)) {
                    // Found the staff, now check PIN
                    while (fileScanner.hasNextLine()) {
                        String nextLine = fileScanner.nextLine();
                        if (nextLine.startsWith("PIN: ")) {
                            String storedPin = nextLine.substring(5).trim();
                            if (pin.equals(storedPin)) {
                                // Store staff ID in global variable
                                logged_staffID = staffId;

                                // Check if staff is a manager
                                while (fileScanner.hasNextLine()) {
                                    String roleLine = fileScanner.nextLine();
                                    if (roleLine.startsWith("Manager: ")) {
                                        String managerStatus = roleLine.substring(9).trim();
                                        isManager = managerStatus.equalsIgnoreCase("Yes");
                                        break;
                                    }
                                    if (roleLine.startsWith("--------------------------")) {
                                        break; // End of staff record
                                    }
                                }
                            }
                            return pin.equals(storedPin);
                        }
                        if (nextLine.startsWith("--------------------------")) {
                            break; // End of staff record
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Staff database not found.");
            System.out.println("Error details: " + e.getMessage());
        }
        return false;
    }

    /**
     * Retrieves the name of the staff with the given staff ID
     * 
     * @param staffId The staff ID to look up
     * @return String The staff's name, or "Staff" if not found
     */
    public static String getStaffName(String staffId) {
        try (Scanner fileScanner = new Scanner(new File(HOTEL_STAFF_FILE))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.startsWith("Staff ID: " + staffId)) {
                    // Get the next line which contains the name
                    if (fileScanner.hasNextLine()) {
                        String nameLine = fileScanner.nextLine();
                        if (nameLine.startsWith("Name: ")) {
                            String staffName = nameLine.substring(6).trim();
                            // Store staff name in global variable
                            logged_staffName = staffName;
                            return staffName;
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Staff database not found.");
            System.out.println("Error details: " + e.getMessage());
        }
        return "Staff";
    }

    /**
     * Displays the menu for viewing checked-in reservations
     * Allows staff to search for specific checked-in reservations, view a client's checked-in reservations,
     * or view all checked-in reservations
     */
    public static void viewCheckedInMenu() {
        byte option = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                // Display menu options
                System.out.println("\n=== View Checked-In Reservation Records Menu ===");
                System.out.println("1. Search for Checked-In Reservation by Transaction ID");
                System.out.println("2. View a Client's Checked-In Reservations");
                System.out.println("3. View all Checked-In Reservations");
                System.out.println("4. Return to Previous Menu");
                System.out.print("Select option: ");

                // Get user input and validate
                option = staff_scanner.nextByte();
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues

                if (option < 1 || option > 4) {
                    System.out.println("Please enter a valid option (1-4)!");
                    continue;
                }

                validInput = true; // Valid input received
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid option (1-4)!");
                staff_scanner.nextLine(); // Clear the buffer to prevent input issues
            }
        }

        // Process user selection
        switch (option) {
            case 1: // Search for checked-in reservation by Transaction ID
                searchForCheckedInReservation();
                break;
            case 2: // View a client's checked-in reservations
                viewClientsCheckInReservation();
                break;
            case 3: // View all checked-in reservations
                viewCheckedInReservations();
                break;
            case 4: // Return to previous menu
                System.out.println("Returning to previous menu...");
                return;
            default: // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter a number between 1 and 4.");
                viewCheckedInMenu();
                break;
        }

        // Return to checked-in menu after viewing
        System.out.println("\nPress Enter to return to Checked-In Reservations Menu...");
        staff_scanner.nextLine();
        viewCheckedInMenu();
    }

    /**
     * Searches for a checked-in reservation by Transaction ID
     * Displays the reservation details if found
     */
    public static void searchForCheckedInReservation() {
        System.out.print("Enter Transaction ID to search (or type 'exit' to cancel): ");
        String transactionId = staff_scanner.nextLine().trim();

        // Allow user to exit the search process
        if (transactionId.equalsIgnoreCase("exit")) {
            System.out.println("Search cancelled.");
            return;
        }

        // Validate transaction ID format (should start with TR)
        if (!transactionId.startsWith("TR")) {
            System.out.println("Invalid Transaction ID format. Transaction IDs start with 'TR'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                searchForCheckedInReservation(); // Retry search
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(CHECKED_IN_FILE))) {
            StringBuilder reservationDetails = new StringBuilder();
            String line;
            int recordCount = 0;

            // Read the file line by line
            while ((line = reader.readLine()) != null) {
                reservationDetails.append(line).append("\n");

                // Check if current line contains the Transaction ID we're looking for
                if (line.contains("Transaction ID: " + transactionId)) {
                    recordCount++;
                }

                // End of a reservation block is marked by a line of equal signs
                if (line.contains("========================================================")) {
                    if (recordCount > 0) {
                        // Found the reservation, display it
                        System.out.println(recordCount + " checked-in record(s) found for Transaction ID: " + transactionId);
                        System.out.println();
                        System.out.println(reservationDetails.toString());
                        return;
                    }
                    // Reset for next block
                    reservationDetails.setLength(0);
                }
            }

            // If we get here, no reservation was found
            System.out.println("No checked-in reservation found with Transaction ID: " + transactionId);

            // Offer to check regular reservations
            System.out.print("Would you like to check if this reservation exists but is not checked in? (Y/N): ");
            String checkReservation = staff_scanner.nextLine().trim().toLowerCase();
            if (checkReservation.equals("y")) {
                searchForReservation();
            }

        } catch (IOException e) {
            System.out.println("Error reading checked-in file: " + e.getMessage());
            System.out.println("Please check if the CHECKED_IN.txt file exists and is accessible.");
        }
    }

    /**
     * Views all checked-in reservations for a specific client by Client ID
     * Displays the checked-in reservation details if found
     */
    public static void viewClientsCheckInReservation() {
        System.out.print("Please enter the Client ID to search for (or type 'exit' to cancel): ");
        String clientId = staff_scanner.nextLine().trim();

        // Allow user to exit the search process
        if (clientId.equalsIgnoreCase("exit")) {
            System.out.println("Search cancelled.");
            return;
        }

        // Validate client ID format (should start with CL)
        if (!clientId.startsWith("CL")) {
            System.out.println("Invalid Client ID format. Client IDs start with 'CL'.");

            // Give user option to retry or return to menu
            System.out.print("Would you like to try again? (Y/N): ");
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                viewClientsCheckInReservation(); // Retry search
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(CHECKED_IN_FILE))) {
            StringBuilder reservationDetails = new StringBuilder();
            String line;
            boolean foundCheckIn = false;
            int checkedInCount = 0;

            // Read the file line by line
            while ((line = reader.readLine()) != null) {
                StringBuilder currentBlock = new StringBuilder();
                boolean foundInBlock = false;

                // Read until the end of the current reservation block
                do {
                    currentBlock.append(line).append("\n");

                    // Check if current line contains the Client ID we're looking for
                    if (line.contains("Client ID: " + clientId)) {
                        foundInBlock = true;
                    }

                    line = reader.readLine();
                } while (line != null && !line.contains("========================================================"));

                // If this block contains the client ID, add it to the results
                if (foundInBlock) {
                    foundCheckIn = true;
                    checkedInCount++;
                    reservationDetails.append(currentBlock.toString());

                    // Add the closing line if we reached the end of the block
                    if (line != null) {
                        reservationDetails.append(line).append("\n");
                    }
                }
            }

            // Display results
            if (foundCheckIn) {
                System.out.println();
                System.out.println("=== CHECKED-IN RESERVATIONS FOR CLIENT ID: " + clientId + " ===");
                System.out.println("Total checked-in reservations: " + checkedInCount);
                System.out.println();
                System.out.println(reservationDetails.toString());
            } else {
                System.out.println("No checked-in reservations found with Client ID: " + clientId);

                // Offer to check regular reservations
                System.out.print("Would you like to check if this client has any non-checked-in reservations? (Y/N): ");
                String checkReservations = staff_scanner.nextLine().trim().toLowerCase();
                if (checkReservations.equals("y")) {
                    viewClientReservations(clientId, false);
                }

                // Offer to check if client exists
                System.out.print("Would you like to check if this client exists? (Y/N): ");
                String checkClient = staff_scanner.nextLine().trim().toLowerCase();
                if (checkClient.equals("y")) {
                    viewClientInfo(clientId);
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading checked-in file: " + e.getMessage());
            System.out.println("Please check if the CHECKED_IN.txt file exists and is accessible.");
        }
    }

    /**
     * Reads and prints all checked-in reservation records from CHECKED_IN.txt
     * Displays a count of total checked-in reservations
     */
    public static void viewCheckedInReservations() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CHECKED_IN_FILE))) {
            System.out.println();
            System.out.println("=== CHECKED-IN RESERVATIONS ===");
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
        System.out.print("Enter Transaction ID (or type 'exit' to cancel): ");
        String transactionId = staff_scanner.nextLine().trim();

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
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                checkInGuest(); // Retry check-in
            }
            return;
        }

        System.out.print("Enter Client ID (or type 'exit' to cancel): ");
        String clientId = staff_scanner.nextLine().trim();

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
            String retry = staff_scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y")) {
                checkInGuest(); // Retry check-in
            }
            return;
        }

        try {
            File file = new File(RESERVE_FILE);
            Scanner fileScanner = new Scanner(file);
            StringBuilder updatedContent = new StringBuilder();

            boolean foundTransaction = false;
            boolean foundClient = false;
            boolean foundReservation = false;
            boolean hasCancellationRequest = false;
            StringBuilder currentBlock = new StringBuilder();

            // Read RESERVE.txt line by line
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                currentBlock.append(line).append("\n");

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
                    String blockText = currentBlock.toString();

                    // Check if this reservation matches both Transaction ID and Client ID
                    if (foundTransaction && foundClient) {
                        // Check if reservation is already checked-in
                        if (blockText.contains("Guest Checked-In")) {
                            System.out.println("This guest has already been checked in.");
                        } 
                        // Check if reservation has a cancellation request
                        else if (hasCancellationRequest) {
                            System.out.println("This reservation has a cancellation request pending.");
                            System.out.print("Do you still want to check in this guest? (Y/N): ");
                            String confirm = staff_scanner.nextLine().trim().toLowerCase();

                            if (confirm.equals("y")) {
                                // Add check-in status to the reservation
                                blockText = blockText.replace(
                                        "========================================================",
                                        "Status: Guest Checked-In\n========================================================"
                                );
                                foundReservation = true;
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
                            foundReservation = true;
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
                String searchReservation = staff_scanner.nextLine().trim().toLowerCase();
                if (searchReservation.equals("y")) {
                    searchForReservation();
                }

                // Offer to check if client exists
                System.out.print("Would you like to check if this client exists? (Y/N): ");
                String checkClient = staff_scanner.nextLine().trim().toLowerCase();
                if (checkClient.equals("y")) {
                    viewClientInfo(clientId);
                }
            }
        } catch (IOException e) {
            System.out.println("Error processing check-in: " + e.getMessage());
            System.out.println("Please check if all required files exist and are accessible.");
        }
    }
}
