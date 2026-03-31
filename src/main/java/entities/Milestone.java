package entities;

import java.util.ArrayList;
import java.util.List;

public final class Milestone {
    private String name;
    private String dueDate;
    private List<String> blockingFor = new ArrayList<>();
    private List<Integer> tickets = new ArrayList<>();
    private List<String> assignedDevs = new ArrayList<>();
    private String createdBy;
    private String createdAt;
    private String completionDate = null;
    private String unblockedAt = null;
    private boolean notifiedDeadline = false;
    private boolean wasBlocked = false;

    /** @return numele milestone-ului */
    public String getName() {
        return name;
    }

    /** @return data limita */
    public String getDueDate() {
        return dueDate;
    }

    /** @return lista de milestone-uri pe care le blocheaza acesta */
    public List<String> getBlockingFor() {
        return blockingFor;
    }

    /** @return lista de ID-uri ale tichetelor */
    public List<Integer> getTickets() {
        return tickets;
    }

    /** @return lista de developeri asignati */
    public List<String> getAssignedDevs() {
        return assignedDevs;
    }

    /** @return utilizatorul care a creat milestone-ul */
    public String getCreatedBy() {
        return createdBy;
    }

    /** @return data crearii */
    public String getCreatedAt() {
        return createdAt;
    }

    /** @return data finalizarii */
    public String getCompletionDate() {
        return completionDate;
    }

    /** @return data deblocarii */
    public String getUnblockedAt() {
        return unblockedAt;
    }

    /** @param name numele milestone-ului */
    public void setName(final String name) {
        this.name = name;
    }

    /** @param dueDate data limita */
    public void setDueDate(final String dueDate) {
        this.dueDate = dueDate;
    }

    /** @param blockingFor lista de milestone-uri blocate */
    public void setBlockingFor(final List<String> blockingFor) {
        this.blockingFor = blockingFor;
    }

    /** @param tickets lista de tichete */
    public void setTickets(final List<Integer> tickets) {
        this.tickets = tickets;
    }

    /** @param assignedDevs lista de developeri */
    public void setAssignedDevs(final List<String> assignedDevs) {
        this.assignedDevs = assignedDevs;
    }

    /** @param createdBy creatorul milestone-ului */
    public void setCreatedBy(final String createdBy) {
        this.createdBy = createdBy;
    }

    /** @param createdAt data crearii */
    public void setCreatedAt(final String createdAt) {
        this.createdAt = createdAt;
    }

    /** @param completionDate data finalizarii */
    public void setCompletionDate(final String completionDate) {
        this.completionDate = completionDate;
    }

    /** @param unblockedAt data deblocarii */
    public void setUnblockedAt(final String unblockedAt) {
        this.unblockedAt = unblockedAt;
    }

    /** @return true daca notificarea de deadline a fost trimisa */
    public boolean isNotifiedDeadline() {
        return notifiedDeadline;
    }

    /** @param notifiedDeadline statusul notificarii de deadline */
    public void setNotifiedDeadline(final boolean notifiedDeadline) {
        this.notifiedDeadline = notifiedDeadline;
    }

    /** @return true daca a fost blocat in trecut */
    public boolean wasBlocked() {
        return wasBlocked;
    }

    /** @param wasBlocked statusul de blocare */
    public void setWasBlocked(final boolean wasBlocked) {
        this.wasBlocked = wasBlocked;
    }
}
