
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ============================================================
// IT HELPDESK TICKET MANAGEMENT SYSTEM
// Java OOP Console Application
// ============================================================

// INTERFACE
interface Identifiable {
    String getDisplayName();
}

// ============================================================
// ABSTRACT USER CLASS
// ============================================================

abstract class User implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final int userId;
    private final String name;
    private final String email;

    public User(int userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getDisplayName() {
        return name;
    }

    public abstract String getRole();

    public abstract String getProfileSummary();
}

// ============================================================
// STUDENT CLASS - INHERITANCE
// ============================================================

class Student extends User {
    private static final long serialVersionUID = 1L;

    private final String department;
    private final String year;

    public Student(int id, String name, String email,
                   String department, String year) {
        super(id, name, email);
        this.department = department;
        this.year = year;
    }

    public String getDepartment() {
        return department;
    }

    public String getYear() {
        return year;
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    @Override
    public String getProfileSummary() {
        return getName() + " | " + department + " | Year " + year;
    }
}

// ============================================================
// TECHNICIAN CLASS - INHERITANCE AND ENCAPSULATION
// ============================================================

class Technician extends User {
    private static final long serialVersionUID = 1L;

    private final String specialization;
    private int assignedCount;

    public Technician(int id, String name, String email,
                      String specialization) {
        super(id, name, email);
        this.specialization = specialization;
        this.assignedCount = 0;
    }

    public String getSpecialization() {
        return specialization;
    }

    public int getAssignedCount() {
        return assignedCount;
    }

    public void incrementWorkload() {
        assignedCount++;
    }

    public void decrementWorkload() {
        if (assignedCount > 0) {
            assignedCount--;
        }
    }

    @Override
    public String getRole() {
        return "TECHNICIAN";
    }

    @Override
    public String getProfileSummary() {
        return getName() + " | " + specialization
                + " | Assigned tickets: " + assignedCount;
    }
}

// ============================================================
// ENUMS
// ============================================================

enum Priority {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    private final int severity;

    Priority(int severity) {
        this.severity = severity;
    }

    public int getSeverity() {
        return severity;
    }
}

enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    @Override
    public String toString() {
        return name().replace('_', ' ');
    }
}

// ============================================================
// ACTIVITY CLASS - TICKET AUDIT HISTORY
// ============================================================

class Activity implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDateTime timestamp;
    private final String actor;
    private final String description;

    public Activity(String actor, String description) {
        this.timestamp = LocalDateTime.now();
        this.actor = actor;
        this.description = description;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss");

        return timestamp.format(formatter)
                + " | " + actor
                + " | " + description;
    }
}

// ============================================================
// TICKET CLASS
// ============================================================

