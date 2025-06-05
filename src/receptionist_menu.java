import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;


public class receptionist_menu {

    // Constants for file paths
    private static final String CLIENT_FILE = "CLIENT.txt";
    private static final String RESERVE_FILE = "RESERVE.txt";
    private static final String CHECKED_IN_FILE = "CHECKED_IN.txt";

    // Scanner for user input in the receptionist menu
    private static final Scanner receptionist_scanner = new Scanner(System.in);

    // displays receptionist menu
    public static void receptionistMenu() {
        System.out.println("\n=== Receptionist Menu ===");

        byte option = 0;
        boolean validInput = false;

        // Display menu and get user selection with input validation
        while (!validInput) {
            try {
                System.out.println("1. View Client Information");
                System.out.println("2. View Reservation Records");
                System.out.println("3. View Checked-In Reservations");
                System.out.println("4. Check-In Guest");
                System.out.println("5. Register a Client");
                System.out.println("6. Create a Reservation for a Client");
                System.out.println("7. Exit to Main Menu");
                System.out.print("Select option: ");

                option = receptionist_scanner.nextByte(); 
                receptionist_scanner.nextLine(); // Clear the buffer
                System.out.println();

                if (option > 7 || option < 1) {
                    System.out.println("Please enter a valid option (1-7)!");
                    continue;
                }

                validInput = true; // Valid input received
            } catch (Exception e) {
                System.out.println("Please enter a valid option (1-7)!");
                receptionist_scanner.nextLine(); // Clear the buffer
            }
        }

        // Process user selection
        switch (option) {
            case 1: { // View client information
                hotel_staff_functions.viewClientInfoMenu();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 2: { // View reservation records
                hotel_staff_functions.viewReservationMenu();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 3: { // View checked-in reservations
                hotel_staff_functions.viewCheckedInMenu();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 4: { // Check-in guest
                hotel_staff_functions.checkInGuest();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 5: { // Register a client
                client_register.clientRegistration();
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 6: { // Create a reservation for a client
                reserve_creation.reserveCreation(true);
                System.out.println("\nPress Enter to continue to menu...");
                receptionist_scanner.nextLine();
                receptionistMenu(); // Return to receptionist menu
                break;
            }
            case 7: { // Exit to main menu
                System.out.println("Returning to main menu...");
                return; // Return to main menu
            }
            default: { // Should never reach here due to input validation
                System.out.println("Invalid option! Please enter a number between 1 and 7.");
                receptionistMenu(); // Return to receptionist menu
                break;
            }
        }
    }

    // main method for testing
    public static void main(String[] args) {
        receptionistMenu();
    }
}
