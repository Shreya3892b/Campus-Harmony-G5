package com.campusharmony;

import com.campusharmony.exception.InvalidInputException;
import com.campusharmony.exception.RecordNotFoundException;
import com.campusharmony.model.AttendanceRecord;
import com.campusharmony.model.Complaint;
import com.campusharmony.model.Course;
import com.campusharmony.model.MarksRecord;
import com.campusharmony.model.Person;
import com.campusharmony.model.Student;
import com.campusharmony.service.CampusService;
import com.campusharmony.util.AttendanceThreadHelper;
import com.campusharmony.util.CsvFileHelper;
import com.campusharmony.util.DatabaseHelper;
import com.campusharmony.util.GenericRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main interactive console application for Campus Harmony (Core Java).
 */
public class CampusHarmonyApp {

    private static final String CSV_FILE = "students_export.csv";
    private static final String BYTE_REPORT_FILE = "campus_summary.txt";

    public static void main(String[] args) {
        CampusService service = new CampusService();
        DatabaseHelper dbHelper = new DatabaseHelper();
        Scanner scanner = new Scanner(System.in);

        System.out.println("===================================================");
        System.out.println("   CAMPUS HARMONY - CORE JAVA CONSOLE SYSTEM");
        System.out.println("===================================================");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String choiceInput = scanner.nextLine().trim();

            int choice;
            try {
                choice = Integer.parseInt(choiceInput); // Wrapper class parsing
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid menu number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        handleStudentMenu(service, scanner);
                        break;
                    case 2:
                        handleSortingAndStreams(service);
                        break;
                    case 3:
                        handleAttendanceAndMarks(service, scanner);
                        break;
                    case 4:
                        handleComplaintsAndLogs(service, scanner);
                        break;
                    case 5:
                        handleFileIoDemo(service);
                        break;
                    case 6:
                        System.out.println("\n--- Multithreading & Synchronization Demo ---");
                        System.out.println(AttendanceThreadHelper.runDemo());
                        break;
                    case 7:
                        handleJdbcMenu(dbHelper, scanner);
                        break;
                    case 8:
                        handleOopGenericsAndStringDemo(service);
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting Campus Harmony. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Try 0-8.");
                }
            } catch (InvalidInputException | RecordNotFoundException e) {
                System.out.println("[Validation Error] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n------------------- MAIN MENU ---------------------");
        System.out.println("1. Manage Students (List / Add / Search / Remove)");
        System.out.println("2. Sort Students & Stream Analytics");
        System.out.println("3. Attendance, Defaulters, 2D Marks & Timetable");
        System.out.println("4. Complaints Queue (PriorityQueue) & Activity Log");
        System.out.println("5. File Handling (CSV Export/Import, Bytes, Tokenizer)");
        System.out.println("6. Multithreading (Thread, synchronized, wait/notify)");
        System.out.println("7. JDBC MySQL Database Operations");
        System.out.println("8. OOP Polymorphism, Generics & String Pool Demo");
        System.out.println("0. Exit");
    }

    private static void handleStudentMenu(CampusService service, Scanner sc) throws InvalidInputException {
        System.out.println("\n[1] View All  [2] Add Student  [3] Find by Roll  [4] Remove by Roll");
        System.out.print("Choice: ");
        String sub = sc.nextLine().trim();

        if ("1".equals(sub)) {
            for (Student s : service.getAllStudents()) {
                System.out.println("  " + s.getSummary());
            }
            System.out.println("Sorted Departments (TreeSet): " + service.getDepartmentsSorted());
            System.out.println("Department Counts (LinkedHashMap): " + service.getDepartmentCounts());
        } else if ("2".equals(sub)) {
            System.out.print("Roll: ");
            String roll = sc.nextLine();
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Department (e.g. CSE, IT): ");
            String dept = sc.nextLine();
            System.out.print("Semester (1-8): ");
            int sem = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Phone: ");
            String phone = sc.nextLine();

            Student created = service.addStudent(roll, name, dept, sem, email, phone, "Active");
            System.out.println("Added: " + created);
        } else if ("3".equals(sub)) {
            System.out.print("Enter Roll: ");
            Student s = service.findByRoll(sc.nextLine());
            System.out.println("Found: " + s);
        } else if ("4".equals(sub)) {
            System.out.print("Enter Roll to remove: ");
            service.removeStudentByRoll(sc.nextLine());
            System.out.println("Student removed successfully.");
        }
    }

    private static void handleSortingAndStreams(CampusService service) {
        System.out.println("\n--- Sorted by Name (Comparator + Lambda) ---");
        for (Student s : service.sortStudents("name")) {
            System.out.println("  " + s.getRoll() + " - " + s.getName());
        }

        System.out.println("\n--- Sorted by Attendance Descending ---");
        for (Student s : service.sortStudents("attendance")) {
            AttendanceRecord att = service.getAttendance(s.getRoll());
            System.out.printf("  %s - %s: %.1f%%%n", s.getRoll(), s.getName(), att.getPercentage());
        }

        System.out.println("\n--- Stream API: Distinct Departments ---");
        System.out.println("  " + service.getDistinctSortedDepartmentsViaStream());

        System.out.println("\n--- Stream API: Paginated Students (skip 1, limit 2) ---");
        service.getStudentsPage(1, 2).forEach(System.out::println);

        System.out.println("\n--- Lambda Filter: CSE Students ---");
        List<Student> cse = service.filterStudents(s -> "CSE".equalsIgnoreCase(s.getDepartment()));
        cse.forEach(s -> System.out.println("  " + s.getName()));
    }

