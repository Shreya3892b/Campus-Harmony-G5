package com.campusharmony.model;

/**
 * Teacher class extending Person. Demonstrates inheritance and method overriding.
 */
public class Teacher extends Person {
    private String teacherCode;
    private String department;
    private String subject;

    public Teacher(int id, String teacherCode, String name, String department,
                   String subject, String email) {
        super(id, name, email);
        this.teacherCode = teacherCode;
        this.department = department;
        this.subject = subject;
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    @Override
    public String getSummary() {
        return "Code: " + teacherCode + " | Name: " + name
                + " | Dept: " + department + " | Subject: " + subject;
    }

    public String getTeacherCode() {
        return teacherCode;
    }

    public void setTeacherCode(String teacherCode) {
        this.teacherCode = teacherCode;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
