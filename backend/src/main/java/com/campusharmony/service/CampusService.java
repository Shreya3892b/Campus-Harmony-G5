package com.campusharmony.service;

import com.campusharmony.exception.InvalidInputException;
import com.campusharmony.exception.RecordNotFoundException;
import com.campusharmony.model.AttendanceRecord;
import com.campusharmony.model.Complaint;
import com.campusharmony.model.Course;
import com.campusharmony.model.MarksRecord;
import com.campusharmony.model.Student;
import com.campusharmony.model.Teacher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Core campus management logic using simple loops and Java Collections Framework.
 */
public class CampusService {

    @FunctionalInterface
    public interface StudentFilter {
        boolean test(Student student);
    }

    private final List<Student> students = new ArrayList<>();
    private final List<Teacher> teachers = new ArrayList<>();
    private final Set<String> registeredRolls = new HashSet<>();          // Fast O(1) uniqueness check
    private final Set<String> subjectsOrder = new LinkedHashSet<>();        // Insertion-ordered unique subjects
    private final Set<String> departmentsSorted = new TreeSet<>();          // Alphabetically sorted departments

    private final Map<String, Student> studentByRoll = new HashMap<>();
    private final Map<String, AttendanceRecord> attendanceMap = new HashMap<>();
    private final Map<String, MarksRecord> marksMap = new HashMap<>();
    private final Map<String, Course> coursesSorted = new TreeMap<>();      // Sorted by course code

    private final LinkedList<String> activityLog = new LinkedList<>();
    private final Queue<String> notificationQueue = new LinkedList<>();
    private final PriorityQueue<Complaint> complaintQueue = new PriorityQueue<>();

    // 2D Array: 6 days (Mon-Sat) x 4 periods per day
    private final String[][] timetableGrid = new String[6][4];
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private int nextStudentId = 1;
    private int nextComplaintId = 1;

    public CampusService() {
        loadSampleData();
    }

    private void loadSampleData() {
        try {
            teachers.add(new Teacher(101, "T-101", "Dr. Rajesh Rao", "CSE", "Data Structures", "rao@college.edu"));
            teachers.add(new Teacher(102, "T-102", "Dr. Amit Kapoor", "CSE", "Programming in Java", "kapoor@college.edu"));
            teachers.add(new Teacher(103, "T-103", "Dr. Priya Sharma", "IT", "DBMS", "priya@college.edu"));

            addCourse(new Course("CS201", "Data Structures", "Dr. Rajesh Rao", 4, 3));
            addCourse(new Course("CS202", "Programming in Java", "Dr. Amit Kapoor", 4, 3));
            addCourse(new Course("IT203", "Database Management", "Dr. Priya Sharma", 3, 3));

            addStudent("24CSE001", "Ayaan Verma", "CSE", 3, "ayaan@college.edu", "9876543210", "Active");
            addStudent("24CSE002", "Aarav Nair", "CSE", 3, "aarav@college.edu", "9876543211", "Active");
            addStudent("24CSE003", "Sneha Kulkarni", "IT", 3, "sneha@college.edu", "9876543212", "Active");
            addStudent("24CSE004", "Yash Patel", "CSE", 3, "yash@college.edu", "9876543213", "Probation");
            addStudent("24ME005", "Arjun Mehta", "ME", 3, "arjun@college.edu", "9876543214", "Active");

            attendanceMap.put("24CSE001", new AttendanceRecord("24CSE001", 20, 19)); // 95%
            attendanceMap.put("24CSE002", new AttendanceRecord("24CSE002", 20, 16)); // 80%
            attendanceMap.put("24CSE003", new AttendanceRecord("24CSE003", 20, 14)); // 70% (Defaulter)
            attendanceMap.put("24CSE004", new AttendanceRecord("24CSE004", 20, 11)); // 55% (Defaulter)
            attendanceMap.put("24ME005", new AttendanceRecord("24ME005", 20, 18));   // 90%

            marksMap.put("24CSE001", new MarksRecord("24CSE001", new int[]{92, 88, 95, 96, 90}));
            marksMap.put("24CSE002", new MarksRecord("24CSE002", new int[]{78, 74, 80, 82, 76}));
            marksMap.put("24CSE003", new MarksRecord("24CSE003", new int[]{70, 68, 75, 72, 74}));
            marksMap.put("24CSE004", new MarksRecord("24CSE004", new int[]{52, 48, 55, 60, 50}));
            marksMap.put("24ME005", new MarksRecord("24ME005", new int[]{85, 81, 88, 84, 86}));

            for (String sub : MarksRecord.SUBJECT_NAMES) {
                subjectsOrder.add(sub);
            }

            // Initialize 2D weekly timetable
            for (int d = 0; d < timetableGrid.length; d++) {
                for (int p = 0; p < timetableGrid[d].length; p++) {
                    timetableGrid[d][p] = "Free";
                }
            }
            timetableGrid[0][0] = "CS201 (DSA)";
            timetableGrid[0][1] = "CS202 (Java)";
            timetableGrid[1][0] = "IT203 (DBMS)";
            timetableGrid[2][2] = "CS202 (Java Lab)";
            timetableGrid[3][1] = "CS201 (DSA)";
            timetableGrid[4][0] = "IT203 (DBMS)";

            fileComplaint("24CSE004", "Attendance", "Medical leave not updated", 1);
            fileComplaint("24CSE003", "Infrastructure", "Projector issue in Room 204", 3);
            fileComplaint("24CSE002", "Examination", "Quiz marks recheck", 2);
        } catch (InvalidInputException ignored) {
        }
    }

