package com.campusharmony.model;

/**
 * Student complaint/grievance model implementing Comparable by priority (1=High, 2=Medium, 3=Low).
 */
public class Complaint implements Comparable<Complaint> {
    private int id;
    private String studentRoll;
    private String category;
    private String description;
    private int priority;
    private String status;

    public Complaint(int id, String studentRoll, String category, String description, int priority) {
        this.id = id;
        this.studentRoll = studentRoll;
        this.category = category;
        this.description = description;
        this.priority = priority;
        this.status = "Open";
    }

    @Override
    public int compareTo(Complaint other) {
        return Integer.compare(this.priority, other.priority);
    }

    public int getId() {
        return id;
    }

    public String getStudentRoll() {
        return studentRoll;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "[#" + id + " | Priority " + priority + " | " + status + "] "
                + studentRoll + " (" + category + "): " + description;
    }
}
