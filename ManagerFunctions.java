import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ManagerFunctions {

    static final String CLIENT_FILE = "CLIENT.txt";
    static final String RESERVATION_FILE = "RESERVATION.txt";
    static final String CHECK_IN_FILE = "CHECK_IN.txt";
    static final String CANCELLED_FILE = "CANCELLED.txt"; // Added file for cancelled reservations
    static final String RESERVE_FILE = "RESERVE.txt"; // Added file for new reservations
    static final int CLIENT_ID_LENGTH = 8; // "CL2025" (6 chars) + 4 random digits = 10 characters. Let's adjust this if needed
    static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    static final Pattern PHONE_PATTERN = Pattern.compile("^(09)\\d{9}$");

    public static String last_name, first_name, address, email, phoneNumber;

    public static void main(String[] args) {
        try {
            registerClient(false, true, true, true, true);

            boolean correct_info = false;
            while (!correct_info) {
                correct_info = doubleCheck(last_name, first_name, address, email, phoneNumber);
            }

            String clientId = generateClientId();

            saveClientToFile(last_name, first_name, address, email, phoneNumber, clientId);

            System.out.println("Client registration successful!");
            System.out.println("Your Client ID is: " + clientId);

            // Example of using the manager functions
            Scanner scanner = new Scanner(System.in);
            boolean running = true;
            while (running) {
                System.out.println("\nManager Options:");
                System.out.println("1. Cancel Reservation");
                System.out.println("2. View Client Info");
                System.out.println("3. View All Reservations (Date and Balance)");
                System.out.println("4. Make a Reservation");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                try {
                    int choice = scanner.nextInt();
                    scanner.nextLine();

                    switch (choice) {
                        case 1:
                            System.out.print("Enter Client ID to cancel reservation: ");
                            String clientIdToCancel = scanner.nextLine();
                            cancelReservation(clientIdToCancel);
                            break;
                        case 2:
                            System.out.print("Enter Client ID to view info: ");
                            String clientIdToView = scanner.nextLine();
                            viewClientInfo(clientIdToView);
                            break;
                        case 3:
                            viewAllReservationsWithDateAndBalance();
                            break;
                        case 4:
                            makeReservation(scanner, clientId);
                            break;
                        case 5:
                            running = false;
                            System.out.println("Exiting manager options.");
                            break;
                        default:
                            System.out.println("Invalid choice. Please try again.");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    scanner.nextLine();
                }
            }

        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }

    public static void registerClient(boolean retry, boolean name_change, boolean address_change, boolean email_change, boolean phone_change) throws IOException {

        Scanner scanner = new Scanner(System.in);
        if (!retry) {
            System.out.println("Client Registration");
            System.out.println("-------------------");
            System.out.println("Personal Info:");
        }

        if (name_change) {
            last_name = "";
            first_name = "";
            System.out.print("Enter your last name: ");
            last_name = scanner.nextLine();
            while (last_name.isEmpty()) {
                System.out.println("Name cannot be empty. Please enter your last name:");
                last_name = scanner.nextLine();
            }

            System.out.print("Enter your first name: ");
            first_name = scanner.nextLine();
            while (first_name.isEmpty()) {
                System.out.println("Name cannot be empty. Please enter your first name:");
                first_name = scanner.nextLine();
            }
        }

        if (address_change) {
            address = "";
            System.out.print("Enter your address: ");
            address = scanner.nextLine();
            while (address.isEmpty()) {
                System.out.println("Address cannot be empty. Please enter your address:");
                address = scanner.nextLine();
            }
        }

        if (email_change) {
            email = "";
            boolean validEmail = false;
            while (!validEmail) {
                System.out.print("Enter your email: ");
                email = scanner.nextLine();
                if (isValidEmail(email)) {
                    validEmail = true;
                } else {
                    System.out.println("Invalid email format. Please enter a valid email address.");
                }
            }
        }

        if (phone_change) {
            phoneNumber = "";
            boolean validPhoneNumber = false;
            while (!validPhoneNumber) {
                System.out.print("Enter your Philippines phone number (e.g., 09123456789): ");
                phoneNumber = scanner.nextLine();
                if (isValidPhoneNumber(phoneNumber)) {
                    validPhoneNumber = true;
                } else {
                    System.out.println("Invalid phone number format. Please use the Philippine format (e.g., 09123456789).");
                }
            }
        }
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        return matcher.matches();
    }

    public static boolean isValidPhoneNumber(String number) {
        if (number == null) {
            return false;
        }
        Matcher matcher = PHONE_PATTERN.matcher(number);
        return matcher.matches();
    }

    public static String generateClientId() throws IOException {
        String prefix = "CL2025";
        int randomNumberLength = 4; // 4 random numbers after "CL2025"
        String clientId = prefix + generateRandomNumber(randomNumberLength);

        while (isClientIdExists(clientId)) {
            clientId = prefix + generateRandomNumber(randomNumberLength);
        }
        return clientId;
    }

    public static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    public static boolean isClientIdExists(String clientId) throws IOException {
        File file = new File(CLIENT_FILE);
        if (!file.exists()) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Client ID:")) {
                    String existingClientId = line.substring(line.indexOf(":") + 1).trim();
                    if (existingClientId.equals(clientId)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean doubleCheck(String last_name, String first_name, String address, String email, String phoneNumber) {
        Scanner sc = new Scanner(System.in);

        System.out.println("--------------------------");
        System.out.println("Name: " + last_name + ", " + first_name);
        System.out.println("Address: " + address);
        System.out.println("Email: " + email);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("--------------------------");

        System.out.println("Are you sure your information is correct? (Y/N)");
        char change_infochoice = sc.next().toLowerCase().charAt(0);

        while (change_infochoice != 'y' && change_infochoice != 'n') {
            System.out.println("Invalid input. Please try again.");
            System.out.println("Are you sure your information is correct? (Y/N)");
            change_infochoice = sc.next().toLowerCase().charAt(0);
        }

        boolean correct_info = false;
        if (change_infochoice == 'y') {
            correct_info = true;
        } else if (change_infochoice == 'n') {
            correct_info = false;
            changeWhichClient();
        }
        return correct_info;
    }

    public static void changeWhichClient() {
        Scanner sc = new Scanner(System.in);
        byte choice = 0;

        do {
            try {
                System.out.println("Which do you want to change?");
                System.out.println("1. Name");
                System.out.println("2. Address");
                System.out.println("3. Email");
                System.out.println("4. Phone Number");
                System.out.println("5. All Information");
                choice = sc.nextByte();

                if (choice > 5 || choice < 1) {
                    System.out.println("Invalid input. Please enter between 1 and 5.");
                }

            } catch (Exception e) {
                System.out.println("Invalid input. Please try again.");
                sc.nextLine();
            }
        } while (choice > 5 || choice < 1);

        switch (choice) {
            case 1:
                try {
                    registerClient(true, true, false, false, false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            case 2:
                try {
                    registerClient(true, false, true, false, false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            case 3:
                try {
                    registerClient(true, false, false, true, false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            case 4:
                try {
                    registerClient(true, false, false, false, true);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            case 5:
                try {
                    registerClient(true, true, true, true, true);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
        }
    }

    public static void saveClientToFile(String last_name, String first_name, String address, String email, String phoneNumber, String clientId) throws IOException {
        File file = new File(CLIENT_FILE);
        FileWriter fw = new FileWriter(file, true);
        PrintWriter pw = new PrintWriter(fw);

        pw.println("--------------------------");
        pw.println("Client ID: " + clientId);
        pw.println("Name: " + last_name + ", " + first_name);
        pw.println("Address: " + address);
        pw.println("Email: " + email);
        pw.println("Phone Number: " + phoneNumber);
        pw.println("--------------------------");
        pw.close();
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


    public static void viewClientInfo(String clientId) throws IOException {
        File file = new File(CLIENT_FILE);
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean found = false;
            System.out.println("\n--- Client Information for ID: " + clientId + " ---");
            while ((line = reader.readLine()) != null) {
                if (line.contains("Client ID: " + clientId)) {
                    found = true;
                    System.out.println(line);
                    while ((line = reader.readLine()) != null && !line.startsWith("--------------------------")) {
                        System.out.println(line);
                    }
                    System.out.println(line);
                    break;
                }
            }
            if (!found) {
                System.out.println("Client with ID " + clientId + " not found.");
            }
        }
    }

    public static void viewCheckInRecords() throws IOException {
        File file = new File(CHECK_IN_FILE);
        System.out.println("\n--- Check-in Records ---");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("No check-in records found.");
        }
    }


    public static void viewAllReservationsWithDateAndBalance() throws IOException {
        File file = new File(RESERVE_FILE);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        System.out.println("\n--- All Reservations (Client ID, Date, and Balance) ---");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            String clientId = null;
            String reservationDate = null;
            String balance = null;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Client ID:")) {
                    clientId = line.substring(line.indexOf(":") + 1).trim();
                } else if (line.startsWith("Reservation Date:")) {
                    reservationDate = line.substring(line.indexOf(":") + 1).trim();
                } else if (line.startsWith("Balance:")) {
                    balance = line.substring(line.indexOf(":") + 1).trim();
                } else if (line.startsWith("--------------------------")) {
                    if (clientId != null && reservationDate != null && balance != null) {
                        System.out.println("Client ID: " + clientId + ", Date: " + reservationDate + ", Balance: " + balance);
                    }
                    // Reset for the next reservation block
                    clientId = null;
                    reservationDate = null;
                    balance = null;
                }
            }
            // Handle the last reservation block if the file doesn't end with a separator
            if (clientId != null && reservationDate != null && balance != null) {
                System.out.println("Client ID: " + clientId + ", Date: " + reservationDate + ", Balance: " + balance);
            }

        } catch (FileNotFoundException e) {
            System.out.println("No reservation records found.");
        }
    }


    static class Reservation {
        String clientId;
        Date reservationDate;
        double balance;

        public Reservation(String clientId, Date reservationDate, double balance) {
            this.clientId = clientId;
            this.reservationDate = reservationDate;
            this.balance = balance;
        }

        public String getClientId() {
            return clientId;
        }

        public Date getReservationDate() {
            return reservationDate;
        }

        public double getBalance() {
            return balance;
        }
    }

    // Method to make a reservation
    public static void makeReservation(Scanner scanner, String clientId) throws IOException {
        File reserveFile = new File(RESERVE_FILE);
        FileWriter reserveWriter = new FileWriter(reserveFile, true);
        PrintWriter reservePrintWriter = new PrintWriter(reserveWriter);

        System.out.println("\n--- Make a Reservation ---");
        System.out.println("Client ID: " + clientId);

        // Get reservation date
        System.out.print("Enter reservation date (yyyy-MM-dd): ");
        String reservationDateStr = scanner.nextLine();
        Date reservationDate = null;
        try {
            reservationDate = new SimpleDateFormat("yyyy-MM-dd").parse(reservationDateStr);
        } catch (ParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            return;
        }

        // Get facility type
        String facilityType = "";
        int maxCapacity = 0;
        boolean validFacility = false;
        while (!validFacility) {
            System.out.println("Select facility type:");
            System.out.println("1. Single Room (Max 2 people)");
            System.out.println("2. Double Room (Max 3 people)");
            System.out.println("3. King Room (Max 4 people)");
            System.out.println("4. Suite (Max 6 people)");
            System.out.print("Enter your choice (1-4): ");
            int facilityChoice = -1;
            try {
                facilityChoice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 4.");
                scanner.nextLine(); // Consume the invalid input
                continue;
            }

            switch (facilityChoice) {
                case 1:
                    facilityType = "Single Room";
                    maxCapacity = 2;
                    validFacility = true;
                    break;
                case 2:
                    facilityType = "Double Room";
                    maxCapacity = 3;
                    validFacility = true;
                    break;
                case 3:
                    facilityType = "King Room";
                    maxCapacity = 4;
                    validFacility = true;
                    break;
                case 4:
                    facilityType = "Suite";
                    maxCapacity = 6;
                    validFacility = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please select a number between 1 and 4.");
            }
        }

        // Get number of people with validation
        int numberOfPeople = 0;
        boolean validInput = false;
        while (!validInput) {
            System.out.print("Enter number of people: ");
            try {
                numberOfPeople = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                if (numberOfPeople > 0 && numberOfPeople <= maxCapacity) {
                    validInput = true;
                } else if (numberOfPeople <= 0) {
                    System.out.println("Number of people must be greater than zero.");
                } else {
                    System.out.println("Number of people exceeds the maximum capacity for " + facilityType + " (Max " + maxCapacity + " people).");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                scanner.nextLine(); // Consume the invalid input
            }
        }

        System.out.print("Enter balance: ");
        double balance = scanner.nextDouble();
        scanner.nextLine();

        System.out.print("Enter room number: ");
        String roomNumber = scanner.nextLine();

        // Write the reservation details to the RESERVE.txt file
        reservePrintWriter.println("--------------------------");
        reservePrintWriter.println("Client ID: " + clientId);
        reservePrintWriter.println("Reservation Date: " + new SimpleDateFormat("yyyy-MM-dd").format(reservationDate));
        reservePrintWriter.println("Facility Type: " + facilityType);
        reservePrintWriter.println("Number of People: " + numberOfPeople);
        reservePrintWriter.println("Balance: " + balance);
        reservePrintWriter.println("Room Number: " + roomNumber);
        reservePrintWriter.println("--------------------------");
        reservePrintWriter.close();

        System.out.println("Reservation successful!");
    }

    //update the reservation file
    public static void updateReservationFile(String clientId, Date reservationDate, double balance, String roomNumber) throws IOException {
        File reservationFile = new File(RESERVATION_FILE);
        FileWriter fileWriter = new FileWriter(reservationFile, true);
        PrintWriter printWriter = new PrintWriter(fileWriter);

        printWriter.println("--------------------------");
        printWriter.println("Client ID: " + clientId);
        printWriter.println("Reservation Date: " + new SimpleDateFormat("yyyy-MM-dd").format(reservationDate));
        printWriter.println("Balance: " + balance);
        printWriter.println("Room Number: " + roomNumber);
        printWriter.println("--------------------------");
        printWriter.close();
    }
}
