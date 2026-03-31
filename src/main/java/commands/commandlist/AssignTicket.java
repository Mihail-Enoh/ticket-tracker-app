package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.Developer;
import entities.users.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comanda pentru asignarea unui tichet catre un developer.
 */
public final class AssignTicket implements Command {

    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode outputNode = mapper.createObjectNode();

        String command = input.get("command").asText();
        String username = input.get("username").asText();
        int ticketId = -1;
        if (input.has("ticketID")) {
            ticketId = input.get("ticketID").asInt();
        }
        String timestamp = input.get("timestamp").asText();

        Database.getInstance().updateTicketPriorities(timestamp);

        outputNode.put("command", command);
        outputNode.put("username", username);
        outputNode.put("timestamp", timestamp);

        User user = Database.getInstance().getUser(username);
        if (user == null) {
            outputNode.put("error", "The user " + username + " does not exist.");
            outputs.add(outputNode);
            return;
        }

        if (!"DEVELOPER".equals(user.getRole())) {
            String errorMsg = "The user does not have permission to execute this command: "
                    + "required role DEVELOPER; user role " + user.getRole() + ".";
            outputNode.put("error", errorMsg);
            outputs.add(outputNode);
            return;
        }
        Developer dev = (Developer) user;

        Ticket ticket = Database.getInstance().getTicketById(ticketId);
        Milestone milestone = null;
        for (Milestone m : Database.getInstance().getMilestones()) {
            if (m.getTickets().contains(ticketId)) {
                milestone = m;
                break;
            }
        }

        if (isMilestoneBlocked(milestone)) {
            String errorMsg = "Cannot assign ticket " + ticketId + " from blocked milestone "
                    + milestone.getName() + ".";
            outputNode.put("error", errorMsg);
            outputs.add(outputNode);
            return;
        }

        if (!"OPEN".equals(ticket.getStatus())) {
            outputNode.put("error", "Only OPEN tickets can be assigned.");
            outputs.add(outputNode);
            return;
        }

        if (!milestone.getAssignedDevs().contains(username)
                || milestone.getAssignedDevs() == null) {
            outputNode.put("error", "Developer " + username + " is not assigned to milestone "
                    + milestone.getName() + ".");
            outputs.add(outputNode);
            return;
        }

        if (!hasExpertise(dev.getExpertiseArea(), ticket.getExpertiseArea())) {
            List<String> requiredAreas = getSpecializationsForArea(ticket.getExpertiseArea());
            Collections.sort(requiredAreas);

            String errorMsg = "Developer " + username + " cannot assign ticket "
                    + ticketId + " due to expertise area. Required: "
                    + String.join(", ", requiredAreas) + "; Current: "
                    + dev.getExpertiseArea() + ".";
            outputNode.put("error", errorMsg);
            outputs.add(outputNode);
            return;
        }

        if (!hasSeniority(dev.getSeniority(), ticket.getBusinessPriority())) {
            List<String> requiredLevels = getSenioritiesForPriority(ticket.getBusinessPriority());
            Collections.sort(requiredLevels);

            String errorMsg = "Developer " + username + " cannot assign ticket "
                    + ticketId + " due to seniority level. Required: "
                    + String.join(", ", requiredLevels) + "; Current: "
                    + dev.getSeniority() + ".";
            outputNode.put("error", errorMsg);
            outputs.add(outputNode);
            return;
        }

        ticket.setStatus("IN_PROGRESS");
        ticket.setAssignedTo(username);
        ticket.setAssignedAt(timestamp);

        ObjectNode assignLog = mapper.createObjectNode();
        assignLog.put("by", username);
        assignLog.put("timestamp", timestamp);
        assignLog.put("action", "ASSIGNED");
        ticket.addHistoryLog(assignLog);

        ObjectNode statusLog = mapper.createObjectNode();
        statusLog.put("from", "OPEN");
        statusLog.put("to", "IN_PROGRESS");
        statusLog.put("by", username);
        statusLog.put("timestamp", timestamp);
        statusLog.put("action", "STATUS_CHANGED");
        ticket.addHistoryLog(statusLog);
    }

    private boolean isMilestoneBlocked(final Milestone m) {
        List<Milestone> all = Database.getInstance().getMilestones();
        for (Milestone other : all) {
            if (other.getName().equals(m.getName())) {
                continue;
            }
            if (other.getBlockingFor() != null && other.getBlockingFor().contains(m.getName())) {
                for (Integer tid : other.getTickets()) {
                    Ticket t = Database.getInstance().getTicketById(tid);
                    if (t != null && !"CLOSED".equals(t.getStatus())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean hasExpertise(final String devExpertise, final String ticketArea) {
        switch (devExpertise) {
            case "FRONTEND":
                return ticketArea.equals("FRONTEND") || ticketArea.equals("DESIGN");
            case "BACKEND":
                return ticketArea.equals("BACKEND") || ticketArea.equals("DB");
            case "DEVOPS":
                return ticketArea.equals("DEVOPS");
            case "DESIGN":
                return ticketArea.equals("DESIGN") || ticketArea.equals("FRONTEND");
            case "DB":
                return ticketArea.equals("DB");
            case "FULLSTACK":
                return true;
            default:
                return false;
        }
    }

    private List<String> getSpecializationsForArea(final String ticketArea) {
        List<String> specs = new ArrayList<>();
        specs.add("FULLSTACK");

        if (ticketArea.equals("FRONTEND")) {
            specs.add("FRONTEND");
            specs.add("DESIGN");
        } else if (ticketArea.equals("BACKEND")) {
            specs.add("BACKEND");
        } else if (ticketArea.equals("DEVOPS")) {
            specs.add("DEVOPS");
        } else if (ticketArea.equals("DESIGN")) {
            specs.add("DESIGN");
            specs.add("FRONTEND");
        } else if (ticketArea.equals("DB")) {
            specs.add("DB");
            specs.add("BACKEND");
        }

        return specs;
    }

    private boolean hasSeniority(final String seniority, final String priority) {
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

    private List<String> getSenioritiesForPriority(final String priority) {
        List<String> levels = new ArrayList<>();
        levels.add("SENIOR");

        if (!"CRITICAL".equals(priority)) {
            levels.add("MID");
        }
        if ("LOW".equals(priority) || "MEDIUM".equals(priority)) {
            levels.add("JUNIOR");
        }
        return levels;
    }
}