class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int ticketId;
    private final LocalDateTime createdAt;
    private final List<Activity> activityLog = new ArrayList<>();

    private String title;
    private String description;
    private String requester;
    private String category;
    private String technician;
    private Priority priority;
    private TicketStatus status;

    public Ticket(int ticketId, String title, String description,
                  String requester, String category, Priority priority) {

        this.ticketId = ticketId;
        this.title = title;
        this.description = description;
        this.requester = requester;
        this.category = category;
        this.priority = priority;
        this.status = TicketStatus.OPEN;
        this.technician = "Unassigned";
        this.createdAt = LocalDateTime.now();

        addActivity("SYSTEM", "Ticket created successfully.");
    }

    private void addActivity(String actor, String message) {
        activityLog.add(new Activity(actor, message));
    }

    public void assignTechnician(String technicianName) {
        String previous = technician;
        technician = technicianName;

        addActivity("ADMIN",
                "Technician assignment changed from "
                        + previous + " to " + technicianName);
    }

    public void changeStatus(TicketStatus newStatus) {
        if (newStatus == status) {
            return;
        }

        TicketStatus previous = status;
        status = newStatus;

        addActivity("ADMIN",
                "Status changed from " + previous + " to " + newStatus);
    }

    public void changePriority(Priority newPriority) {
        if (newPriority == priority) {
            return;
        }

        Priority previous = priority;
        priority = newPriority;

        addActivity("ADMIN",
                "Priority changed from " + previous + " to " + newPriority);
    }

    public int getTicketId() {
        return ticketId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRequester() {
        return requester;
    }

    public String getCategory() {
        return category;
    }

    public String getTechnician() {
        return technician;
    }

    public Priority getPriority() {
        return priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Activity> getActivityLog() {
        return Collections.unmodifiableList(activityLog);
    }
}

// ============================================================
// TICKET REPOSITORY - COLLECTIONS AND FILE PERSISTENCE
// ============================================================

class TicketRepository {
    private final List<Ticket> tickets = new ArrayList<>();

    private int nextId = 2401;

    private final File dataFile = new File("helpdesk-data.ser");

    public TicketRepository() {
        load();

        if (tickets.isEmpty()) {
            seedData();
            save();
        }
    }

    public Ticket create(String title, String description,
                         String requester, String category,
                         Priority priority) {

        Ticket ticket = new Ticket(
                nextId++,
                title,
                description,
                requester,
                category,
                priority
        );

        tickets.add(ticket);
        save();

        return ticket;
    }

    public List<Ticket> findAll() {
        List<Ticket> result = new ArrayList<>(tickets);

        result.sort(
                Comparator.comparingInt(
                        (Ticket t) -> t.getPriority().getSeverity()
                ).reversed()
                .thenComparing(Ticket::getCreatedAt)
        );

        return result;
    }

    public Ticket findById(int id) {
        for (Ticket ticket : tickets) {
            if (ticket.getTicketId() == id) {
                return ticket;
            }
        }

        return null;
    }

    public List<Ticket> search(String query) {
        String q = query.toLowerCase(Locale.ROOT);
        List<Ticket> result = new ArrayList<>();

        for (Ticket ticket : tickets) {
            if (String.valueOf(ticket.getTicketId()).contains(q)
                    || ticket.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || ticket.getRequester().toLowerCase(Locale.ROOT).contains(q)
                    || ticket.getCategory().toLowerCase(Locale.ROOT).contains(q)) {

                result.add(ticket);
            }
        }

        return result;
    }

    public long countByStatus(TicketStatus status) {
        return tickets.stream()
                .filter(t -> t.getStatus() == status)
                .count();
    }

    public long countByPriority(Priority priority) {
        return tickets.stream()
                .filter(t -> t.getPriority() == priority)
                .count();
    }

    public int size() {
        return tickets.size();
    }

    private void seedData() {
        Ticket t1 = createWithoutSaving(
                "Campus Wi-Fi connectivity failure",
                "Unable to access the campus network from the engineering block.",
                "Aarav Sharma",
                "NETWORK",
                Priority.CRITICAL
        );

        t1.assignTechnician("Ananya Rao");
        t1.changeStatus(TicketStatus.IN_PROGRESS);

        Ticket t2 = createWithoutSaving(
                "Java development environment setup",
                "Request for assistance with IDE installation and configuration.",
                "Diya Nair",
                "SOFTWARE",
                Priority.MEDIUM
        );

        t2.assignTechnician("Karan Shah");

        Ticket t3 = createWithoutSaving(
                "Student portal account locked",
                "Multiple failed login attempts have locked the student account.",
                "Rohan Mehta",
                "ACCOUNT ACCESS",
                Priority.HIGH
        );

        t3.assignTechnician("Meera Iyer");
        t3.changeStatus(TicketStatus.RESOLVED);

        createWithoutSaving(
                "Projector not displaying output",
                "Classroom projector is powered on but no display is detected.",
                "Ishita Rao",
                "HARDWARE",
                Priority.LOW
        );
    }

    private Ticket createWithoutSaving(
            String title, String description,
            String requester, String category, Priority priority) {

        Ticket ticket = new Ticket(
                nextId++, title, description,
                requester, category, priority
        );

        tickets.add(ticket);
        return ticket;
    }

    @SuppressWarnings("unchecked")
    private void load() {
        if (!dataFile.exists()) {
            return;
        }

        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(dataFile))) {

            List<Ticket> stored = (List<Ticket>) input.readObject();
            int storedNextId = input.readInt();

            tickets.addAll(stored);
            nextId = storedNextId;

        } catch (IOException | ClassNotFoundException
                 | ClassCastException exception) {

            System.out.println(
                    "Warning: Saved data could not be loaded. "
                            + "A new workspace will be created."
            );

            tickets.clear();
            nextId = 2401;
        }
    }

    public void save() {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(dataFile))) {

            output.writeObject(tickets);
            output.writeInt(nextId);

        } catch (IOException exception) {
            System.out.println(
                    "Error saving data: " + exception.getMessage()
            );
        }
    }
}

