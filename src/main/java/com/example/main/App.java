package com.example.main;

import java.util.List;
import java.util.Scanner;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import com.example.model.Student;
import com.example.util.HibernateUtil;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\nStudent Registration System");
            System.out.println("1. Add Student");
            System.out.println("2. List All Students");
            System.out.println("3. Update Student Email");
            System.out.println("4. Delete Student");
            System.out.println("5. View Student by ID");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); 

            switch (choice) {
                case 1:
                    System.out.print("Enter first name: ");
                    String first = scanner.nextLine();
                    System.out.print("Enter last name: ");
                    String last = scanner.nextLine();
                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();
                    save(new Student(first, last, email));
                    break;
                case 2:
                    listAll();
                    break;
                case 3:
                    System.out.print("Enter student ID to update: ");
                    Long updateId = scanner.nextLong();
                    scanner.nextLine();
                    System.out.print("Enter new email: ");
                    String newEmail = scanner.nextLine();
                    updateEmail(updateId, newEmail);
                    break;
                case 4:
                    System.out.print("Enter student ID to delete: ");
                    Long deleteId = scanner.nextLong();
                    deleteById(deleteId);
                    break;
                case 5:
                    System.out.print("Enter student ID to view: ");
                    Long viewId = scanner.nextLong();
                    viewById(viewId);
                    break;
                case 6:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }

        scanner.close();
        HibernateUtil.shutdown();  //  close the factory
    }

    private static void save(Student s) {
        // validation
        if (s.getEmail() == null || !s.getEmail().contains("@")) {
            System.out.println("Invalid email. Must contain '@'.");
            return;
        }

        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(s);
            tx.commit();
            System.out.println("Saved: " + s);
        } catch (ConstraintViolationException e) {
            if (tx != null) tx.rollback();
            System.out.println("Error: Email must be unique.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    private static void listAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Student> list = session.createQuery("from Student", Student.class).list();  
            System.out.println("\nAll students:");
            if (list.isEmpty()) {
                System.out.println("No students found.");
            } else {
                list.forEach(System.out::println);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void updateEmail(Long id, String newEmail) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Student s = session.get(Student.class, id);  
            if (s != null) {
                s.setEmail(newEmail);
                session.update(s);
                tx.commit();
                System.out.println("Updated: " + s);
            } else {
                System.out.println("Student with ID " + id + " not found.");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    private static void deleteById(Long id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Student s = session.get(Student.class, id);  
            if (s != null) {
                session.delete(s);
                tx.commit();
                System.out.println("Deleted student with ID: " + id);
            } else {
                System.out.println("Student with ID " + id + " not found.");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    private static void viewById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Student s = session.get(Student.class, id);
            if (s != null) {
                System.out.println("\nStudent details: " + s);
            } else {
                System.out.println("Student with ID " + id + " not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
