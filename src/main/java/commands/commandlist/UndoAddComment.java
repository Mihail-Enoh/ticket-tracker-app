package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import entities.users.User;

import java.util.List;

public final class UndoAddComment implements Command {

    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode outputNode = mapper.createObjectNode();

        String command = input.get("command").asText();
        String username = input.get("username").asText();
        String timestamp = input.get("timestamp").asText();

        int ticketId = input.has("ticketID") ? input.get("ticketID").asInt()
                : (input.has("ticketId") ? input.get("ticketId").asInt() : -1);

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

        if (ticket.getReportedBy() == null || ticket.getReportedBy().isEmpty()) {
            outputNode.put("error", "Comments are not allowed on anonymous tickets.");
            outputs.add(outputNode);
            return;
        }

        List<ObjectNode> comments = ticket.getComments();
        boolean found = false;

        for (int i = comments.size() - 1; i >= 0; i--) {
            ObjectNode comment = comments.get(i);
            if (comment.has("author") && comment.get("author").asText().equals(username)) {
                comments.remove(i);
                found = true;
                break;
            }
        }
    }
}
