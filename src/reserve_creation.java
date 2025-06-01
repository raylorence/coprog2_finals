import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;

public class reserve_creation {

    private static String clientId = client_menu.logged_clientID;
    private static String clientName = client_menu.logged_clientName;

    private static String transID, reserveDate, checkOutDate;
    private static int facilityNo, totalGuests;
    private static double grandTotal, foodTotal, finalTotal;

    private static final String RESERVE_FILE = "RESERVE.txt";
    private static final int TRANS_ID_LENGTH = 6;
    private static final Scanner reserve_scanner = new Scanner(System.in);
    private static final StringBuilder facilityDetails = new StringBuilder();
    private static final StringBuilder paymentDetails = new StringBuilder();

    public static void main(String[] args) {
        reserveCreation(true);
    }

    // double checks current logged in user
    private static void reEnterClientID() {
        System.out.print("Re-enter Client ID: ");
        String temp_clientId = reserve_scanner.nextLine().trim();

        if (!temp_clientId.equals(client_menu.logged_clientID)) {
            System.out.println("\nClient ID does not match with logged-in account.");
            reEnterClientID();
        }

    }

    public static void reserveCreation(boolean hotel_staff) {

        finals_c1a_cabauatan_candelaria_vivas.initializeFiles();

        System.out.println("========================================================");
        System.out.println("               HOTEL RESERVATION PORTAL                ");
        System.out.println("========================================================");
        System.out.println();

        if (hotel_staff) {
                System.out.print("Staff logged in. Please enter the Client's ID: ");
                String temp_clientId = reserve_scanner.nextLine().trim();
                clientName = client_login.getClientName(temp_clientId);

                if (!clientName.equals("Guest")) {
                    clientId = temp_clientId;
                }
                else {

                    System.out.println("Client ID does not exist.");

                    System.out.println("Enter any key to return to staff menu.");

                    reserve_scanner.nextLine();

                    return; // return to staff menu
                }

        }
        else {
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

    private static String generateTransactionId() throws IOException {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMddyyyy");
        String dateString = dateFormat.format(calendar.getTime());

        String randomPart = generateRandomNumber(TRANS_ID_LENGTH);
        String transId = "TR" + dateString + randomPart;

        while (isTransIdExists(transId)) {
            randomPart = generateRandomNumber(TRANS_ID_LENGTH);
            transId = "TR" + dateString + randomPart;
        }
        return transId;
    }

    private static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private static boolean isTransIdExists(String clientId) throws IOException {
        File file = new File(RESERVE_FILE);
        if (!file.exists()) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Transaction ID:")) {
                    String existingClientId = line.substring(line.indexOf(":") + 1).trim();
                    if (existingClientId.equals(clientId)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void facilityOptions() {
        System.out.println();
        System.out.println("Note: There is an additional PHP 500.00 for every extra person for room accommodation.\n");

        System.out.println("FACILITY     PRICE PER UNIT  MAXIMUM # OF PAX");
        System.out.println("A. Single Room  ₱1,500.00           2");
        System.out.println("B. Double       ₱2,000.00           3");
        System.out.println("C. King         ₱3,000.00           4");
        System.out.println("D. Suite        ₱4,000.00           5");
        System.out.println();


    }

    public static double mealOptions() {
        System.out.println("Which meal set would you like to avail during your stay?:");
        System.out.println("A. Breakfast Only: FREE");
        System.out.println("B. Add Lunch: ₱250 (per person)");
        System.out.println("C. Add Dinner: ₱350 (per person)");
        System.out.println("D. All");

        char foodOption = reserve_scanner.next().charAt(0);
        foodOption = Character.toUpperCase(foodOption);

        int lunchRate = 250;
        int dinnerRate = 350;
        double total_foodrate = 0;

        switch (foodOption) {
            case 'A': {
                System.out.println("A. Breakfast Only: FREE");
                facilityDetails.append("Breakfast: FREE\n");
                return 0;
            }
            case 'B': {
                total_foodrate = totalGuests * lunchRate;
                System.out.println("B. Lunch: ₱250 (per person)");
                facilityDetails.append("Breakfast: FREE\n");
                facilityDetails.append(String.format("Lunch: ₱%.2f\n", total_foodrate));
                return total_foodrate;
            }
            case 'C': {
                total_foodrate = totalGuests * dinnerRate;
                System.out.println("C. Dinner: ₱350 (per person)");
                facilityDetails.append("Breakfast: FREE\n");
                facilityDetails.append(String.format("Dinner: ₱%.2f\n", total_foodrate));
                return total_foodrate;
            }
            case 'D': {
                total_foodrate = totalGuests * (lunchRate + dinnerRate);
                double lunch = totalGuests * lunchRate;
                double dinner = totalGuests * dinnerRate;
                System.out.println("D. All");
                facilityDetails.append("Breakfast: FREE\n");
                facilityDetails.append(String.format("Lunch: ₱%.2f\n", lunch));
                facilityDetails.append(String.format("Dinner: ₱%.2f\n", dinner));
                return total_foodrate;
            }
            default: {
                System.out.println("Invalid option.");
                return 0;
            }
        }
    }


    private static void facilityInfo(String facilityName, int guestNo,
                                    double basePrice, double additional, double totalAmount, int facilityNo) {
        facilityDetails.append("Facility #").append(facilityNo).append(": ").append(facilityName).append("\n");
        facilityDetails.append("Guests: ").append(guestNo).append("\n");
        facilityDetails.append("Base Price: ₱").append(String.format("%.2f", basePrice)).append("\n");
        facilityDetails.append("Additional Charges: ₱").append(String.format("%.2f", additional)).append("\n");
        facilityDetails.append("Meal Options:\n");

        double food = mealOptions();
        totalAmount += food;
        foodTotal += food;

        facilityDetails.append("Subtotal: ₱").append(String.format("%.2f", totalAmount)).append("\n\n");
    }


    private static void paymentOption(char paymentOption, double finalTotal, double amountPaid) {
        if (paymentOption == 'A') {
            double reservationFee = finalTotal * 0.30;
            double balanceDue = finalTotal - reservationFee;

            paymentDetails.append("Payment Option: 30% Reservation Fee\n");
            paymentDetails.append("30% of ₱").append(String.format("%.2f", finalTotal))
                    .append(" = ₱").append(String.format("%.2f", reservationFee)).append("\n");
            paymentDetails.append("Balance Due Upon Check-in: ₱").append(String.format("%.2f", balanceDue)).append("\n");
        } else if (paymentOption == 'B') {
            paymentDetails.append("Payment Option: Full Payment\n");
            paymentDetails.append("Total: ₱").append(String.format("%.2f", finalTotal))
                    .append(" = ₱").append(String.format("%.2f", amountPaid)).append("\n");
            paymentDetails.append("No balance due.\n");
        } else {
            paymentDetails.append("Payment Option: Unknown\n");
        }
    }


    private static void saveReserveToFile() throws IOException {
        File file = new File(RESERVE_FILE);
        FileWriter fw = new FileWriter(file, true);
        PrintWriter pw = new PrintWriter(fw);

        pw.println("========================================================");
        pw.println("Transaction ID: " + transID);
        pw.println("Client ID: " + clientId);
        pw.println("Name: " + clientName);
        pw.println();
        pw.println("Check-in Date: " + reserveDate);
        pw.println("Check-out Date: " + checkOutDate);
        pw.println();
        pw.println("No. of facilities reserved: " + facilityNo);
        pw.println();
        pw.println(facilityDetails);
        pw.println("SUMMARY:");
        pw.println("Total Guests: " + totalGuests);
        pw.println(String.format("Facility Charges: ₱%.2f", grandTotal));
        pw.println(String.format("Meal Charges: ₱%.2f", foodTotal));

        //pw.println(stringbuilder for facilities);
        pw.println(paymentDetails);

        pw.println(String.format("Final Total Amount: ₱%.2f", finalTotal));
        pw.println("========================================================");
        pw.close();
    }
}