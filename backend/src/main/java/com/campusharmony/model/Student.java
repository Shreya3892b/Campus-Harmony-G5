package com.campusharmony.model;

/**
 * Student class extending Person and implementing Comparable for natural sorting by roll.
 */
public class Student extends Person implements Comparable<Student> {
    private String roll;
    private String department;
    private Integer semester; // Wrapper class usage
    private String phone;
    private String status;

    public Student(int id, String roll, String name, String department,
                   Integer semester, String email, String phone, String status) {
        super(id, name, email);
        this.roll = roll;
        this.department = department;
        this.semester = semester;
        this.phone = phone;
        this.status = (status != null && !status.isEmpty()) ? status : "Active";
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Roll: ").append(roll)
          .append(" | Name: ").append(name)
          .append(" | Dept: ").append(department)
          .append(" | Sem: ").append(semester)
          .append(" | Status: ").append(status);
        return sb.toString();
    }

    @Override
    public int compareTo(Student other) {
        return this.roll.compareToIgnoreCase(other.roll);
    }

    public String getRoll() {
        return roll;
    }

    public void setRoll(String roll) {
        this.roll = roll;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
