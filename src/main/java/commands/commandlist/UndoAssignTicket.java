package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import entities.users.User;
import java.util.List;

public final class UndoAssignTicket implements Command {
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

        if (!"IN_PROGRESS".equals(ticket.getStatus())) {
            outputNode.put("error", "Only IN_PROGRESS tickets can be unassigned.");
            outputs.add(outputNode);
            return;
        }

        if (!username.equals(ticket.getAssignedTo())) {
            return;
        }

        ObjectNode deassignLog = mapper.createObjectNode();
        deassignLog.put("by", username);
        deassignLog.put("timestamp", timestamp);
        deassignLog.put("action", "DE-ASSIGNED");
        ticket.addHistoryLog(deassignLog);

        ticket.setStatus("OPEN");
        ticket.setAssignedTo("");
        ticket.setAssignedAt("");
    }
}
