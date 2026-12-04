package sdams.model;

import java.time.LocalDate;

public final class Rating {
    private final String id;
    private final Booking booking;
    private final Student student;
    private final Instructor instructor;
    private final TrainingClass trainingClass;
    private final int score;
    private final String comment;
    private final LocalDate ratingDate;

    public Rating(String id, Booking booking, Student student, Instructor instructor, TrainingClass trainingClass,
                  int score, String comment, LocalDate ratingDate) {
        if (score < 1 || score > 5) throw new IllegalArgumentException("Rating must be from 1 to 5");
        this.id = id; this.booking = booking; this.student = student; this.instructor = instructor;
        this.trainingClass = trainingClass; this.score = score; this.comment = comment; this.ratingDate = ratingDate;
    }
    public String getId() { return id; }
    public Booking getBooking() { return booking; }
    public Student getStudent() { return student; }
    public Instructor getInstructor() { return instructor; }
    public TrainingClass getTrainingClass() { return trainingClass; }
    public int getScore() { return score; }
    public String getComment() { return comment; }
    public LocalDate getRatingDate() { return ratingDate; }
}
