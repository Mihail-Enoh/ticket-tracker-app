package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import entities.users.User;
import java.util.List;

public final class UndoChangeStatus implements Command {

    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode outputNode = mapper.createObjectNode();

        String command = input.get("command").asText();
        String username = input.get("username").asText();
        int ticketId = input.has("ticketID") ? input.get("ticketID").asInt()
                : (input.has("ticketId") ? input.get("ticketId").asInt() : -1);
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

        Ticket ticket = Database.getInstance().getTicketById(ticketId);
        if (ticket == null) {
            return;
        }

        if (!username.equals(ticket.getAssignedTo())) {
            outputNode.put("error",
                    "Ticket " + ticketId + " is not assigned to developer " + username + ".");
            outputs.add(outputNode);
            return;
        }

        String currentStatus = ticket.getStatus();
        String oldStatus = ticket.getStatus();
        String newStatus = null;
        switch (currentStatus) {
            case "CLOSED":
                newStatus = "RESOLVED";
                ticket.setStatus("RESOLVED");
                break;
            case "RESOLVED":
                newStatus = "IN_PROGRESS";
                ticket.setStatus("IN_PROGRESS");
                ticket.setSolvedAt("");
                break;
            case "IN_PROGRESS":
                break;
            default:
                break;
        }

        if (newStatus != null) {
            ObjectNode log = mapper.createObjectNode();
            log.put("from", oldStatus);
            log.put("to", newStatus);
            log.put("by", username);
            log.put("timestamp", timestamp);
            log.put("action", "STATUS_CHANGED");
            ticket.addHistoryLog(log);
        }
    }
}
