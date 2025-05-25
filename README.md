public class Main {

    //user ln, fn and clientID;
    static String first_name = "";
    static String last_name = "";
    static String clientId = "";


    private static final String RESERVE_FILE = "RESERVE.txt";
    private static final int TRANS_ID_LENGTH = 6;

    public static String generateTransactionId() throws IOException {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMddyyyy");
        String dateString = dateFormat.format(calendar.getTime());

        String randomPart = generateRandomNumber(TRANS_ID_LENGTH);
        String transId = "TR" + dateString + randomPart;

        while (isTransIdExists(transId)) {
            randomPart = generateRandomNumber(TRANS_ID_LENGTH);
            transId = "CL" + dateString + randomPart;
        }
        return transId;
    }

    private static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private static boolean isTransIdExists(String clientId) throws IOException {
        File file = new File(RESERVE_FILE);
        if (!file.exists()) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Transaction ID:")) {
                    String existingClientId = line.substring(line.indexOf(":") + 1).trim();
                    if (existingClientId.equals(clientId)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }









    public static void fileReservation(File file) {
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

    }

    public static void header() {
        System.out.println("========================================================");
        System.out.println("               HOTEL RESERVATION PORTAL                ");
        System.out.println("========================================================");
        System.out.println();
    }

    public static void facilityOption() {
        System.out.println();
        System.out.println("Note: There is an additional PHP 500.00 for every extra person for room accommodation.\n");

        System.out.println("FACILITY     PRICE PER UNIT  MAXIMUM # OF PAX");
        System.out.println("A. Single Room  ₱1,500.00           2");
        System.out.println("B. Double       ₱2,000.00           3");
        System.out.println("C. King         ₱3,000.00           4");
        System.out.println("D. Suite        ₱4,000.00           5");
        System.out.println();
    }

public static int mealOptions(Scanner sc, int totalGuests){
    System.out.println("Which meal set would you like to avail during your stay?:");
    System.out.println("A. Breakfast: FREE");
    System.out.println("B. Lunch: ₱250 (per person)");
    System.out.println("C. Dinner: ₱350 (per person)");
    System.out.println("D. All");

    char foodOption = sc.next().charAt(0);
    foodOption = Character.toUpperCase(foodOption);

    int lunchRate = 250;
    int dinnerRate = 350;

    if (foodOption == 'A') {
        System.out.println("A. Breakfast: FREE");
        return 0;

    } else if (foodOption == 'B') {
        System.out.println("B. Lunch: ₱250 (per person)");
        return totalGuests * lunchRate;

    } else if (foodOption == 'C') {
        System.out.println("C. Dinner: ₱350 (per person)");
        return totalGuests * dinnerRate;

    } else if (foodOption == 'D') {
        System.out.println("D. All");
        return totalGuests * (lunchRate + dinnerRate);

    } else {
        System.out.println("Invalid option.");
        return 0;
    }
}
    public static void reserveInfo(StringBuilder rd, String clientId, String last_name, String first_name, String transId, String reserveDate, String checkOutDate, int facilityNo){
        rd.append("========================================================\n");
        rd.append("               HOTEL RESERVATION PORTAL                 \n");
        rd.append("========================================================\n\n");
        rd.append("Client ID: " + clientId);
        rd.append("Name: " + last_name + ", " + first_name);
        rd.append("Transaction ID: ").append(transId).append("\n\n");
        rd.append("\n");
        rd.append("Check-in Date: ").append(reserveDate + "\n");
        rd.append("Check-out Date: ").append(checkOutDate+ "\n\n");
        rd.append("No. of facilities reserved: ").append(facilityNo + "\n\n");
    }

    public static void Summary(StringBuilder rd, int totalGuests, double grandTotal, double foodTotal, double finalTotal) {
        rd.append("========================================================\n");
        rd.append("SUMMARY:\n");
        rd.append("Total Guests: ").append(totalGuests + "\n");
        rd.append("Accommodation Total: ₱").append(String.format("%.2f", grandTotal) + "\n");
        rd.append("Meal Charges: ₱").append(String.format("%.2f", foodTotal) + "\n");
        rd.append("Final Total Amount: ₱").append(String.format("%.2f", finalTotal) + "\n");
        rd.append("========================================================\n");
    }



    public static void purchaseSummary(String transId, String checkIn, String checkOut, int totalGuests, double grandTotal, double foodTotal, double finalTotal) {
        System.out.println("\n========================================================");
        System.out.println("                    PURCHASE SUMMARY                    ");
        System.out.println("========================================================");

        System.out.println("Transaction ID: " + transId);
        System.out.println("Check-in Date: " + checkIn);
        System.out.println("Check-out Date: " + checkOut);
        System.out.println("Total Guests: " + totalGuests);
        System.out.println("Accommodation Total: ₱" + String.format("%.2f", grandTotal));
        System.out.println("Meal Charges: ₱" + String.format("%.2f", foodTotal));
        System.out.println("Final Total Amount: ₱" + String.format("%.2f", finalTotal));
        System.out.println("========================================================");
    }






    public static void reserve_creation(){
        Scanner sc = new Scanner(System.in);
        File file = new File("reserve.txt");
        fileReservation(file);

        try {
            FileWriter writer = new FileWriter("reserve.txt");
            StringBuilder rd = new StringBuilder();
            String transId = generateTransactionId();


            header();


                //format checker/expected format ng date

            
                SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy"); //date format na need i-follow sa input
                format.setLenient(false); //validation

                boolean isValid1 = false;
                String reserveDate = "";

                //check-in
                while (!isValid1) {
                    System.out.print("Enter date for reservation (MM/dd/yyyy): ");
                    reserveDate = sc.nextLine();

                    try {
                        format.parse(reserveDate);
                        System.out.println("Reservation Date: " + reserveDate);
                        isValid1 = true;
                    } catch (ParseException e) {
                        System.out.println("Invalid date format. Please refer to the date format example: 05/12/2025.");
                    }
                }

                //check-out
                String checkOutDate = "";
                boolean isValid2 = false;
                while (!isValid2) {
                    System.out.print("Enter date for Check-out (MM/DD/YYYY): ");
                    checkOutDate = sc.nextLine();

                    try {
                        format.parse(checkOutDate);
                        System.out.println("Check-out Date: " + checkOutDate);
                        isValid2 = true;
                    } catch (ParseException e) {
                        System.out.println("Invalid date format. Please refer to the date format example: 05/12/2025.");
                    }
                }

            char facility = ' ';
            int guestNo = 0;
            int maximumGuest = 0;
            double basePrice = 0;
            String facilityName = "";
            int additional = 0;

            int facilityNo;
            double totalAmount = 0;
            double foodTotal = 0;

            facilityOption();
            System.out.print("Enter the number of facilities to reserve: ");
            facilityNo = sc.nextInt();
            sc.nextLine();

            //StringBuilder rd = new StringBuilder(); //long details na so sb

            double grandTotal = 0;
            int totalGuests = 0;




            for (int i = 0; i < facilityNo; i++) {
                additional = 0;
                while (true) {
                    System.out.print("Enter facility " + (i + 1) + " to reserve [A, B, C, D]: ");
                    facility = sc.next().charAt(0);
                    facility = Character.toUpperCase(facility);
                    sc.nextLine();

                    if (facility == 'A' || facility == 'B' || facility == 'C' || facility == 'D') {
                        switch (facility) {
                            case 'A':
                                facilityName = "Single Room";
                                basePrice = 1500;
                                maximumGuest = 2;
                                break;
                            case 'B':
                                facilityName = "Double";
                                basePrice = 2000;
                                maximumGuest = 3;
                                break;
                            case 'C':
                                facilityName = "King";
                                basePrice = 3000;
                                maximumGuest = 4;
                                break;
                            case 'D':
                                facilityName = "Suite";
                                basePrice = 4000;
                                maximumGuest = 5;
                                break;
                        }

                        System.out.print("Enter number of guests: ");
                        guestNo = sc.nextInt();
                        sc.nextLine();
                        System.out.println();

                        if (guestNo > maximumGuest) {//3>2
                            int extra = guestNo - maximumGuest;//3-2=1
                            additional = extra * 500;//1*500=500
                        }

                        totalAmount = basePrice + additional;//2500+500=3000
                        totalGuests += guestNo;
                        grandTotal += totalAmount;

                        rd.append("Facility #").append(i + 1).append(": ").append(facilityName + "\n");
                        rd.append("Guests: ").append(guestNo + "\n");
                        rd.append("Base Price: ₱").append(basePrice+ "\n");
                        rd.append("Additional Charges: ₱").append(additional + "\n");
                        rd.append("Subtotal: ₱").append(String.format("%.2f", totalAmount) + "\n\n");

                        break;

                    } else {
                        System.out.println("Invalid option. Please choose A, B, C, or D only.\n");
                    }
                }
            }

            foodTotal = mealOptions(sc, totalGuests);
            double finalTotal = grandTotal + foodTotal;



            reserveInfo(rd, clientId, last_name, first_name, transId, reserveDate, checkOutDate, facilityNo);

            //Sa TXT
            Summary( rd,  totalGuests,  grandTotal,  foodTotal,  finalTotal);

            //Sa IDE
            purchaseSummary(transId, reserveDate, checkOutDate, totalGuests, grandTotal, foodTotal, finalTotal);


            writer.write(rd.toString());
            writer.close();
            System.out.println("Client info saved to reserve.txt.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }
