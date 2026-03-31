package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import entities.users.User;
import java.util.List;
import java.util.stream.Collectors;

public final class ViewAssignedTickets implements Command {
    private static final int FOUR = 4;
    private static final int THREE = 3;
    private static final int TWO = 2;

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

        Database.getInstance().updateTicketPriorities(timestamp);

        User user = Database.getInstance().getUser(username);
        if (user == null) {
            outputNode.put("error", "The user " + username + " does not exist.");
            outputs.add(outputNode);
            return;
        }

        if (!"DEVELOPER".equals(user.getRole())) {
            outputNode.put("error",
                    "The user does not have permission to execute this command: "
                            + "required role DEVELOPER; user role " + user.getRole() + ".");
            outputs.add(outputNode);
            return;
        }

        List<Ticket> allTickets = Database.getInstance().getTickets();
        List<Ticket> assignedTickets = allTickets.stream()
                .filter(t -> username.equals(t.getAssignedTo()))
                .collect(Collectors.toList());

        assignedTickets.sort((t1, t2) -> {
            int p1 = getPriorityValue(t1.getBusinessPriority());
            int p2 = getPriorityValue(t2.getBusinessPriority());

            if (p1 != p2) {
                return p2 - p1;
            }

            int dateCompare = t1.getCreatedAt().compareTo(t2.getCreatedAt());
            if (dateCompare != 0) {
                return dateCompare;
            }

            return Integer.compare(t1.getId(), t2.getId());
        });

        ArrayNode ticketsArray = mapper.createArrayNode();

        for (Ticket t : assignedTickets) {
            ObjectNode tNode = mapper.createObjectNode();

            tNode.put("id", t.getId());
            tNode.put("type", t.getType());
            tNode.put("title", t.getTitle());
            tNode.put("businessPriority", t.getBusinessPriority());
            tNode.put("status", t.getStatus());
            tNode.put("createdAt", t.getCreatedAt());
            tNode.put("assignedAt", t.getAssignedAt());
            tNode.put("reportedBy", t.getReportedBy());

            tNode.set("comments", mapper.valueToTree(t.getComments()));

            ticketsArray.add(tNode);
        }

        outputNode.set("assignedTickets", ticketsArray);
        outputs.add(outputNode);
    }

    /**
     * transformam prioritatea in valoare ca sa le putem sorta, skema romaneasca
     */
    private int getPriorityValue(final String priority) {
        if (priority == null) {
            return 0;
        }
        switch (priority) {
            case "CRITICAL": return FOUR;
            case "HIGH": return THREE;
            case "MEDIUM": return TWO;
            case "LOW": return 1;
            default: return 0;
        }
    }
}
