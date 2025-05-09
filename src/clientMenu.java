import java.util.InputMismatchException;
import java.util.Scanner;

public class clientMenu {

    private static final Scanner sc = finals_c1a_cabauatan_candelaria_vivas.sc;

    public static void main(String[] args) {
        System.out.println("\n=== Client Menu ===");
        byte option = 0;

        do {
            try {
                System.out.println("1. Register");
                System.out.println("2. Make Reservation");
                System.out.print("Select option: ");
                option = sc.nextByte();

                if (option > 2 || option < 1) {
                    System.out.println("Please enter a valid option!");
                }
            }
            catch (InputMismatchException e) {
                System.out.println("Please enter a valid option!");
            }
        } while (option > 2 || option < 1);

        switch (option) {
            case 1: {
                clientregister.main(args);
                break;
            }
            case 2: {

                break;
            }
        }

    }
}
