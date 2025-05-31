import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class receptionist_menu {

    // Reference to external client file and scanner from another class
    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE;
    private static final String RESERVE_FILE = "RESERVE.txt";
    private static final Scanner sc = finals_c1a_cabauatan_candelaria_vivas.sc;

    // Main menu for receptionist
    public static void receptionistMenu(boolean b) {
        System.out.println("\n=== Receptionist Menu ===");

        byte option = 0;
        do {
            try {
                System.out.println("1. View Client Information");
                System.out.println("2. View Reservation Records");
                System.out.println("3. Sort Reservations by Date");
                System.out.println("4. Filter Reservations with Remaining Balance");
                System.out.println("5. Check-In Guest");
                System.out.print("Select option: ");
                option = sc.nextByte();
                System.out.println();

                if (option > 5 || option < 1) {
                    System.out.println("Please enter a valid option!");
                }
            } catch (Exception e) {
                System.out.println("Please enter a valid option!");
            }
        } while (option > 5 || option < 1);


        switch (option) {
            case 1:
                viewClientInformation();
                break;
            case 2:
                viewReservationRecords();
                break;
            case 3:
                    sortReservationsByDate();

                break;
            case 4:
                filterReservationsWithBalance();
                break;
            case 5:
                checkInGuest();
                break;

        }
    }

    /* VIEW CLIENT INFORMATION
     Reads client file and displays each client's data
     Used for receptionist to view stored client personal details
     */
    private static void viewClientInformation() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CLIENT_FILE))) {
            System.out.println("=== CLIENT INFORMATION ===");
            String line;
            boolean newClient = true;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("--------------------------")) {
                    if (!newClient) {
                        System.out.println(); // Add space between clients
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
        final String RESERVE_FILE = "RESERVE.txt";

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
        String filename = "RESERVE.txt";

        String[] reservations = new String[100];
        int count = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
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




    // Only displays reservations where balance is <= maxBalance
    // Helps receptionist identify guests who have minimal or no payment
    public static void filterReservationsWithBalance() {
            final String RESERVE_FILE = "RESERVE.txt";

            String[] blocks = new String[10];     
            double[] balances = new double[10];
            int count = 0;

            try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
                System.out.println("=== RESERVATIONS SORTED BY REMAINING BALANCE ===");

                StringBuilder block = new StringBuilder();
                String line;
                double balance = 0;
                boolean hasBalance = false;

                while ((line = reader.readLine()) != null) {
                    block.append(line).append("\n");

                    // Look for balance
                    if (line.contains("Balance Due Upon Check-in")) {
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

                    
                    if (line.contains("========================================================")) {
                        if (hasBalance) {

                            blocks[count] = block.toString();
                            balances[count] = balance;
                            count++;
                        }

                        // Reset for next block
                        block.setLength(0);
                        balance = 0;
                        hasBalance = false;
                    }
                }

                // Sort by balance descending
                for (int i = 0; i < count - 1; i++) {
                    for (int j = i + 1; j < count; j++) {
                        if (balances[i] < balances[j]) {
                            double tempBal = balances[i];
                            balances[i] = balances[j];
                            balances[j] = tempBal;

                            String tempBlock = blocks[i];
                            blocks[i] = blocks[j];
                            blocks[j] = tempBlock;
                        }
                    }
                }

                // Display sorted reservations
                if (count == 0) {
                    System.out.println("No reservations with balances found.");
                } else {
                    for (int i = 0; i < count; i++) {
                        System.out.print(blocks[i]);
                    }
                }

            } catch (IOException e) {
                System.out.println("Error reading file.");
                e.printStackTrace();
            }
        }

    // Searches for reservation by name or ID and adds "Checked-In" status
    // Used during guest arrival to officially log their check-in
    public static void checkInGuest() {
        final String RESERVE_FILE = "RESERVE.txt";
        sc.nextLine(); // clear buffer
        System.out.print("Enter Client ID or Name to check in: ");
        String input = sc.nextLine().trim().toLowerCase(); // user input (converted to lowercase)

        try {
            File file = new File(RESERVE_FILE);
            Scanner fileScanner = new Scanner(file);
            StringBuilder newContent = new StringBuilder();

            boolean found = false;
            boolean alreadyCheckedIn = false;
            StringBuilder currentBlock = new StringBuilder();

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                currentBlock.append(line).append("\n");

                // Check if this block contains the name or ID
                if (line.toLowerCase().contains(input)) {
                    found = true;
                }

                // If we reach the end of a reservation block
                if (line.contains("========================================================")) {
                    String blockText = currentBlock.toString();

                    if (found) {
                        if (blockText.contains("Guest Checked-In")) {
                            System.out.println("This guest has already been checked in.");
                            alreadyCheckedIn = true;
                        } else {
                            // Add check-in status before the separator line
                            blockText = blockText.replace(
                                    "========================================================",
                                    "Status: Guest Checked-In\n========================================================"
                            );
                            System.out.println("Guest successfully checked in.");
                        }
                    }

                    newContent.append(blockText);
                    currentBlock.setLength(0); // Clear the current block
                    found = false;
                    alreadyCheckedIn = false;
                }
            }

            // Write the updated content back to the file
            FileWriter writer = new FileWriter(RESERVE_FILE);
            writer.write(newContent.toString());
            writer.close();
            fileScanner.close();

        } catch (IOException e) {
            System.out.println("Something went wrong!");
            e.printStackTrace();
        }
    }


    // Main method to keep displaying the receptionist menu until user exits
    public static void main(String[] args) {
        while (true) {
            receptionistMenu(true);
            System.out.print("\nReturn to receptionist menu? (Y/N): ");
            String again = sc.next().trim().toUpperCase();
            if (!again.equals("Y")) break;
        }
    }
}
