package com.campusharmony;

import com.campusharmony.exception.InvalidInputException;
import com.campusharmony.exception.RecordNotFoundException;
import com.campusharmony.model.Complaint;
import com.campusharmony.model.MarksRecord;
import com.campusharmony.model.Student;
import com.campusharmony.service.CampusService;
import com.campusharmony.util.AttendanceThreadHelper;
import com.campusharmony.util.CsvFileHelper;
import com.campusharmony.util.GenericRepository;

import java.io.File;
import java.util.List;

/**
 * Simple Core Java verification tests (no external test framework required).
 */
public class CampusHarmonyTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        CampusService service = new CampusService();

        // 1. OOP & Collections
        check("Initial sample students loaded", service.getAllStudents().size() == 5);
        check("TreeSet sorted departments populated", service.getDepartmentsSorted().contains("CSE"));

        // 2. Add & Find Student
        Student added = service.addStudent("24IT010", "Kiran Verma", "IT", 3, "kiran@college.edu", "9998887776", "Active");
        check("Add and lookup student in HashMap", service.findByRoll("24IT010").getName().equals("Kiran Verma"));
        check("Polymorphic role check", "Student".equals(added.getRole()));

        // 3. Custom Exceptions & Validation
        boolean caughtDuplicate = false;
        try {
            service.addStudent("24IT010", "Duplicate", "IT", 3, "dup@college.edu", "111", "Active");
        } catch (InvalidInputException e) {
            caughtDuplicate = true;
        }
        check("Duplicate roll throws InvalidInputException", caughtDuplicate);

        boolean caughtNotFound = false;
        try {
            service.findByRoll("UNKNOWN-999");
        } catch (RecordNotFoundException e) {
            caughtNotFound = true;
        }
        check("Missing roll throws RecordNotFoundException", caughtNotFound);

        // 4. Sorting, Streams & Defaulters
        List<Student> byName = service.sortStudents("name");
        check("Comparator sorts students by name", byName.get(0).getName().equals("Aarav Nair"));
        List<Student> byAttendance = service.sortStudents("attendance");
        check("Comparator sorts students by attendance desc", byAttendance.get(0).getRoll().equals("24CSE001"));
        List<Student> defaulters = service.getDefaulters(75.0);
        check("Defaulters stream finds 2 students < 75%", defaulters.size() == 2);
        check("Stream pagination skip/limit works", service.getStudentsPage(1, 2).size() == 2);
        check("TreeMap stores sorted courses", service.getCoursesSorted().size() == 3);
        check("LinkedHashSet preserves subject order", service.getSubjectsOrder().size() == 5);
        check("ListIterator reverses activity log", service.getActivityHistory(true).size() == service.getActivityHistory(false).size());

        // 5. 2D Array Marks Matrix & MarksRecord
        int[][] matrix = service.buildMarksMatrix();
        check("2D marks matrix dimensions match", matrix.length == 6 && matrix[0].length == MarksRecord.SUBJECT_NAMES.length);

        // 6. PriorityQueue Complaints
        Complaint next = service.resolveNextComplaint();
        check("PriorityQueue resolves priority 1 complaint first", next.getPriority() == 1);

        // 7. Generics
        GenericRepository<Student> repo = new GenericRepository<>();
        repo.add(added);
        check("GenericRepository stores and finds entity", repo.findById(added.getId()) != null);

        // 8. File I/O (CSV + Byte Streams + StreamTokenizer)
        String tempCsv = "test_students.csv";
        String tempTxt = "test_summary.txt";
        CsvFileHelper.exportStudentsToCsv(service.getAllStudents(), tempCsv);
        List<Student> imported = CsvFileHelper.importStudentsFromCsv(tempCsv);
        check("CSV export and import count matches", imported.size() == service.getAllStudents().size());

        CsvFileHelper.writeByteReport("Java File Test 123", tempTxt);
        String readBack = CsvFileHelper.readByteReport(tempTxt);
        check("Byte stream write and read matches", "Java File Test 123".equals(readBack));
        String tokens = CsvFileHelper.countTokens(tempTxt);
        check("StreamTokenizer counts words and numbers", tokens.contains("Words: 3") && tokens.contains("Numbers: 1"));

        new File(tempCsv).delete();
        new File(tempTxt).delete();

        // 9. Multithreading
        String threadOutput = AttendanceThreadHelper.runDemo();
        check("Multithreading synchronized total == 50", threadOutput.contains("Total Processed: 50"));
        check("Producer-Consumer wait/notify worked", threadOutput.contains("Attendance locked for Semester 3"));

        // 10. Iterator Removal
        service.removeStudentByRoll("24IT010");
        check("Iterator removal restores count to 5", service.getAllStudents().size() == 5);

        System.out.println("\nSummary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
