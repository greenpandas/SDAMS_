package sdams.view;

import sdams.model.*;
import sdams.repository.DataStore;
import sdams.service.DomainModelFactory;
import sdams.util.StyleUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.function.Predicate;

@SuppressWarnings("serial")
public class DashboardFrame extends JFrame {
    protected final User user;
    protected final DataStore store;
    private final DomainModelFactory models;
    private final Runnable logoutAction;
    private final JTabbedPane tabs = new JTabbedPane();

    protected DashboardFrame(User user, DataStore store, Runnable logoutAction) {
        super(user.getDashboardTitle());
        this.user = user;
        this.store = store;
        this.models = new DomainModelFactory(store);
        this.logoutAction = logoutAction;
    }

    public static DashboardFrame forUser(User user, DataStore store, Runnable logoutAction) {
        DashboardFrame dashboard = switch (user.getRole().toUpperCase(Locale.ROOT)) {
            case "MANAGER" -> new ManagerDashboard(user, store, logoutAction);
            case "ADMINISTRATOR" -> new AdministratorDashboard(user, store, logoutAction);
            case "INSTRUCTOR" -> new InstructorDashboard(user, store, logoutAction);
            case "STUDENT" -> new StudentDashboard(user, store, logoutAction);
            case "FACILITIES_OFFICER" -> new FacilitiesDashboard(user, store, logoutAction);
            case "ATTENDANCE_OFFICER" -> new AttendanceDashboard(user, store, logoutAction);
            default -> throw new IllegalArgumentException("Unknown user role");
        };
        dashboard.build();
        return dashboard;
    }

