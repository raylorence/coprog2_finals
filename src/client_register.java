import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class client_register {


    private static final String CLIENT_FILE = finals_c1a_cabauatan_candelaria_vivas.CLIENT_FILE;
    private static final int CLIENT_ID_LENGTH = 8;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(09)\\d{9}$");
    private static final Scanner client_register_sc = new Scanner(System.in);

    private static String last_name, first_name, address, email, phoneNumber, PIN;


    public static void main(String[] args) {

        clientRegistration();
    }

    public static void clientRegistration() {

        finals_c1a_cabauatan_candelaria_vivas.initializeFiles();

        try {
            registerClient(false, true,true,true,true, true);

            do {
                System.out.println("Let's check your information.");
            } while (!doubleCheck(last_name, first_name, address, email, phoneNumber, PIN));

            String clientId = generateClientId();


            saveClientToFile(last_name, first_name, address, email, phoneNumber, clientId, PIN);

            System.out.println("Client registration successful!");
            System.out.println("Your Client ID is: " + clientId);


        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }

        client_register_sc.close();
    }

    // boolean variables are used to check if the user wants to change information or not.
    private static void registerClient(boolean retry, boolean name_change, boolean address_change, boolean email_change, boolean phone_change, boolean PIN_change) throws IOException {


        if (!retry) {
            System.out.println("Client Registration");
            System.out.println("-------------------");
            System.out.println("Personal Info:");
        } else {
            System.out.println("Please type your information correctly.");
        }



        if (name_change) {
            last_name = "";
            first_name = "";
            System.out.print("Enter your last name: ");
            last_name = client_register_sc.nextLine();
            while (last_name.isEmpty()) {
                System.out.println("Name cannot be empty. Please enter your last name:");
                last_name = client_register_sc.nextLine();
            }

            System.out.print("Enter your first name: ");
            first_name = client_register_sc.nextLine();
            while (first_name.isEmpty()) {
                System.out.println("Name cannot be empty. Please enter your first name:");
                first_name = client_register_sc.nextLine();
            }
        }


        if (address_change) {
            address = "";
            System.out.print("Enter your address: ");
            address = client_register_sc.nextLine();
            while (address.isEmpty()) {
                System.out.println("Address cannot be empty. Please enter your address:");
                address = client_register_sc.nextLine();
            }
        }


        if (email_change) {
            email = "";
            boolean validEmail = false;
            while (!validEmail) {
                System.out.print("Enter your email: ");
                email = client_register_sc.nextLine();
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
                phoneNumber = client_register_sc.nextLine();
                if (isValidPhoneNumber(phoneNumber)) {
                    validPhoneNumber = true;
                } else {
                    System.out.println("Invalid phone number format. Please use the Philippine format (e.g., 09123456789).");
                }
            }
        }

        if (PIN_change) {
            PIN = "";
            String PINnum = "";
            for (boolean rePIN = false, validPin = false; !validPin; ) {
                String firstPrint = ("Enter your 6-Digit PIN: ");
                String rePrint = ("Re-enter your 6-Digit PIN: ");
                for (byte fail_ctr = 0; !validPin; ) {
                    try {
                        System.out.print(rePIN ? rePrint : firstPrint);
                        PINnum = client_register_sc.nextLine();
                    } catch (Exception e) {
                        System.out.println("Invalid PIN format. Please enter a valid PIN.");
                        client_register_sc.nextLine();
                        continue;
                    }

                    if (rePIN) {
                        if (PIN.equals(PINnum)) {
                            validPin = true;
                        } else {
                            System.out.println("PIN does not match.");
                            fail_ctr++;
                            if (fail_ctr >= 3) {
                                System.out.print("Change PIN? (Y/N): ");
                                char pinchange = client_register_sc.next().toLowerCase().charAt(0);

                                while (pinchange != 'y' && pinchange != 'n') {
                                    System.out.println("Invalid. Please enter (Y/N)");
                                    System.out.print("Change PIN? (Y/N): ");
                                    pinchange = client_register_sc.next().toLowerCase().charAt(0);
                                }

                                if (pinchange == 'y') {
                                    fail_ctr = 0;
                                    rePIN = false;
                                }
                            }
                            continue;
                        }
                    }

                    PIN = PINnum;


                    if (!PINnum.matches("\\d{6}")) {
                        System.out.println("PIN must be 6 digits.");
                        PIN = "";
                        continue;
                    } else {
                        rePIN = true;
                    }
                }
            }
        }


    }

    private static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        return matcher.matches();
    }

    private static boolean isValidPhoneNumber(String number) {
        if (number == null) {
            return false;
        }
        Matcher matcher = PHONE_PATTERN.matcher(number);
        return matcher.matches();
    }
    private static String generateClientId() throws IOException {
        String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
        String randomPart = generateRandomNumber();
        String clientId = "CL" + year + randomPart;

        while (isClientIdExists(clientId)) {
            randomPart = generateRandomNumber();
            clientId = "CL" + year + randomPart;
        }
        return clientId;
    }

    private static String generateRandomNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < client_register.CLIENT_ID_LENGTH; i++) {
            sb.append(random.nextInt(10)); 
        }
        return sb.toString();
    }

    private static boolean isClientIdExists(String clientId) throws IOException {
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


    // double checks if user information is correct.
    private static boolean doubleCheck(String last_name, String first_name, String address, String email, String phoneNumber, String PIN) {

        System.out.println("--------------------------");
        System.out.println("Name: " + last_name + ", " + first_name);
        System.out.println("Address: " + address);
        System.out.println("Email: " + email);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("PIN: " + PIN);
        System.out.println("--------------------------");

        System.out.println("Are you sure your information is correct? (Y/N)");
        char change_infochoice = client_register_sc.next().toLowerCase().charAt(0);

        while (change_infochoice != 'y' && change_infochoice != 'n') {
            System.out.println("Invalid input. Please try again.");
            System.out.println("Are you sure your information is correct? (Y/N)");
            change_infochoice = client_register_sc.next().toLowerCase().charAt(0);
        }

        boolean correct_info = false;
        if (change_infochoice == 'y') {
            correct_info = true;
        } else {
            changeWhichClient();
        }
        return correct_info;
    }

    private static void changeWhichClient() {

        byte choice = 0;

        do {
            try {
                System.out.println("Which do you want to change?");
                System.out.println("1. Name");
                System.out.println("2. Address");
                System.out.println("3. Email");
                System.out.println("4. Phone Number");
                System.out.println("5. PIN");
                System.out.println("6. All Information");
                choice = client_register_sc.nextByte();

                if (choice > 6 || choice < 1) {
                    System.out.println("Invalid input. Please enter between 1 and 6.");
                }

            }
            catch (Exception e) {
                System.out.println("Invalid input. Please try again.");
                client_register_sc.nextLine();
            }
        } while (choice > 6 || choice < 1);

        switch (choice) {
            case 1: {
                try {
                    registerClient(true, true,false,false,false, false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 2: {
                try {
                    registerClient(true, false,true,false,false, false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 3: {
                try {
                    registerClient(true, false,false,true,false, false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 4: {
                try {
                    registerClient(true, false,false,false,true, false);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 5 : {
                try {
                    registerClient(true, false,false,false,false, true);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
            case 6: {
                try {
                    registerClient(true, true,true,true,true, true);
                } catch (IOException e) {
                    System.err.println("An error occurred: " + e.getMessage());
                }
                break;
            }
        }

    }

    private static void saveClientToFile(String last_name, String first_name, String address, String email, String phoneNumber, String clientId, String PIN) throws IOException {
        File file = new File(CLIENT_FILE);
        FileWriter fw = new FileWriter(file, true);
        PrintWriter pw = new PrintWriter(fw);

        pw.println("--------------------------");
        pw.println("Client ID: " + clientId);
        pw.println("Name: " + last_name + ", " + first_name);
        pw.println("Address: " + address);
        pw.println("Email: " + email);
        pw.println("Phone Number: " + phoneNumber);
        pw.println("PIN: " + PIN);
        pw.println("--------------------------");
        pw.close();
    }
}
