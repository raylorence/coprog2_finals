import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Client Registration class for the DLSL Hotel Reservation System.
 * This class handles the registration of new clients, including collecting and validating
 * client information, generating a unique client ID, and saving the client information
 * to the client database.
 */
public class client_register {

    // Constants and variables
    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE; // Path to client database file
    private static final int CLIENT_ID_LENGTH = 8; // Length of the random part of client ID

    // Regular expression patterns for validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$"); // Email validation pattern
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(09)\\d{9}$"); // Philippine phone number validation pattern

    // Scanner for user input
    private static final Scanner client_register_sc = new Scanner(System.in);

    // Variables to store client information
    private static String last_name;    // Client's last name
    private static String first_name;   // Client's first name
    private static String address;      // Client's address
    private static String email;        // Client's email address
    private static String phoneNumber;  // Client's phone number
    private static String PIN;          // Client's 6-digit PIN


    /**
     * Main method for testing the client registration independently
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        clientRegistration();
    }

    /**
     * Handles the client registration process
     * Collects client information, validates it, generates a client ID,
     * and saves the information to the client database
     */
    public static void clientRegistration() {
        // Initialize necessary files before starting
        finals_c1a_cabauatan_candelaria_vivas.initializeFiles();

        try {
            System.out.println("\n=== Client Registration ===");
            System.out.println("Welcome to the DLSL Hotel client registration system.");
            System.out.println("Please provide the following information to create your account.");

            // Collect client information (all fields are required for first-time registration)
            registerClient(false, true, true, true, true, true);

            // Verify the information with the client
            boolean infoConfirmed = false;
            do {
                System.out.println("\nPlease review your information for accuracy:");
                infoConfirmed = doubleCheck(last_name, first_name, address, email, phoneNumber, PIN);
            } while (!infoConfirmed);

            // Generate a unique client ID
            String clientId = generateClientId();

            // Save client information to the database
            saveClientToFile(last_name, first_name, address, email, phoneNumber, clientId, PIN);

            // Confirm successful registration
            System.out.println("\n=== Registration Successful! ===");
            System.out.println("Your Client ID is: " + clientId);
            System.out.println("Please keep your Client ID and PIN secure.");
            System.out.println("You will need them to log in to your account.");

        } catch (IOException e) {
            System.err.println("An error occurred during registration: " + e.getMessage());
            System.err.println("Please try again later or contact support.");
        }
    }

    /**
     * Collects and validates client information
     * 
     * @param retry Indicates if this is a retry after validation failure
     * @param name_change Indicates if name information should be collected
     * @param address_change Indicates if address information should be collected
     * @param email_change Indicates if email information should be collected
     * @param phone_change Indicates if phone information should be collected
     * @param PIN_change Indicates if PIN information should be collected
     * @throws IOException If there's an error during the registration process
     */
    private static void registerClient(boolean retry, boolean name_change, boolean address_change, 
                                      boolean email_change, boolean phone_change, boolean PIN_change) throws IOException {
        // Display appropriate header based on whether this is initial registration or a retry
        if (!retry) {
            System.out.println("\n--- Personal Information ---");
        } else {
            System.out.println("\nPlease update the requested information:");
        }



        if (name_change) {
            last_name = "";
            first_name = "";
            System.out.print("Enter your last name: ");
            last_name = client_register_sc.nextLine();
            while (last_name.isEmpty()) {
                System.out.println("Name cannot be empty. Please enter your last name:");
                last_name = client_register_sc.nextLine();
            }

            System.out.print("Enter your first name: ");
            first_name = client_register_sc.nextLine();
            while (first_name.isEmpty()) {
                System.out.println("Name cannot be empty. Please enter your first name:");
                first_name = client_register_sc.nextLine();
            }
        }


        if (address_change) {
            address = "";
            System.out.print("Enter your address: ");
            address = client_register_sc.nextLine();
            while (address.isEmpty()) {
                System.out.println("Address cannot be empty. Please enter your address:");
                address = client_register_sc.nextLine();
            }
        }


        if (email_change) {
            email = "";
            boolean validEmail = false;
            while (!validEmail) {
                System.out.print("Enter your email: ");
                email = client_register_sc.nextLine();
                if (isValidEmail(email)) {
                    validEmail = true;
                } else {
                    System.out.println("Invalid email format. Please enter a valid email address.");
                }
            }
        }


        if (phone_change) {
            phoneNumber = "";
            boolean validPhoneNumber = false;
            while (!validPhoneNumber) {
                System.out.print("Enter your Philippine phone number (e.g., 09123456789): ");
                phoneNumber = client_register_sc.nextLine();
                if (isValidPhoneNumber(phoneNumber)) {
                    validPhoneNumber = true;
                } else {
                    System.out.println("Invalid phone number format. Please use the Philippine format (e.g., 09123456789).");
                }
            }
        }

        if (PIN_change) {
            PIN = "";
            String PINnum = "";
            for (boolean rePIN = false, validPin = false; !validPin; ) {
                String firstPrint = ("Enter your 6-Digit PIN: ");
                String rePrint = ("Re-enter your 6-Digit PIN: ");
                for (byte fail_ctr = 0; !validPin; ) {
                    try {
                        System.out.print(rePIN ? rePrint : firstPrint);
                        PINnum = client_register_sc.nextLine();
                    } catch (Exception e) {
                        System.out.println("Invalid PIN format. Please enter a valid PIN.");
                        client_register_sc.nextLine();
                        continue;
                    }

                    if (rePIN) {
                        if (PIN.equals(PINnum)) {
                            validPin = true;
                        } else {
                            System.out.println("PIN does not match.");
                            fail_ctr++;
                            if (fail_ctr >= 3) {
                                System.out.print("Change PIN? (Y/N): ");
                                char pinchange = client_register_sc.next().toLowerCase().charAt(0);

                                while (pinchange != 'y' && pinchange != 'n') {
                                    System.out.println("Invalid. Please enter (Y/N)");
                                    System.out.print("Change PIN? (Y/N): ");
                                    pinchange = client_register_sc.next().toLowerCase().charAt(0);
                                }

                                if (pinchange == 'y') {
                                    fail_ctr = 0;
                                    rePIN = false;
                                }
                            }
                            continue;
                        }
                    }

                    PIN = PINnum;


                    if (!PINnum.matches("\\d{6}")) {
                        System.out.println("PIN must be 6 digits.");
                        PIN = "";
                        continue;
                    } else {
                        rePIN = true;
                    }
                }
            }
        }


    }

