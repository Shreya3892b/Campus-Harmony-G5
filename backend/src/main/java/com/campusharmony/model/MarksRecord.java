package com.campusharmony.model;

/**
 * Stores 5 subject marks for a student using a 1D array and computes total, average, and grade.
 */
public class MarksRecord {
    public static final String[] SUBJECT_NAMES = {
            "Mathematics", "Discrete Math", "DBMS", "Java", "Frontend"
    };

    private String studentRoll;
    private int[] scores;

    public MarksRecord(String studentRoll, int[] scores) {
        this.studentRoll = studentRoll;
        this.scores = new int[SUBJECT_NAMES.length];
        if (scores != null) {
            for (int i = 0; i < SUBJECT_NAMES.length && i < scores.length; i++) {
                this.scores[i] = scores[i];
            }
        }
    }

    public int getTotal() {
        int sum = 0;
        for (int score : scores) {
            sum += score;
        }
        return sum;
    }

    public double getAverage() {
        return getTotal() / (double) scores.length;
    }

    public String getGrade() {
        double avg = getAverage();
        if (avg >= 90) return "O";
        if (avg >= 80) return "A+";
        if (avg >= 70) return "A";
        if (avg >= 60) return "B";
        if (avg >= 50) return "C";
        return "F";
    }

    public String getStudentRoll() {
        return studentRoll;
    }

    public int[] getScores() {
        return scores;
    }

    public void setScore(int subjectIndex, int value) {
        if (subjectIndex >= 0 && subjectIndex < scores.length) {
            scores[subjectIndex] = value;
        }
    }

    @Override
    public String toString() {
        return String.format("Roll: %s | Total: %d/500 | Avg: %.1f | Grade: %s",
                studentRoll, getTotal(), getAverage(), getGrade());
    }
}
