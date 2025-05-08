import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    private static final String CLIENT_FILE = "CLIENT.txt";
    private static final int CLIENT_ID_LENGTH = 8;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(09)\\d{9}$"); 
    public static void main(String[] args) {
        try {
            registerClient();
        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }

    public static void registerClient() throws IOException {
        Scanner scanner = new Scanner(System.in);


        System.out.println("Client Registration");
        System.out.println("-------------------");
        System.out.println("Personal Info:");

        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        while (name.isEmpty()) {
            System.out.println("Name cannot be empty. Please enter your name:");
            name = scanner.nextLine();
        }


        System.out.print("Enter your address: ");
        String address = scanner.nextLine();
        while (address.isEmpty()) {
            System.out.println("Address cannot be empty. Please enter your address:");
            address = scanner.nextLine();
        }


        String email = "";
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


        String phoneNumber = "";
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

        String clientId = generateClientId();


        saveClientToFile(name, address, email, phoneNumber, clientId);

        System.out.println("Client registration successful!");
        System.out.println("Your Client ID is: " + clientId);

        scanner.close();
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
        String randomPart = generateRandomNumber(CLIENT_ID_LENGTH);
        String clientId = "CL" + year + randomPart;


        while (isClientIdExists(clientId)) {
            randomPart = generateRandomNumber(CLIENT_ID_LENGTH);
            clientId = "CL" + year + randomPart;
        }
        return clientId;
    }

    private static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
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

    private static void saveClientToFile(String name, String address, String email, String phoneNumber, String clientId) throws IOException {
        File file = new File(CLIENT_FILE);
        FileWriter fw = new FileWriter(file, true);
        PrintWriter pw = new PrintWriter(fw);

        pw.println("--------------------------");
        pw.println("Client ID: " + clientId);
        pw.println("Name: " + name);
        pw.println("Address: " + address);
        pw.println("Email: " + email);
        pw.println("Phone Number: " + phoneNumber);
        pw.println("--------------------------");
        pw.close();
    }
}
