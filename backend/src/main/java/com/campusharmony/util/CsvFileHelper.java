package com.campusharmony.util;

import com.campusharmony.exception.InvalidInputException;
import com.campusharmony.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StreamTokenizer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles File I/O operations:
 * - Character streams (FileWriter, FileReader) for CSV export/import
 * - Byte streams (FileOutputStream, FileInputStream) for summary backup
 * - StreamTokenizer for counting words and numbers in a file
 */
public class CsvFileHelper {

    public static void exportStudentsToCsv(List<Student> students, String filePath) throws IOException {
        try (FileWriter fw = new FileWriter(filePath);
             BufferedWriter bw = new BufferedWriter(fw)) {

            bw.write("ID,Roll,Name,Department,Semester,Email,Phone,Status");
            bw.newLine();

            for (Student s : students) {
                String line = s.getId() + ","
                        + s.getRoll() + ","
                        + s.getName() + ","
                        + s.getDepartment() + ","
                        + s.getSemester() + ","
                        + s.getEmail() + ","
                        + s.getPhone() + ","
                        + s.getStatus();
                bw.write(line);
                bw.newLine();
            }
        }
    }

    public static List<Student> importStudentsFromCsv(String filePath)
            throws IOException, InvalidInputException {
        List<Student> list = new ArrayList<>();

        try (FileReader fr = new FileReader(filePath);
             BufferedReader br = new BufferedReader(fr)) {

            String header = br.readLine();
            if (header == null) {
                throw new InvalidInputException("CSV file is empty.");
            }

            String line;
            int row = 1;
            while ((line = br.readLine()) != null) {
                row++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 8) {
                    throw new InvalidInputException("Row " + row + " has fewer than 8 columns.");
                }
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String roll = parts[1].trim();
                    String name = parts[2].trim();
                    String dept = parts[3].trim();
                    int sem = Integer.parseInt(parts[4].trim());
                    String email = parts[5].trim();
                    String phone = parts[6].trim();
                    String status = parts[7].trim();

                    list.add(new Student(id, roll, name, dept, sem, email, phone, status));
                } catch (NumberFormatException e) {
                    throw new InvalidInputException("Row " + row + " contains invalid number format.");
                }
            }
        }
        return list;
    }

    // Byte stream write using FileOutputStream
    public static void writeByteReport(String content, String filePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            fos.write(bytes);
        }
    }

    // Byte stream read using FileInputStream
    public static String readByteReport(String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            int data;
            while ((data = fis.read()) != -1) {
                sb.append((char) data);
            }
        }
        return sb.toString();
    }

    // StreamTokenizer demo: counts words and numeric tokens in a text/CSV file
    public static String countTokens(String filePath) throws IOException {
        int wordCount = 0;
        int numberCount = 0;

        try (FileReader reader = new FileReader(filePath)) {
            StreamTokenizer tokenizer = new StreamTokenizer(reader);
            while (tokenizer.nextToken() != StreamTokenizer.TT_EOF) {
                if (tokenizer.ttype == StreamTokenizer.TT_WORD) {
                    wordCount++;
                } else if (tokenizer.ttype == StreamTokenizer.TT_NUMBER) {
                    numberCount++;
                }
            }
        }
        return "Words: " + wordCount + ", Numbers: " + numberCount;
    }
}