    public Student addStudent(String roll, String name, String dept, int semester,
                              String email, String phone, String status) throws InvalidInputException {
        if (roll == null || roll.trim().isEmpty()) {
            throw new InvalidInputException("Roll number cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Student name cannot be empty.");
        }
        if (semester < 1 || semester > 8) {
            throw new InvalidInputException("Semester must be between 1 and 8.");
        }
        if (email == null || !email.contains("@")) {
            throw new InvalidInputException("Invalid email address.");
        }

        String cleanRoll = roll.trim().toUpperCase();
        if (registeredRolls.contains(cleanRoll)) {
            throw new InvalidInputException("Duplicate roll number: " + cleanRoll);
        }

        Student student = new Student(nextStudentId++, cleanRoll, name.trim(),
                dept.trim().toUpperCase(), semester, email.trim(), phone.trim(), status);

        students.add(student);
        registeredRolls.add(cleanRoll);
        departmentsSorted.add(student.getDepartment());
        studentByRoll.put(cleanRoll, student);
        attendanceMap.putIfAbsent(cleanRoll, new AttendanceRecord(cleanRoll, 0, 0));
        marksMap.putIfAbsent(cleanRoll, new MarksRecord(cleanRoll, new int[5]));

        logActivity("Added student " + cleanRoll + " (" + student.getName() + ")");
        return student;
    }

    public Student findByRoll(String roll) {
        if (roll == null) {
            throw new RecordNotFoundException("Student roll cannot be null.");
        }
        Student s = studentByRoll.get(roll.trim().toUpperCase());
        if (s == null) {
            throw new RecordNotFoundException("No student found with roll: " + roll);
        }
        return s;
    }

