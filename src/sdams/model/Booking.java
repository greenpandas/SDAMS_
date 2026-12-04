package sdams.model;

import java.time.LocalDate;

public final class Booking {
    private final String id;
    private final Student student;
    private final TrainingClass trainingClass;
    private final LocalDate bookingDate;
    private final String status;

    public Booking(String id, Student student, TrainingClass trainingClass, LocalDate bookingDate, String status) {
        this.id = id; this.student = student; this.trainingClass = trainingClass;
        this.bookingDate = bookingDate; this.status = status;
    }
    public String getId() { return id; }
    public Student getStudent() { return student; }
    public TrainingClass getTrainingClass() { return trainingClass; }
    public LocalDate getBookingDate() { return bookingDate; }
    public String getStatus() { return status; }
}
