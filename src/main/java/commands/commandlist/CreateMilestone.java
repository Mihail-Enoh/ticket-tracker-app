package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.User;

import java.util.List;

public final class CreateMilestone implements Command {

    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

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

        if (!"MANAGER".equals(user.getRole())) {
            outputNode.put("error",
                    "The user does not have permission to execute this command:"
                            + " required role MANAGER; user role " + user.getRole() + ".");
            outputs.add(outputNode);
            return;
        }

        try {
            Milestone newMilestone = mapper.treeToValue(input, Milestone.class);

            for (Integer ticketId : newMilestone.getTickets()) {
                String existingMilestoneName =
                        Database.getInstance().getMilestoneNameForTicketId(ticketId);
                if (existingMilestoneName != null) {
                    outputNode.put("error", "Tickets " + ticketId
                            + " already assigned to milestone " + existingMilestoneName + ".");
                    outputs.add(outputNode);
                    return;
                }
            }

            newMilestone.setCreatedBy(username);
            newMilestone.setCreatedAt(timestamp);
            if (newMilestone.getBlockingFor() == null) {
                newMilestone.setBlockingFor(List.of());
            }

            Database.getInstance().addMilestone(newMilestone);

            if (newMilestone.getAssignedDevs() != null) {
                for (String devName : newMilestone.getAssignedDevs()) {
                    User dev = Database.getInstance().getUser(devName);
                    if (dev != null) {
                        dev.addNotification("New milestone " + newMilestone.getName()
                                + " has been created with due date "
                                + newMilestone.getDueDate() + ".");
                    }
                }
            }

            for (Integer tid : newMilestone.getTickets()) {
                Ticket t = Database.getInstance().getTicketById(tid);
                if (t != null) {
                    ObjectNode log = mapper.createObjectNode();
                    log.put("milestone", newMilestone.getName());
                    log.put("by", username);
                    log.put("timestamp", timestamp);
                    log.put("action", "ADDED_TO_MILESTONE");
                    t.addHistoryLog(log);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
