# Campus Harmony — Core Java Backend (`25CSE0202`)

Simplified, pure Core Java console implementation of **Campus Harmony** aligned with the **Programming in Java (25CSE0202)** syllabus (no Spring Boot, no HTTP server, no Hibernate/JPA).

---

## Folder & Package Structure

```text
backend/
├── pom.xml
├── README.md
└── src/main/java/com/campusharmony/
    ├── CampusHarmonyApp.java          # Main console menu (Scanner + try/catch)
    ├── CampusHarmonyTest.java         # Built-in test runner for all modules
    ├── model/
    │   ├── Displayable.java           # Interface (abstraction)
    │   ├── Person.java                # Abstract parent class, static counter, this/super
    │   ├── Student.java               # Extends Person, implements Comparable<Student>
    │   ├── Teacher.java               # Extends Person (polymorphism)
    │   ├── Course.java                # Course model
    │   ├── AttendanceRecord.java      # Attendance calculation & defaulter check
    │   ├── MarksRecord.java           # 1D subject marks array, total, average, grade
    │   └── Complaint.java             # Implements Comparable<Complaint> for PriorityQueue
    ├── exception/
    │   ├── InvalidInputException.java # Checked custom exception
    │   └── RecordNotFoundException.java # Unchecked custom exception
    ├── util/
    │   ├── GenericRepository.java     # Generic class <T extends Person>, wildcards
    │   ├── CsvFileHelper.java         # FileReader/Writer, FileInput/OutputStream, StreamTokenizer
    │   ├── AttendanceThreadHelper.java# Thread, Runnable, synchronized, wait/notify
    │   └── DatabaseHelper.java        # Pure JDBC (DriverManager, PreparedStatement, ResultSet)
    └── service/
        └── CampusService.java         # Collections, 2D arrays, loops, Lambdas & Streams
```

---

## Syllabus Mapping (Viva Reference)

| Syllabus Topic | Where Used |
|---|---|
| **OOP (Classes, Inheritance, Polymorphism, Abstract, Interface, `this`/`static`)** | `Displayable`, `Person`, `Student`, `Teacher` |
| **Multi-Dimensional Arrays** | `CampusService.buildMarksMatrix()` (`int[][]`), `timetableGrid` (`String[][]`) |
| **Strings, StringBuilder/StringBuffer, Wrapper Classes** | `Student.getSummary()`, `AttendanceThreadHelper` (`StringBuffer`), `CampusHarmonyApp` (`Integer.parseInt`, String pool check) |
| **Exception Handling (`try-catch-finally`, `throw`/`throws`, Custom Exceptions)** | `InvalidInputException`, `RecordNotFoundException`, `CampusService`, `CampusHarmonyApp` |
| **Collections (`ArrayList`, `LinkedList`, `HashSet`, `LinkedHashSet`, `TreeSet`, `HashMap`, `LinkedHashMap`, `TreeMap`, `Queue`, `PriorityQueue`, `Iterator`, `ListIterator`, `Comparable`, `Comparator`)** | `CampusService`, `Student`, `Complaint` |
| **Multithreading (`Thread`, `Runnable`, `sleep`, `join`, `daemon`, `priority`, `synchronized`, `wait`, `notify`)** | `AttendanceThreadHelper` |
| **JDBC (`DriverManager`, `Connection`, `Statement`, `PreparedStatement`, `ResultSet`, CRUD)** | `DatabaseHelper` |
| **Lambdas, Functional Interfaces, Method References & Streams (`filter`, `map`, `sorted`, `distinct`, `limit`, `skip`)** | `CampusService` (`StudentFilter`, `getDefaulters`, `getDistinctSortedDepartmentsViaStream`, `getStudentsPage`) |
| **Generics (`<T extends Person>`, `<>`, generic methods, `? extends`)** | `GenericRepository` |
| **File Handling (`FileReader`, `FileWriter`, `FileInputStream`, `FileOutputStream`, `StreamTokenizer`, CSV)** | `CsvFileHelper` |

---

## How to Compile & Run

### Option 1: Plain `javac` & `java` (Zero Setup)
```cmd
cd backend
mkdir target\classes
javac -d target\classes src\main\java\com\campusharmony\model\*.java src\main\java\com\campusharmony\exception\*.java src\main\java\com\campusharmony\util\*.java src\main\java\com\campusharmony\service\*.java src\main\java\com\campusharmony\*.java
java -cp target\classes com.campusharmony.CampusHarmonyTest
java -cp target\classes com.campusharmony.CampusHarmonyApp
```

### Option 2: With Maven & MySQL JDBC Driver
```cmd
cd backend
mvn compile
java -cp "target\classes;%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar" com.campusharmony.CampusHarmonyApp
```
