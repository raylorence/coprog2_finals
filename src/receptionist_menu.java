import java.io.*;
import java.util.Scanner;


public class receptionist_menu {

    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE;
    private static final Scanner sc = finals_c1a_cabauatan_candelaria_vivas.sc;

    public static void main(String[] args) {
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
                //viewReservationRecords();
                break;
            case 3:
                //sortReservationsByDate();
                break;
            case 4:
                //filterReservationsWithBalance();
                break;
            case 5:
                //checkInGuest();
                break;
        }
    }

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


}
