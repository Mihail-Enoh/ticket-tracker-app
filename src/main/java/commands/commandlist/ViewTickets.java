package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import entities.users.User;
import entities.Milestone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class ViewTickets implements Command {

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

        List<Ticket> allTickets = Database.getInstance().getTickets();
        List<Ticket> filteredTickets = new ArrayList<>();
        String role = user.getRole();

        switch (role) {
            case "MANAGER":
                filteredTickets.addAll(allTickets);
                break;
            case "REPORTER":
                filteredTickets = allTickets.stream()
                        .filter(t -> t.getReportedBy() != null
                                && t.getReportedBy().equals(username))
                        .collect(Collectors.toList());
                break;
            case "DEVELOPER":
                List<Milestone> milestones = Database.getInstance().getMilestones();
                if (milestones != null) {
                    for (Milestone m : milestones) {
                        if (m.getAssignedDevs() != null
                                && m.getAssignedDevs().contains(username)) {
                            List<Integer> ticketIds = m.getTickets();
                            if (ticketIds != null) {
                                for (Integer tid : ticketIds) {
                                    Ticket t = Database.getInstance().getTicketById(tid);
                                    if (t != null && "OPEN".equals(t.getStatus())) {
                                        if (!filteredTickets.contains(t)) {
                                            filteredTickets.add(t);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            default:
                break;
        }

        filteredTickets.sort(Comparator.comparing(Ticket::getCreatedAt)
                .thenComparingInt(Ticket::getId));

        ArrayNode ticketsArray = mapper.createArrayNode();

        for (Ticket t : filteredTickets) {
            ObjectNode tNode = mapper.createObjectNode();

            tNode.put("id", t.getId());
            tNode.put("type", t.getType());
            tNode.put("title", t.getTitle());
            tNode.put("businessPriority", t.getBusinessPriority());
            tNode.put("status", t.getStatus());
            tNode.put("createdAt", t.getCreatedAt());
            tNode.put("assignedAt", t.getAssignedAt());
            tNode.put("solvedAt", t.getSolvedAt());
            tNode.put("assignedTo", t.getAssignedTo());
            tNode.put("reportedBy", t.getReportedBy());
            tNode.set("comments", mapper.valueToTree(t.getComments()));
            ticketsArray.add(tNode);
        }

        outputNode.set("tickets", ticketsArray);
        outputs.add(outputNode);
    }
}
