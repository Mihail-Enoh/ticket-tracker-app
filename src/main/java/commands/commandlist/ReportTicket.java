package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import engine.WorkflowManager;
import entities.tickets.Ticket;
import entities.users.User;
import java.util.List;

public final class ReportTicket implements Command {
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

        if (!username.isEmpty()) {
            User user = Database.getInstance().getUser(username);
            if (user == null) {
                outputNode.put("error", "The user " + username + " does not exist.");
                outputs.add(outputNode);
                return;
            }
        }

        if (!WorkflowManager.getInstance().isTestingPhase(timestamp)) {
            outputNode.put("error", "Tickets can only be reported during testing phases.");
            outputs.add(outputNode);
            return;
        }

        JsonNode params = input.get("params");
        String type = params.get("type").asText();
        String reportedBy = params.has("reportedBy") ? params.get("reportedBy").asText() : "";

        if (reportedBy.isEmpty() && !type.equals("BUG")) {
            outputNode.put("error",
                    "Anonymous reports are only allowed for tickets of type BUG.");
            outputs.add(outputNode);
            return;
        }

        try {
            Ticket newTicket = mapper.treeToValue(params, Ticket.class);
            newTicket.setId(Database.getInstance().getNextTicketId());

            newTicket.setCreatedAt(timestamp);

            if (newTicket.getReportedBy() == null || newTicket.getReportedBy().isEmpty()) {
                newTicket.setBusinessPriority("LOW");
            }

            newTicket.setInitialBusinessPriority(newTicket.getBusinessPriority());

            Database.getInstance().addTicket(newTicket);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