// ============================================================
// HELPDESK SERVICE - BUSINESS LOGIC
// ============================================================

class HelpdeskService {
    private final TicketRepository repository;

    public HelpdeskService(TicketRepository repository) {
        this.repository = repository;
    }

    public Ticket raiseTicket(String title, String description,
                              String requester, String category,
                              Priority priority) {

        return repository.create(
                title, description, requester, category, priority
        );
    }

    public boolean assignTechnician(int id, String technician) {
        Ticket ticket = repository.findById(id);

        if (ticket == null) {
            return false;
        }

        ticket.assignTechnician(technician);
        repository.save();

        return true;
    }

    public boolean updateStatus(int id, TicketStatus status) {
        Ticket ticket = repository.findById(id);

        if (ticket == null) {
            return false;
        }

        ticket.changeStatus(status);
        repository.save();

        return true;
    }

    public boolean updatePriority(int id, Priority priority) {
        Ticket ticket = repository.findById(id);

        if (ticket == null) {
            return false;
        }

        ticket.changePriority(priority);
        repository.save();

        return true;
    }

    public TicketRepository getRepository() {
        return repository;
    }
}

// ============================================================
// MAIN APPLICATION
// ============================================================

public class Main {

    private static final Scanner SC = new Scanner(System.in);

    private static final TicketRepository REPOSITORY =
            new TicketRepository();

    private static final HelpdeskService SERVICE =
            new HelpdeskService(REPOSITORY);

