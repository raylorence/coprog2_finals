import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class clientregister {

    static final String CLIENT_FILE = "CLIENT.txt";
    static final int CLIENT_ID_LENGTH = 8;
    static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    static final Pattern PHONE_PATTERN = Pattern.compile("^(09)\\d{9}$");

    public static String last_name, first_name, address, email, phoneNumber;


    public static void main(String[] args) {
        try {
            registerClient(false, true,true,true,true);

            boolean correct_info = false;
            while (!correct_info) {
                correct_info = doubleCheck(last_name, first_name, address, email, phoneNumber);
            }

            String clientId = generateClientId();


            saveClientToFile(last_name, first_name, address, email, phoneNumber, clientId);

            System.out.println("Client registration successful!");
            System.out.println("Your Client ID is: " + clientId);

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
                System.out.print("Enter your Philippine phone number (e.g., 09123456789): ");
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
        clientId = "CL202587648158";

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

            }
            catch (Exception e) {
                System.out.println("Invalid input. Please try again.");
                sc.nextLine();
            }
        } while (choice > 5 || choice < 1);

        switch (choice) {
            case 1: {
                try {
                    registerClient(true, true,false,false,false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 2: {
                try {
                    registerClient(true, false,true,false,false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 3: {
                try {
                    registerClient(true, false,false,true,false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 4: {
                try {
                    registerClient(true, false,false,false,true);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 5: {
                try {
                    registerClient(true, true,true,true,true);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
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
}
