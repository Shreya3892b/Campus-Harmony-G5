package com.campusharmony.model;

/**
 * Abstract base class for campus users (Student, Teacher).
 * Demonstrates inheritance, abstraction, encapsulation, and static counter.
 */
public abstract class Person implements Displayable {
    private static int totalPersons = 0;

    protected int id;
    protected String name;
    protected String email;

    public Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        totalPersons++;
    }

    public static int getTotalPersons() {
        return totalPersons;
    }

    public abstract String getRole();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
