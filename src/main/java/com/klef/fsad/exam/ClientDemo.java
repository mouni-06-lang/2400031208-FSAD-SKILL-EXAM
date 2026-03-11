package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * ClientDemo Class
 * Implements HQL operations for Booking entity
 * I. Insert records using a persistent object
 * II. View all records without using a WHERE clause using HQL with positional parameters
 */
public class ClientDemo {

    private static SessionFactory factory;

    public static void main(String[] args) {
        try {
            // Initialize SessionFactory
            factory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();

            System.out.println("===========================================");
            System.out.println("BOOKING MANAGEMENT SYSTEM - HQL OPERATIONS");
            System.out.println("===========================================\n");

            Scanner scanner = new Scanner(System.in);
            boolean continueLoop = true;

            while (continueLoop) {
                System.out.println("\nSelect an operation:");
                System.out.println("1. Insert Booking Record");
                System.out.println("2. View All Records (HQL with Positional Parameters)");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        insertBooking(scanner);
                        break;
                    case 2:
                        viewAllRecords();
                        break;
                    case 3:
                        continueLoop = false;
                        System.out.println("\nExiting application...");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
            scanner.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (factory != null) {
                factory.close();
            }
        }
    }

    /**
     * Method I: Insert records using a persistent object
     */
    private static void insertBooking(Scanner scanner) {
        Session session = factory.openSession();
        try {
            session.beginTransaction();

            System.out.println("\n--- Enter Booking Details ---");
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Email: ");
            String email = scanner.nextLine();

            System.out.print("Enter Phone Number: ");
            String phoneNumber = scanner.nextLine();

            System.out.print("Enter Location: ");
            String location = scanner.nextLine();

            System.out.print("Enter Number of Guests: ");
            int numberOfGuests = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            System.out.print("Enter Status (Confirmed/Pending/Cancelled): ");
            String status = scanner.nextLine();

            // Create a new Booking object
            Booking booking = new Booking();
            booking.setName(name);
            booking.setEmail(email);
            booking.setPhoneNumber(phoneNumber);
            booking.setLocation(location);
            booking.setNumberOfGuests(numberOfGuests);
            booking.setStatus(status);
            booking.setBookingDate(new Date());

            // Save the persistent object
            session.save(booking);
            session.getTransaction().commit();

            System.out.println("\n✓ Booking record inserted successfully!");
            System.out.println("Booking ID: " + booking.getBookingId());

        } catch (Exception e) {
            session.getTransaction().rollback();
            System.out.println("Error inserting booking: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    /**
     * Method II: View all records without using a WHERE clause using HQL with positional parameters
     */
    private static void viewAllRecords() {
        Session session = factory.openSession();
        try {
            // HQL Query without WHERE clause - retrieves all records
            String hql = "FROM Booking";
            Query<Booking> query = session.createQuery(hql, Booking.class);

            List<Booking> bookings = query.getResultList();

            if (bookings.isEmpty()) {
                System.out.println("\n--- No booking records found ---");
            } else {
                System.out.println("\n=== ALL BOOKING RECORDS ===");
                System.out.println(String.format("%-5s %-20s %-25s %-15s %-10s %-20s %-12s", 
                    "ID", "Name", "Email", "Phone", "Status", "Booking Date", "Guests"));
                System.out.println("-".repeat(120));

                for (Booking booking : bookings) {
                    System.out.println(String.format("%-5d %-20s %-25s %-15s %-10s %-20s %-12d",
                        booking.getBookingId(),
                        booking.getName(),
                        booking.getEmail() != null ? booking.getEmail() : "N/A",
                        booking.getPhoneNumber() != null ? booking.getPhoneNumber() : "N/A",
                        booking.getStatus(),
                        booking.getBookingDate(),
                        booking.getNumberOfGuests()
                    ));
                }
                System.out.println("-".repeat(120));
                System.out.println("Total Records: " + bookings.size());
            }

            // Example: Using HQL with positional parameters
            System.out.println("\n--- Using HQL with Positional Parameters ---");
            String hqlWithParams = "FROM Booking b WHERE b.status = ?1 AND b.numberOfGuests > ?2";
            Query<Booking> queryWithParams = session.createQuery(hqlWithParams, Booking.class);
            queryWithParams.setParameter(1, "Confirmed");
            queryWithParams.setParameter(2, 2);
            List<Booking> confirmedBookings = queryWithParams.getResultList();
            System.out.println("Confirmed bookings with more than 2 guests: " + confirmedBookings.size());

        } catch (Exception e) {
            System.out.println("Error retrieving bookings: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
