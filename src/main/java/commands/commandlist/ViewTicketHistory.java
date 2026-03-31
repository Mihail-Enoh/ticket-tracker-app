package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.User;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ViewTicketHistory implements Command {

    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode outputNode = mapper.createObjectNode();

        String command = input.get("command").asText();
        String username = input.get("username").asText();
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

        List<Ticket> allTickets = Database.getInstance().getTickets();
        List<Ticket> visibleTickets = new ArrayList<>();
        String role = user.getRole();

        if ("REPORTER".equals(user.getRole())) {
            outputNode.put("error",
                    "The user does not have permission to execute this command: "
                            + "required role DEVELOPER, MANAGER; user role REPORTER.");
            outputs.add(outputNode);
            return;
        }

        if ("MANAGER".equals(role)) {
            List<Milestone> myMilestones = new ArrayList<>();
            for (Milestone m : Database.getInstance().getMilestones()) {
                if (m.getCreatedBy().equals(username)) {
                    myMilestones.add(m);
                }
            }

            for (Ticket t : allTickets) {
                for (Milestone m : myMilestones) {
                    if (m.getTickets().contains(t.getId())) {
                        visibleTickets.add(t);
                        break;
                    }
                }
            }

        } else if ("DEVELOPER".equals(role)) {
            for (Ticket t : allTickets) {
                boolean wasAssigned = false;

                if (username.equals(t.getAssignedTo())) {
                    wasAssigned = true;
                } else {
                    for (JsonNode log : t.getHistory()) {
                        if (log.has("by") && log.get("by").asText().equals(username)) {
                            wasAssigned = true;
                            break;
                        }
                        if (log.has("action")
                                && "REMOVED_FROM_DEV".equals(log.get("action").asText())) {
                            if (log.has("from") && log.get("from").asText().equals(username)) {
                                wasAssigned = true;
                                break;
                            }
                        }
                    }
                }

                if (wasAssigned) {
                    visibleTickets.add(t);
                }
            }
        }

        visibleTickets.sort(Comparator.comparing(Ticket::getCreatedAt)
                .thenComparingInt(Ticket::getId));

        ArrayNode historyArray = mapper.createArrayNode();

        for (Ticket t : visibleTickets) {
            ObjectNode tNode = mapper.createObjectNode();
            tNode.put("id", t.getId());
            tNode.put("title", t.getTitle());
            tNode.put("status", t.getStatus());

            ArrayNode actionsNode = mapper.createArrayNode();
            List<ObjectNode> fullHistory = t.getHistory();

            if ("DEVELOPER".equals(role)) {

                boolean currentlyAssigned = username.equals(t.getAssignedTo());

                for (ObjectNode log : fullHistory) {
                    actionsNode.add(log);

                    if (!currentlyAssigned) {
                        String action = log.get("action").asText();
                        String by = log.has("by") ? log.get("by").asText() : "";

                        if ("DE-ASSIGNED".equals(action) && by.equals(username)) {
                            break;
                        }
                        if ("REMOVED_FROM_DEV".equals(action) && log.has("from")
                                && log.get("from").asText().equals(username)) {
                            break;
                        }
                    }
                }
            } else {
                for (ObjectNode log : fullHistory) {
                    actionsNode.add(log);
                }
            }

            tNode.set("actions", actionsNode);

            tNode.set("comments", mapper.valueToTree(t.getComments()));

            historyArray.add(tNode);
        }

        outputNode.set("ticketHistory", historyArray);
        outputs.add(outputNode);
    }
}
