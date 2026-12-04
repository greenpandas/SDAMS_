package sdams.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public final class TrainingClass {
    private final String id;
    private final String name;
    private final String discipline;
    private final Instructor instructor;
    private final LocalDate date;
    private final LocalTime startTime;
    private final int durationMinutes;
    private final int capacity;
    private final BigDecimal fee;
    private final String room;
    private final String status;

    public TrainingClass(String id, String name, String discipline, Instructor instructor, LocalDate date,
                         LocalTime startTime, int durationMinutes, int capacity, BigDecimal fee,
                         String room, String status) {
        if (durationMinutes <= 0 || capacity <= 0 || fee.signum() < 0) throw new IllegalArgumentException("Invalid class details");
        this.id = id; this.name = name; this.discipline = discipline; this.instructor = instructor;
        this.date = date; this.startTime = startTime; this.durationMinutes = durationMinutes;
        this.capacity = capacity; this.fee = fee; this.room = room; this.status = status;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDiscipline() { return discipline; }
    public Instructor getInstructor() { return instructor; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getCapacity() { return capacity; }
    public BigDecimal getFee() { return fee; }
    public String getRoom() { return room; }
    public String getStatus() { return status; }
}