    private static final List<Technician> TECHNICIANS =
            new ArrayList<>();

    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[96m";
    private static final String BLUE = "\u001B[94m";
    private static final String GREEN = "\u001B[92m";
    private static final String YELLOW = "\u001B[93m";
    private static final String RED = "\u001B[91m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";

    // MAIN METHOD - PROGRAM EXECUTION STARTS HERE

    public static void main(String[] args) {

        initializeTechnicians();
        showBanner();

        boolean running = true;

        while (running) {
            showDashboard();
            showMenu();

            int choice = readInt("Select operation", 0, 9);

            switch (choice) {
                case 1 -> createTicket();
                case 2 -> viewTickets();
                case 3 -> searchTickets();
                case 4 -> viewTicketDetails();
                case 5 -> assignTechnician();
                case 6 -> updateStatus();
                case 7 -> updatePriority();
                case 8 -> showAnalytics();
                case 9 -> showSupportTeam();
                case 0 -> running = false;
            }

            if (running) {
                pause();
            }
        }

        REPOSITORY.save();

        System.out.println(
                "\n" + GREEN + BOLD
                        + "Session closed. All ticket data has been saved."
                        + RESET
        );

        System.out.println(
                DIM + "IT Helpdesk Ticket Management System"
                        + RESET + "\n"
        );
    }

    // ========================================================
    // INITIALIZE TECHNICIAN RECORDS
    // ========================================================

    private static void initializeTechnicians() {
        TECHNICIANS.add(new Technician(
                101, "Ananya Rao", "ananya@college.edu", "Network Support"));

        TECHNICIANS.add(new Technician(
                102, "Karan Shah", "karan@college.edu", "Software Support"));

        TECHNICIANS.add(new Technician(
                103, "Meera Iyer", "meera@college.edu", "Account Support"));

        TECHNICIANS.add(new Technician(
                104, "Arjun Menon", "arjun@college.edu", "Hardware Support"));
    }

    // ========================================================
    // APPLICATION BANNER
    // ========================================================

    private static void showBanner() {
        clear();

        System.out.println(CYAN + BOLD);
        System.out.println("  ================================================================");
        System.out.println("                 IT HELPDESK TICKET MANAGEMENT SYSTEM");
        System.out.println("  ================================================================");
        System.out.println(RESET);

        System.out.println(
                DIM + "       CAMPUS TECHNOLOGY SUPPORT MANAGEMENT CONSOLE"
                        + RESET
        );

        System.out.println();
    }

    // ========================================================
    // DASHBOARD
    // ========================================================

    private static void showDashboard() {

        System.out.println(
                CYAN + BOLD
                        + "  -------------------- LIVE OPERATIONS DASHBOARD ----------------"
                        + RESET
        );

        System.out.printf(
                "  Total Tickets       : %-8d Open Tickets        : %-8d%n",
                REPOSITORY.size(),
                REPOSITORY.countByStatus(TicketStatus.OPEN)
        );

        System.out.printf(
                "  In Progress         : %-8d Resolved Tickets    : %-8d%n",
                REPOSITORY.countByStatus(TicketStatus.IN_PROGRESS),
                REPOSITORY.countByStatus(TicketStatus.RESOLVED)
        );

        System.out.printf(
                "  Closed Tickets      : %-8d Critical Priority   : %-8d%n",
                REPOSITORY.countByStatus(TicketStatus.CLOSED),
                REPOSITORY.countByPriority(Priority.CRITICAL)
        );

        System.out.println(
                CYAN + "  ----------------------------------------------------------------"
                        + RESET
        );

        System.out.println();
    }

    // ========================================================
    // MAIN MENU
    // ========================================================

    private static void showMenu() {

        System.out.println(BOLD + "  SYSTEM OPERATIONS" + RESET);

        System.out.println(
                "  1. Raise New Support Ticket       6. Update Ticket Status"
        );

        System.out.println(
                "  2. View Ticket Register           7. Change Ticket Priority"
        );

        System.out.println(
                "  3. Search Support Requests        8. Service Analytics"
        );

        System.out.println(
                "  4. View Ticket Details            9. View Support Team"
        );

        System.out.println(
                "  5. Assign Technician              0. Exit and Save"
        );

        System.out.println();
    }

    // ========================================================
    // CREATE TICKET
    // ========================================================

    private static void createTicket() {

        header("NEW SUPPORT TICKET REGISTRATION");

        String title = readRequired("Issue title");
        String requester = readRequired("Requester name");
        String description = readRequired("Issue description");

        String category = choose(
                "Select issue category",
                new String[]{
                        "NETWORK",
                        "HARDWARE",
                        "SOFTWARE",
                        "ACCOUNT ACCESS",
                        "EMAIL",
                        "OTHER"
                }
        );

        Priority priority = choosePriority();

        Ticket ticket = SERVICE.raiseTicket(
                title, description, requester, category, priority
        );

        success("Ticket registered successfully.");

        System.out.println(
                "  Ticket Reference : #" + ticket.getTicketId()
        );

        System.out.println(
                "  Current Status   : " + ticket.getStatus()
        );

        System.out.println(
                "  Priority         : " + ticket.getPriority()
        );
    }

    // ========================================================
    // VIEW ALL TICKETS
    // ========================================================

    private static void viewTickets() {

        header("CENTRAL TICKET REGISTER");

        List<Ticket> tickets = REPOSITORY.findAll();

        if (tickets.isEmpty()) {
            warning("No tickets are currently registered.");
            return;
        }

        printTable(tickets);

        System.out.println(
                DIM + "\n  Total records: " + tickets.size() + RESET
        );
    }

    // ========================================================
    // SEARCH TICKETS
    // ========================================================

    private static void searchTickets() {

        header("SUPPORT REQUEST SEARCH");

        String query = readRequired(
                "Enter ticket ID, subject, requester or category"
        );

        List<Ticket> results = REPOSITORY.search(query);

        if (results.isEmpty()) {
            warning("No matching tickets found.");
        } else {
            success(results.size() + " matching ticket(s) found.");
            printTable(results);
        }
    }

    // ========================================================
    // VIEW TICKET DETAILS AND ACTIVITY LOG
    // ========================================================

    private static void viewTicketDetails() {

        header("TICKET INSPECTION AND AUDIT HISTORY");

        Ticket ticket = getTicket();

        if (ticket == null) {
            return;
        }

        System.out.println(
                CYAN + "\n  TICKET #" + ticket.getTicketId() + RESET
        );

        detail("Subject", ticket.getTitle());
        detail("Requester", ticket.getRequester());
        detail("Category", ticket.getCategory());
        detail("Priority", ticket.getPriority().toString());
        detail("Status", ticket.getStatus().toString());
        detail("Technician", ticket.getTechnician());
        detail("Description", ticket.getDescription());

        detail(
                "Created",
                ticket.getCreatedAt().format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss")
                )
        );

        System.out.println(
                "\n" + BOLD + "  TICKET ACTIVITY HISTORY" + RESET
        );

        for (Activity activity : ticket.getActivityLog()) {
            System.out.println("  > " + activity);
        }
    }

