import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;

/**
 * Reservation Creation class for the DLSL Hotel Reservation System.
 * This class handles the creation of reservations, including selecting dates,
 * choosing facilities, specifying guests, selecting meal options, and processing payments.
 */
public class reserve_creation {

    // Client information from client_menu
    private static String clientId = client_menu.logged_clientID;    // ID of the client making the reservation
    private static String clientName = client_menu.logged_clientName; // Name of the client making the reservation

    // Reservation details
    private static String transID;      // Transaction ID for the reservation
    private static String reserveDate;  // Check-in date
    private static String checkOutDate; // Check-out date
    private static int facilityNo;      // Number of facilities reserved
    private static int totalGuests;     // Total number of guests

    // Financial details
    private static double grandTotal;   // Total cost of facilities
    private static double foodTotal;    // Total cost of meals
    private static double finalTotal;   // Grand total (facilities + meals)

    // Constants
    private static final String RESERVE_FILE = "RESERVE.txt"; // File to store reservations
    private static final int TRANS_ID_LENGTH = 6;            // Length of random part of transaction ID

    // Scanner for user input
    private static final Scanner reserve_scanner = new Scanner(System.in);

    // StringBuilder objects to store reservation details
    private static final StringBuilder facilityDetails = new StringBuilder(); // Stores facility information
    private static final StringBuilder paymentDetails = new StringBuilder();  // Stores payment information

    /**
     * Main method for testing the reservation creation independently
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        reserveCreation(true);
    }

    /**
     * Verifies the client ID of the currently logged-in user
     * Asks the user to re-enter their client ID for security purposes
     */
    private static void reEnterClientID() {
        System.out.print("For security, please re-enter your Client ID: ");
        String temp_clientId = reserve_scanner.nextLine().trim();

        // Validate that the entered ID matches the logged-in user's ID
        if (temp_clientId.isEmpty()) {
            System.out.println("\nClient ID cannot be empty. Please try again.");
            reEnterClientID();
        } else if (!temp_clientId.equals(client_menu.logged_clientID)) {
            System.out.println("\nClient ID does not match with logged-in account.");
            System.out.println("Please ensure you are entering the correct ID.");
            reEnterClientID();
        } else {
            System.out.println("Client ID verified successfully.");
        }
    }

