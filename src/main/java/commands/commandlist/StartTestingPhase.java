package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import engine.WorkflowManager;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.User;
import java.util.List;

public final class StartTestingPhase implements Command {
    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();

        String command = input.get("command").asText();
        String username = input.get("username").asText();
        String timestamp = input.get("timestamp").asText();

        Database.getInstance().updateTicketPriorities(timestamp);

        User user = Database.getInstance().getUser(username);
        if (user == null || !"MANAGER".equals(user.getRole())) {
            return;
        }

        boolean hasActiveMilestones = false;
        for (Milestone m : Database.getInstance().getMilestones()) {
            boolean milestoneIsActive = false;
            for (Integer tid : m.getTickets()) {
                Ticket t = Database.getInstance().getTicketById(tid);
                if (t != null && !"CLOSED".equals(t.getStatus())) {
                    milestoneIsActive = true;
                    break;
                }
            }
            if (milestoneIsActive) {
                hasActiveMilestones = true;
                break;
            }
        }

        if (hasActiveMilestones) {
            ObjectNode errorNode = mapper.createObjectNode();
            errorNode.put("command", command);
            errorNode.put("username", username);
            errorNode.put("timestamp", timestamp);
            errorNode.put("error", "Cannot start a new testing phase.");
            outputs.add(errorNode);
            return;
        }

        WorkflowManager.getInstance().startNewTestingPhase(timestamp);
    }
}
