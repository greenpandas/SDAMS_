package sdams.repository;

import sdams.util.FileUtil;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Small text-file repository. Each row is re-read when requested so role dashboards
 * immediately see changes made by another workflow.
 */
public final class DataStore {
    public static final Map<String, String[]> COLUMNS = Map.of(
            "users", new String[]{"User ID","Username","Password","Full Name","Role","Phone","Email","Status"},
            "classes", new String[]{"Class ID","Class Name","Discipline","Instructor ID","Instructor Name","Date","Start Time","Duration","Capacity","Fee","Room","Status"},
            "bookings", new String[]{"Booking ID","Student ID","Student Name","Class ID","Class Name","Booking Date","Status"},
            "payments", new String[]{"Payment ID","Booking ID","Student ID","Student Name","Amount","Payment Method","Payment Date","Status"},
            "ratings", new String[]{"Rating ID","Booking ID","Student ID","Student Name","Instructor ID","Instructor Name","Class ID","Score","Comment","Rating Date"},
            "equipment", new String[]{"Equipment ID","Equipment Name","Category","Quantity","Reorder Level","Condition","Location","Last Updated"},
            "issues", new String[]{"Issue ID","Instructor ID","Instructor Name","Equipment or Location","Category","Description","Date Reported","Priority","Status","Officer Remarks"},
            "attendance", new String[]{"Attendance ID","Booking ID","Student ID","Student Name","Class ID","Class Name","Instructor ID","Discipline","Class Date","Attendance Status","Recorded Date"});
    private static final Map<String, String> PREFIXES = Map.of(
            "users","USR","classes","CLS","bookings","BKG","payments","PAY",
            "ratings","RAT","equipment","EQP","issues","ISS","attendance","ATT");

    public DataStore() {
        try {
            for (String key : COLUMNS.keySet()) FileUtil.readLines(key);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to initialize data files", ex);
        }
        seedIfEmpty();
    }

