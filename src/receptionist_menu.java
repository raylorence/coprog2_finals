import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class receptionist_menu {
    // Maximum balance filter value
    private static double maxBalance = 0;
    // Reference to external client file and scanner from another class
    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE;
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
                System.out.print("Enter maximum balance to filter reservations: ");
                maxBalance = sc.nextDouble();
                sc.nextLine();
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
                System.out.println(data);// Output each line of reservation file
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
        final String RESERVE_FILE = "RESERVE.txt";
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
        List<ManagerFunctions.Reservation> reservationList = new ArrayList<>();

        try {
            BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE));
            String line;
            String id = null;
            Date resDate = null;
            double balance = 0.0;

            // Go through each line in the file
            while ((line = reader.readLine()) != null) {

                // Try to get client ID
                if (line.startsWith("Client ID:")) {
                    String[] parts = line.split(":");
                    if (parts.length > 1) {
                        id = parts[1].trim();
                    }
                }

                // Try to get the reservation date
                else if (line.startsWith("Reservation Date:")) {
                    try {
                        String[] parts = line.split(":");
                        if (parts.length > 1) {
                            resDate = dateFormat.parse(parts[1].trim());
                        }
                    } catch (ParseException pe) {
                        System.out.println("Date format is not valid: " + line);
                    }
                }

                // Try to get the balance
                else if (line.startsWith("Balance:")) {
                    try {
                        String[] parts = line.split(":");
                        if (parts.length > 1) {
                            balance = Double.parseDouble(parts[1].trim());
                        }
                    } catch (NumberFormatException nfe) {
                        balance = 0.0; // just use 0 if it fails
                    }
                }

                // End of one reservation block
                else if (line.startsWith("--------------------------")) {
                    if (id != null && resDate != null) {
                        // Add reservation to the list
                        ManagerFunctions.Reservation r = new ManagerFunctions.Reservation(id, resDate, balance);
                        reservationList.add(r);
                    }

                    // Reset everything for next record
                    id = null;
                    resDate = null;
                    balance = 0.0;
                }
            }

            if (id != null && resDate != null) {
                reservationList.add(new ManagerFunctions.Reservation(id, resDate, balance));
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Something went wrong while reading the file.");
            return;
        }

        for (int i = 0; i < reservationList.size() - 1; i++) {
            for (int j = i + 1; j < reservationList.size(); j++) {
                Date date1 = reservationList.get(i).getReservationDate();
                Date date2 = reservationList.get(j).getReservationDate();

                if (date1.after(date2)) {
                    // Swap them
                    ManagerFunctions.Reservation temp = reservationList.get(i);
                    reservationList.set(i, reservationList.get(j));
                    reservationList.set(j, temp);
                }
            }
        }

        // Show sorted reservations
        System.out.println("\n=== Reservations Sorted by Date ===");
        if (reservationList.size() == 0) {
            System.out.println("No reservations found.");
        } else {
            for (ManagerFunctions.Reservation res : reservationList) {
                System.out.println("Client ID: " + res.getClientId());
                System.out.println("Date: " + dateFormat.format(res.getReservationDate()));
                System.out.println("Balance: ₱" + String.format("%.2f", res.getBalance()));
                System.out.println("-----------------------------");
            }
        }
    }


    // Only displays reservations where balance is <= maxBalance
    // Helps receptionist identify guests who owe minimal or no payment
    public static void filterReservationsWithBalance() {
        final String RESERVE_FILE = "RESERVE.txt";

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println("=== RESERVATIONS WITH BALANCE <= ₱" + maxBalance + " ===");

            String line;
            StringBuilder reservationBlock = new StringBuilder();
            boolean hasBalanceLine = false;
            double currentBalance = 0;


            while ((line = reader.readLine()) != null) {
                reservationBlock.append(line).append("\n");

                // Extract balance value for comparison
                if (line.contains("Balance Due Upon Check-in")) {
                    hasBalanceLine = true;
                    // Extract balance value from line
                    String[] parts = line.split(":");
                    if (parts.length == 2) {
                        try {
                            String balanceStr = parts[1].replace("₱", "").replace(",", "").trim();
                            currentBalance = Double.parseDouble(balanceStr);
                        } catch (NumberFormatException e) {
                            currentBalance = 0;
                        }
                    }
                }


                if (line.contains("========================================================")) {
                    if (hasBalanceLine && currentBalance <= maxBalance) {
                        System.out.print(reservationBlock.toString());
                    }
                    // Reset
                    reservationBlock.setLength(0);
                    hasBalanceLine = false;
                    currentBalance = 0;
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
