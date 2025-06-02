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

        byte option;
        do {
            System.out.println("\n=== View Client Information Menu ===");
            System.out.println("1. Search for Client");
            System.out.println("2. View All Clients");
            System.out.println("3. Exit to Main Menu");
            System.out.print("Select option: ");
            option = staff_scanner.nextByte();
            staff_scanner.nextLine(); // Clear the buffer
            System.out.println();

            if (option < 1 || option > 3) {
                System.out.println("Please enter a valid option!");
            }
        } while (option < 1 || option > 3);

        switch (option) {
            case 1:
                System.out.print("Enter Client ID: ");
                String clientId = staff_scanner.nextLine().trim();
                viewClientInfo(clientId);
                break;
            case 2:
                viewClientInformationList();
                break;
            case 3:
                return; // Exit to main menu
            default:
                System.out.println("Invalid option!");
        }
    }

    // Reads CLIENT.txt and displays each client's data
    public static void viewClientInformationList() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CLIENT_FILE))) {
            System.out.println("=== CLIENT INFORMATION ===");
            String line;
            boolean isNewClient = true;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("--------------------------")) {
                    if (!isNewClient) {
                        System.out.println("------------------------------");
                    }
                    isNewClient = true;
                } else {
                    if (isNewClient) {
                        isNewClient = false;
                    }
                    System.out.println(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }

    // Reads CLIENT.txt and displays a client's data based on their client ID
    public static void viewClientInfo(String clientId) {
        try (BufferedReader reader = new BufferedReader(new FileReader(CLIENT_FILE))) {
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
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }

    // Displays the menu for viewing reservation records
    public static void viewReservationMenu() {
        byte option;
        do {
            System.out.println("\n=== View Reservation Records Menu ===");
            System.out.println("1. Search for Reservation");
            System.out.println("2. View a Client's Reservations");
            System.out.println("3. View all Reservations");
            System.out.print("Select option: ");
            option = staff_scanner.nextByte();
            staff_scanner.nextLine();
            System.out.println();

            if (option < 1 || option > 3) {
                System.out.println("Please enter a valid option!");
            }
        } while (option < 1 || option > 3);

        switch (option) {
            case 1:
                searchForReservation();
                break;
            case 2:
                viewClientReservations();
                break;
            case 3:
                viewReservationRecords();
                break;
        }
    }

    // Searches for a reservation by Transaction ID
    public static void searchForReservation() {
        System.out.print("Enter Transaction ID to search: ");
        String transactionId = staff_scanner.nextLine().trim();

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            StringBuilder reservationDetails = new StringBuilder();
            String line;
            int recordCount = 0;


            while ((line = reader.readLine()) != null) {
                reservationDetails.append(line).append("\n");


                if (line.contains("Transaction ID: " + transactionId)) {
                    recordCount++;
                }
                if (line.contains("========================================================")) {
                    if (recordCount > 0) {
                        System.out.println(recordCount + " record(s) found for Transaction ID: " + transactionId);
                        System.out.println();
                        System.out.println(reservationDetails.toString());
                        return;
                    }
                    reservationDetails.setLength(0);
                }
            }

            System.out.println("No reservation found with Transaction ID: " + transactionId);
        } catch (IOException e) {
            System.out.println("Error reading file.");
            e.printStackTrace();
        }
    }

    // Views all reservations for a specific client by Client ID
    public static void viewClientReservations() {
        System.out.print("Please enter the Client ID to search for: ");
        String clientId = staff_scanner.nextLine().trim();

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            StringBuilder reservationDetails = new StringBuilder();
            String line;
            boolean foundReservation = false;

            while ((line = reader.readLine()) != null) {
                StringBuilder currentBlock = new StringBuilder();
                boolean foundInBlock = false;

                do {
                    currentBlock.append(line).append("\n");

                    if (line.contains("Client ID: " + clientId)) {
                        foundInBlock = true;
                    }

                    line = reader.readLine();
                } while (line != null && !line.contains("========================================================"));

                if (foundInBlock) {
                    foundReservation = true;
                    reservationDetails.append(currentBlock.toString());
                }
            }

            if (foundReservation) {
                System.out.println();
                System.out.println("=== RESERVATIONS FOUND FOR CLIENT ID: " + clientId + " ===");
                System.out.println();
                System.out.println(reservationDetails.toString());
            } else {
                System.out.println("No reservations found with Client ID: " + clientId);
            }

        } catch (IOException e) {
            System.out.println("Error reading file.");
            e.printStackTrace();
        }
    }

    // Reads and prints all reservation records from RESERVE.txt
    public static void viewReservationRecords() {
        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println();
            System.out.println("=== RESERVATION RECORDS ===");
            System.out.println();

            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("File not found!");
            e.printStackTrace();
        }
    }



    // to be removed later
    public static void main(String[] args) {
        viewCheckedInMenu();
    }

    // Displays the menu for viewing checked-in reservations
    public static void viewCheckedInMenu() {
        byte option = 0;

        do{
        System.out.println("\n=== View Checked-In Reservation Records Menu ===");
        System.out.println("1. Search for Reservation");
        System.out.println("2. View a Client's Checked-In Reservations");
        System.out.println("3. View all Checked-In Reservations");
        System.out.print("Select option: ");

        option = staff_scanner.nextByte();
        staff_scanner.nextLine();
        System.out.println();
        if (option < 1 || option > 3) {
            System.out.println("Please enter a valid option!");
        }
        }while (option < 1 || option > 3);

        switch (option) {
            case 1:
                searchForReservation();
                break;
            case 2:
                viewClientsCheckInReservation();
                break;
            case 3:
                checkInGuest();
                break;

        }
    }

    // Views all checked-in reservations for a specific client by Client ID
    public static void viewClientsCheckInReservation() {
        System.out.print("Please enter the Client ID to search for: ");
        String clientId = staff_scanner.nextLine().trim();

        try (BufferedReader reader = new BufferedReader(new FileReader(CHECKED_IN_FILE))) {
            StringBuilder reservationDetails = new StringBuilder();
            String line;
            boolean foundCheckIn = false;

            while ((line = reader.readLine()) != null) {
                StringBuilder currentBlock = new StringBuilder();
                boolean foundInBlock = false;

                do {
                    currentBlock.append(line).append("\n");

                    if (line.contains("Client ID: " + clientId)) {
                        foundInBlock = true;
                    }

                    line = reader.readLine();
                } while (line != null && !line.contains("========================================================"));

                if (foundInBlock) {
                    foundCheckIn = true;
                    reservationDetails.append(currentBlock.toString());
                }
            }

            if (foundCheckIn) {
                System.out.println();
                System.out.println("=== CHECKED-IN FOUND FOR CLIENT ID: " + clientId + " ===");
                System.out.println();
                System.out.println(reservationDetails.toString());
            } else {
                System.out.println("No checked-in reservations found with Client ID: " + clientId);
            }

        } catch (IOException e) {
            System.out.println("Error reading file.");
            e.printStackTrace();
        }
    }


    // Reads and prints all checked-in reservation records from CHECKED_IN.txt
    public static void viewCheckedInReservations() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CHECKED_IN_FILE))) {
            System.out.println();
            System.out.println("=== CHECKED-IN RESERVATIONS ===");
            System.out.println();

            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("File not found or empty!");
            e.printStackTrace();
        }
    }

    // Parses and sorts reservation records based on reservation date
    public static void sortReservationsByDate() {
        String[] reservations = new String[100];
        int count = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(RESERVE_FILE))) {
            String line;
            StringBuilder block = new StringBuilder();

            while ((line = br.readLine()) != null) {
                if (line.contains("========================================================")) {
                    if (block.length() > 0) {
                        reservations[count++] = block.toString();
                    }
                    block.setLength(0);
                } else {
                    block.append(line).append("\n");
                }
            }

            if (block.length() > 0) {
                reservations[count++] = block.toString();
            }
        } catch (IOException e) {
            System.out.println("Error reading file.");
            return;
        }

        // Sort reservations by check-in date
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                try {
                    Date date1 = extractCheckInDate(reservations[j], sdf);
                    Date date2 = extractCheckInDate(reservations[j + 1], sdf);

                    if (date1 != null && date2 != null && date1.after(date2)) {
                        String temp = reservations[j];
                        reservations[j] = reservations[j + 1];
                        reservations[j + 1] = temp;
                    }
                } catch (ParseException e) {

                }
            }
        }

        // Display sorted reservations
        System.out.println();
        System.out.println("=== Sorted Reservations by Check-in Date ===");
        System.out.println();
        for (int i = 0; i < count; i++) {
            System.out.println(reservations[i]);
            System.out.println("========================================================");
        }
    }

    // Extracts the check-in date from a reservation block
    private static Date extractCheckInDate(String reservation, SimpleDateFormat sdf) throws ParseException {
        String key = "Check-in Date: ";
        String[] lines = reservation.split("\n");

        for (String line : lines) {
            if (line.startsWith(key)) {
                String dateString = line.substring(key.length()).trim();
                return sdf.parse(dateString);
            }
        }
        return null;
    }

    // Identifies guests with minimal or no payment
    public static void filterReservationsWithBalance() {
        String[] reservations = new String[100];
        double[] withBalances = new double[100];
        int count = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVE_FILE))) {
            System.out.println();
            System.out.println("=== RESERVATIONS WITH BALANCE ===");
            System.out.println();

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

                if (line.trim().startsWith("===") && block.toString().split("\n").length > 5) {
                    if (hasBalance) {
                        reservations[count] = block.toString();
                        withBalances[count] = balance;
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
                for (int i = 0; i < count; i++) {
                    System.out.print(reservations[i]);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file.");
            e.printStackTrace();
        }
    }

    // Checks in a guest based on Transaction ID and Client ID
    public static void checkInGuest() {
        System.out.print("Enter Transaction ID: ");
        String transactionId = staff_scanner.nextLine().trim();

        System.out.print("Enter Client ID: ");
        String clientId = staff_scanner.nextLine().trim();

        try {
            File file = new File(RESERVE_FILE);
            Scanner fileScanner = new Scanner(file);
            StringBuilder updatedContent = new StringBuilder();

            boolean foundTransaction = false;
            boolean foundClient = false;
            boolean foundReservation = false;
            StringBuilder currentBlock = new StringBuilder();

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                currentBlock.append(line).append("\n");

                if (line.contains("Transaction ID: " + transactionId)) {
                    foundTransaction = true;
                }

                if (line.contains("Client ID: " + clientId)) {
                    foundClient = true;
                }

                if (line.contains("========================================================")) {
                    String blockText = currentBlock.toString();

                    if (foundTransaction && foundClient) {
                        if (blockText.contains("Guest Checked-In")) {
                            System.out.println("This guest has already been checked in.");
                        } else {
                            blockText = blockText.replace(
                                    "========================================================",
                                    "Status: Guest Checked-In\n========================================================"
                            );
                            foundReservation = true;
                            System.out.println("Guest successfully checked in.");

                            try (FileWriter checkedInWriter = new FileWriter(CHECKED_IN_FILE, true)) {
                                checkedInWriter.write(blockText);
                                System.out.println("Reservation copied to CHECKED_IN.txt");
                            } catch (IOException e) {
                                System.out.println("Error writing to CHECKED_IN.txt");
                                e.printStackTrace();
                            }
                        }
                    }

                    updatedContent.append(blockText);
                    currentBlock.setLength(0);
                    foundTransaction = false;
                    foundClient = false;
                }
            }

            try (FileWriter writer = new FileWriter(RESERVE_FILE)) {
                writer.write(updatedContent.toString());
            }

            fileScanner.close();

            if (!foundReservation) {
                System.out.println("No reservation found with the provided Transaction ID and Client ID.");
            }
        } catch (IOException e) {
            System.out.println("Something went wrong!");
            e.printStackTrace();
        }
    }
}
