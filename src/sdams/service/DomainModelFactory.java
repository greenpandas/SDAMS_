package sdams.service;

import sdams.model.*;
import sdams.repository.DataStore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Builds associated domain objects from the simple text-file rows. */
public final class DomainModelFactory {
    private final DataStore store;

    public DomainModelFactory(DataStore store) { this.store = store; }

    public Student student(String id) {
        String[] r = find("users", id);
        return new Student(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
    }

    public Instructor instructor(String id) {
        String[] r = find("users", id);
        return new Instructor(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
    }

    public TrainingClass trainingClass(String[] r) {
        return new TrainingClass(r[0], r[1], r[2], instructor(r[3]), LocalDate.parse(r[5]),
                LocalTime.parse(r[6]), Integer.parseInt(r[7]), Integer.parseInt(r[8]),
                new BigDecimal(r[9]), r[10], r[11]);
    }

    public Booking booking(String[] r) {
        String[] clazz = find("classes", r[3]);
        return new Booking(r[0], student(r[1]), trainingClass(clazz), LocalDate.parse(r[5]), r[6]);
    }

    public Payment payment(String[] r) {
        return new Payment(r[0], booking(find("bookings", r[1])), new BigDecimal(r[4]), r[5],
                LocalDate.parse(r[6]), r[7]);
    }

    public Attendance attendance(String[] r) {
        String[] bookingRow = find("bookings", r[1]);
        return new Attendance(r[0], booking(bookingRow), student(r[2]), trainingClass(find("classes", r[4])),
                instructor(r[6]), r[9], LocalDate.parse(r[10]));
    }

    public Rating rating(String[] r) {
        return new Rating(r[0], booking(find("bookings", r[1])), student(r[2]), instructor(r[4]),
                trainingClass(find("classes", r[6])), Integer.parseInt(r[7]), r[8], LocalDate.parse(r[9]));
    }

    public FacilityIssue facilityIssue(String[] r) {
        return new FacilityIssue(r[0], instructor(r[1]), r[3], r[4], r[5],
                LocalDate.parse(r[6]), r[7], r[8], r[9]);
    }

    private String[] find(String key, String id) {
        return store.rows(key).stream().filter(row -> row[0].equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Related " + key + " record does not exist"));
    }
}
