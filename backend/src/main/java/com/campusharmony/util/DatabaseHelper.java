package com.campusharmony.util;

import com.campusharmony.model.Course;
import com.campusharmony.model.Student;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure JDBC helper using DriverManager, Connection, Statement, PreparedStatement, and ResultSet.
 * Reads optional DB credentials from environment variables or ../.env file.
 */
public class DatabaseHelper {
    private String url;
    private String user;
    private String password;

    public DatabaseHelper() {
        this.url = "jdbc:mysql://localhost:3306/campus_harmony?useSSL=false&allowPublicKeyRetrieval=true";
        this.user = "root";
        this.password = "";
        loadConfig();
    }

    public DatabaseHelper(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private void loadConfig() {
        String envUrl = System.getenv("SPRING_DATASOURCE_URL");
        String envUser = System.getenv("CAMPUS_DB_USER");
        String envPass = System.getenv("CAMPUS_DB_PASSWORD");

        if (envUrl != null && !envUrl.isEmpty()) url = envUrl;
        if (envUser != null && !envUser.isEmpty()) user = envUser;
        if (envPass != null && !envPass.isEmpty()) password = envPass;

        // Also check parent .env file if running from repo root or backend folder
        String[] paths = {".env", "../.env"};
        for (String path : paths) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                        continue;
                    }
                    String[] parts = line.split("=", 2);
                    String key = parts[0].trim();
                    String val = parts[1].trim().replace("\"", "");
                    if ("SPRING_DATASOURCE_URL".equals(key) && !val.isEmpty()) url = val;
                    if ("CAMPUS_DB_USER".equals(key) && !val.isEmpty()) user = val;
                    if ("CAMPUS_DB_PASSWORD".equals(key) && !val.isEmpty()) password = val;
                }
                break;
            } catch (IOException ignored) {
                // .env is optional
            }
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    // CREATE
    public int insertStudent(Student s, int departmentId, String gender) throws SQLException {
        String sql = "INSERT INTO students (roll, name, department_id, department, semester, email, phone, status, gender) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getRoll());
            ps.setString(2, s.getName());
            ps.setInt(3, departmentId);
            ps.setString(4, s.getDepartment());
            ps.setInt(5, s.getSemester());
            ps.setString(6, s.getEmail());
            ps.setString(7, s.getPhone());
            ps.setString(8, s.getStatus());
            ps.setString(9, gender);
            return ps.executeUpdate();
        }
    }

    // READ (ResultSet cursor iteration and mapping to Java objects)
    public List<Student> fetchAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT id, roll, name, department, semester, email, phone, status FROM students ORDER BY roll";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Student s = new Student(
                        rs.getInt("id"),
                        rs.getString("roll"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getInt("semester"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("status")
                );
                list.add(s);
            }
        }
        return list;
    }

    // READ courses
    public List<Course> fetchAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT code, name, faculty, credits, semester FROM courses ORDER BY code";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                courses.add(new Course(
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getString("faculty"),
                        rs.getInt("credits"),
                        rs.getInt("semester")
                ));
            }
        }
        return courses;
    }

    // UPDATE
    public int updateStudentEmail(String roll, String newEmail) throws SQLException {
        String sql = "UPDATE students SET email = ? WHERE roll = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newEmail);
            ps.setString(2, roll);
            return ps.executeUpdate();
        }
    }

    // DELETE
    public int deleteStudentByRoll(String roll) throws SQLException {
        String sql = "DELETE FROM students WHERE roll = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roll);
            return ps.executeUpdate();
        }
    }
}
