package com.campusharmony.model;

/**
 * Course model representing an academic subject offered in a semester.
 */
public class Course implements Displayable {
    private String code;
    private String name;
    private String teacherName;
    private int credits;
    private int semester;

    public Course(String code, String name, String teacherName, int credits, int semester) {
        this.code = code;
        this.name = name;
        this.teacherName = teacherName;
        this.credits = credits;
        this.semester = semester;
    }

    @Override
    public String getSummary() {
        return code + " - " + name + " (Sem " + semester + ", Credits: " + credits + ", Faculty: " + teacherName + ")";
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
