package com.campusharmony.model;

/**
 * Tracks total classes, attended classes, and attendance percentage for a student.
 */
public class AttendanceRecord {
    private String studentRoll;
    private int totalClasses;
    private int attendedClasses;

    public AttendanceRecord(String studentRoll, int totalClasses, int attendedClasses) {
        this.studentRoll = studentRoll;
        this.totalClasses = totalClasses;
        this.attendedClasses = attendedClasses;
    }

    public void markLecture(boolean present) {
        totalClasses++;
        if (present) {
            attendedClasses++;
        }
    }

    public double getPercentage() {
        if (totalClasses == 0) {
            return 0.0;
        }
        return (attendedClasses * 100.0) / totalClasses;
    }

    public boolean isDefaulter(double threshold) {
        return totalClasses > 0 && getPercentage() < threshold;
    }

    public String getStudentRoll() {
        return studentRoll;
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getAttendedClasses() {
        return attendedClasses;
    }

    public int getAbsentClasses() {
        return totalClasses - attendedClasses;
    }

    @Override
    public String toString() {
        return String.format("Roll: %s | Attended: %d/%d (%.1f%%)",
                studentRoll, attendedClasses, totalClasses, getPercentage());
    }
}