    private void build() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(StyleUtil.LIGHT);
        root.setBorder(new EmptyBorder(10, 12, 12, 12));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleUtil.NAVY);
        header.setBorder(new EmptyBorder(13, 16, 13, 16));
        JLabel title = new JLabel(user.getDashboardTitle() + "  |  " + user.getFullName()
                + "  |  " + user.getId() + "  |  " + user.getRoleName());
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(title, BorderLayout.CENTER);
        JButton logout = new JButton("Logout");
        StyleUtil.styleButton(logout, StyleUtil.RED);
        logout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Log out of SDAMS?", "Confirm logout",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                logoutAction.run();
            }
        });
        header.add(logout, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        addTab("Dashboard Overview", overview());
        switch (user.getRole().toUpperCase(Locale.ROOT)) {
            case "MANAGER" -> managerTabs();
            case "ADMINISTRATOR" -> administratorTabs();
            case "STUDENT" -> studentTabs();
            case "INSTRUCTOR" -> instructorTabs();
            case "FACILITIES_OFFICER" -> facilitiesTabs();
            case "ATTENDANCE_OFFICER" -> attendanceTabs();
            default -> throw new IllegalStateException("Unknown role");
        }
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            refreshPanels(selected);
        });
        setMinimumSize(new Dimension(900, 600));
        setSize(1120, 720);
        setLocationRelativeTo(null);
    }

    private void addTab(String title, Component component) { tabs.addTab(title, component); }

    private void managerTabs() {
        addTab("Manage Administrators", records("users", "Administrator Accounts",
                r -> r[4].equalsIgnoreCase("ADMINISTRATOR"), true, true, Map.of(4, "ADMINISTRATOR"), List.of(), false));
        addTab("Staff Report", records("users", "Staff Report",
                r -> isStaff(r[4]), false, false, Map.of(), List.of(), true));
        addTab("Revenue Report", records("payments", "Revenue Report",
                r -> true, false, false, Map.of(), List.of(), true));
    }

    private void administratorTabs() {
        addTab("Manage Staff", records("users", "Manage Staff",
                r -> isStaff(r[4]) && !r[4].equalsIgnoreCase("ADMINISTRATOR"), true, true, Map.of(), List.of(), false));
        addTab("Manage Students", records("users", "Manage Students",
                r -> r[4].equalsIgnoreCase("STUDENT"), true, true, Map.of(4, "STUDENT"), List.of(), false));
        addTab("Payment Records", records("payments", "Payment Records",
                r -> true, false, false, Map.of(), List.of(), false));
    }

    private void studentTabs() {
        RecordPanel classes = records("classes", "Available Classes", r -> r[11].equalsIgnoreCase("SCHEDULED")
                        && r[5].compareTo(LocalDate.now().toString()) >= 0,
                false, false, Map.of(), List.of(new RecordPanel.Action("Book selected class",
                        this::bookSelectedClass, StyleUtil.GREEN)), false);
        addTab("Book Classes", classes);
        RecordPanel bookings = records("bookings", "My Bookings", r -> r[1].equals(user.getId()), false, false, Map.of(),
                List.of(new RecordPanel.Action("Reschedule", this::rescheduleBooking, StyleUtil.ORANGE),
                        new RecordPanel.Action("Cancel booking", this::cancelBooking, StyleUtil.RED),
                        new RecordPanel.Action("Pay selected booking", this::payBooking, StyleUtil.GREEN)), false);
        addTab("My Bookings", bookings);
        addTab("Manage Payment", records("payments", "My Payment History",
                r -> r[2].equals(user.getId()), false, false, Map.of(), List.of(), false));
        addTab("Instructor Rating", records("attendance", "Eligible Attended Classes",
                r -> r[2].equals(user.getId()) && (r[9].equals("PRESENT") || r[9].equals("LATE")),
                false, false, Map.of(),
                List.of(new RecordPanel.Action("Rate instructor", this::rateInstructor, StyleUtil.BLUE)), false));
        addTab("My Ratings", records("ratings", "My Ratings",
                r -> r[2].equals(user.getId()), false, false, Map.of(), List.of(), false));
    }

    private void instructorTabs() {
        addTab("Manage Class Schedule", records("classes", "My Classes", r -> r[3].equals(user.getId()),
                true, false, Map.of(3, user.getId(), 4, user.getFullName()), List.of(
                        new RecordPanel.Action("Cancel selected class", this::cancelClass, StyleUtil.RED)), false));
        addTab("Issue Facility Problem", records("issues", "My Facility Issues",
                r -> r[1].equals(user.getId()), true, true,
                Map.of(1, user.getId(), 2, user.getFullName(), 6, LocalDate.now().toString(),
                        8, "REPORTED", 9, ""), List.of(), false));
        addTab("View Instructor Rating", records("ratings", "Ratings Received",
                r -> r[4].equals(user.getId()), false, false, Map.of(), List.of(), false));
    }

    private void facilitiesTabs() {
        addTab("Equipment Inventory", records("equipment", "Equipment Inventory",
                r -> true, true, true, Map.of(7, LocalDate.now().toString()), List.of(), false));
        addTab("Facility Problem Management", records("issues", "Facility Issues",
                r -> true, false, false, Map.of(),
                List.of(new RecordPanel.Action("Process issue", this::processIssue, StyleUtil.ORANGE)), false));
        addTab("Equipment Stock Report", records("equipment", "Equipment Stock Report",
                r -> true, false, false, Map.of(), List.of(), true));
    }

    private void attendanceTabs() {
        addTab("Manage Class Attendance", new AttendancePanel(store));
        addTab("Attendance Records", records("attendance", "Attendance Records",
                r -> true, false, false, Map.of(), List.of(), false));
        addTab("Attendance Report", records("attendance", "Attendance Report",
                r -> true, false, false, Map.of(), List.of(), true));
    }

    private RecordPanel records(String key, String title, Predicate<String[]> filter,
                                boolean edit, boolean delete, Map<Integer, String> fixed,
                                List<RecordPanel.Action> actions, boolean export) {
        return new RecordPanel(store, key, title, filter, edit, delete, fixed, actions, export);
    }

    private JPanel overview() {
        JPanel panel = StyleUtil.paddedPanel();
        panel.add(StyleUtil.heading("Welcome, " + user.getFullName()), BorderLayout.NORTH);
        JPanel cards = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        cards.setOpaque(false);
        Map<String, String> counts = new LinkedHashMap<>();
        switch (user.getRole().toUpperCase(Locale.ROOT)) {
            case "MANAGER" -> {
                counts.put("Administrators", String.valueOf(count("users", r -> r[4].equals("ADMINISTRATOR"))));
                counts.put("Staff", String.valueOf(count("users", r -> isStaff(r[4]))));
                counts.put("Students", String.valueOf(count("users", r -> r[4].equals("STUDENT"))));
                counts.put("Payments", String.valueOf(store.rows("payments").size()));
                counts.put("Total revenue", "RM " + store.rows("payments").stream().filter(r -> r[7].equals("PAID"))
                        .map(r -> decimal(r[4])).reduce(BigDecimal.ZERO, BigDecimal::add).toPlainString());
            }
            case "ADMINISTRATOR" -> {
                counts.put("Total staff", String.valueOf(count("users", r -> isStaff(r[4]))));
                counts.put("Students", String.valueOf(count("users", r -> r[4].equals("STUDENT"))));
                counts.put("Active classes", String.valueOf(count("classes", r -> r[11].equals("SCHEDULED"))));
                counts.put("Payment records", String.valueOf(store.rows("payments").size()));
            }
            case "STUDENT" -> {
                counts.put("Available classes", String.valueOf(count("classes", r -> r[11].equals("SCHEDULED")
                        && r[5].compareTo(LocalDate.now().toString()) >= 0)));
                counts.put("Active bookings", String.valueOf(count("bookings", r -> r[1].equals(user.getId()) && r[6].equals("ACTIVE"))));
                counts.put("Unpaid bookings", String.valueOf(count("bookings", r -> r[1].equals(user.getId())
                        && !paid(r[0]) && r[6].equals("ACTIVE"))));
                counts.put("Attended classes", String.valueOf(count("attendance", r -> r[2].equals(user.getId())
                        && (r[9].equals("PRESENT") || r[9].equals("LATE")))));
            }
            case "INSTRUCTOR" -> {
                counts.put("Active classes", String.valueOf(count("classes", r -> r[3].equals(user.getId()) && r[11].equals("SCHEDULED"))));
                counts.put("Upcoming classes", String.valueOf(count("classes", r -> r[3].equals(user.getId()) && r[5].compareTo(LocalDate.now().toString()) >= 0)));
                counts.put("Facility issues", String.valueOf(count("issues", r -> r[1].equals(user.getId()))));
                List<String[]> instructorRatings = store.rows("ratings").stream().filter(r -> r[4].equals(user.getId())).toList();
                double average = instructorRatings.stream().mapToInt(r -> integer(r[7])).average().orElse(0);
                counts.put("Average rating", String.format(Locale.ROOT, "%.2f / 5", average));
                counts.put("Rating count", String.valueOf(instructorRatings.size()));
            }
            case "FACILITIES_OFFICER" -> {
                counts.put("Equipment types", String.valueOf(store.rows("equipment").size()));
                counts.put("Total quantity", String.valueOf(store.rows("equipment").stream().mapToLong(r -> integer(r[3])).sum()));
                counts.put("Low stock", String.valueOf(count("equipment", r -> integer(r[3]) <= integer(r[4]))));
                counts.put("Unresolved issues", String.valueOf(count("issues", r -> !r[8].equals("RESOLVED"))));
            }
            case "ATTENDANCE_OFFICER" -> {
                counts.put("Attendance records", String.valueOf(store.rows("attendance").size()));
                counts.put("Present", String.valueOf(count("attendance", r -> r[9].equals("PRESENT"))));
                counts.put("Absent", String.valueOf(count("attendance", r -> r[9].equals("ABSENT"))));
                counts.put("Late", String.valueOf(count("attendance", r -> r[9].equals("LATE"))));
            }
            default -> { }
        }
        counts.forEach((label, value) -> {
            JPanel card = new JPanel(new BorderLayout(5, 5));
            card.setPreferredSize(new Dimension(220, 95));
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 218, 228)),
                    new EmptyBorder(16, 16, 16, 16)));
            card.setBackground(Color.WHITE);
            JLabel title = new JLabel(label);
            title.setForeground(StyleUtil.NAVY);
            JLabel total = new JLabel(String.valueOf(value));
            total.setFont(new Font("SansSerif", Font.BOLD, 24));
            card.add(title, BorderLayout.NORTH); card.add(total, BorderLayout.CENTER);
            cards.add(card);
        });
        panel.add(cards, BorderLayout.CENTER);
        panel.add(overviewHelp(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel overviewHelp() {
        String[] destinations;
        String[] tips;
        switch (user.getRole().toUpperCase(Locale.ROOT)) {
            case "MANAGER" -> {
                destinations = new String[]{"Manage Administrators", "Staff Report", "Revenue Report"};
                tips = new String[]{"Manage administrator accounts.",
                        "Review staff and payment records.", "Export reports when needed."};
            }
            case "ADMINISTRATOR" -> {
                destinations = new String[]{"Manage Staff", "Manage Students", "Payment Records"};
                tips = new String[]{"Keep staff and student details current.",
                        "Review payment records.", "Search a table to find a record."};
            }
            case "INSTRUCTOR" -> {
                destinations = new String[]{"Manage Class Schedule", "Issue Facility Problem", "View Instructor Rating"};
                tips = new String[]{"Schedule your classes.",
                        "Report issues and check officer updates.", "Review feedback from students."};
            }
            case "STUDENT" -> {
                destinations = new String[]{"Book Classes", "My Bookings", "Instructor Rating"};
                tips = new String[]{"Book an available class.",
                        "Manage bookings and record payments.", "Rate a class after eligible attendance."};
            }
            case "FACILITIES_OFFICER" -> {
                destinations = new String[]{"Equipment Inventory", "Facility Problem Management", "Equipment Stock Report"};
                tips = new String[]{"Review equipment and low stock.",
                        "Update issue status and remarks.", "Export the equipment stock report."};
            }
            case "ATTENDANCE_OFFICER" -> {
                destinations = new String[]{"Manage Class Attendance", "Attendance Records", "Attendance Report"};
                tips = new String[]{"Select a class and registered student.",
                        "Record attendance on or after class day.", "Review or export attendance records."};
            }
            default -> throw new IllegalStateException("Unknown role");
        }

        JPanel help = new JPanel(new GridLayout(1, 2, 12, 0));
        help.setOpaque(false);
        help.setPreferredSize(new Dimension(0, 155));
        JPanel shortcuts = overviewSection("Quick actions");
        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 4));
        buttons.setOpaque(false);
        for (String destination : destinations) {
            JButton button = new JButton(destination);
            StyleUtil.styleButton(button, StyleUtil.BLUE);
            button.setBorder(new EmptyBorder(3, 8, 3, 8));
            button.addActionListener(e -> tabs.setSelectedIndex(tabs.indexOfTab(destination)));
            buttons.add(button);
        }
        shortcuts.add(buttons, BorderLayout.CENTER);

        JPanel guidance = overviewSection("Your workflow");
        JPanel steps = new JPanel(new GridLayout(3, 1, 0, 4));
        steps.setOpaque(false);
        for (int i = 0; i < tips.length; i++) {
            JLabel step = new JLabel((i + 1) + ". " + tips[i]);
            step.setForeground(StyleUtil.NAVY);
            steps.add(step);
        }
        guidance.add(steps, BorderLayout.CENTER);
        help.add(shortcuts);
        help.add(guidance);
        return help;
    }

    private JPanel overviewSection(String title) {
        JPanel section = new JPanel(new BorderLayout(0, 6));
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 228)),
                new EmptyBorder(10, 12, 10, 12)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setForeground(StyleUtil.NAVY);
        section.add(heading, BorderLayout.NORTH);
        return section;
    }

    private long count(String key, Predicate<String[]> predicate) { return store.rows(key).stream().filter(predicate).count(); }
    private boolean paid(String bookingId) { return store.rows("payments").stream().anyMatch(p -> p[1].equals(bookingId) && p[7].equals("PAID")); }
    private static BigDecimal decimal(String value) { try { return new BigDecimal(value); } catch (RuntimeException ex) { return BigDecimal.ZERO; } }
    private static int integer(String value) { try { return Integer.parseInt(value); } catch (RuntimeException ex) { return 0; } }
    private static boolean isStaff(String role) {
        return List.of("ADMINISTRATOR", "INSTRUCTOR", "FACILITIES_OFFICER", "ATTENDANCE_OFFICER").contains(role.toUpperCase(Locale.ROOT));
    }

    private void bookSelectedClass(String[] classRow) {
        if (!classRow[11].equalsIgnoreCase("SCHEDULED") || classRow[5].compareTo(LocalDate.now().toString()) < 0) {
            RecordPanel.message("Only future scheduled classes can be booked."); return;
        }
        if (store.rows("bookings").stream().anyMatch(b -> b[1].equals(user.getId()) && b[3].equals(classRow[0])
                && !b[6].equals("CANCELLED"))) { RecordPanel.message("You already have a booking for this class."); return; }
        long booked = store.rows("bookings").stream().filter(b -> b[3].equals(classRow[0]) && !b[6].equals("CANCELLED")).count();
        if (booked >= integer(classRow[8])) { RecordPanel.message("This class is full."); return; }
        if (JOptionPane.showConfirmDialog(this, "Book " + classRow[1] + "?", "Confirm booking",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        TrainingClass trainingClass = models.trainingClass(classRow);
        Booking booking = new Booking(store.nextId("bookings"), models.student(user.getId()), trainingClass,
                LocalDate.now(), "ACTIVE");
        String[] record = {booking.getId(), booking.getStudent().getId(), booking.getStudent().getFullName(),
                trainingClass.getId(), trainingClass.getName(), booking.getBookingDate().toString(), booking.getStatus()};
        try { store.add("bookings", record); RecordPanel.message("Class booked successfully."); }
        catch (RuntimeException ex) { RecordPanel.message("Booking could not be saved: " + ex.getMessage()); }
    }

    private void rescheduleBooking(String[] booking) {
        if (!booking[6].equals("ACTIVE")) { RecordPanel.message("Only active bookings can be rescheduled."); return; }
        if (store.rows("payments").stream().anyMatch(p -> p[1].equals(booking[0]))) {
            RecordPanel.message("Bookings with a payment record cannot be rescheduled. Contact an academy administrator.");
            return;
        }
        List<String[]> options = store.rows("classes").stream().filter(r -> r[11].equals("SCHEDULED")
                && r[5].compareTo(LocalDate.now().toString()) >= 0 && !r[0].equals(booking[3])).toList();
        if (options.isEmpty()) { RecordPanel.message("No future classes are available."); return; }
        String[] labels = options.stream().map(r -> r[0] + " - " + r[1] + " (" + r[5] + ")").toArray(String[]::new);
        JComboBox<String> choices = new JComboBox<>(labels);
        while (JOptionPane.showConfirmDialog(this, choices, "Choose a new class",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String[] target = options.get(choices.getSelectedIndex());
            long enrolled = store.rows("bookings").stream().filter(b -> b[3].equals(target[0]) && !b[6].equals("CANCELLED")).count();
            boolean duplicate = store.rows("bookings").stream().anyMatch(b -> !b[0].equals(booking[0])
                    && b[1].equals(user.getId()) && b[3].equals(target[0]) && !b[6].equals("CANCELLED"));
            if (duplicate || enrolled >= integer(target[8])) {
                RecordPanel.message("Class is full or already booked."); continue;
            }
            String[] updated = booking.clone();
            updated[3] = target[0]; updated[4] = target[1];
            try { store.update("bookings", updated[0], updated); RecordPanel.message("Booking rescheduled."); return; }
            catch (RuntimeException ex) { RecordPanel.message("Unable to reschedule booking: " + ex.getMessage()); }
        }
    }

    private void cancelBooking(String[] booking) {
        if (!booking[6].equals("ACTIVE")) { RecordPanel.message("This booking is already cancelled."); return; }
        if (JOptionPane.showConfirmDialog(this, "Cancel this booking?", "Confirm cancellation",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        booking[6] = "CANCELLED";
        try { store.update("bookings", booking[0], booking); RecordPanel.message("Booking cancelled."); }
        catch (RuntimeException ex) { RecordPanel.message("Unable to cancel booking."); }
    }

    private void payBooking(String[] selectedBooking) {
        String bookingId = selectedBooking[0];
        String[] booking = store.rows("bookings").stream().filter(b -> b[0].equals(bookingId)).findFirst().orElse(null);
        if (booking == null || !booking[1].equals(user.getId())) { RecordPanel.message("Booking is unavailable."); return; }
        if (!booking[6].equals("ACTIVE")) { RecordPanel.message("Only active bookings can be paid."); return; }
        String[] existingPayment = store.rows("payments").stream().filter(p -> p[1].equals(bookingId)).findFirst().orElse(null);
        if (existingPayment != null && existingPayment[7].equals("PAID")) {
            RecordPanel.message("This booking has already been paid."); return;
        }
        String[] clazz = store.rows("classes").stream().filter(c -> c[0].equals(booking[3])).findFirst().orElse(null);
        if (clazz == null) { RecordPanel.message("Related class could not be found."); return; }
        String[] methods = {"CASH", "CARD", "ONLINE_TRANSFER"};
        JComboBox<String> method = new JComboBox<>(methods);
        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.add(new JLabel("Payment method"), BorderLayout.WEST);
        form.add(method, BorderLayout.CENTER);
        while (JOptionPane.showConfirmDialog(this, form, "Simulated payment",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Booking domainBooking = models.booking(booking);
                Payment payment = new Payment(existingPayment == null ? store.nextId("payments") : existingPayment[0],
                        domainBooking, models.trainingClass(clazz).getFee(), String.valueOf(method.getSelectedItem()),
                        LocalDate.now(), "PAID");
                String[] record = {payment.getId(), payment.getBooking().getId(), payment.getBooking().getStudent().getId(),
                        payment.getBooking().getStudent().getFullName(), payment.getAmount().toPlainString(),
                        payment.getPaymentMethod(), payment.getPaymentDate().toString(), payment.getStatus()};
                if (existingPayment == null) store.add("payments", record);
                else store.update("payments", existingPayment[0], record);
                RecordPanel.message("Payment recorded successfully.");
                return;
            } catch (RuntimeException ex) { RecordPanel.message("Payment could not be recorded: " + ex.getMessage()); }
        }
    }

    private void rateInstructor(String[] attendance) {
        if (store.rows("ratings").stream().anyMatch(r -> r[1].equals(attendance[1]))) {
            RecordPanel.message("This booking already has a rating."); return;
        }
        JTextField score = new JTextField(10), comment = new JTextField(28);
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Rating score from 1 to 5")); form.add(score);
        form.add(new JLabel("Optional comment")); form.add(comment);
        while (JOptionPane.showConfirmDialog(this, form, "Rate instructor",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            int rating;
            try { rating = Integer.parseInt(score.getText().trim()); }
            catch (NumberFormatException ex) { RecordPanel.message("Enter a score from 1 to 5."); continue; }
            String text = comment.getText().trim();
            if (rating < 1 || rating > 5 || text.contains("|") || text.contains("\n") || text.contains("\r")) {
                RecordPanel.message("Enter a score from 1 to 5 and a comment without | or line breaks."); continue;
            }
            try {
                Attendance attendedClass = models.attendance(attendance);
                Rating domainRating = new Rating(store.nextId("ratings"), attendedClass.getBooking(), attendedClass.getStudent(),
                        attendedClass.getInstructor(), attendedClass.getTrainingClass(), rating, text, LocalDate.now());
                String[] record = {domainRating.getId(), domainRating.getBooking().getId(), domainRating.getStudent().getId(),
                        domainRating.getStudent().getFullName(), domainRating.getInstructor().getId(),
                        domainRating.getInstructor().getFullName(), domainRating.getTrainingClass().getId(),
                        String.valueOf(domainRating.getScore()), domainRating.getComment(), domainRating.getRatingDate().toString()};
                store.add("ratings", record);
                RecordPanel.message("Thank you. Your rating was submitted.");
                return;
            } catch (RuntimeException ex) { RecordPanel.message("Rating could not be saved: " + ex.getMessage()); }
        }
    }

    private String userName(String id) {
        return store.rows("users").stream().filter(r -> r[0].equals(id)).map(r -> r[3]).findFirst().orElse("Instructor");
    }

    private void cancelClass(String[] clazz) {
        if (!clazz[11].equals("SCHEDULED")) { RecordPanel.message("Only scheduled classes can be cancelled."); return; }
        if (JOptionPane.showConfirmDialog(this, "Cancel this class? Existing bookings will remain for records.",
                "Confirm cancellation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        clazz[11] = "CANCELLED";
        try { store.update("classes", clazz[0], clazz); RecordPanel.message("Class cancelled."); }
        catch (RuntimeException ex) { RecordPanel.message("Unable to cancel class."); }
    }

    private void processIssue(String[] issue) {
        String[] statuses = {"REPORTED", "IN_PROGRESS", "RESOLVED"};
        JComboBox<String> status = new JComboBox<>(statuses);
        status.setSelectedItem(issue[8]);
        JTextField remarks = new JTextField(issue[9], 28);
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Status")); form.add(status); form.add(new JLabel("Officer remarks")); form.add(remarks);
        while (JOptionPane.showConfirmDialog(this, form, "Update facility issue",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String newStatus = String.valueOf(status.getSelectedItem());
            String text = remarks.getText().trim();
            if (newStatus.equals("RESOLVED") && text.length() < 5) {
                RecordPanel.message("Add meaningful remarks before resolving the issue."); continue;
            }
            if (text.contains("|") || text.contains("\n") || text.contains("\r")) {
                RecordPanel.message("Remarks cannot contain | or line breaks."); continue;
            }
            String[] updated = issue.clone();
            updated[8] = newStatus; updated[9] = text;
            try {
                store.update("issues", updated[0], updated);
                RecordPanel.message("Facility issue updated.");
                return;
            } catch (RuntimeException ex) { RecordPanel.message("Unable to update facility issue: " + ex.getMessage()); }
        }
    }

    private void refreshPanels(Component component) {
        if (component instanceof RecordPanel panel) panel.reload();
        else if (component instanceof AttendancePanel panel) panel.refresh();
    }
}