    public List<String[]> rows(String key) {
        String[] columns = requireKey(key);
        List<String[]> result = new ArrayList<>();
        try {
            for (String line : FileUtil.readLines(key)) {
                if (line.isBlank()) continue;
                String[] row = line.split("\\|", -1);
                if (row.length == columns.length) result.add(row);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read " + key, ex);
        }
        return result;
    }

    public String nextId(String key) {
        String prefix = PREFIXES.get(key);
        int max = rows(key).stream().mapToInt(row -> numericSuffix(row[0], prefix)).max().orElse(0);
        return prefix + String.format("%03d", max + 1);
    }

    public void add(String key, String[] values) {
        requireKey(key);
        if (values.length != COLUMNS.get(key).length) throw new IllegalArgumentException("Incorrect field count");
        validateValues(values);
        List<String[]> current = rows(key);
        if (current.stream().anyMatch(row -> row[0].equals(values[0]))) throw new IllegalArgumentException("ID already exists");
        if (key.equals("users") && current.stream().anyMatch(row -> row[1].equalsIgnoreCase(values[1])))
            throw new IllegalArgumentException("Username is already in use");
        current.add(values.clone());
        write(key, current);
    }

    public void update(String key, String id, String[] values) {
        requireKey(key);
        validateValues(values);
        List<String[]> current = rows(key);
        boolean found = false;
        for (int i = 0; i < current.size(); i++) {
            if (!current.get(i)[0].equals(id)) continue;
            if (key.equals("users") && current.stream().anyMatch(row -> !row[0].equals(id) && row[1].equalsIgnoreCase(values[1])))
                throw new IllegalArgumentException("Username is already in use");
            current.set(i, values.clone());
            found = true;
            break;
        }
        if (!found) throw new IllegalArgumentException("Record no longer exists; refresh and try again");
        write(key, current);
    }

    public void delete(String key, String id) {
        List<String[]> current = rows(key);
        current.removeIf(row -> row[0].equals(id));
        write(key, current);
    }

    public void saveOrReplace(String key, String id, String[] values) {
        if (rows(key).stream().anyMatch(row -> row[0].equals(id))) update(key, id, values);
        else add(key, values);
    }

    private void validateValues(String[] values) {
        for (String value : values) {
            if (value == null || value.contains("|") || value.contains("\n") || value.contains("\r"))
                throw new IllegalArgumentException("Fields cannot be empty or contain | or a line break");
        }
    }

    private String[] requireKey(String key) {
        String[] columns = COLUMNS.get(key);
        if (columns == null) throw new IllegalArgumentException("Unknown data collection");
        return columns;
    }

    private int numericSuffix(String id, String prefix) {
        try { return id.startsWith(prefix) ? Integer.parseInt(id.substring(prefix.length())) : 0; }
        catch (NumberFormatException ex) { return 0; }
    }

    private void write(String key, List<String[]> rows) {
        try {
            List<String> lines = rows.stream().map(row -> String.join("|", row)).toList();
            FileUtil.replaceLines(key, lines);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save " + key, ex);
        }
    }

    private void seedIfEmpty() {
        if (!rows("users").isEmpty()) return;
        Map<String, List<String[]>> initial = new LinkedHashMap<>();
        initial.put("users", List.of(
                row("USR001","manager","Manager123","Maya Chen","MANAGER","0123456789","maya@example.com","ACTIVE"),
                row("USR002","admin","Admin123","Ari Tan","ADMINISTRATOR","0123456780","ari@example.com","ACTIVE"),
                row("USR003","instructor","Instructor123","Daniel Lee","INSTRUCTOR","0123456781","daniel@example.com","ACTIVE"),
                row("USR004","instructor2","Instructor123","Sara Lim","INSTRUCTOR","0123456782","sara@example.com","ACTIVE"),
                row("USR005","student","Student123","Nora Wong","STUDENT","0123456783","nora@example.com","ACTIVE"),
                row("USR006","student2","Student123","Ethan Goh","STUDENT","0123456784","ethan@example.com","ACTIVE"),
                row("USR007","student3","Student123","Aisha Rahman","STUDENT","0123456785","aisha@example.com","ACTIVE"),
                row("USR008","student4","Student123","Lucas Teo","STUDENT","0123456786","lucas@example.com","ACTIVE"),
                row("USR009","student5","Student123","Zara Noor","STUDENT","0123456787","zara@example.com","ACTIVE"),
                row("USR010","facilities","Facilities123","Ben Ho","FACILITIES_OFFICER","0123456788","ben@example.com","ACTIVE"),
                row("USR011","attendance","Attendance123","Ivy Koh","ATTENDANCE_OFFICER","0123456789","ivy@example.com","ACTIVE")));
        initial.put("classes", List.of(
                row("CLS001","Morning Karate","Karate","USR003","Daniel Lee","2026-11-10","09:00","60","12","25.00","Studio A","COMPLETED"),
                row("CLS002","Judo Basics","Judo","USR004","Sara Lim","2026-12-11","10:30","60","10","30.00","Studio B","SCHEDULED"),
                row("CLS003","Taekwondo Forms","Taekwondo","USR003","Daniel Lee","2026-12-12","14:00","75","12","28.00","Studio A","SCHEDULED"),
                row("CLS004","MMA Fundamentals","MMA","USR004","Sara Lim","2026-11-20","18:00","60","10","35.00","Studio C","COMPLETED"),
                row("CLS005","Evening Karate","Karate","USR003","Daniel Lee","2026-11-28","17:00","60","12","25.00","Studio A","COMPLETED")));
        initial.put("bookings", List.of(
                row("BKG001","USR005","Nora Wong","CLS004","MMA Fundamentals","2026-11-01","ACTIVE"),
                row("BKG002","USR006","Ethan Goh","CLS004","MMA Fundamentals","2026-11-02","ACTIVE"),
                row("BKG003","USR005","Nora Wong","CLS001","Morning Karate","2026-12-01","ACTIVE"),
                row("BKG004","USR007","Aisha Rahman","CLS002","Judo Basics","2026-12-01","ACTIVE"),
                row("BKG005","USR008","Lucas Teo","CLS003","Taekwondo Forms","2026-12-02","ACTIVE"),
                row("BKG006","USR009","Zara Noor","CLS005","Evening Karate","2026-11-20","ACTIVE"),
                row("BKG007","USR007","Aisha Rahman","CLS004","MMA Fundamentals","2026-11-03","ACTIVE")));
        initial.put("payments", List.of(
                row("PAY001","BKG001","USR005","Nora Wong","35.00","CARD","2026-11-01","PAID"),
                row("PAY002","BKG002","USR006","Ethan Goh","35.00","CASH","2026-11-02","PAID"),
                row("PAY003","BKG003","USR005","Nora Wong","25.00","ONLINE_TRANSFER","2026-12-01","PAID"),
                row("PAY004","BKG004","USR007","Aisha Rahman","30.00","CARD","2026-12-01","PAID"),
                row("PAY005","BKG005","USR008","Lucas Teo","28.00","CASH","2026-12-02","PENDING")));
        initial.put("equipment", List.of(
                row("EQP001","Training Mats","Safety",8,5,"GOOD","Studio A","2026-12-01"),
                row("EQP002","Punching Bags","Training",2,3,"FAIR","Studio C","2026-12-01"),
                row("EQP003","Boxing Gloves","Protective",14,5,"GOOD","Storage","2026-12-01"),
                row("EQP004","Uniforms","Clothing",3,5,"GOOD","Storage","2026-12-01"),
                row("EQP005","Focus Pads","Training",1,2,"DAMAGED","Studio B","2026-12-01")));
        initial.put("issues", List.of(
                row("ISS001","USR003","Daniel Lee","Studio A mats","EQUIPMENT","Several mats are split at the edge.","2026-11-25","HIGH","REPORTED",""),
                row("ISS002","USR004","Sara Lim","Studio C air conditioning","FACILITY","Cooling unit is noisy.","2026-11-24","MEDIUM","IN_PROGRESS","Maintenance inspection arranged."),
                row("ISS003","USR003","Daniel Lee","Studio B light","FACILITY","One ceiling light is flickering.","2026-11-20","LOW","RESOLVED","Replaced the lamp on 2026-11-22."),
                row("ISS004","USR004","Sara Lim","Focus pads","EQUIPMENT","One focus pad has a torn strap.","2026-12-01","MEDIUM","REPORTED","")));
        initial.put("attendance", List.of(
                row("ATT001","BKG001","USR005","Nora Wong","CLS004","MMA Fundamentals","USR004","MMA","2026-11-20","PRESENT","2026-11-20"),
                row("ATT002","BKG002","USR006","Ethan Goh","CLS004","MMA Fundamentals","USR004","MMA","2026-11-20","LATE","2026-11-20"),
                row("ATT003","BKG007","USR007","Aisha Rahman","CLS004","MMA Fundamentals","USR004","MMA","2026-11-20","PRESENT","2026-11-20"),
                row("ATT004","BKG003","USR005","Nora Wong","CLS001","Morning Karate","USR003","Karate","2026-11-10","ABSENT","2026-11-10"),
                row("ATT005","BKG006","USR009","Zara Noor","CLS005","Evening Karate","USR003","Karate","2026-11-28","LATE","2026-11-28")));
        initial.put("ratings", List.of(
                row("RAT001","BKG001","USR005","Nora Wong","USR004","Sara Lim","CLS004","5","Clear and encouraging class.","2026-11-21"),
                row("RAT002","BKG002","USR006","Ethan Goh","USR004","Sara Lim","CLS004","4","Good pace.","2026-11-21"),
                row("RAT003","BKG007","USR007","Aisha Rahman","USR004","Sara Lim","CLS004","5","Helpful instructor.","2026-11-22")));
        initial.forEach((key, records) -> {
            if (rows(key).isEmpty()) write(key, records);
        });
    }

    private String[] row(Object... values) {
        return Arrays.stream(values).map(String::valueOf).toArray(String[]::new);
    }
}
