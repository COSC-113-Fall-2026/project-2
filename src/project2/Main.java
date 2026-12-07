import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LabManagementSystem {
    private static final Scanner input = new Scanner(System.in);
    private static final String DATA_FILE = "lab_system_data.ser";
    private static Database db = loadData();
    private static User currentUser;
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        addDefaultUsers();
        System.out.println("Laboratory Inventory and Equipment Management System");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Log in");
            System.out.println("2. Exit");
            int choice = readInt("Choose an option: ");

            if (choice == 1) {
                login();
            } else if (choice == 2) {
                saveData();
                running = false;
                System.out.println("System closed.");
            } else {
                System.out.println("Please choose a valid option.");
            }
        }
    }

    private static void login() {
        System.out.print("Username: ");
        String username = input.nextLine().trim();
        System.out.print("Password: ");
        String password = input.nextLine().trim();

        for (User user : db.users) {
            if (user.username.equals(username) && user.password.equals(password)) {
                currentUser = user;
                System.out.println("\nWelcome, " + user.name + "!");
                openMenu();
                return;
            }
        }
        System.out.println("Username or password was incorrect.");
    }

    private static void openMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            if (currentUser.role.equals("Administrator")) {
                loggedIn = administratorMenu();
            } else if (currentUser.role.equals("Faculty")) {
                loggedIn = facultyMenu();
            } else {
                loggedIn = studentMenu();
            }
        }
        currentUser = null;
        saveData();
    }

    private static boolean administratorMenu() {
        System.out.println("\nAdministrator Menu");
        System.out.println("1. Add student or faculty member");
        System.out.println("2. View users");
        System.out.println("3. Update user information");
        System.out.println("4. Register equipment");
        System.out.println("5. View all equipment");
        System.out.println("6. Update equipment information");
        System.out.println("7. View equipment assignment history");
        System.out.println("8. View laboratory access history");
        System.out.println("9. Log out");

        int choice = readInt("Choose an option: ");
        switch (choice) {
            case 1: addUser(); break;
            case 2: viewUsers(); break;
            case 3: updateUser(); break;
            case 4: registerEquipment(); break;
            case 5: viewEquipment(); break;
            case 6: updateEquipment(); break;
            case 7: viewAssignmentHistory(); break;
            case 8: viewAccessHistory(); break;
            case 9: return false;
            default: System.out.println("Please choose a valid option.");
        }
        return true;
    }

    private static boolean facultyMenu() {
        System.out.println("\nFaculty Menu");
        System.out.println("1. View available equipment");
        System.out.println("2. Assign equipment to a student or group");
        System.out.println("3. View equipment usage records");
        System.out.println("4. Return equipment and record its condition");
        System.out.println("5. View laboratory access history");
        System.out.println("6. Log laboratory entry");
        System.out.println("7. Log laboratory exit");
        System.out.println("8. Log out");

        int choice = readInt("Choose an option: ");
        switch (choice) {
            case 1: viewAvailableEquipment(); break;
            case 2: assignEquipment(); break;
            case 3: viewAssignmentHistory(); break;
            case 4: returnEquipment(); break;
            case 5: viewAccessHistory(); break;
            case 6: logEntry(); break;
            case 7: logExit(); break;
            case 8: return false;
            default: System.out.println("Please choose a valid option.");
        }
        return true;
    }

    private static boolean studentMenu() {
        System.out.println("\nStudent Menu");
        System.out.println("1. View equipment assigned to me");
        System.out.println("2. View my laboratory access history");
        System.out.println("3. Log laboratory entry");
        System.out.println("4. Log laboratory exit");
        System.out.println("5. Log out");

        int choice = readInt("Choose an option: ");
        switch (choice) {
            case 1: viewMyAssignments(); break;
            case 2: viewMyAccessHistory(); break;
            case 3: logEntry(); break;
            case 4: logExit(); break;
            case 5: return false;
            default: System.out.println("Please choose a valid option.");
        }
        return true;
    }

    private static void addUser() {
        System.out.println("\n1. Student");
        System.out.println("2. Faculty");
        int type = readInt("Choose user type: ");
        if (type != 1 && type != 2) {
            System.out.println("Invalid user type.");
            return;
        }

        String role = type == 1 ? "Student" : "Faculty";
        System.out.print("Full name: ");
        String name = input.nextLine().trim();
        System.out.print("New username: ");
        String username = input.nextLine().trim();
        if (name.isEmpty() || username.isEmpty() || findUser(username) != null) {
            System.out.println("Please enter a name and a username that is not already being used.");
            return;
        }
        System.out.print("Password: ");
        String password = input.nextLine().trim();
        if (password.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return;
        }
        db.users.add(new User(name, username, password, role));
        saveData();
        System.out.println(role + " account added.");
    }

    private static void viewUsers() {
        System.out.println("\nUser List");
        for (User user : db.users) {
            System.out.println(user.name + " | " + user.username + " | " + user.role);
        }
    }

    private static void updateUser() {
        System.out.print("Enter the username of the person to update: ");
        User user = findUser(input.nextLine().trim());
        if (user == null || user.role.equals("Administrator")) {
            System.out.println("User was not found or cannot be updated.");
            return;
        }
        System.out.print("New full name: ");
        String name = input.nextLine().trim();
        System.out.print("New password: ");
        String password = input.nextLine().trim();
        if (!name.isEmpty()) user.name = name;
        if (!password.isEmpty()) user.password = password;
        saveData();
        System.out.println("User information updated.");
    }

    private static void registerEquipment() {
        System.out.print("Equipment name: ");
        String name = input.nextLine().trim();
        System.out.print("Equipment category: ");
        String category = input.nextLine().trim();
        System.out.print("Equipment condition: ");
        String condition = input.nextLine().trim();
        if (name.isEmpty() || category.isEmpty() || condition.isEmpty()) {
            System.out.println("Please fill in all equipment information.");
            return;
        }
        String id = "LAB" + String.format("%04d", db.nextEquipmentNumber++);
        db.equipment.add(new Equipment(id, name, category, condition));
        saveData();
        System.out.println("Equipment registered. Its ID is " + id + ".");
    }

    private static void viewEquipment() {
        System.out.println("\nEquipment List");
        if (db.equipment.isEmpty()) System.out.println("No equipment has been registered yet.");
        for (Equipment item : db.equipment) printEquipment(item);
    }

    private static void viewAvailableEquipment() {
        System.out.println("\nAvailable Equipment");
        boolean found = false;
        for (Equipment item : db.equipment) {
            if (item.available) {
                printEquipment(item);
                found = true;
            }
        }
        if (!found) System.out.println("There is no equipment available right now.");
    }

    private static void printEquipment(Equipment item) {
        System.out.println(item.id + " | " + item.name + " | " + item.category
                + " | " + (item.available ? "Available" : "Assigned") + " | Condition: " + item.condition);
    }

    private static void updateEquipment() {
        System.out.print("Enter equipment ID: ");
        Equipment item = findEquipment(input.nextLine().trim());
        if (item == null) {
            System.out.println("Equipment was not found.");
            return;
        }
        System.out.print("New name (press Enter to keep current): ");
        String name = input.nextLine().trim();
        System.out.print("New category (press Enter to keep current): ");
        String category = input.nextLine().trim();
        System.out.print("New condition (press Enter to keep current): ");
        String condition = input.nextLine().trim();
        if (!name.isEmpty()) item.name = name;
        if (!category.isEmpty()) item.category = category;
        if (!condition.isEmpty()) item.condition = condition;
        saveData();
        System.out.println("Equipment information updated.");
    }

    private static void assignEquipment() {
        viewAvailableEquipment();
        System.out.print("Enter equipment ID to assign: ");
        Equipment item = findEquipment(input.nextLine().trim());
        if (item == null || !item.available) {
            System.out.println("That equipment is not available for assignment.");
            return;
        }

        System.out.println("1. Assign to one student");
        System.out.println("2. Assign to a group");
        int type = readInt("Choose assignment type: ");
        if (type != 1 && type != 2) {
            System.out.println("Invalid assignment type.");
            return;
        }

        Set<String> studentUsernames = new LinkedHashSet<>();
        String receiver;
        if (type == 1) {
            System.out.print("Enter student username: ");
            String username = input.nextLine().trim();
            User student = findUser(username);
            if (student == null || !student.role.equals("Student")) {
                System.out.println("That student account was not found.");
                return;
            }
            studentUsernames.add(username);
            receiver = student.name;
        } else {
            System.out.print("Enter group name: ");
            receiver = input.nextLine().trim();
            System.out.print("Enter student usernames separated by commas: ");
            String[] names = input.nextLine().split(",");
            for (String value : names) {
                String username = value.trim();
                User student = findUser(username);
                if (student == null || !student.role.equals("Student")) {
                    System.out.println("Student username not found: " + username + ". Assignment cancelled.");
                    return;
                }
                studentUsernames.add(username);
            }
            if (receiver.isEmpty() || studentUsernames.isEmpty()) {
                System.out.println("A group name and at least one student are required.");
                return;
            }
            receiver = "Group: " + receiver;
        }

        LocalDate assignmentDate = readDate("Assignment date (yyyy-MM-dd): ");
        LocalDate returnDate = readDate("Expected return date (yyyy-MM-dd): ");
        if (assignmentDate == null || returnDate == null || returnDate.isBefore(assignmentDate)) {
            System.out.println("Please enter valid dates. The return date cannot be before the assignment date.");
            return;
        }

        Assignment record = new Assignment(item.id, item.name, receiver, studentUsernames,
                currentUser.username, assignmentDate, returnDate);
        db.assignments.add(record);
        item.available = false;
        saveData();
        System.out.println("Equipment assigned successfully.");
    }

    private static void returnEquipment() {
        System.out.print("Enter equipment ID being returned: ");
        String id = input.nextLine().trim();
        Assignment active = findActiveAssignment(id);
        if (active == null) {
            System.out.println("There is no active assignment for that equipment.");
            return;
        }
        System.out.print("Condition when returned: ");
        String condition = input.nextLine().trim();
        if (condition.isEmpty()) {
            System.out.println("Please enter the equipment condition.");
            return;
        }
        active.actualReturnDate = LocalDate.now();
        active.returnCondition = condition;
        active.active = false;
        Equipment item = findEquipment(id);
        if (item != null) {
            item.available = true;
            item.condition = condition;
        }
        saveData();
        System.out.println("Return recorded. Equipment is now available.");
    }

    private static void viewAssignmentHistory() {
        System.out.println("\nEquipment Assignment Records");
        if (db.assignments.isEmpty()) System.out.println("No assignment records found.");
        for (Assignment record : db.assignments) printAssignment(record);
    }

    private static void viewMyAssignments() {
        System.out.println("\nEquipment Assigned to Me");
        boolean found = false;
        for (Assignment record : db.assignments) {
            if (record.studentUsernames.contains(currentUser.username)) {
                printAssignment(record);
                found = true;
            }
        }
        if (!found) System.out.println("There are no equipment assignments for your account.");
    }

    private static void printAssignment(Assignment record) {
        User faculty = findUser(record.facultyUsername);
        String facultyName = faculty == null ? record.facultyUsername : faculty.name;
        System.out.println("Equipment: " + record.equipmentName + " | ID: " + record.equipmentId);
        System.out.println("Assigned to: " + record.receiver + " | Faculty: " + facultyName);
        System.out.println("Assignment date: " + record.assignmentDate + " | Expected return: " + record.expectedReturnDate);
        System.out.println("Actual return: " + (record.actualReturnDate == null ? "Not returned" : record.actualReturnDate));
        System.out.println("Status: " + (record.active ? "Active" : "Returned"));
        if (record.returnCondition != null) System.out.println("Condition when returned: " + record.returnCondition);
        System.out.println();
    }

    private static void logEntry() {
        for (AccessRecord record : db.accessRecords) {
            if (record.username.equals(currentUser.username) && record.exitTime == null) {
                System.out.println("You already have an open laboratory entry record.");
                return;
            }
        }
        db.accessRecords.add(new AccessRecord(currentUser.username, currentUser.name,
                currentUser.role, LocalDateTime.now()));
        saveData();
        System.out.println("Laboratory entry recorded at " + LocalDateTime.now().format(DATE_TIME_FORMAT) + ".");
    }

    private static void logExit() {
        for (int i = db.accessRecords.size() - 1; i >= 0; i--) {
            AccessRecord record = db.accessRecords.get(i);
            if (record.username.equals(currentUser.username) && record.exitTime == null) {
                record.exitTime = LocalDateTime.now();
                saveData();
                System.out.println("Laboratory exit recorded at " + record.exitTime.format(DATE_TIME_FORMAT) + ".");
                return;
            }
        }
        System.out.println("No open laboratory entry record was found.");
    }

    private static void viewAccessHistory() {
        System.out.println("\nLaboratory Access History");
        if (db.accessRecords.isEmpty()) System.out.println("No laboratory access records found.");
        for (AccessRecord record : db.accessRecords) printAccessRecord(record);
    }

    private static void viewMyAccessHistory() {
        System.out.println("\nMy Laboratory Access History");
        boolean found = false;
        for (AccessRecord record : db.accessRecords) {
            if (record.username.equals(currentUser.username)) {
                printAccessRecord(record);
                found = true;
            }
        }
        if (!found) System.out.println("There are no laboratory access records for your account.");
    }

    private static void printAccessRecord(AccessRecord record) {
        String exit = record.exitTime == null ? "Still inside or exit not recorded" : record.exitTime.format(DATE_TIME_FORMAT);
        System.out.println(record.name + " | " + record.role + " | Entry: "
                + record.entryTime.format(DATE_TIME_FORMAT) + " | Exit: " + exit);
    }

    private static User findUser(String username) {
        for (User user : db.users) {
            if (user.username.equalsIgnoreCase(username)) return user;
        }
        return null;
    }

    private static Equipment findEquipment(String id) {
        for (Equipment item : db.equipment) {
            if (item.id.equalsIgnoreCase(id)) return item;
        }
        return null;
    }

    private static Assignment findActiveAssignment(String equipmentId) {
        for (int i = db.assignments.size() - 1; i >= 0; i--) {
            Assignment record = db.assignments.get(i);
            if (record.equipmentId.equalsIgnoreCase(equipmentId) && record.active) return record;
        }
        return null;
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static LocalDate readDate(String message) {
        System.out.print(message);
        String value = input.nextLine().trim();
        try {
            return LocalDate.parse(value);
        } catch (Exception e) {
            System.out.println("Date format should look like 2026-12-06.");
            return null;
        }
    }

    private static void addDefaultUsers() {
        if (findUser("admin") == null) {
            db.users.add(new User("System Administrator", "admin", "admin123", "Administrator"));
        }
        if (findUser("faculty1") == null) {
            db.users.add(new User("Faculty Member", "faculty1", "pass123", "Faculty"));
        }
        if (findUser("student1") == null) {
            db.users.add(new User("Student User", "student1", "pass123", "Student"));
        }
        saveData();
    }

    private static Database loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return new Database();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Database) in.readObject();
        } catch (Exception e) {
            System.out.println("Saved data could not be loaded. A new database will be started.");
            return new Database();
        }
    }

    private static void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(db);
        } catch (IOException e) {
            System.out.println("There was a problem saving the system data.");
        }
    }

    // This class keeps all the system information together so it can be saved.
    private static class Database implements Serializable {
        private static final long serialVersionUID = 1L;
        ArrayList<User> users = new ArrayList<>();
        ArrayList<Equipment> equipment = new ArrayList<>();
        ArrayList<Assignment> assignments = new ArrayList<>();
        ArrayList<AccessRecord> accessRecords = new ArrayList<>();
        int nextEquipmentNumber = 1;
    }

    // Each user has a role that decides which menu they can use.
    private static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        String name;
        String username;
        String password;
        String role;

        User(String name, String username, String password, String role) {
            this.name = name;
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }

    // Equipment stays in the system even after it gets returned.
    private static class Equipment implements Serializable {
        private static final long serialVersionUID = 1L;
        String id;
        String name;
        String category;
        String condition;
        boolean available = true;

        Equipment(String id, String name, String category, String condition) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.condition = condition;
        }
    }

    // This record keeps the assignment details and whether the item was returned.
    private static class Assignment implements Serializable {
        private static final long serialVersionUID = 1L;
        String equipmentId;
        String equipmentName;
        String receiver;
        Set<String> studentUsernames;
        String facultyUsername;
        LocalDate assignmentDate;
        LocalDate expectedReturnDate;
        LocalDate actualReturnDate;
        String returnCondition;
        boolean active = true;

        Assignment(String equipmentId, String equipmentName, String receiver,
                   Set<String> studentUsernames, String facultyUsername,
                   LocalDate assignmentDate, LocalDate expectedReturnDate) {
            this.equipmentId = equipmentId;
            this.equipmentName = equipmentName;
            this.receiver = receiver;
            this.studentUsernames = new LinkedHashSet<>(studentUsernames);
            this.facultyUsername = facultyUsername;
            this.assignmentDate = assignmentDate;
            this.expectedReturnDate = expectedReturnDate;
        }
    }

    // Every entry gets its own record so the system can keep the full access history.
    private static class AccessRecord implements Serializable {
        private static final long serialVersionUID = 1L;
        String username;
        String name;
        String role;
        LocalDateTime entryTime;
        LocalDateTime exitTime;

        AccessRecord(String username, String name, String role, LocalDateTime entryTime) {
            this.username = username;
            this.name = name;
            this.role = role;
            this.entryTime = entryTime;
        }
    }
}
