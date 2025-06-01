import java.util.Scanner;

public class client_menu {

    private static final Scanner clientMenu_scanner = new Scanner(System.in);

    public static String logged_clientID, logged_PIN, logged_clientName;

    public static void main(String[] args) {
        clientMenu(false);
    }

    // boolean isClientLogin is used to determine if the client is already logged in or not
    public static void clientMenu(boolean isClientLogin) {
        System.out.println("\n=== Client Menu ===");
        byte option = 0;
        while (true) {
            try {
                System.out.println("1. Login");
                System.out.println("2. Register");
                System.out.println("3. Make Reservation");
                System.out.println("4. View Reservations");
                System.out.println("5. Request Cancellation of Reservation");
                System.out.println("6. Exit to Main Menu");
                System.out.print("Select option: ");
                option = clientMenu_scanner.nextByte();
                clientMenu_scanner.nextLine(); // nextLine consume new line

                if (option > 6 || option < 1) {
                    System.out.println("Please enter a valid option!");
                    continue; // Try again
                }
                if (option == 1 && isClientLogin) {
                    alreadyLoggedIn(); // displays to the client that they are already logged in
                }

                break; // ends loop when correct option is selected
            } catch (Exception e) {
                System.out.println("Please enter a valid option!");
                clientMenu_scanner.nextLine();
                continue;
            }
        }

        switch (option) {
            case 1: { // client login
                clientMenu(client_login.clientLogin());
                break;
            }
            case 2: { // client registration
                client_register.clientRegistration();
                clientMenu(loginWithNewAccount());
                break;
            }
            case 3: { // create reservation
                if (isClientLogin) {
                    reserve_creation.reserveCreation(false);
                }
                else { // client is not logged in
                    System.out.println("You are not logged in!");
                    clientMenu(false);
                }
                break;
            }
            case 4: { // exit to main menu
                finals_c1a_cabauatan_candelaria_vivas.homeMenu();
                break;
            }
            default: {
                System.out.println("Please enter a valid option!");
                clientMenu(isClientLogin);
                break;
            }
        }

    }

    // displays to the client that they are already logged in and asks them if they want to log out
    public static void alreadyLoggedIn() {
        System.out.println("You are already logged in!");
        System.out.print("Do you want to log out? (Y/N): ");
        char log_outChoice = clientMenu_scanner.next().toLowerCase().charAt(0);

        switch (log_outChoice) {
            case 'y': {
                double_checkLogout();
            }
            case 'n': {
                clientMenu(true);
            }
            default: {
                System.out.println();
                System.out.println("Please enter a valid option!");
                alreadyLoggedIn();
            }
        }

    }

    // double checks if user wants to log out
    public static void double_checkLogout() {
        System.out.println("Are you sure you want to log out? (Y/N): ");
        char log_outChoice2 = clientMenu_scanner.next().toLowerCase().charAt(0);
        switch (log_outChoice2) {
            case 'y': {
                System.out.println("Logging out...");
                clientMenu(false);
            }
            case 'n': {
                clientMenu(true);
            }
            default: {}
            System.out.println("Please enter a valid option!");
            double_checkLogout();
        }

    }

    // asks the client if they want to log in with their newly created account and returns boolean value
    public static boolean loginWithNewAccount() {
        char log_inChoice;

        while (true) {
            System.out.print("\nLogin with new account? (Y/N): ");
            log_inChoice = clientMenu_scanner.next().toLowerCase().charAt(0);

            if (log_inChoice == 'y' || log_inChoice == 'n') {
                break;
            }
            else {
                System.out.println("Please enter a valid option!");
            }
        }
        switch (log_inChoice) {
            case 'y': {
                return true;
            }
            case 'n': {
                return false;
            }
        }
        return false;
    }
}
