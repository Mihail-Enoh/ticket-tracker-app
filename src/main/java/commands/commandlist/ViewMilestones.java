package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.User;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ViewMilestones implements Command {
    private static final double ONE_HUNDRED = 100.0;
    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode outputNode = mapper.createObjectNode();
        String command = input.get("command").asText();
        String username = input.get("username").asText();
        String timestamp = input.get("timestamp").asText();
        outputNode.put("command", command);
        outputNode.put("username", username);
        outputNode.put("timestamp", timestamp);
        User user = Database.getInstance().getUser(username);
        if (user == null) {
            outputNode.put("error", "The user " + username + " does not exist.");
            outputs.add(outputNode);
            return;
        }
        List<Milestone> allMilestones = Database.getInstance().getMilestones();
        List<Milestone> filteredMilestones = new ArrayList<>();
        String role = user.getRole();
        for (Milestone m : allMilestones) {
            if ("MANAGER".equals(role)) {
                if (m.getCreatedBy().equals(username)) {
                    filteredMilestones.add(m);
                }
            } else if ("DEVELOPER".equals(role)) {
                if (m.getAssignedDevs() != null && m.getAssignedDevs().contains(username)) {
                    filteredMilestones.add(m);
                }
            }
        }
        filteredMilestones.sort(Comparator.comparing(Milestone::getDueDate)
                .thenComparing(Milestone::getName));
        ArrayNode milestonesArray = mapper.createArrayNode();
        LocalDate currentDay = LocalDate.parse(timestamp);
        for (Milestone m : filteredMilestones) {
            ObjectNode mNode = mapper.createObjectNode();
            mNode.put("name", m.getName());
            mNode.set("blockingFor", mapper.valueToTree(m.getBlockingFor()));
            mNode.put("dueDate", m.getDueDate());
            mNode.put("createdAt", m.getCreatedAt());
            mNode.set("tickets", mapper.valueToTree(m.getTickets()));
            mNode.set("assignedDevs", mapper.valueToTree(m.getAssignedDevs()));
            mNode.put("createdBy", m.getCreatedBy());
            List<Integer> openTicketIds = new ArrayList<>();
            List<Integer> closedTicketIds = new ArrayList<>();
            int totalTickets = m.getTickets().size();
            LocalDate lastClosedDate = null;
            for (Integer tid : m.getTickets()) {
                Ticket t = Database.getInstance().getTicketById(tid);
                if (t != null) {
                    if ("CLOSED".equals(t.getStatus())) {
                        closedTicketIds.add(tid);
                        if (t.getClosedAt() != null && !t.getClosedAt().isEmpty()) {
                            LocalDate closedAt = LocalDate.parse(t.getClosedAt());
                            if (lastClosedDate == null || closedAt.isAfter(lastClosedDate)) {
                                lastClosedDate = closedAt;
                            }
                        }
                    } else {
                        openTicketIds.add(tid);
                    }
                }
            }
            String status = (openTicketIds.isEmpty() && totalTickets > 0) ? "COMPLETED" : "ACTIVE";
            mNode.put("status", status);
            boolean isBlocked = false;
            for (Milestone other : allMilestones) {
                if (!other.getName().equals(m.getName())) {
                    if (other.getBlockingFor() != null
                            && other.getBlockingFor().contains(m.getName())) {
                        boolean otherIsActive = false;
                        for (Integer tid : other.getTickets()) {
                            Ticket t = Database.getInstance().getTicketById(tid);
                            if (t != null && !"CLOSED".equals(t.getStatus())) {
                                otherIsActive = true;
                                break;
                            }
                        }
                        if (otherIsActive) {
                            isBlocked = true;
                            break;
                        }
                    }
                }
            }
            mNode.put("isBlocked", isBlocked);
            LocalDate dueDate = LocalDate.parse(m.getDueDate());
            LocalDate calculationReferenceDate;
            if ("COMPLETED".equals(status)) {
                calculationReferenceDate = (lastClosedDate != null) ? lastClosedDate : currentDay;
            } else {
                calculationReferenceDate = currentDay;
            }
            long daysUntil = 0;
            long overdueBy = 0;
            if (!calculationReferenceDate.isAfter(dueDate)) {
                daysUntil = ChronoUnit.DAYS.between(calculationReferenceDate, dueDate) + 1;
            } else {
                overdueBy = ChronoUnit.DAYS.between(dueDate, calculationReferenceDate) + 1;
            }
            mNode.put("daysUntilDue", daysUntil);
            mNode.put("overdueBy", overdueBy);
            mNode.set("openTickets", mapper.valueToTree(openTicketIds));
            mNode.set("closedTickets", mapper.valueToTree(closedTicketIds));
            double percentage = 0.00;
            if (totalTickets > 0) {
                double ratio = (double) closedTicketIds.size() / totalTickets;
                percentage = Math.round(ratio * ONE_HUNDRED) / ONE_HUNDRED;
            }
            mNode.put("completionPercentage", percentage);
            ArrayNode repartitionArray = mapper.createArrayNode();
            List<ObjectNode> devRepList = new ArrayList<>();
            if (m.getAssignedDevs() != null) {
                for (String devName : m.getAssignedDevs()) {
                    ObjectNode devNode = mapper.createObjectNode();
                    devNode.put("developer", devName);
                    List<Integer> assignedToDevIds = new ArrayList<>();
                    for (Integer tid : m.getTickets()) {
                        Ticket t = Database.getInstance().getTicketById(tid);
                        if (t != null && devName.equals(t.getAssignedTo())) {
                            assignedToDevIds.add(tid);
                        }
                    }
                    devNode.set("assignedTickets", mapper.valueToTree(assignedToDevIds));
                    devRepList.add(devNode);
                }
            }
            devRepList.sort((a, b) -> {
                int sizeA = a.get("assignedTickets").size();
                int sizeB = b.get("assignedTickets").size();
                if (sizeA != sizeB) {
                    return sizeA - sizeB;
                }
                return a.get("developer").asText().compareTo(b.get("developer").asText());
            });
            repartitionArray.addAll(devRepList);
            mNode.set("repartition", repartitionArray);
            milestonesArray.add(mNode);
        }
        outputNode.set("milestones", milestonesArray);
        outputs.add(outputNode);
    }
}
