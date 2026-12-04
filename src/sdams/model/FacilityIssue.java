package sdams.model;

import java.time.LocalDate;

public final class FacilityIssue {
    private final String id;
    private final Instructor instructor;
    private final String equipmentOrLocation;
    private final String category;
    private final String description;
    private final LocalDate dateReported;
    private final String priority;
    private final String status;
    private final String officerRemarks;

    public FacilityIssue(String id, Instructor instructor, String equipmentOrLocation, String category,
                         String description, LocalDate dateReported, String priority, String status, String officerRemarks) {
        this.id = id; this.instructor = instructor; this.equipmentOrLocation = equipmentOrLocation;
        this.category = category; this.description = description; this.dateReported = dateReported;
        this.priority = priority; this.status = status; this.officerRemarks = officerRemarks;
    }
    public String getId() { return id; }
    public Instructor getInstructor() { return instructor; }
    public String getEquipmentOrLocation() { return equipmentOrLocation; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public LocalDate getDateReported() { return dateReported; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public String getOfficerRemarks() { return officerRemarks; }
}
