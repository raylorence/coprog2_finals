import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ManagerFunctions {

    private static final String CLIENT_FILE = "CLIENT.txt";
    private static final String RESERVATION_FILE = "RESERVATION.txt";
    private static final String CHECK_IN_FILE = "CHECK_IN.txt";
    private static final String CANCELLED_FILE = "CANCELLED.txt"; // Added file for cancelled reservations
    private static final String RESERVE_FILE = "RESERVE.txt"; // Added file for new reservations
    private static final int CLIENT_ID_LENGTH = 8;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(09)\\d{9}$");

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
                System.out.println("3. View Check-in Records");
                System.out.println("4. View Reservations (Sorted by Date, Filtered by Balance)");
                System.out.println("5. Make a Reservation"); // Added option to make a reservation
                System.out.println("6. Exit");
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
                            viewCheckInRecords();
                            break;
                        case 4:
                            System.out.print("Enter maximum balance to filter reservations: ");
                            double maxBalance = scanner.nextDouble();
                            scanner.nextLine(); 
                            viewReservationsByDateAndBalance(maxBalance);
                            break;
                        case 5: // Added case for making a reservation
                            makeReservation(scanner, clientId);
                            break;
                        case 6:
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
        String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
        String randomPart = generateRandomNumber(CLIENT_ID_LENGTH);
        String clientId = "CL" + year + randomPart;
        clientId = "CL2025" + generateRandomNumber(CLIENT_ID_LENGTH - 4); 

        while (isClientIdExists(clientId)) {
            randomPart = generateRandomNumber(CLIENT_ID_LENGTH);
            clientId = "CL" + year + randomPart;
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

    /**
     * Cancels a reservation for a given Client ID.  It reads the reservation
     * file, finds the reservation associated with the Client ID, removes it,
     * and writes the cancelled reservation details from RESERVE.txt to CANCELLED.txt.
     *
     * @param clientId The Client ID of the reservation to cancel.
     * @throws IOException If an error occurs while reading or writing files.
     */
    public static void cancelReservation(String clientId) throws IOException {
        File reserveFile = new File(RESERVE_FILE); //changed from reservation file to reserve file
        File tempFile = new File("temp_reserve.txt"); // Changed to temp_reserve.txt
        File cancelledFile = new File(CANCELLED_FILE);
        FileWriter cancelledWriter = new FileWriter(cancelledFile, true);
        PrintWriter cancelledPrintWriter = new PrintWriter(cancelledWriter);

        try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile)); // Changed to reserveFile
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {  // Changed to tempFile

            String currentLine;
            boolean found = false;
            boolean reservationFound = false;
            StringBuilder cancelledReservationDetails = new StringBuilder();

            String clientIdToCancel = clientId.trim(); // Trim the input Client ID

            while ((currentLine = reader.readLine()) != null) {
                if (currentLine.contains("Client ID: ")) {
                    String storedClientId = currentLine.substring(currentLine.indexOf(":") + 1).trim();
                    if (storedClientId.equalsIgnoreCase(clientIdToCancel)) { // Use equalsIgnoreCase()
                        reservationFound = true;
                        cancelledReservationDetails.append(currentLine).append(System.getProperty("line.separator"));

                        // Read until the end of the reservation
                        while ((currentLine = reader.readLine()) != null && !currentLine.startsWith("--------------------------")) {
                            cancelledReservationDetails.append(currentLine).append(System.getProperty("line.separator"));
                            found = true;
                        }
                        if (currentLine != null) {
                            //write the separator
                            cancelledReservationDetails.append(currentLine).append(System.getProperty("line.separator"));
                        }

                        System.out.println("Reservation for Client ID " + clientIdToCancel + " cancelled.");

                        // Write reservation details from RESERVE.txt to CANCELLED.txt
                        cancelledPrintWriter.println("--------------------------");
                        cancelledPrintWriter.print(cancelledReservationDetails);
                        cancelledPrintWriter.println("Cancellation Date: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                        cancelledPrintWriter.println("--------------------------");


                    } else {
                        writer.write(currentLine + System.getProperty("line.separator"));
                    }
                } else {
                    writer.write(currentLine + System.getProperty("line.separator"));
                }
            }

            if (!reservationFound) {
                System.out.println("No reservation found for Client ID: " + clientIdToCancel);
            }

        } catch (FileNotFoundException e) {
            System.out.println("No reservation records found.");
        } finally {
            cancelledPrintWriter.close();
        }

        reserveFile.delete(); // Changed to reserveFile
        tempFile.renameTo(reserveFile); // Changed to tempFile and reserveFile

    }

    /**
     * Displays the client information for a given Client ID.  It reads the
     * CLIENT_FILE and prints the details associated with the Client ID.
     *
     * @param clientId The Client ID to search for.
     * @throws IOException If an error occurs while reading the file.
     */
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
                    System.out.println(line); // Print the separator
                    break;
                }
            }
            if (!found) {
                System.out.println("Client with ID " + clientId + " not found.");
            }
        }
    }

    /**
     * Displays all check-in records from the CHECK_IN_FILE.
     *
     * @throws IOException If an error occurs while reading the file.
     */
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

    /**
     * Displays reservations, sorted by date, and filtered by a maximum balance.
     * It reads reservation data from RESERVATION_FILE, parses the date and balance,
     * filters based on the balance, sorts by date, and then prints the results.
     *
     * @param maxBalance The maximum balance allowed for a reservation to be displayed.
     * @throws IOException If an error occurs while reading the file.
     */
    public static void viewReservationsByDateAndBalance(double maxBalance) throws IOException {
        File file = new File(RESERVATION_FILE);
        List<Reservation> reservations = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // Consistent date format

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            String clientId = null;
            Date reservationDate = null;
            double balance = 0.0;
            boolean withinReservation = false; //track the reservation

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("--------------------------")) {
                    if (withinReservation && reservationDate != null) { // process only if a valid date was found.
                        if (balance <= maxBalance) {
                            reservations.add(new Reservation(clientId, reservationDate, balance));
                        }
                    }
                    
                    clientId = null;
                    reservationDate = null;
                    balance = 0.0;
                    withinReservation = false;

                } else if (line.startsWith("Client ID:")) {
                    clientId = line.substring(line.indexOf(":") + 1).trim();
                    withinReservation = true;
                } else if (line.startsWith("Reservation Date:")) {
                    String dateString = line.substring(line.indexOf(":") + 1).trim();
                    try {
                        reservationDate = dateFormat.parse(dateString);
                    } catch (ParseException e) {
                        System.err.println("Error parsing reservation date: " + dateString + ". Skipping reservation.");
                        reservationDate = null; // Set to null to indicate an error
                    }
                } else if (line.startsWith("Balance:")) {
                    try {
                        balance = Double.parseDouble(line.substring(line.indexOf(":") + 1).trim());
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing balance: " + line + ".  Setting balance to 0.");
                        balance = 0.0;
                    }
                }
            }
            //handle last reservation
            if (withinReservation && reservationDate != null && balance <= maxBalance) {
                reservations.add(new Reservation(clientId, reservationDate, balance));
            }

        } catch (FileNotFoundException e) {
            System.out.println("No reservation records found.");
            return; // Important: Exit the method if no file
        }

        // Sort reservations by date
        reservations.sort(Comparator.comparing(Reservation::getReservationDate));

        System.out.println("\n--- Reservations (Sorted by Date, Balance <= " + maxBalance + ") ---");
        if (reservations.isEmpty()) {
            System.out.println("No reservations found matching the criteria.");
        } else {
            for (Reservation res : reservations) {
                System.out.println("Client ID: " + res.getClientId() + ", Date: " + dateFormat.format(res.getReservationDate()) + ", Balance: " + res.getBalance());
            }
        }
    }

    // Helper class to represent a reservation for sorting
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
        System.out.println("Client ID: " + clientId); // Show the Client ID

        // Get reservation details from the user
        System.out.print("Enter reservation date (yyyy-MM-dd): ");
        String reservationDateStr = scanner.nextLine();
        Date reservationDate = null;
        try {
            reservationDate = new SimpleDateFormat("yyyy-MM-dd").parse(reservationDateStr);
        } catch (ParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            return; // Exit the method if the date is invalid
        }

        System.out.print("Enter balance: ");
        double balance = scanner.nextDouble();
        scanner.nextLine(); // Consume newline

        System.out.print("Enter room number: ");
        String roomNumber = scanner.nextLine();

        // Write the reservation details to the RESERVE.txt file
        reservePrintWriter.println("--------------------------");
        reservePrintWriter.println("Client ID: " + clientId);
        reservePrintWriter.println("Reservation Date: " + new SimpleDateFormat("yyyy-MM-dd").format(reservationDate));
        reservePrintWriter.println("Balance: " + balance);
        reservePrintWriter.println("Room Number: " + roomNumber); 
        reservePrintWriter.println("--------------------------");
        reservePrintWriter.close();

        System.out.println("Reservation successfully made and recorded in RESERVE.txt.");

        //updateReservationFile(clientId, reservationDate, balance, roomNumber); //update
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