import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class manager_menu {

    static final String CLIENT_FILE = "CLIENT.txt";
    static final String RESERVATION_FILE = "RESERVATION.txt";
    static final String CHECK_IN_FILE = "CHECK_IN.txt";
    static final String CANCELLED_FILE = "CANCELLED.txt"; // Added file for cancelled reservations
    static final String RESERVE_FILE = "RESERVE.txt"; // Added file for new reservations

    private static final Scanner manager_scanner = new Scanner(System.in);


    public static void main(String[] args) {
        managerMenu();
    }
    public static void managerMenu() {
        try {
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
                    System.out.println("9. Cancel a Reservation for a Client"); //
                    System.out.println("0. Exit to Main Menu");
                    System.out.print("Select option: ");
                    option = manager_scanner.nextByte(); manager_scanner.nextLine(); // clear buffer
                    System.out.println();

                    if (option > 9 || option < 0) {
                        System.out.println("Please enter a valid option!");
                        continue;
                    }
                } catch (Exception e) {
                    System.out.println("Please enter a valid option!");
                    manager_scanner.nextLine(); // clear buffer
                }
            } while (option > 9 || option < 0);

            try {

                switch (option) {
                    case 1: {

                        hotel_staff_functions.viewClientInfoMenu();

                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();

                        managerMenu();
                        break;
                    }
                    case 2: {

                        hotel_staff_functions.viewReservationRecords();
                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();

                        break;
                    }
                    case 3: {

                        hotel_staff_functions.viewCheckedInReservations();
                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();

                        break;
                    }
                    case 4: {
                        hotel_staff_functions.sortReservationsByDate();
                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();

                        break;
                    }
                    case 5: {

                        hotel_staff_functions.filterReservationsWithBalance();
                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();

                        break;
                    }
                    case 6: {
                        hotel_staff_functions.checkInGuest();
                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();

                        break;
                    }
                    case 7: {
                        client_register.clientRegistration();
                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();
                        managerMenu();
                        break;
                    }
                    case 8: {
                        reserve_creation.reserveCreation(true);
                        System.out.println("Enter any key to continue to menu");
                        manager_scanner.nextLine();
                        managerMenu();
                        break;
                    }

                    case 9: {
                        System.out.print("Enter Client ID to cancel reservation: ");
                        String clientIdToCancel = manager_scanner.nextLine();
                        cancelReservation(clientIdToCancel);
                        break;
                    }
                    default: {
                        System.out.println("Invalid choice. Please try again.");
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                manager_scanner.nextLine();
            }


        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }


    public static void cancelReservation(String clientId) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Are you sure you want to cancel the reservation for Client ID " + clientId + "? (Y/N): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();

        if (!confirmation.equals("y")) {
            System.out.println("Reservation cancellation aborted.");
            return;
        }

        File reserveFile = new File(RESERVE_FILE);
        File tempFile = new File("temp_reserve.txt");
        File cancelledFile = new File(CANCELLED_FILE);
        
        boolean reservationFound = false;
        StringBuilder cancelledReservationDetails = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));
             PrintWriter cancelledPrintWriter = new PrintWriter(new FileWriter(cancelledFile, true))) {

            String currentLine;
            String clientIdToCancel = clientId.trim();

            while ((currentLine = reader.readLine()) != null) {
                // If the current line contains a Client ID, check if it matches the one to cancel
                if (currentLine.contains("Client ID: ")) {
                    String storedClientId = currentLine.substring(currentLine.indexOf(":") + 1).trim();
                    if (storedClientId.equalsIgnoreCase(clientIdToCancel)) {
                        reservationFound = true;
                        cancelledReservationDetails.append(currentLine).append(System.getProperty("line.separator"));

                        // Read and append the rest of the reservation details until the separator
                        while ((currentLine = reader.readLine()) != null && !currentLine.startsWith("--------------------------")) {
                            cancelledReservationDetails.append(currentLine).append(System.getProperty("line.separator"));
                        }
                        if (currentLine != null) {
                            cancelledReservationDetails.append(currentLine).append(System.getProperty("line.separator")); // Append the separator
                        }

                        // Write the cancelled reservation details to CANCELLED.txt
                        cancelledPrintWriter.println("--------------------------");
                        cancelledPrintWriter.print(cancelledReservationDetails.toString());
                        cancelledPrintWriter.println("Cancellation Date: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                        cancelledPrintWriter.println("--------------------------");
                        System.out.println("Reservation for Client ID " + clientIdToCancel + " has been successfully cancelled.");
                        cancelledReservationDetails.setLength(0); // Clear for the next potential cancellation if needed
                    } else {
                        writer.write(currentLine + System.getProperty("line.separator"));
                    }
                } else {
                    writer.write(currentLine + System.getProperty("line.separator"));
                }
            }

            if (!reservationFound) {
                System.out.println("No reservation found for Client ID: " + clientIdToCancel + " to cancel.");
            }

        } catch (FileNotFoundException e) {
            System.out.println("No reservation records found in " + RESERVE_FILE + ".");
        } finally {

            if (reserveFile.exists()) {
                reserveFile.delete();
            }
            if (tempFile.exists()) {
                tempFile.renameTo(reserveFile);
            }
        }
    }

}
