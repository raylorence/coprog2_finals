import java.util.InputMismatchException;
import java.util.Scanner;
import java.io.*;

public class Jaz_reserve_1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        File file = new File("RESERVE.txt");

        try { 
            if (file.createNewFile()) {
                System.out.println("File created successfully.");
            } else {
                System.out.println("File already exists.");
            }
        } catch (IOException e) {
            System.out.println("Failed to create the file.");
            e.printStackTrace();
        }

        try {
            FileWriter writer = new FileWriter("reserve.txt");

            System.out.println("========================================================");
            System.out.println("               HOTEL RESERVATION PORTAL                ");
            System.out.println("========================================================");

            System.out.print("Enter date for reservation (MM/DD/YYYY): ");
            int date = sc.nextInt();

            System.out.print("Enter the number of guests: ");
            int guestNo = sc.nextInt();

            System.out.print("Enter facility to reserve: \n");
            System.out.println("FACILITY     PRICE PER UNIT  MAXIMUM # OF PAX");
            System.out.println("A. Single Room  ₱1,500.00           2");
            System.out.println("B. Double       ₱2,000.00           3");
            System.out.println("C. King         ₱3,000.00           4");
            System.out.println("D. Suite        ₱4,000.00           5");
            char facility = sc.next().charAt(0);

            System.out.print("Enter the number of facilities to reserve: ");
            System.out.print("Note: There is an additional PHP 500.00 for every extra person for rooom accomodation.");
            int facilityNo = sc.nextInt();

            //

            writer.write("========================================================\n");
            writer.write("               HOTEL RESERVATION PORTSL                 \n");
            writer.write("========================================================\n");
            writer.write("\n");
            writer.write("Date: " + date + "\n");
            writer.write("No. of guest: " + guestNo + "\n");
            writer.write("\n");
            writer.write("FACILITY     PRICE PER UNIT  MAXIMUM # OF PAX\n");
            writer.write("A. Single Room  ₱1,500.00           2\n");
            writer.write("B. Double       ₱2,000.00           3\n");
            writer.write("C. King         ₱3,000.00           4\n");
            writer.write("D. Suite        ₱4,000.00           5\n");
            writer.write("Facility: " + facility + "\n");
            writer.write("\n");
            writer.write("No. of facility: " + facilityNo + "\n");

            writer.close();
            System.out.println("\nClient info saved to reserve.txt");

        }catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }





    }
