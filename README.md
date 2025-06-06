# DLSL Hotel Reservation System
## Instructions and Prerequisites

### Installation
1. Ensure a Java IDE is installed on your system.

2. Download the DLSL Hotel Reservation System files to your computer.

3. Ensure all data and java files exist.

4. Navigate to the directory containing the program files.

5. Use preffered Java IDE and open project folder.

### Running the Program
1. Compile the Java files (if not already compiled):

2. Run the main program: finals_c1a_cabauatan_candelaria_vivas.java

3. The system will automatically create necessary data files on first run.

### Java Files
- client_login.java
- client_menu.java
- client_register.java
- finals_c1a_cabauatan_candelaria_vivas.java
- hotel_staff_functions.java
- manager_menu.java
- receptionist_menu.java
- reserve_creation.java

### Data File Structure
The system uses several text files to store data:
- CLIENT.txt: Stores client information
- RESERVE.txt: Stores reservation information
- CHECKED_IN.txt: Stores checked-in guest information
- CANCELLED.txt: Stores cancelled reservation information
- HOTEL_STAFF.txt: Stores hotel staff information

These files are automatically created when the program is first run.

### Default Staff Accounts
To access the staff functionality, you'll need to create staff accounts in the HOTEL_STAFF.txt file with the following format:

```
--------------------------
Staff ID: ST2023XXXXX
Name: Staff Name
PIN: 1234
Manager: Yes/No
--------------------------
```

Replace XXXXX with random digits, and set Manager to "Yes" for manager access or "No" for receptionist access.
