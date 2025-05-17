import java.util.Scanner;

public class client_menu {

    private static final Scanner sc = finals_c1a_cabauatan_candelaria_vivas.sc;

    public static String logged_clientID, logged_PIN, logged_clientName;

    public static void main(String[] args) {
        clientMenu(false);
    }
    public static void clientMenu(boolean isClientLogin) {
        System.out.println("\n=== Client Menu ===");
        byte option = 0;
            try {
                System.out.println("1. Login");
                System.out.println("2. Register");
                System.out.println("3. Make Reservation");
                System.out.println("4. Exit to Main Menu");
                System.out.print("Select option: ");
                option = sc.nextByte(); sc.nextLine(); // nextLine consume new line

                if (option > 3 || option < 1) {
                    System.out.println("Please enter a valid option!");
                }
                if (option == 1 && isClientLogin) {
                    alreadyLoggedIn();
                }
            }
            catch (Exception e) {
                System.out.println("Please enter a valid option!");
            }

        switch (option) {
            case 1: { // client login
                clientMenu(client_login.clientLogin());
                break;
            }
            case 2: { // client registration
                client_register.clientRegistration();
                loginWithNewAccount();
                clientMenu(false);
                break;
            }
            case 3: { // create reservation
                if (isClientLogin) {
                    reserve_creation.reserveCreation();
                }
                else {
                    System.out.println("You are not logged in!");
                    clientMenu(false);
                }
                break;
            }
            case 4: {
                finals_c1a_cabauatan_candelaria_vivas.homeMenu();
                break;
            }
            default: {
                System.out.println("Please enter a valid option!");
                clientMenu(false);
                break;
            }
        }

    }

    public static void alreadyLoggedIn() {
        System.out.println("You are already logged in!");
        System.out.print("Do you want to log out? (Y/N): ");
        char log_outChoice = sc.next().toLowerCase().charAt(0);

        switch (log_outChoice) {
            case 'y': {
                double_checkLogout();
            }
            case 'n': {
                clientMenu(true);
            }
            default: {
                System.out.println("Please enter a valid option!");
                alreadyLoggedIn();
            }
        }

    }
    public static void double_checkLogout() {
        System.out.println("Are you sure you want to log out? (Y/N): ");
        char log_outChoice2 = sc.next().toLowerCase().charAt(0);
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

    public static void loginWithNewAccount() {
        System.out.print("\nLogin with new account? (Y/N): ");
        char log_inChoice = sc.next().toLowerCase().charAt(0);
        switch (log_inChoice) {
            case 'y': {
                clientMenu(client_login.clientLogin());
                break;
            }
            case 'n': {
                clientMenu(false);
            }
            default: {
                System.out.println("Please enter a valid option!");
                loginWithNewAccount();
            }
        }
    }
}
