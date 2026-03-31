package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class GenerateCustomerImpactReport implements Command {
    private static final double ONE_HUNDRED = 100.0;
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

        List<Ticket> tickets = Database.getInstance().getTickets();
        int totalTickets = 0;

        Map<String, Integer> ticketsByType = new TreeMap<>();
        ticketsByType.put("BUG", 0);
        ticketsByType.put("FEATURE_REQUEST", 0);
        ticketsByType.put("UI_FEEDBACK", 0);

        Map<String, Double> totalScoresByType = new HashMap<>();
        totalScoresByType.put("BUG", 0.0);
        totalScoresByType.put("FEATURE_REQUEST", 0.0);
        totalScoresByType.put("UI_FEEDBACK", 0.0);

        Map<String, Integer> ticketsByPriority = new LinkedHashMap<>();
        ticketsByPriority.put("LOW", 0);
        ticketsByPriority.put("MEDIUM", 0);
        ticketsByPriority.put("HIGH", 0);
        ticketsByPriority.put("CRITICAL", 0);

        for (Ticket t : tickets) {
            if ("OPEN".equals(t.getStatus()) || "IN_PROGRESS".equals(t.getStatus())) {
                totalTickets++;

                String type = t.getType();
                ticketsByType.put(type, ticketsByType.get(type) + 1);

                String prio = t.getBusinessPriority();
                if (prio != null && ticketsByPriority.containsKey(prio)) {
                    ticketsByPriority.put(prio, ticketsByPriority.get(prio) + 1);
                }

                double impactScore = t.calculateImpactScore();
                totalScoresByType.put(type, totalScoresByType.get(type) + impactScore);
            }
        }

        ObjectNode reportNode = mapper.createObjectNode();
        reportNode.put("totalTickets", totalTickets);
        reportNode.set("ticketsByType", mapper.valueToTree(ticketsByType));
        reportNode.set("ticketsByPriority", mapper.valueToTree(ticketsByPriority));

        ObjectNode impactNode = mapper.createObjectNode();

        for (String type : ticketsByType.keySet()) {
            int count = ticketsByType.get(type);
            double sum = totalScoresByType.get(type);
            double avg = (count > 0) ? sum / count : 0.0;
            impactNode.put(type, round(avg));
        }

        reportNode.set("customerImpactByType", impactNode);
        outputNode.set("report", reportNode);

        outputs.add(outputNode);
    }

    private double round(final double value) {
        return Math.round(value * ONE_HUNDRED) / ONE_HUNDRED;
    }
}