    // ========================================================
    // ASSIGN TECHNICIAN
    // ========================================================

    private static void assignTechnician() {

        header("TECHNICIAN ALLOCATION");

        Ticket ticket = getTicket();

        if (ticket == null) {
            return;
        }

        System.out.println("\n  AVAILABLE TECHNICIANS");

        for (int i = 0; i < TECHNICIANS.size(); i++) {
            System.out.println(
                    "  " + (i + 1) + ". "
                            + TECHNICIANS.get(i).getProfileSummary()
            );
        }

        int selection = readInt(
                "Select technician",
                1,
                TECHNICIANS.size()
        );

        Technician selected = TECHNICIANS.get(selection - 1);

        SERVICE.assignTechnician(
                ticket.getTicketId(),
                selected.getName()
        );

        selected.incrementWorkload();

        success(
                "Ticket #" + ticket.getTicketId()
                        + " assigned to " + selected.getName()
        );
    }

    // ========================================================
    // UPDATE TICKET STATUS
    // ========================================================

    private static void updateStatus() {

        header("TICKET LIFECYCLE MANAGEMENT");

        Ticket ticket = getTicket();

        if (ticket == null) {
            return;
        }

        TicketStatus[] statuses = TicketStatus.values();

        for (int i = 0; i < statuses.length; i++) {
            System.out.println(
                    "  " + (i + 1) + ". " + statuses[i]
            );
        }

        int selection = readInt(
                "Select new status",
                1,
                statuses.length
        );

        TicketStatus newStatus = statuses[selection - 1];

        SERVICE.updateStatus(ticket.getTicketId(), newStatus);

        success("Ticket status updated to " + newStatus);
    }

    // ========================================================
    // UPDATE PRIORITY
    // ========================================================

    private static void updatePriority() {

        header("PRIORITY MANAGEMENT");

        Ticket ticket = getTicket();

        if (ticket == null) {
            return;
        }

        Priority newPriority = choosePriority();

        SERVICE.updatePriority(
                ticket.getTicketId(),
                newPriority
        );

        success("Ticket priority updated to " + newPriority);
    }

    // ========================================================
    // SERVICE ANALYTICS
    // ========================================================

    private static void showAnalytics() {

        header("SERVICE PERFORMANCE ANALYTICS");

        int total = REPOSITORY.size();

        if (total == 0) {
            warning("No ticket data is available.");
            return;
        }

        System.out.println(BOLD + "\n  STATUS DISTRIBUTION" + RESET);

        for (TicketStatus status : TicketStatus.values()) {
            printBar(
                    status.toString(),
                    REPOSITORY.countByStatus(status),
                    total
            );
        }

        System.out.println(BOLD + "\n  PRIORITY DISTRIBUTION" + RESET);

        for (Priority priority : Priority.values()) {
            printBar(
                    priority.toString(),
                    REPOSITORY.countByPriority(priority),
                    total
            );
        }

        long completed =
                REPOSITORY.countByStatus(TicketStatus.RESOLVED)
                        + REPOSITORY.countByStatus(TicketStatus.CLOSED);

        double resolutionRate = completed * 100.0 / total;

        System.out.printf(
                "%n  Resolution Completion Rate : %.2f%%%n",
                resolutionRate
        );

        System.out.println(
                "  Total Registered Tickets   : " + total
        );
    }

    // ========================================================
    // VIEW SUPPORT TEAM - POLYMORPHISM
    // ========================================================