    /**
     * Validates an email address against a standard email pattern
     * 
     * @param email The email address to validate
     * @return boolean True if the email is valid, false otherwise
     */
    private static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            System.out.println("Email cannot be empty.");
            return false;
        }

        Matcher matcher = EMAIL_PATTERN.matcher(email);
        boolean isValid = matcher.matches();

        if (!isValid) {
            System.out.println("Invalid email format. Please use a standard email format (e.g., name@example.com).");
        }

        return isValid;
    }

    /**
     * Validates a Philippine phone number (must start with 09 and have 11 digits total)
     * 
     * @param number The phone number to validate
     * @return boolean True if the phone number is valid, false otherwise
     */
    private static boolean isValidPhoneNumber(String number) {
        if (number == null || number.trim().isEmpty()) {
            System.out.println("Phone number cannot be empty.");
            return false;
        }

        Matcher matcher = PHONE_PATTERN.matcher(number);
        boolean isValid = matcher.matches();

        if (!isValid) {
            System.out.println("Invalid phone number format. Philippine phone numbers must start with '09' and have 11 digits total.");
            System.out.println("Example: 09123456789");
        }

        return isValid;
    }

    /**
     * Generates a unique client ID in the format CL[YEAR][RANDOM_NUMBER]
     * 
     * @return String The generated client ID
     * @throws IOException If there's an error checking if the ID exists
     */
    private static String generateClientId() throws IOException {
        // Get current year
        String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));

        // Generate random part of the ID
        String randomPart = generateRandomNumber();

        // Combine to form client ID
        String clientId = "CL" + year + randomPart;

        // Ensure the ID is unique
        int attempts = 0;
        while (isClientIdExists(clientId)) {
            if (attempts++ > 100) {
                // Avoid infinite loop if there's an issue
                System.out.println("Warning: Having difficulty generating a unique ID. Using timestamp.");
                randomPart = String.valueOf(System.currentTimeMillis() % 100000000);
            } else {
                randomPart = generateRandomNumber();
            }
            clientId = "CL" + year + randomPart;
        }

        return clientId;
    }

    /**
     * Generates a random number string of specified length
     * 
     * @return String The generated random number
     */
    private static String generateRandomNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        // Generate random digits
        for (int i = 0; i < CLIENT_ID_LENGTH; i++) {
            sb.append(random.nextInt(10)); 
        }

        return sb.toString();
    }

    /**
     * Checks if a client ID already exists in the client database
     * 
     * @param clientId The client ID to check
     * @return boolean True if the client ID exists, false otherwise
     * @throws IOException If there's an error reading the client file
     */
    private static boolean isClientIdExists(String clientId) throws IOException {
        File file = new File(CLIENT_FILE);

        // If file doesn't exist, no clients exist yet
        if (!file.exists()) {
            return false; 
        }

        // Check if the client ID exists in the file
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Client ID:")) {
                    String existingClientId = line.substring(line.indexOf(":") + 1).trim();
                    if (existingClientId.equals(clientId)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error checking if client ID exists: " + e.getMessage());
            throw e;
        }

        return false; 
    }

    /**
     * Displays client information and asks for confirmation
     * If information is incorrect, allows the client to change specific fields
     * 
     * @param last_name Client's last name
     * @param first_name Client's first name
     * @param address Client's address
     * @param email Client's email
     * @param phoneNumber Client's phone number
     * @param PIN Client's PIN
     * @return boolean True if information is confirmed, false otherwise
     */
    private static boolean doubleCheck(String last_name, String first_name, String address, String email, String phoneNumber, String PIN) {
        // Display client information for review
        System.out.println("--------------------------");
        System.out.println("Name: " + last_name + ", " + first_name);
        System.out.println("Address: " + address);
        System.out.println("Email: " + email);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("PIN: " + PIN);
        System.out.println("--------------------------");

        // Ask for confirmation
        System.out.print("Is this information correct? (Y/N): ");

        try {
            String input = client_register_sc.next().toLowerCase().trim();
            client_register_sc.nextLine(); // Clear the buffer

            if (input.isEmpty()) {
                System.out.println("Please enter Y or N!");
                return false;
            }

            char change_infochoice = input.charAt(0);

            // Validate input
            while (change_infochoice != 'y' && change_infochoice != 'n') {
                System.out.println("Invalid input. Please enter Y or N.");
                System.out.print("Is this information correct? (Y/N): ");
                input = client_register_sc.next().toLowerCase().trim();
                client_register_sc.nextLine(); // Clear the buffer

                if (!input.isEmpty()) {
                    change_infochoice = input.charAt(0);
                }
            }

            // Process response
            if (change_infochoice == 'y') {
                System.out.println("Information confirmed.");
                return true;
            } else {
                System.out.println("Let's update your information.");
                changeWhichClient();
                return false;
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Please try again.");
            client_register_sc.nextLine(); // Clear the buffer
            return false;
        }
    }

    /**
     * Allows the client to select which information to change
     * Calls registerClient with appropriate parameters based on selection
     */
    private static void changeWhichClient() {
        byte choice = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                // Display menu for information change options
                System.out.println("\n--- Update Information ---");
                System.out.println("Which information would you like to change?");
                System.out.println("1. Name");
                System.out.println("2. Address");
                System.out.println("3. Email");
                System.out.println("4. Phone Number");
                System.out.println("5. PIN");
                System.out.println("6. All Information");
                System.out.print("Enter your choice (1-6): ");

                // Get user input and validate
                choice = client_register_sc.nextByte();
                client_register_sc.nextLine(); // Clear the buffer to prevent input issues

                if (choice > 6 || choice < 1) {
                    System.out.println("Invalid input. Please enter a number between 1 and 6.");
                    continue;
                }

                validInput = true; // Valid input received
            }
            catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 6.");
                client_register_sc.nextLine(); // Clear the buffer to prevent input issues
            }
        }

        // Process user selection
        try {
            switch (choice) {
                case 1: { // Change name
                    System.out.println("\nUpdating name information:");
                    registerClient(true, true, false, false, false, false);
                    break;
                }
                case 2: { // Change address
                    System.out.println("\nUpdating address information:");
                    registerClient(true, false, true, false, false, false);
                    break;
                }
                case 3: { // Change email
                    System.out.println("\nUpdating email information:");
                    registerClient(true, false, false, true, false, false);
                    break;
                }
                case 4: { // Change phone number
                    System.out.println("\nUpdating phone number information:");
                    registerClient(true, false, false, false, true, false);
                    break;
                }
                case 5: { // Change PIN
                    System.out.println("\nUpdating PIN information:");
                    registerClient(true, false, false, false, false, true);
                    break;
                }
                case 6: { // Change all information
                    System.out.println("\nUpdating all information:");
                    registerClient(true, true, true, true, true, true);
                    break;
                }
                default: { // Should never reach here due to input validation
                    System.out.println("Invalid option. No changes made.");
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("An error occurred while updating information: " + e.getMessage());
            System.err.println("Please try again later or contact support.");
        }
    }

    /**
     * Saves client information to the client database file
     * 
     * @param last_name Client's last name
     * @param first_name Client's first name
     * @param address Client's address
     * @param email Client's email
     * @param phoneNumber Client's phone number
     * @param clientId Client's ID
     * @param PIN Client's PIN
     * @throws IOException If there's an error writing to the client file
     */
    private static void saveClientToFile(String last_name, String first_name, String address, 
                                        String email, String phoneNumber, String clientId, 
                                        String PIN) throws IOException {
        try {
            // Open file for appending
            File file = new File(CLIENT_FILE);
            FileWriter fw = new FileWriter(file, true);
            PrintWriter pw = new PrintWriter(fw);

            // Write client information to file
            pw.println("--------------------------");
            pw.println("Client ID: " + clientId);
            pw.println("Name: " + last_name + ", " + first_name);
            pw.println("Address: " + address);
            pw.println("Email: " + email);
            pw.println("Phone Number: " + phoneNumber);
            pw.println("PIN: " + PIN);
            pw.println("--------------------------");

            // Close the file
            pw.close();

            System.out.println("Client information saved successfully.");
        } catch (IOException e) {
            System.err.println("Error saving client information: " + e.getMessage());
            throw e; // Re-throw to be handled by caller
        }
    }
}
