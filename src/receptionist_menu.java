import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class receptionist_menu {

    // Reference to external client file and scanner from another class
    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE;
    private static final String RESERVE_FILE = "RESERVE.txt";
    private static final String CHECKED_IN_FILE = "CHECKED_IN.txt";
    private static final Scanner receptionist_scanner = new Scanner(System.in);

    // Main menu for receptionist
    public static void receptionistMenu() {
        System.out.println("\n=== Receptionist Menu ===");

        byte option = 0;
        do {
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
                option = receptionist_scanner.nextByte(); receptionist_scanner.nextLine();

                System.out.println();

                if (option > 9 || option < 1) {
                    System.out.println("Please enter a valid option!");
                    continue;
                }
            } catch (Exception e) {
                System.out.println("Please enter a valid option!");
                receptionist_scanner.nextLine(); // clear buffer
            }
        } while (option > 9 || option < 1);



        switch (option) {
            case 1: {

                hotel_staff_functions.viewClientInfoMenu();

                System.out.println("Enter any key to continue to menu");
                receptionist_scanner.nextLine();

                receptionistMenu();
                break;
            }
            case 2: {

                hotel_staff_functions.viewReservationMenu();

                System.out.println("Enter any key to continue to menu");
                receptionist_scanner.nextLine();

                receptionistMenu();
                break;
            }
            case 3: {

                hotel_staff_functions.viewCheckedInMenu();

                System.out.println("Enter any key to continue to menu");
                receptionist_scanner.nextLine();

                receptionistMenu();
                break;
            }
            case 4: {
                sortReservationsByDate();

                System.out.println("Enter any key to continue to menu");
                receptionist_scanner.nextLine();

                receptionistMenu();
                break;
            }
            case 5: {
                filterReservationsWithBalance();

                System.out.println("Enter any key to continue to menu");
                receptionist_scanner.nextLine();

                receptionistMenu();
                break;
            }
            case 6: {
                hotel_staff_functions.checkInGuest();

                System.out.println("Enter any key to continue to menu");
                receptionist_scanner.nextLine();

                receptionistMenu();
                break;
            }
            case 7: {
                client_register.clientRegistration();
                receptionistMenu();
                break;
            }
            case 8: {
                reserve_creation.reserveCreation(true);
                receptionistMenu();
                break;
            }
            case 9: {

                return; // return to main menu
            }
            default: {
                System.out.println("Invalid option!");
            }
        }
    }

    /* VIEW CLIENT INFORMATION
     Reads client file and displays each client's data
     Used for receptionist to view stored client personal details
     */
    public static void viewClientInformation() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CLIENT_FILE))) {
            System.out.println("=== CLIENT INFORMATION ===");
            String line;
            boolean newClient = true;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("--------------------------")) {
                    if (!newClient) {
                        System.out.println("------------------------------");
                    }
                    newClient = true;
                } else {
                    if (newClient) {
                        newClient = false;
                    }
                    System.out.println(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }

    /* VIEW RESERVATION RECORDS
     Reads and prints all reservation records from text file
     This allows the receptionist to view the current list of reservations
    */
    public static void viewReservationRecords(){

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println("== RESERVATION RECORDS ===");

            Scanner sc = new Scanner(reader);

            while (sc.hasNextLine()) {
                String data = sc.nextLine();
                System.out.println(data);
            }


            
            sc.close();
        } catch (IOException e) {
            System.out.println("File not found!");
            e.printStackTrace();
        }

    }

    // Parses and sorts reservation records based on reservation date
    // Allows receptionist to view reservations in chronological order
    public static void sortReservationsByDate() {

        String[] reservations = new String[100];
        int count = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(RESERVE_FILE))) {
            String line;
            String block = "";

            while ((line = br.readLine()) != null) {
                if (line.contains("========================================================")) {
                    if (!block.trim().isEmpty()) {
                        reservations[count] = block;
                        count++;
                    }
                    block = "";
                } else {
                    block += line + "\n";
                }
            }

            if (!block.trim().isEmpty()) {
                reservations[count] = block;
                count++;
            }
        } catch (IOException e) {
            System.out.println("Error reading file.");
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");

        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                try {
                    Date d1 = DFR(reservations[j], sdf);
                    Date d2 = DFR(reservations[j + 1], sdf);

                    if (d1 != null && d2 != null) {
                        if (d1.after(d2)) {
                            String temp = reservations[j];
                            reservations[j] = reservations[j + 1];
                            reservations[j + 1] = temp;
                        }
                    }
                } catch (ParseException e) {

                }
            }
        }

        
        System.out.println("=== Sorted Reservations by Check-in Date ===");
        for (int i = 0; i < count; i++) {
            System.out.println(reservations[i]);
            System.out.println("========================================================");
        }
    }

    // Get ang Check-in Date from reservation
    private static Date DFR(String reservation, SimpleDateFormat sdf) throws ParseException {
        String key = "Check-in Date: ";
        String[] lines = reservation.split("\n");

        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith(key)) {
                String dateString = lines[i].substring(key.length()).trim();
                return sdf.parse(dateString);
            }
        }
        return null;
    }

    
    /* VIEW CHECKED-IN RESERVATIONS
     Prints all checked-in reservation records from CHECKED_IN.txt
     This allows the receptionist to view the current list of checked-in guests (after dumaan sa option 6)
    */
    public static void viewCheckedInReservations() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CHECKED_IN_FILE))) {
            System.out.println("=== CHECKED-IN RESERVATIONS ===");

            Scanner sc = new Scanner(reader);

            while (sc.hasNextLine()) {
                String data = sc.nextLine();
                System.out.println(data);
            }

            sc.close();
        } catch (IOException e) {
            System.out.println("File not found or empty!");
            e.printStackTrace();
        }
    }




    // Helps receptionist identify guests who have minimal or no payment
    public static void filterReservationsWithBalance() {

        String[] reservations = new String[100];
        double[] balances = new double[100];
        int count = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println("=== RESERVATIONS WITH BALANCE ===");

            StringBuilder block = new StringBuilder();
            String line;
            double balance = 0;
            boolean hasBalance = false;

            while ((line = reader.readLine()) != null) {
                block.append(line).append("\n");

                if (line.toLowerCase().contains("balance due upon check-in")) {
                    String[] parts = line.split(":");
                    if (parts.length == 2) {
                        try {
                            String balanceStr = parts[1].replace("₱", "").replace(",", "").trim();
                            balance = Double.parseDouble(balanceStr);
                            hasBalance = true;
                        } catch (NumberFormatException e) {
                            balance = 0;
                            hasBalance = true;
                        }
                    }
                }

                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");

                for (int i = 0; i < count - 1; i++) {
                    for (int j = 0; j < count - 1 - i; j++) {
                        try {
                            Date d1 = DFR(reservations[j], sdf);
                            Date d2 = DFR(reservations[j + 1], sdf);

                            if (d1 != null && d2 != null) {
                                if (d1.after(d2)) {
                                    String temp = reservations[j];
                                    reservations[j] = reservations[j + 1];
                                    reservations[j + 1] = temp;
                                }
                            }
                        } catch (ParseException e) {

                        }
                    }
                }

                if (line.trim().startsWith("===") && block.toString().split("\n").length > 5) {
                    if (hasBalance) {
                        reservations[count] = block.toString();
                        balances[count] = balance;
                        count++;
                    }
                    block.setLength(0);
                    balance = 0;
                    hasBalance = false;
                }
            }

            if (count == 0) {
                System.out.println("No reservations with balances found.");
            } else {
                // place the ung recently reservation to oldest int i = count - 1; i >= 0; i--
                for (int i = 0; i < count; i++) {
                    System.out.print(reservations[i]);
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading file.");
            e.printStackTrace();
        }
    }
    

    // Searches for reservation by Transaction ID and Client ID and adds "Checked-In" status
    // Used during guest arrival to officially log their check-in and copy to CHECKED_IN.txt
    public static void checkInGuest() {
        receptionist_scanner.nextLine(); // clear buffer

        System.out.print("Enter Transaction ID: ");
        String transactionId = receptionist_scanner.nextLine().trim();

        System.out.print("Enter Client ID: ");
        String clientId = receptionist_scanner.nextLine().trim();

        try {
            File file = new File(RESERVE_FILE);
            Scanner fileScanner = new Scanner(file);
            StringBuilder newContent = new StringBuilder();

            boolean foundTransaction = false;
            boolean foundClient = false;
            boolean found_reservation = false;
            StringBuilder currentBlock = new StringBuilder();

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                currentBlock.append(line).append("\n");

                // Check if this block contains the Transaction ID
                if (line.contains("Transaction ID: " + transactionId)) {
                    foundTransaction = true;
                }

                // Check if this block contains the Client ID
                if (line.contains("Client ID: " + clientId)) {
                    foundClient = true;
                }

                
                if (line.contains("========================================================")) {
                    String blockText = currentBlock.toString();

                    // Only proceed if both Transaction ID and Client ID match
                    if (foundTransaction && foundClient) {
                        if (blockText.contains("Guest Checked-In")) {
                            System.out.println("This guest has already been checked in.");

                        } else {
                            // Add check-in status 
                            blockText = blockText.replace(
                                    "========================================================",
                                    "Status: Guest Checked-In\n========================================================"
                            );
                            found_reservation = true;
                            System.out.println("Guest successfully checked in.");

                            // add the reservation to CHECKED_IN.txt
                            try {
                                FileWriter checkedInWriter = new FileWriter(CHECKED_IN_FILE, true);
                                checkedInWriter.write(blockText);
                                checkedInWriter.close();
                                System.out.println("Reservation copied to CHECKED_IN.txt");
                            } catch (IOException e) {
                                System.out.println("Error writing to CHECKED_IN.txt");
                                e.printStackTrace();
                            }
                        }
                    }

                    newContent.append(blockText);
                    currentBlock.setLength(0); 
                    foundTransaction = false;
                    foundClient = false;
                }
            }

            // update the content in the file
            FileWriter writer = new FileWriter(RESERVE_FILE);
            writer.write(newContent.toString());
            writer.close();
            fileScanner.close();

            if (!found_reservation) {
                System.out.println("No reservation found with the provided Transaction ID and Client ID.");
            }

        } catch (IOException e) {
            System.out.println("Something went wrong!");
            e.printStackTrace();
        }
    }

    // Main method to keep displaying the receptionist menu until user exits
    public static void main(String[] args) {
        receptionistMenu();
        /*while (true) {
            receptionistMenu();
            System.out.print("\nReturn to receptionist menu? (Y/N): ");
            String again = receptionist_scanner.next().trim().toUpperCase();
            if (!again.equals("Y")) break;
        }
*/
    }
}