    // Demonstrates Iterator safe removal
    public boolean removeStudentByRoll(String roll) {
        String key = roll.trim().toUpperCase();
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            Student s = it.next();
            if (s.getRoll().equalsIgnoreCase(key)) {
                it.remove();
                registeredRolls.remove(key);
                studentByRoll.remove(key);
                attendanceMap.remove(key);
                marksMap.remove(key);
                logActivity("Removed student " + key);
                return true;
            }
        }
        throw new RecordNotFoundException("Cannot remove. Student not found: " + roll);
    }

    public void addCourse(Course course) {
        coursesSorted.put(course.getCode(), course);
    }

    public void markAttendance(String roll, boolean present) {
        Student s = findByRoll(roll);
        AttendanceRecord rec = attendanceMap.get(s.getRoll());
        rec.markLecture(present);
        logActivity("Marked " + (present ? "Present" : "Absent") + " for " + s.getRoll());
    }

    public void updateMarks(String roll, int subjectIndex, int score) throws InvalidInputException {
        if (subjectIndex < 0 || subjectIndex >= MarksRecord.SUBJECT_NAMES.length) {
            throw new InvalidInputException("Invalid subject index.");
        }
        if (score < 0 || score > 100) {
            throw new InvalidInputException("Marks must be between 0 and 100.");
        }
        Student s = findByRoll(roll);
        MarksRecord mr = marksMap.get(s.getRoll());
        mr.setScore(subjectIndex, score);
        logActivity("Updated " + MarksRecord.SUBJECT_NAMES[subjectIndex] + " marks for " + s.getRoll());
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public List<Teacher> getAllTeachers() {
        return new ArrayList<>(teachers);
    }

    public Map<String, Course> getCoursesSorted() {
        return coursesSorted;
    }

    public Set<String> getDepartmentsSorted() {
        return departmentsSorted;
    }

    public Set<String> getSubjectsOrder() {
        return subjectsOrder;
    }

    public AttendanceRecord getAttendance(String roll) {
        findByRoll(roll);
        return attendanceMap.get(roll.trim().toUpperCase());
    }

    public MarksRecord getMarks(String roll) {
        findByRoll(roll);
        return marksMap.get(roll.trim().toUpperCase());
    }

    // Sorting with Comparable & Comparator + Lambda / Method reference
    public List<Student> sortStudents(String mode) {
        List<Student> copy = new ArrayList<>(students);
        if ("name".equalsIgnoreCase(mode)) {
            Collections.sort(copy, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        } else if ("attendance".equalsIgnoreCase(mode)) {
            copy.sort((a, b) -> Double.compare(
                    attendanceMap.get(b.getRoll()).getPercentage(),
                    attendanceMap.get(a.getRoll()).getPercentage()
            ));
        } else if ("semester".equalsIgnoreCase(mode)) {
            copy.sort(Comparator.comparingInt(Student::getSemester));
        } else {
            Collections.sort(copy); // Uses Student.compareTo (by roll)
        }
        return copy;
    }

    // Functional interface + lambda filtering
    public List<Student> filterStudents(StudentFilter rule) {
        List<Student> matched = new ArrayList<>();
        for (Student s : students) {
            if (rule.test(s)) {
                matched.add(s);
            }
        }
        return matched;
    }

    // Stream API using syllabus operations: filter, map, sorted, distinct, limit, skip
    public List<Student> getDefaulters(double threshold) {
        return students.stream()
                .filter(s -> attendanceMap.get(s.getRoll()).isDefaulter(threshold))
                .sorted(Comparator.comparing(Student::getName))
                .collect(Collectors.toList());
    }

    public List<String> getDistinctSortedDepartmentsViaStream() {
        return students.stream()
                .map(Student::getDepartment)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Student> getStudentsPage(int skipCount, int limitCount) {
        return students.stream()
                .sorted()
                .skip(skipCount)
                .limit(limitCount)
                .collect(Collectors.toList());
    }

    // LinkedHashMap counting students per department
    public Map<String, Integer> getDepartmentCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Student s : students) {
            String dept = s.getDepartment();
            counts.put(dept, counts.getOrDefault(dept, 0) + 1);
        }
        return counts;
    }

    // 2D Array: Builds marks matrix [studentIndex][subjectIndex]
    public int[][] buildMarksMatrix() {
        int[][] matrix = new int[students.size()][MarksRecord.SUBJECT_NAMES.length];
        for (int i = 0; i < students.size(); i++) {
            MarksRecord mr = marksMap.get(students.get(i).getRoll());
            int[] scores = mr.getScores();
            for (int j = 0; j < scores.length; j++) {
                matrix[i][j] = scores[j];
            }
        }
        return matrix;
    }

    public String[][] getTimetableGrid() {
        return timetableGrid;
    }

    public String[] getDays() {
        return DAYS;
    }

    public void setTimetableSlot(int dayIndex, int periodIndex, String courseLabel) throws InvalidInputException {
        if (dayIndex < 0 || dayIndex >= 6 || periodIndex < 0 || periodIndex >= 4) {
            throw new InvalidInputException("Day must be 0-5 and Period must be 0-3.");
        }
        timetableGrid[dayIndex][periodIndex] = courseLabel;
        logActivity("Updated timetable for " + DAYS[dayIndex] + " Period " + (periodIndex + 1));
    }

    // PriorityQueue & Queue operations
    public Complaint fileComplaint(String roll, String category, String desc, int priority)
            throws InvalidInputException {
        findByRoll(roll);
        if (priority < 1 || priority > 3) {
            throw new InvalidInputException("Priority must be 1 (High), 2 (Medium), or 3 (Low).");
        }
        Complaint c = new Complaint(nextComplaintId++, roll.trim().toUpperCase(), category, desc, priority);
        complaintQueue.add(c);
        notificationQueue.add("New ticket #" + c.getId() + " from " + c.getStudentRoll());
        logActivity("Filed complaint #" + c.getId());
        return c;
    }

    public Complaint resolveNextComplaint() {
        Complaint c = complaintQueue.poll();
        if (c == null) {
            throw new RecordNotFoundException("No pending complaints in queue.");
        }
        c.setStatus("Resolved");
        logActivity("Resolved complaint #" + c.getId());
        return c;
    }

    public List<Complaint> getPendingComplaintsOrdered() {
        List<Complaint> list = new ArrayList<>(complaintQueue);
        Collections.sort(list);
        return list;
    }

    public Queue<String> getNotificationQueue() {
        return notificationQueue;
    }

    public void logActivity(String entry) {
        activityLog.addFirst(entry);
        if (activityLog.size() > 15) {
            activityLog.removeLast();
        }
    }

    // Demonstrates ListIterator forward/backward traversal
    public List<String> getActivityHistory(boolean reverse) {
        List<String> result = new ArrayList<>();
        if (!reverse) {
            for (String item : activityLog) {
                result.add(item);
            }
        } else {
            ListIterator<String> it = activityLog.listIterator(activityLog.size());
            while (it.hasPrevious()) {
                result.add(it.previous());
            }
        }
        return result;
    }
}
