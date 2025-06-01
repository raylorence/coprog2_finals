import java.util.*;
import java.io.*;

public class finals_c1a_cabauatan_candelaria_vivas {
    public static final String CLIENT_FILE = "CLIENT.txt";
    public static final String RESERVE_FILE = "RESERVE.txt";
    public static final String CHECKED_IN_FILE = "CHECKED_IN.txt";
    public static final String CANCELLED_FILE = "CANCELLED.txt";

    public static Scanner mainMenu_scanner = new Scanner(System.in);

    public static void main(String[] args) {
        homeMenu();
    }

    public static void homeMenu() {
        initializeFiles();

        System.out.println("=== DLSL Hotel Reservation System ===");

        byte userType = 0;
        do {
            try {
                System.out.println("1. Client");
                System.out.println("2. Receptionist");
                System.out.println("3. Manager");
                System.out.print("Select user type: ");
                userType = mainMenu_scanner.nextByte();

                if (userType > 3 || userType < 1) {
                    System.out.println("Please enter a valid option!");
                }
            }
            catch (InputMismatchException e) {
                System.out.println("Please enter a valid option!");
                mainMenu_scanner.nextLine();
            }

        } while(userType > 3 || userType < 1);

        switch (userType) {
            case 1: { // Client Menu
                client_menu.clientMenu(false);
                break;
            }

            case 2: { // Receptionist Menu
                receptionist_menu.receptionistMenu();
            }

            case 3: { // Manager Menu

            }

        }

        mainMenu_scanner.close();
    }

    public static void initializeFiles() {
        try {
            // Create files if they don't exist
            new File(CLIENT_FILE).createNewFile();
            new File(RESERVE_FILE).createNewFile();
            new File(CHECKED_IN_FILE).createNewFile();
            new File(CANCELLED_FILE).createNewFile();
        } catch (IOException e) {
            System.out.println("Error initializing files: " + e.getMessage());
        }
    }

    public static void methodName() {
        System.out.println("Hello this from methodName()");
    }
}
