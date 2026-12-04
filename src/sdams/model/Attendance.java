package sdams.model;

import java.time.LocalDate;

public final class Attendance {
    private final String id;
    private final Booking booking;
    private final Student student;
    private final TrainingClass trainingClass;
    private final Instructor instructor;
    private final String status;
    private final LocalDate recordedDate;

    public Attendance(String id, Booking booking, Student student, TrainingClass trainingClass,
                      Instructor instructor, String status, LocalDate recordedDate) {
        this.id = id; this.booking = booking; this.student = student; this.trainingClass = trainingClass;
        this.instructor = instructor; this.status = status; this.recordedDate = recordedDate;
    }
    public String getId() { return id; }
    public Booking getBooking() { return booking; }
    public Student getStudent() { return student; }
    public TrainingClass getTrainingClass() { return trainingClass; }
    public Instructor getInstructor() { return instructor; }
    public String getStatus() { return status; }
    public LocalDate getRecordedDate() { return recordedDate; }
}