    /**
     * Handles the reservation creation process
     * Collects reservation details, calculates costs, and saves the reservation
     * 
     * @param hotel_staff Boolean indicating if this method is called by hotel staff (true) or client (false)
     */
    public static void reserveCreation(boolean hotel_staff) {
        // Initialize necessary files before starting
        finals_c1a_cabauatan_candelaria_vivas.initializeFiles();

        // Reset StringBuilder objects for new reservation
        facilityDetails.setLength(0);
        paymentDetails.setLength(0);

        // Display header
        System.out.println("========================================================");
        System.out.println("               HOTEL RESERVATION PORTAL                ");
        System.out.println("========================================================");
        System.out.println();

        // Handle client identification differently based on who is creating the reservation
        if (hotel_staff) {
            // If hotel staff is creating the reservation, they need to specify the client
            System.out.print("Staff logged in. Please enter the Client's ID (or type 'exit' to cancel): ");
            String temp_clientId = reserve_scanner.nextLine().trim();

            // Allow staff to exit the reservation process
            if (temp_clientId.equalsIgnoreCase("exit")) {
                System.out.println("Reservation creation cancelled.");
                return;
            }

            // Validate client ID format (should start with CL)
            if (!temp_clientId.startsWith("CL")) {
                System.out.println("Invalid Client ID format. Client IDs start with 'CL'.");
                System.out.println("Reservation creation cancelled.");

                System.out.println("\nPress Enter to return to staff menu...");
                reserve_scanner.nextLine();
                return;
            }

            // Get client name using the provided ID
            clientName = client_login.getClientName(temp_clientId);

            // Verify that the client exists
            if (!clientName.equals("Guest")) {
                clientId = temp_clientId;
                System.out.println("Creating reservation for client: " + clientName);
            } else {
                System.out.println("Client ID does not exist in the system.");
                System.out.println("Please register the client first or check the ID.");

                System.out.println("\nPress Enter to return to staff menu...");
                reserve_scanner.nextLine();
                return; // Return to staff menu
            }
        } else {
            // If client is creating their own reservation, verify their identity
            reEnterClientID();
        }
        try {

            SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy");
            format.setLenient(false); // strictly enforce date format

            boolean isValid1 = false;
            reserveDate = "";

            while (!isValid1) {
                System.out.print("Enter reservation date (MM/dd/yyyy): ");
                reserveDate = reserve_scanner.nextLine();

                try {
                    Date inputDate = format.parse(reserveDate); // parse input date string to Date object
                    Date today = new Date(); // get current date

                    if (inputDate.before(today)) { // check if input date is before current date
                        System.out.println("Date is in the past. Try again.");
                    } else {
                        isValid1 = true;
                    }
                } catch (ParseException e) { // if input date is invalid
                    System.out.println("Invalid format. Use MM/dd/yyyy.");
                }
            }

            checkOutDate = "";
            boolean isValid2 = false;
            while (!isValid2) {
                System.out.print("Enter check-out date (MM/dd/yyyy): ");
                checkOutDate = reserve_scanner.nextLine();

                try {
                    Date outDate = format.parse(checkOutDate);
                    Date inDate = format.parse(reserveDate);

                    if (!outDate.after(inDate)) { // check if check-out date is after input date
                        System.out.println("Check-out date must be valid.");
                    } else {
                        isValid2 = true;
                    }
                } catch (ParseException e) { // if input date is invalid
                    System.out.println("Invalid format. Use MM/dd/yyyy.");
                }
            }

            // variable declarations
            char facility = ' ';
            int guestNo = 0;
            int maximumGuest = 0;
            double basePrice = 0;
            String facilityName = "";
            int additional = 0;
            double totalAmount = 0;
            foodTotal = 0;
            grandTotal = 0;
            totalGuests = 0;



            while (true) {
                try {
                    facilityOptions();  // displays facility options

                    System.out.print("Enter the number of facilities to reserve: ");
                    facilityNo = reserve_scanner.nextInt(); reserve_scanner.nextLine();

                        char choice;
                        while (true) {
                            System.out.print("Are you sure you want to reserve " + facilityNo + " " + (facilityNo == 1 ? "facility?" : "facilities?") + " (Y/N): ");
                            choice = reserve_scanner.next().toLowerCase().charAt(0);

                            if (choice != 'y' && choice != 'n') {
                                System.out.println("Invalid option. Please enter a valid choice.");
                                continue;
                            }
                            else {
                                break;
                            }
                        }
                        if (choice == 'n') {
                            continue;
                        }
                        else if (choice == 'y') {
                            break;
                        }

                    break; // ends loop if correct
                }
                catch (Exception e) {
                    System.out.println("Invalid option. Please enter a valid number.");
                    reserve_scanner.nextLine();
                    continue; // try again
                }
            }


            for (int i = 0; i < facilityNo; i++) {

                facilityOptions();

                additional = 0;
                while (true) {
                    System.out.print("Enter facility " + (i + 1) + " to reserve [A, B, C, D]: ");
                    facility = reserve_scanner.next().charAt(0);
                    facility = Character.toUpperCase(facility);
                    reserve_scanner.nextLine();

                    if (facility == 'A' || facility == 'B' || facility == 'C' || facility == 'D') {
                        switch (facility) {
                            case 'A':
                                facilityName = "Single Room";
                                basePrice = 1500;
                                maximumGuest = 2;
                                break;
                            case 'B':
                                facilityName = "Double";
                                basePrice = 2000;
                                maximumGuest = 3;
                                break;
                            case 'C':
                                facilityName = "King";
                                basePrice = 3000;
                                maximumGuest = 4;
                                break;
                            case 'D':
                                facilityName = "Suite";
                                basePrice = 4000;
                                maximumGuest = 5;
                                break;
                        }

                        while (true) {

                            try {
                                System.out.print("Enter number of guests: ");
                                guestNo = reserve_scanner.nextInt();
                                reserve_scanner.nextLine();
                                System.out.println();

                                char choice;
                                while (true) {
                                    System.out.print("Are you sure you want to have " + guestNo + " " + (guestNo == 1 ? "guest?" : "guests?") + " (Y/N): ");
                                    choice = reserve_scanner.next().toLowerCase().charAt(0);

                                    if (choice != 'y' && choice != 'n') {
                                        System.out.println("Invalid option. Please enter a valid choice.");
                                        continue;
                                    }
                                    else {
                                        break;
                                    }
                                }
                                if (choice == 'n') {
                                    continue;
                                }
                                else if (choice == 'y') {
                                    break;
                                }

                                break;
                            }
                            catch (Exception e) {
                                System.out.println("Please enter a valid number.");
                                reserve_scanner.nextLine();
                                continue;
                            }
                        }

                        if (guestNo > maximumGuest) {
                            int extra = guestNo - maximumGuest;
                            additional = extra * 500;
                        }

                        totalAmount = basePrice + additional;
                        totalGuests += guestNo;
                        grandTotal += totalAmount;


                        facilityInfo(facilityName, guestNo, basePrice, additional, totalAmount, i + 1);
                        break;
                    } else {
                        System.out.println("Invalid option. Please choose A, B, C, or D only.\n");
                    }
                }
            }


            finalTotal = grandTotal + foodTotal;

            char paymentChoice;
            while (true) {
                System.out.println("Pay the 30% reservation fee or pay full amount?: ");
                System.out.println("A. Pay 30% reservation fee");
                System.out.println("B. Pay full amount reservation fee");
                paymentChoice = reserve_scanner.next().charAt(0);
                paymentChoice = Character.toUpperCase(paymentChoice);

                if (paymentChoice == 'A' || paymentChoice == 'B') {
                    break;
                } else {
                    System.out.println("Invalid option. Please choose A or B only.\n");
                    continue;
                }
            }

            double amountToPay;
            if (paymentChoice == 'A') {
                amountToPay = finalTotal * 0.30;
                System.out.println("You chose to pay 30% reservation fee.");
                System.out.printf("Amount to pay: ₱%.2f\n", amountToPay);
            } else if (paymentChoice == 'B') {
                amountToPay = finalTotal;
                System.out.println("You chose to pay full amount.");
                System.out.printf("Amount to pay: ₱%.2f\n", amountToPay);
            } else {
                System.out.println("Invalid option. Defaulting to full payment.");
                paymentChoice = 'B';
                amountToPay = finalTotal;
            }

            transID = generateTransactionId();

            paymentOption(paymentChoice, finalTotal, amountToPay);

            saveReserveToFile();

            System.out.println("Reservation saved to database.");
            System.out.println();
            System.out.println("Transaction ID: " + transID);
            System.out.println("Thank you for your reservation. Have a great stay!");
            System.out.println("========================================================");
            System.out.println();
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    /**
     * Generates a unique transaction ID in the format TR[DATE][RANDOM_NUMBER]
     * 
     * @return String The generated transaction ID
     * @throws IOException If there's an error checking if the ID exists
     */
    private static String generateTransactionId() throws IOException {
        // Get current date in MMddyyyy format
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMddyyyy");
        String dateString = dateFormat.format(calendar.getTime());

        // Generate random part of the ID
        String randomPart = generateRandomNumber(TRANS_ID_LENGTH);

        // Combine to form transaction ID
        String transId = "TR" + dateString + randomPart;

        // Ensure the ID is unique
        int attempts = 0;
        while (isTransIdExists(transId)) {
            if (attempts++ > 100) {
                // Avoid infinite loop if there's an issue
                System.out.println("Warning: Having difficulty generating a unique ID. Using timestamp.");
                randomPart = String.valueOf(System.currentTimeMillis() % 1000000);
            } else {
                randomPart = generateRandomNumber(TRANS_ID_LENGTH);
            }
            transId = "TR" + dateString + randomPart;
        }

        return transId;
    }

    /**
     * Generates a random number string of specified length
     * 
     * @param length The length of the random number to generate
     * @return String The generated random number
     */
    private static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        // Generate random digits
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }

    /**
     * Checks if a transaction ID already exists in the reservation database
     * 
     * @param transId The transaction ID to check
     * @return boolean True if the transaction ID exists, false otherwise
     * @throws IOException If there's an error reading the reservation file
     */
    private static boolean isTransIdExists(String transId) throws IOException {
        File file = new File(RESERVE_FILE);

        // If file doesn't exist, no reservations exist yet
        if (!file.exists()) {
            return false;
        }

        // Check if the transaction ID exists in the file
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Transaction ID:")) {
                    String existingTransId = line.substring(line.indexOf(":") + 1).trim();
                    if (existingTransId.equals(transId)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error checking if transaction ID exists: " + e.getMessage());
            throw e;
        }

        return false;
    }

    /**
     * Displays the available facility options and their details
     * Shows room types, prices, and maximum number of guests
     */
    public static void facilityOptions() {
        System.out.println("\n--- Available Facilities ---");
        System.out.println("Note: There is an additional ₱500.00 charge for every guest exceeding the maximum capacity.\n");

        System.out.println("FACILITY        PRICE PER NIGHT    MAXIMUM GUESTS");
        System.out.println("A. Single Room  ₱1,500.00          2 persons");
        System.out.println("B. Double       ₱2,000.00          3 persons");
        System.out.println("C. King         ₱3,000.00          4 persons");
        System.out.println("D. Suite        ₱4,000.00          5 persons");
        System.out.println();
    }

    /**
     * Displays meal options and calculates the total cost based on selection
     * 
     * @return double The total cost of selected meals
     */
    public static double mealOptions() {
        System.out.println("\n--- Meal Options ---");
        System.out.println("Please select a meal package for your stay:");
        System.out.println("A. Breakfast Only: FREE");
        System.out.println("B. Breakfast + Lunch: ₱250 per person");
        System.out.println("C. Breakfast + Dinner: ₱350 per person");
        System.out.println("D. All Meals (Breakfast, Lunch, Dinner): ₱600 per person");
        System.out.print("Enter your choice (A/B/C/D): ");

        char foodOption;
        try {
            String input = reserve_scanner.next().toUpperCase().trim();
            reserve_scanner.nextLine(); // Clear the buffer

            if (input.isEmpty()) {
                System.out.println("Invalid option. Defaulting to Breakfast Only (FREE).");
                facilityDetails.append("Breakfast: FREE\n");
                return 0;
            }

            foodOption = input.charAt(0);
        } catch (Exception e) {
            System.out.println("Invalid input. Defaulting to Breakfast Only (FREE).");
            reserve_scanner.nextLine(); // Clear the buffer
            facilityDetails.append("Breakfast: FREE\n");
            return 0;
        }

        // Meal rates
        int lunchRate = 250;
        int dinnerRate = 350;
        double total_foodrate = 0;

        // Calculate cost based on selection
        switch (foodOption) {
            case 'A': {
                System.out.println("You selected: Breakfast Only (FREE)");
                facilityDetails.append("Breakfast: FREE\n");
                return 0;
            }
            case 'B': {
                total_foodrate = totalGuests * lunchRate;
                System.out.println("You selected: Breakfast + Lunch");
                System.out.printf("Lunch cost: ₱%d × %d guests = ₱%.2f\n", lunchRate, totalGuests, total_foodrate);
                facilityDetails.append("Breakfast: FREE\n");
                facilityDetails.append(String.format("Lunch: ₱%.2f\n", total_foodrate));
                return total_foodrate;
            }
            case 'C': {
                total_foodrate = totalGuests * dinnerRate;
                System.out.println("You selected: Breakfast + Dinner");
                System.out.printf("Dinner cost: ₱%d × %d guests = ₱%.2f\n", dinnerRate, totalGuests, total_foodrate);
                facilityDetails.append("Breakfast: FREE\n");
                facilityDetails.append(String.format("Dinner: ₱%.2f\n", total_foodrate));
                return total_foodrate;
            }
            case 'D': {
                double lunch = totalGuests * lunchRate;
                double dinner = totalGuests * dinnerRate;
                total_foodrate = lunch + dinner;
                System.out.println("You selected: All Meals (Breakfast, Lunch, Dinner)");
                System.out.printf("Lunch cost: ₱%d × %d guests = ₱%.2f\n", lunchRate, totalGuests, lunch);
                System.out.printf("Dinner cost: ₱%d × %d guests = ₱%.2f\n", dinnerRate, totalGuests, dinner);
                System.out.printf("Total meal cost: ₱%.2f\n", total_foodrate);
                facilityDetails.append("Breakfast: FREE\n");
                facilityDetails.append(String.format("Lunch: ₱%.2f\n", lunch));
                facilityDetails.append(String.format("Dinner: ₱%.2f\n", dinner));
                return total_foodrate;
            }
            default: {
                System.out.println("Invalid option. Defaulting to Breakfast Only (FREE).");
                facilityDetails.append("Breakfast: FREE\n");
                return 0;
            }
        }
    }


    /**
     * Records facility information and calculates costs
     * 
     * @param facilityName The name of the facility (e.g., Single Room, Double, etc.)
     * @param guestNo The number of guests for this facility
     * @param basePrice The base price of the facility
     * @param additional Additional charges for extra guests
     * @param totalAmount The total amount for the facility
     * @param facilityNo The facility number (for multiple facility reservations)
     */
    private static void facilityInfo(String facilityName, int guestNo,
                                    double basePrice, double additional, double totalAmount, int facilityNo) {
        // Add facility details to the StringBuilder
        facilityDetails.append("Facility #").append(facilityNo).append(": ").append(facilityName).append("\n");
        facilityDetails.append("Guests: ").append(guestNo).append("\n");
        facilityDetails.append("Base Price: ₱").append(String.format("%.2f", basePrice)).append("\n");

        // Add additional charges if any
        if (additional > 0) {
            facilityDetails.append("Additional Charges for Extra Guests: ₱").append(String.format("%.2f", additional)).append("\n");
        } else {
            facilityDetails.append("Additional Charges: ₱0.00\n");
        }

        // Add meal options
        facilityDetails.append("Meal Options:\n");

        // Get meal selection and calculate cost
        System.out.println("\nPlease select meal options for Facility #" + facilityNo + ":");
        double food = mealOptions();
        totalAmount += food;
        foodTotal += food;

        // Add subtotal for this facility
        facilityDetails.append("Subtotal for Facility #").append(facilityNo).append(": ₱")
                     .append(String.format("%.2f", totalAmount)).append("\n\n");

        System.out.println("Facility #" + facilityNo + " details recorded successfully.");
    }

    /**
     * Processes payment options and calculates amounts
     * 
     * @param paymentOption The selected payment option (A for 30% deposit, B for full payment)
     * @param finalTotal The total amount for the reservation
     * @param amountPaid The amount being paid now
     */
    private static void paymentOption(char paymentOption, double finalTotal, double amountPaid) {
        // Process based on payment option
        if (paymentOption == 'A') {
            // 30% reservation fee option
            double reservationFee = finalTotal * 0.30;
            double balanceDue = finalTotal - reservationFee;

            // Record payment details
            paymentDetails.append("Payment Option: 30% Reservation Fee\n");
            paymentDetails.append("Total Reservation Cost: ₱").append(String.format("%.2f", finalTotal)).append("\n");
            paymentDetails.append("30% Deposit Amount: ₱").append(String.format("%.2f", reservationFee)).append("\n");
            paymentDetails.append("Balance Due Upon Check-in: ₱").append(String.format("%.2f", balanceDue)).append("\n");

            System.out.println("\nPayment Summary:");
            System.out.printf("Total Reservation Cost: ₱%.2f\n", finalTotal);
            System.out.printf("30%% Deposit Amount: ₱%.2f\n", reservationFee);
            System.out.printf("Balance Due Upon Check-in: ₱%.2f\n", balanceDue);

        } else if (paymentOption == 'B') {
            // Full payment option
            paymentDetails.append("Payment Option: Full Payment\n");
            paymentDetails.append("Total Reservation Cost: ₱").append(String.format("%.2f", finalTotal)).append("\n");
            paymentDetails.append("Amount Paid: ₱").append(String.format("%.2f", amountPaid)).append("\n");
            paymentDetails.append("Balance Due: ₱0.00 (No balance due)\n");

            System.out.println("\nPayment Summary:");
            System.out.printf("Total Reservation Cost: ₱%.2f\n", finalTotal);
            System.out.printf("Amount Paid: ₱%.2f\n", amountPaid);
            System.out.println("Balance Due: ₱0.00 (No balance due)");

        } else {
            // Should never reach here due to input validation
            paymentDetails.append("Payment Option: Unknown\n");
            paymentDetails.append("Please contact hotel staff for payment clarification.\n");

            System.out.println("\nWarning: Invalid payment option selected.");
            System.out.println("Please contact hotel staff for payment clarification.");
        }
    }

    /**
     * Saves the reservation details to the reservation file
     * 
     * @throws IOException If there's an error writing to the reservation file
     */
    private static void saveReserveToFile() throws IOException {
        try {
            // Open file for appending
            File file = new File(RESERVE_FILE);
            FileWriter fw = new FileWriter(file, true);
            PrintWriter pw = new PrintWriter(fw);

            // Write reservation header
            pw.println("========================================================");
            pw.println("Transaction ID: " + transID);
            pw.println("Client ID: " + clientId);
            pw.println("Name: " + clientName);
            pw.println();

            // Write reservation dates
            pw.println("Check-in Date: " + reserveDate);
            pw.println("Check-out Date: " + checkOutDate);
            pw.println();

            // Write facility information
            pw.println("No. of facilities reserved: " + facilityNo);
            pw.println();
            pw.println(facilityDetails);

            // Write summary
            pw.println("SUMMARY:");
            pw.println("Total Guests: " + totalGuests);
            pw.println(String.format("Facility Charges: ₱%.2f", grandTotal));
            pw.println(String.format("Meal Charges: ₱%.2f", foodTotal));

            // Write payment details
            pw.println(paymentDetails);

            // Write final total and closing line
            pw.println(String.format("Final Total Amount: ₱%.2f", finalTotal));
            pw.println("========================================================");

            // Close the file
            pw.close();

            System.out.println("\nReservation details saved successfully.");

        } catch (IOException e) {
            System.err.println("Error saving reservation: " + e.getMessage());
            throw e; // Re-throw to be handled by caller
        }
    }
}
