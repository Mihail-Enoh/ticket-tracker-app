package engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.User;
import entities.users.Developer;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Database {
    private static final int DUE_CNT = 2;
    private static final int INC_CNT = 3;

    private static Database instance;
    private final Map<String, User> users = new HashMap<>();
    private final List<Ticket> tickets = new ArrayList<>();
    private final List<Milestone> milestones = new ArrayList<>();
    private int ticketIdCounter = 0;

    private Database() {
    }

    /**
     * returneaza instanta unica a bazei de date
     * @return instanta clasei database
     */
    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    /**
     * incarca o lista de utilizatori in baza de date
     * @param userList lista de utilizatori care trebuie incarcata
     */
    public void loadUsers(final List<User> userList) {
        this.users.clear();
        for (User user : userList) {
            this.users.put(user.getUsername(), user);
        }
    }

    /**
     * cauta un utilizator pe baza numelui
     * @param username numele de utilizator cautat
     * @return user sau null
     */
    public User getUser(final String username) {
        return users.get(username);
    }

    /**
     * adauga un tichet in baza de date
     * @param ticket tichetul care trebuie adaugat
     */
    public void addTicket(final Ticket ticket) {
        this.tickets.add(ticket);
    }

    /**
     * genereaza si returneaza urmatorul id disponibil pentru un tichet
     * @return id-ul urmator unic
     */
    public int getNextTicketId() {
        return ticketIdCounter++;
    }

    /**
     * returneaza toate tichetele din baza de date
     * @return o copie a listei de tichete
     */
    public List<Ticket> getTickets() {
        return new ArrayList<>(tickets);
    }

    /**
     * cauta un tichet dupa id
     * @param id id-ul tichetului cautat
     * @return ticket sau null daca nu este gasit
     */
    public Ticket getTicketById(final int id) {
        for (Ticket t : tickets) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    /**
     * adauga un milestone in baza de date
     * @param m milestone-ul care trebuie adaugat
     */
    public void addMilestone(final Milestone m) {
        this.milestones.add(m);
    }

    /**
     * returneaza toate milestone-urile din baza de date
     * @return o copie a listei de milestone-uri
     */
    public List<Milestone> getMilestones() {
        return new ArrayList<>(milestones);
    }

    /**
     * gaseste numele milestone-ului asociat cu acel id
     * @param ticketId id-ul tichetului
     * @return numele milestone-ului sau null
     */
    public String getMilestoneNameForTicketId(final int ticketId) {
        for (Milestone m : milestones) {
            if (m.getTickets().contains(ticketId)) {
                return m.getName();
            }
        }
        return null;
    }

    /**
     * cauta un milestone dupa numele acestuia
     * @param name numele milestone-ului
     * @return milestone sau null
     */
    public Milestone getMilestone(final String name) {
        for (Milestone m : milestones) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        return null;
    }

    /**
     * reseteaza baza de date la starea initiala
     * sterge toti utilizatorii, tichetele si milestone-urile si reseteaza contorul de id-uri
     */
    public void reset() {
        this.users.clear();
        this.tickets.clear();
        this.milestones.clear();
        this.ticketIdCounter = 0;
    }

    /**
     * actualizeaza prioritatea tichetelor
     * @param currentTimestamp data curenta
     */
    public void updateTicketPriorities(final String currentTimestamp) {
        ObjectMapper mapper = new ObjectMapper();
        LocalDate now = LocalDate.parse(currentTimestamp);

        for (Ticket t : tickets) {
            boolean isActive = !"CLOSED".equals(t.getStatus()) && !"RESOLVED".equals(t.getStatus());
            if (isActive && t.getInitialBusinessPriority() != null) {
                t.setBusinessPriority(t.getInitialBusinessPriority());
            }
        }

        for (Milestone m : milestones) {
            boolean isCurrentlyBlocked = checkMilestoneBlocked(m);
            LocalDate due = LocalDate.parse(m.getDueDate());

            handleUnblocking(m, isCurrentlyBlocked, now, due, currentTimestamp);
            m.setWasBlocked(isCurrentlyBlocked);

            if (isCurrentlyBlocked) {
                continue;
            }

            long daysUntilDue = ChronoUnit.DAYS.between(now, due) + 1;
            boolean isUrgent = (daysUntilDue <= DUE_CNT) || (now.isAfter(due));

            handleDeadlineNotification(m, daysUntilDue);

            LocalDate calcStart = (m.getUnblockedAt() != null)
                    ? LocalDate.parse(m.getUnblockedAt()) : LocalDate.parse(m.getCreatedAt());
            long activeDays = ChronoUnit.DAYS.between(calcStart, now);
            int increases = (int) (activeDays / INC_CNT);

            updateTicketsInMilestone(m, isUrgent, increases, mapper, currentTimestamp);
        }
    }

    private boolean checkMilestoneBlocked(final Milestone m) {
        for (Milestone other : milestones) {
            if (other.getName().equals(m.getName())) {
                continue;
            }
            if (other.getBlockingFor() != null
                    && other.getBlockingFor().contains(m.getName())) {
                boolean otherIsActive = false;
                for (Integer tid : other.getTickets()) {
                    Ticket t = getTicketById(tid);
                    if (t != null && !"CLOSED".equals(t.getStatus())) {
                        otherIsActive = true;
                        break;
                    }
                }
                if (otherIsActive) {
                    return true;
                }
            }
        }
        return false;
    }

    private void handleUnblocking(final Milestone m, final boolean isBlocked,
                                  final LocalDate now, final LocalDate due,
                                  final String timestamp) {
        if (m.wasBlocked() && !isBlocked) {
            m.setUnblockedAt(timestamp);
            if (now.isAfter(due) && m.getAssignedDevs() != null) {
                for (String devName : m.getAssignedDevs()) {
                    User u = getUser(devName);
                    if (u != null) {
                        u.addNotification("Milestone " + m.getName()
                                + " was unblocked after due date. "
                                + "All active tickets are now CRITICAL.");
                    }
                }
            }
        }
    }

    private void handleDeadlineNotification(final Milestone m, final long daysUntilDue) {
        if (!m.isNotifiedDeadline() && daysUntilDue == DUE_CNT) {
            if (m.getAssignedDevs() != null) {
                for (String devName : m.getAssignedDevs()) {
                    User dev = getUser(devName);
                    if (dev != null) {
                        dev.addNotification("Milestone " + m.getName()
                                + " is due tomorrow. All unresolved tickets are now CRITICAL.");
                    }
                }
            }
            m.setNotifiedDeadline(true);
        }
    }

    private void updateTicketsInMilestone(final Milestone m, final boolean isUrgent,
                                          final int increases, final ObjectMapper mapper,
                                          final String timestamp) {
        for (Integer tid : m.getTickets()) {
            Ticket t = getTicketById(tid);
            if (t == null || "CLOSED".equals(t.getStatus())) {
                continue;
            }

            if (isUrgent) {
                t.setBusinessPriority("CRITICAL");
            } else {
                String p = t.getInitialBusinessPriority();
                for (int i = 0; i < increases; i++) {
                    p = promotePriority(p);
                }
                t.setBusinessPriority(p);
            }

            checkDeveloperSeniority(t, mapper, timestamp);
        }
    }

    private void checkDeveloperSeniority(final Ticket t, final ObjectMapper mapper,
                                         final String timestamp) {
        if (t.getAssignedTo() != null && !t.getAssignedTo().isEmpty()) {
            User u = getUser(t.getAssignedTo());
            if (u != null && "DEVELOPER".equals(u.getRole())) {
                Developer dev = (Developer) u;
                if (!checkSeniority(dev.getSeniority(), t.getBusinessPriority())) {
                    String devName = t.getAssignedTo();
                    t.setAssignedTo("");
                    t.setAssignedAt("");
                    t.setStatus("OPEN");

                    ObjectNode removeLog = mapper.createObjectNode();
                    removeLog.put("from", devName);
                    removeLog.put("timestamp", timestamp);
                    removeLog.put("action", "REMOVED_FROM_DEV");
                    removeLog.put("by", "system");
                    t.addHistoryLog(removeLog);
                }
            }
        }
    }

    private String promotePriority(final String p) {
        if ("LOW".equals(p)) {
            return "MEDIUM";
        }
        if ("MEDIUM".equals(p)) {
            return "HIGH";
        }
        return "CRITICAL";
    }

    private boolean checkSeniority(final String seniority, final String priority) {
        if ("SENIOR".equals(seniority)) {
            return true;
        }
        if ("MID".equals(seniority)) {
            return !"CRITICAL".equals(priority);
        }
        if ("JUNIOR".equals(seniority)) {
            return "LOW".equals(priority) || "MEDIUM".equals(priority);
        }
        return false;
    }
}
