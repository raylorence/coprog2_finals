import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;



public class hotel_staff_functions {
    static final String CLIENT_FILE = "CLIENT.txt";
    static final String CHECKED_IN_FILE = "CHECKED_IN.txt";
    static final String CANCELLED_FILE = "CANCELLED.txt";
    static final String RESERVE_FILE = "RESERVE.txt";

    private static final Scanner staff_scanner = new Scanner(System.in);


    public static void viewClientInfoMenu() {

        byte option = 0;
        do {
            System.out.println("\n=== View Client Information Menu ===");

            System.out.println("1. Search for Client");
            System.out.println("2. View All Clients");
            System.out.println("3. Exit to Main Menu");
            System.out.print("Select option: ");
            option = staff_scanner.nextByte(); staff_scanner.nextLine();
            System.out.println();
            if (option > 2 || option < 1) {
                System.out.println("Please enter a valid option!");
            }
        } while (option > 2 || option < 1);

        switch (option) {
            case 1: {
                System.out.print("Enter Client ID: ");
                String clientId = staff_scanner.nextLine().trim();
                viewClientInfo(clientId);
                break;
            }
            case 2: {
                viewClientInformationList();
            }
            case 3 : {
                return;
            }
            default: {
                System.out.println("Invalid option!");
            }
        }


    }

   // read client.txt and displays each client's data
    public static void viewClientInformationList() {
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

    // read client.txt and displays a client's data based on their client ID
    public static void viewClientInfo(String clientId) {
        File file = new File(CLIENT_FILE);
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean found = false;
            System.out.println("\n--- Client Information for ID: " + clientId + " ---");
            while ((line = reader.readLine()) != null) {
                if (line.contains("Client ID: " + clientId)) {
                    found = true;
                    System.out.println(line);
                    while ((line = reader.readLine()) != null && !line.startsWith("--------------------------")) {
                        System.out.println(line);
                    }
                    System.out.println(line);
                    break;
                }
            }
            if (!found) {
                System.out.println("Client with ID " + clientId + " not found.");
            }
        }
        catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }

    public static void viewReservationMenu() {
        System.out.println("\n=== View Reservation Records Menu ===");

        System.out.println("1. Search for Reservation");
        System.out.println("2. View a Client's Reservations");
        System.out.println("3. View all Reservations");


    }

    // Reads and prints all reservation records from RESERVE.txt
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


    public static void viewCheckedInMenu() {
        System.out.println("\n=== View Checked-In Reservation Records Menu ===");

        System.out.println("1. Search for Reservation");
        System.out.println("2. View a Client's Checked-In Reservations");
        System.out.println("3. View all Checked-In Reservations");


    }
    //Reads and prints all checked-in reservation records from CHECKED_IN.txt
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



    public static void checkInGuest() {

        System.out.print("Enter Transaction ID: ");
        String transactionId = staff_scanner.nextLine().trim();

        System.out.print("Enter Client ID: ");
        String clientId = staff_scanner.nextLine().trim();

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

                // If we reach the end of a reservation block
                if (line.contains("========================================================")) {
                    String blockText = currentBlock.toString();

                    // Only proceed if both Transaction ID and Client ID match
                    if (foundTransaction && foundClient) {
                        if (blockText.contains("Guest Checked-In")) {
                            System.out.println("This guest has already been checked in.");

                        } else {
                            // Add check-in status before the separator line
                            blockText = blockText.replace(
                                    "========================================================",
                                    "Status: Guest Checked-In\n========================================================"
                            );
                            found_reservation = true;
                            System.out.println("Guest successfully checked in.");

                            // Copy the reservation to CHECKED_IN.txt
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
                    currentBlock.setLength(0); // Clear the current block
                    foundTransaction = false;
                    foundClient = false;
                }
            }

            // Write the updated content back to the file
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
}
