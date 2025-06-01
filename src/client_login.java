import java.io.*;
import java.util.*;

public class client_login {

    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE;
    private static final Scanner client_login_scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean login = loginMenu();
    }

    public static boolean loginMenu() {
        byte choice = 0;

        while (true) {
            try {
                System.out.println("\n1. Login");
                System.out.println("2. Exit to client menu");
                System.out.print("Select option: ");

                choice = client_login_scanner.nextByte();
                client_login_scanner.nextLine(); // Consume newline

                if (choice > 2 || choice < 1) {
                    System.out.println("Please enter a valid option!");
                    continue; // Try again
                }

                break; // ends loop when correct option is selected
            } catch (Exception e) {
                System.out.println("Please enter a valid option!");
                client_login_scanner.next();
                continue; // Try again
            }
        }
        switch (choice) {
            case 1: // returns true if login is successful, false if not
                return clientLogin();
            case 2: // exits to client menu
                System.out.println("Exiting system...");
                client_menu.clientMenu(false);
                break;
        }
        client_login_scanner.close();
        return false;
    }

    // Returns true if login is successful, false if not
    public static boolean clientLogin() {
        System.out.println("\n=== Client Login ===");
        System.out.print("Enter Client ID: ");
        String clientId = client_login_scanner.nextLine().trim();

        System.out.print("Enter PIN: ");
        String pin = client_login_scanner.nextLine().trim();

        if (authenticate(clientId, pin)) {
            String client_name = getClientName(clientId);
            System.out.println("\nLogin successful! Welcome, " + client_name);
            client_menu.logged_clientName = client_name; // Store client name in global variable for access elsewhere
            return true; // proceed to client menu
        } else {
            System.out.println("\nInvalid Client ID or PIN. Please try again.");
            loginMenu(); // try again if login is not successful
        }
        return false;
    }

    // checks if the client ID and PIN provided by the user match the stored data in the client database
    public static boolean authenticate(String clientId, String pin) {
        try (Scanner fileScanner = new Scanner(new File(CLIENT_FILE))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.startsWith("Client ID: " + clientId)) {
                    // Found the client, now check PIN
                    while (fileScanner.hasNextLine()) {
                        String nextLine = fileScanner.nextLine();
                        if (nextLine.startsWith("PIN: ")) {
                            String storedPin = nextLine.substring(5).trim();
                            if (pin.equals(storedPin)) {
                                client_menu.logged_clientID = clientId; // Store client ID in global variable for access elsewhere
                                client_menu.logged_PIN = pin; // Store PIN in global variable for access elsewhere
                            }
                            return pin.equals(storedPin);
                        }
                        if (nextLine.startsWith("--------------------------")) {
                            break; // End of client record
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Client database not found.");
        }
        return false;
    }

    // Returns the name of the client with the given client ID
    // If client ID is not found, returns "Guest"
    public static String getClientName(String clientId) {
        try (Scanner fileScanner = new Scanner(new File(CLIENT_FILE))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.startsWith("Client ID: " + clientId)) {
                    // Get the next line which contains the name
                    if (fileScanner.hasNextLine()) {
                        String nameLine = fileScanner.nextLine();
                        if (nameLine.startsWith("Name: ")) {
                            String client_name = nameLine.substring(6).trim();

                            return client_name;
                        }
                    }
                }
                else {
                    return "";
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Client database not found.");
        }
        return "Guest";
    }
}
