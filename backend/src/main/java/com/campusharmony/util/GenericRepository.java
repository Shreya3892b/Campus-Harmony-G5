package com.campusharmony.util;

import com.campusharmony.model.Person;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic class with a bounded type parameter (<T extends Person>).
 * Demonstrates Generics, diamond operator <>, generic methods, and wildcards.
 */
public class GenericRepository<T extends Person> {
    private final List<T> items = new ArrayList<>();

    public void add(T item) {
        if (item != null) {
            items.add(item);
        }
    }

    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    public T findById(int id) {
        for (T item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public int count() {
        return items.size();
    }

    // Generic method with independent type parameter <E>
    public static <E> void printItems(List<E> list) {
        for (E item : list) {
            System.out.println("  -> " + item);
        }
    }

    // Wildcard method accepting any list of Person subtypes
    public static void printPersonRoles(List<? extends Person> people) {
        for (Person p : people) {
            System.out.println("  [" + p.getRole() + "] " + p.getName());
        }
    }
}
