import java.io.*;
import java.util.*;
import java.util.regex.*;

public class client_login {

    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE;
    private static final Scanner sc = finals_c1a_cabauatan_candelaria_vivas.sc;

    public static void main(String[] args) {
        boolean login = loginMenu();
    }

    public static boolean loginMenu() {
        System.out.println("\n1. Login");
        System.out.println("2. Exit to client menu");
        System.out.print("Select option: ");

        int choice = sc.nextInt();
        sc.nextLine(); // Consume newline

        switch (choice) {
            case 1:
                return clientLogin();
            case 2:
                System.out.println("Exiting system...");
                client_menu.clientMenu(false);
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
                loginMenu();
        }
        return false;
    }

    public static boolean clientLogin() {
        System.out.println("\n=== Client Login ===");
        System.out.print("Enter Client ID: ");
        String clientId = sc.nextLine().trim();

        System.out.print("Enter PIN: ");
        String pin = sc.nextLine().trim();

        if (authenticate(clientId, pin)) {
            System.out.println("\nLogin successful! Welcome, " + getClientName(clientId));
            return true;
            // Proceed to client dashboard/reservation system
            // clientDashboard();
        } else {
            System.out.println("\nInvalid Client ID or PIN. Please try again.");
            loginMenu();
        }
        return false;
    }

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
                                client_menu.logged_clientID = clientId;
                                client_menu.logged_PIN = pin;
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
                            client_menu.logged_clientName = client_name;
                            return client_name;
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Client database not found.");
        }
        return "Guest";
    }
}
