package glucotrack;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static User user = null;
    static ArrayList<Reading> readings = new ArrayList<>();

    public static void main(String[] args) {
        try {
            Database.createTables();
        } catch (SQLException e) {
            System.out.println("Cannot connect to MySQL: " + e.getMessage());
            System.out.println("Start MySQL and check the password in Database.java");
            return;
        }

        int choice = 0;
        while (choice != 9) {
            showMenu();
            choice = readNumber("Enter your choice: ", 1, 9);
            try {
                if (choice == 1) {
                    register();
                } else if (choice == 2) {
                    login();
                } else if (choice == 9) {
                    System.out.println("Thank you for using GlucoTrack Pro!");
                } else if (user == null) {
                    System.out.println("Please login first.");
                } else if (choice == 3) {
                    addReading();
                } else if (choice == 4) {
                    showReadings(ReadingTools.getHistory(readings));
                } else if (choice == 5) {
                    searchReading();
                } else if (choice == 6) {
                    updateReading();
                } else if (choice == 7) {
                    deleteReading();
                } else if (choice == 8) {
                    showReport();
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    static void showMenu() {
        System.out.println("\n===== GLUCOTRACK PRO =====");
        System.out.println("BLOOD GLUCOSE TRACKING SYSTEM");
        if (user != null) {
            System.out.println("Logged in as " + user.getName());
        }
        System.out.println("1. Register User");
        System.out.println("2. Login");
        System.out.println("3. Add Glucose Reading");
        System.out.println("4. View All Readings");
        System.out.println("5. Search Reading");
        System.out.println("6. Update Reading");
        System.out.println("7. Delete Reading");
        System.out.println("8. View Reports");
        System.out.println("9. Exit");
    }

    static void register() throws SQLException {
        String name = readText("Name: ");
        String email = readText("Email: ");
        String password = readText("Password (at least 8 characters): ");

        if (name.isEmpty() || !email.contains("@") || password.length() < 8) {
            System.out.println("Please enter a name, a valid email and a password of at least 8 characters.");
            return;
        }
        try {
            UserDao.register(name, email, password);
            System.out.println("Registered successfully. Now choose 2 to login.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("This email is already registered.");
        }
    }

    static void login() throws SQLException {
        String email = readText("Email: ");
        String password = readText("Password: ");
        User found = UserDao.login(email, password);

        if (found == null) {
            System.out.println("Wrong email or password.");
        } else {
            user = found;
            loadReadings();
            System.out.println("Welcome, " + user.getName() + "! You have " + readings.size() + " readings.");
        }
    }

    static void addReading() throws SQLException {
        Reading r = readReading(0);
        ReadingDao.add(user.getId(), r);
        loadReadings();
        System.out.println("Reading added.");
    }

    static void searchReading() {
        int choice = readNumber("Search by 1. ID  2. Date: ", 1, 2);
        if (choice == 1) {
            Reading r = findReading();
            if (r != null) {
                showReadings(List.of(r));
            }
        } else {
            LocalDate date = readDate();
            showReadings(ReadingTools.findByDate(readings, date));
        }
    }

    static void updateReading() throws SQLException {
        Reading old = findReading();
        if (old != null) {
            showReadings(List.of(old));
            System.out.println("Enter the new values:");
            ReadingDao.update(readReading(old.getId()));
            loadReadings();
            System.out.println("Reading updated.");
        }
    }

    static void deleteReading() throws SQLException {
        Reading r = findReading();
        if (r != null) {
            showReadings(List.of(r));
            if (readText("Delete this reading? (y/n): ").equalsIgnoreCase("y")) {
                ReadingDao.delete(r.getId());
                loadReadings();
                System.out.println("Reading deleted.");
            }
        }
    }

    static void showReport() {
        int days = readNumber("Report for how many days (1 to 365)? ", 1, 365);
        LocalDate firstDay = LocalDate.now().minusDays(days - 1);

        int count = 0;
        int total = 0;
        int highest = 0;
        int lowest = 1000;
        for (Reading r : readings) {
            if (!r.getDate().isBefore(firstDay)) {
                count++;
                total = total + r.getLevel();
                highest = Math.max(highest, r.getLevel());
                lowest = Math.min(lowest, r.getLevel());
            }
        }

        if (count == 0) {
            System.out.println("No readings in this period.");
            return;
        }
        System.out.println("\n--- Report: " + firstDay + " to " + LocalDate.now() + " ---");
        System.out.println("Total readings : " + count);
        System.out.println("Average level  : " + Math.round((double) total / count) + " mg/dL");
        System.out.println("Highest level  : " + highest + " mg/dL");
        System.out.println("Lowest level   : " + lowest + " mg/dL");
    }

    static void loadReadings() throws SQLException {
        readings = ReadingDao.getAll(user.getId());
    }

    static void showReadings(List<Reading> list) {
        if (list.isEmpty()) {
            System.out.println("No readings found.");
            return;
        }
        System.out.printf("%n%-5s %-12s %-7s %-7s %-12s %s%n", "ID", "Date", "Time", "mg/dL", "Meal", "Notes");
        for (Reading r : list) {
            System.out.printf("%-5d %-12s %-7s %-7d %-12s %s%n",
                    r.getId(), r.getDate(), r.getTime(), r.getLevel(), r.getMeal(), r.getNotes());
        }
    }

    static Reading findReading() {
        int id = readNumber("Reading ID: ", 1, Integer.MAX_VALUE);
        Reading r = ReadingTools.findById(readings, id);
        if (r == null) {
            System.out.println("Reading not found.");
        }
        return r;
    }

    static Reading readReading(int id) {
        int level = readNumber("Glucose level (mg/dL): ", 20, 600);
        LocalDate date = readDate();
        LocalTime time = readTime();
        String meal = "Before Meal";
        if (readNumber("1. Before Meal  2. After Meal: ", 1, 2) == 2) {
            meal = "After Meal";
        }
        String notes = readText("Notes (optional): ");
        return new Reading(id, level, date, time, meal, notes);
    }

    static String readText(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    static int readNumber(String message, int min, int max) {
        while (true) {
            try {
                int number = Integer.parseInt(readText(message));
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Please enter a valid number.");
        }
    }

    static LocalDate readDate() {
        while (true) {
            try {
                LocalDate date = LocalDate.parse(readText("Date (YYYY-MM-DD): "));
                if (!date.isAfter(LocalDate.now())) {
                    return date;
                }
                System.out.println("The date cannot be in the future.");
            } catch (DateTimeException e) {
                System.out.println("Please enter a date like 2025-03-09.");
            }
        }
    }

    static LocalTime readTime() {
        while (true) {
            try {
                return LocalTime.parse(readText("Time (HH:MM, 24-hour): "));
            } catch (DateTimeException e) {
                System.out.println("Please enter a time like 08:30.");
            }
        }
    }
}