    private static void handleAttendanceAndMarks(CampusService service, Scanner sc) throws InvalidInputException {
        System.out.println("\n--- Attendance Defaulters (< 75%) ---");
        for (Student d : service.getDefaulters(75.0)) {
            System.out.println("  " + service.getAttendance(d.getRoll()) + " | " + d.getName());
        }

        System.out.println("\n--- 2D Array: Student Marks Matrix ---");
        List<Student> list = service.getAllStudents();
        int[][] matrix = service.buildMarksMatrix();
        System.out.print("Roll       ");
        for (String sub : MarksRecord.SUBJECT_NAMES) {
            System.out.printf("%-14s", sub);
        }
        System.out.println("Avg");

        for (int i = 0; i < matrix.length; i++) {
            System.out.printf("%-11s", list.get(i).getRoll());
            int sum = 0;
            for (int j = 0; j < matrix[i].length; j++) {
                System.out.printf("%-14d", matrix[i][j]);
                sum += matrix[i][j];
            }
            System.out.printf("%.1f%n", sum / (double) matrix[i].length);
        }

        System.out.println("\n--- 2D Array: Weekly Timetable ---");
        String[][] grid = service.getTimetableGrid();
        String[] days = service.getDays();
        for (int d = 0; d < grid.length; d++) {
            System.out.print(days[d] + ": ");
            for (int p = 0; p < grid[d].length; p++) {
                System.out.print("[P" + (p + 1) + ": " + grid[d][p] + "] ");
            }
            System.out.println();
        }

        System.out.print("\nMark attendance for a roll? (y/n): ");
        if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
            System.out.print("Roll: ");
            String roll = sc.nextLine();
            System.out.print("Present? (true/false): ");
            boolean present = Boolean.parseBoolean(sc.nextLine().trim());
            service.markAttendance(roll, present);
            System.out.println("Updated: " + service.getAttendance(roll));
        }
    }

    private static void handleComplaintsAndLogs(CampusService service, Scanner sc) throws InvalidInputException {
        System.out.println("\n--- Pending Complaints (PriorityQueue: 1=High first) ---");
        for (Complaint c : service.getPendingComplaintsOrdered()) {
            System.out.println("  " + c);
        }

        System.out.println("\n--- Recent Activity Log (LinkedList) ---");
        for (String log : service.getActivityHistory(false)) {
            System.out.println("  * " + log);
        }

        System.out.print("\nResolve highest-priority complaint? (y/n): ");
        if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
            Complaint resolved = service.resolveNextComplaint();
            System.out.println("Resolved: " + resolved);
        }
    }

    private static void handleFileIoDemo(CampusService service) {
        try {
            CsvFileHelper.exportStudentsToCsv(service.getAllStudents(), CSV_FILE);
            System.out.println("Exported students to " + CSV_FILE);

            List<Student> loaded = CsvFileHelper.importStudentsFromCsv(CSV_FILE);
            System.out.println("Imported " + loaded.size() + " students back from CSV.");

            String tokenSummary = CsvFileHelper.countTokens(CSV_FILE);
            System.out.println("StreamTokenizer Result -> " + tokenSummary);

            String summaryText = "Total Students: " + loaded.size()
                    + "\nCourses (TreeMap): " + service.getCoursesSorted().size();
            CsvFileHelper.writeByteReport(summaryText, BYTE_REPORT_FILE);
            System.out.println("Byte Stream Read Back:\n" + CsvFileHelper.readByteReport(BYTE_REPORT_FILE));
        } catch (IOException | InvalidInputException e) {
            System.out.println("[File Error] " + e.getMessage());
        }
    }

    private static void handleJdbcMenu(DatabaseHelper dbHelper, Scanner sc) {
        System.out.println("\n--- JDBC MySQL Menu (DriverManager + PreparedStatement) ---");
        System.out.println("[1] Fetch Students from MySQL  [2] Fetch Courses from MySQL");
        System.out.print("Choice: ");
        String sub = sc.nextLine().trim();
        try {
            if ("1".equals(sub)) {
                List<Student> dbStudents = dbHelper.fetchAllStudents();
                System.out.println("Fetched " + dbStudents.size() + " rows from MySQL:");
                dbStudents.stream().limit(5).forEach(System.out::println);
            } else if ("2".equals(sub)) {
                List<Course> dbCourses = dbHelper.fetchAllCourses();
                System.out.println("Fetched " + dbCourses.size() + " courses from MySQL:");
                dbCourses.forEach(System.out::println);
            }
        } catch (SQLException e) {
            System.out.println("[JDBC Info] Could not connect to MySQL: " + e.getMessage());
            System.out.println("Tip: Ensure MySQL is running and .env has valid CAMPUS_DB_PASSWORD.");
        }
    }

    private static void handleOopGenericsAndStringDemo(CampusService service) {
        System.out.println("\n--- Generics (<T extends Person> & Wildcards) ---");
        GenericRepository<Student> repo = new GenericRepository<>();
        for (Student s : service.getAllStudents()) {
            repo.add(s);
        }
        System.out.println("GenericRepository count: " + repo.count());
        GenericRepository.printPersonRoles(service.getAllTeachers());

        System.out.println("\n--- String Pool & Immutability ---");
        String s1 = "CampusHarmony";
        String s2 = "CampusHarmony";
        String s3 = new String("CampusHarmony");
        System.out.println("s1 == s2 (same pool literal): " + (s1 == s2));
        System.out.println("s1 == s3 (new object): " + (s1 == s3));
        System.out.println("s1.equals(s3): " + s1.equals(s3));
        System.out.println("Total Person objects created (static counter): " + Person.getTotalPersons());
    }
}
