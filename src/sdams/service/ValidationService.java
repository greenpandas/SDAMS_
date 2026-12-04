package sdams.service;

import java.time.LocalDate;
import java.time.LocalTime;

public final class ValidationService {
    private ValidationService() { }

    public static boolean validDate(String value) {
        try { LocalDate.parse(value); return true; } catch (RuntimeException ex) { return false; }
    }

    public static boolean validTime(String value) {
        try { LocalTime.parse(value); return true; } catch (RuntimeException ex) { return false; }
    }

    public static String validateFields(String[] values) {
        for (String value : values) {
            if (value == null || value.isBlank()) return "All required fields must be completed.";
            if (value.contains("|")) return "The | character is not allowed in fields.";
        }
        return null;
    }

    public static boolean validEmail(String value) {
        return value != null && value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }
}