    private static void showSupportTeam() {

        header("SUPPORT TEAM DIRECTORY");

        List<User> users = new ArrayList<>();

        users.add(new Student(
                201, "Aarav Sharma", "aarav@college.edu",
                "Computer Science", "2"
        ));

        users.addAll(TECHNICIANS);

        System.out.println(
                "  " + BOLD + "ROLE        | USER PROFILE" + RESET
        );

        System.out.println(
                "  ---------------------------------------------------------------"
        );

        for (User user : users) {
            System.out.println(
                    "  " + user.getRole()
                            + " | " + user.getProfileSummary()
            );
        }

        System.out.println(
                "\n  Polymorphism: The same User reference invokes "
                        + "different subclass implementations."
        );
    }

    // ========================================================
    // BAR CHART
    // ========================================================

    private static void printBar(
            String label, long count, int total) {

        int blocks = (int) Math.round(
                count * 25.0 / Math.max(total, 1)
        );

        String bar = "#".repeat(Math.max(0, blocks));

        System.out.printf(
                "  %-18s %3d  %-25s%n",
                label,
                count,
                bar
        );
    }

    // ========================================================
    // TABLE DISPLAY
    // ========================================================

    private static void printTable(List<Ticket> tickets) {

        System.out.println();

        System.out.printf(
                "  %-8s %-29s %-17s %-15s %-10s %-12s%n",
                "ID",
                "SUBJECT",
                "REQUESTER",
                "CATEGORY",
                "PRIORITY",
                "STATUS"
        );

        System.out.println(
                "  " + "-".repeat(100)
        );

        for (Ticket ticket : tickets) {

            System.out.printf(
                    "  %-8s %-29s %-17s %-15s %-10s %-12s%n",
                    "#" + ticket.getTicketId(),
                    cut(ticket.getTitle(), 29),
                    cut(ticket.getRequester(), 17),
                    cut(ticket.getCategory(), 15),
                    ticket.getPriority(),
                    ticket.getStatus()
            );
        }
    }

    // ========================================================
    // COMMON INPUT AND DISPLAY METHODS
    // ========================================================

    private static Ticket getTicket() {

        int id = readInt(
                "Enter ticket ID",
                1,
                Integer.MAX_VALUE
        );

        Ticket ticket = REPOSITORY.findById(id);

        if (ticket == null) {
            warning("Ticket #" + id + " was not found.");
        }

        return ticket;
    }

    private static Priority choosePriority() {

        System.out.println("\n  1. LOW");
        System.out.println("  2. MEDIUM");
        System.out.println("  3. HIGH");
        System.out.println("  4. CRITICAL");

        int choice = readInt("Select priority", 1, 4);

        return Priority.values()[choice - 1];
    }

    private static String choose(
            String prompt, String[] options) {

        System.out.println("\n  " + prompt);

        for (int i = 0; i < options.length; i++) {
            System.out.println(
                    "  " + (i + 1) + ". " + options[i]
            );
        }

        int choice = readInt(
                "Select option",
                1,
                options.length
        );

        return options[choice - 1];
    }

    private static String readRequired(String prompt) {

        while (true) {

            System.out.print("  " + prompt + " : ");

            String value = SC.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            warning("This field cannot be empty.");
        }
    }

    private static int readInt(
            String prompt, int min, int max) {

        while (true) {

            System.out.print("  " + prompt + " : ");

            String input = SC.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value >= min && value <= max) {
                    return value;
                }

            } catch (NumberFormatException ignored) {
                // Invalid input is handled below.
            }

            warning(
                    "Please enter a number between "
                            + min + " and " + max + "."
            );
        }
    }

    private static void detail(String key, String value) {
        System.out.printf(
                "  %-16s : %s%n",
                key,
                value
        );
    }

    private static String cut(String value, int maxLength) {

        if (value == null) {
            return "";
        }

        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }

    private static void header(String title) {

        System.out.println(
                "\n" + CYAN + BOLD
                        + "  === " + title + " ==="
                        + RESET
        );
    }

    private static void success(String message) {
        System.out.println(
                GREEN + "  SUCCESS: " + message + RESET
        );
    }

    private static void warning(String message) {
        System.out.println(
                YELLOW + "  WARNING: " + message + RESET
        );
    }

    private static void clear() {
        System.out.print("\u001B[2J\u001B[H");
    }

    private static void pause() {

        System.out.print(
                "\n  Press ENTER to continue..."
        );

        SC.nextLine();

        showBanner();
    }
}
