package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import entities.users.User;

import java.util.List;

public final class AddComment implements Command {

    private static final int MIN_COM_LEN = 10;

    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode outputNode = mapper.createObjectNode();

        String command = input.get("command").asText();
        String username = input.get("username").asText();
        String timestamp = input.get("timestamp").asText();

        int ticketId = -1;
        if (input.has("ticketID")) {
            ticketId = input.get("ticketID").asInt();
        }

        String content = input.has("comment") ? input.get("comment").asText() : "";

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

        String role = user.getRole();
        if ("REPORTER".equals(role) && "CLOSED".equals(ticket.getStatus())) {
            outputNode.put("error", "Reporters cannot comment on CLOSED tickets.");
            outputs.add(outputNode);
            return;
        }

        if (content.length() < MIN_COM_LEN) {
            outputNode.put("error", "Comment must be at least 10 characters long.");
            outputs.add(outputNode);
            return;
        }

        if ("DEVELOPER".equals(role) && !username.equals(ticket.getAssignedTo())) {
            String errorMsg = "Ticket " + ticketId + " is not assigned to the developer "
                    + username + ".";
            outputNode.put("error", errorMsg);
            outputs.add(outputNode);
            return;
        }

        if ("REPORTER".equals(role) && !username.equals(ticket.getReportedBy())) {
            String errorMsg = "Reporter " + username + " cannot comment on ticket "
                    + ticketId + ".";
            outputNode.put("error", errorMsg);
            outputs.add(outputNode);
            return;
        }

        ObjectNode newComment = mapper.createObjectNode();
        newComment.put("author", username);
        newComment.put("content", content);
        newComment.put("createdAt", timestamp);

        ticket.getComments().add(newComment);
    }
}
