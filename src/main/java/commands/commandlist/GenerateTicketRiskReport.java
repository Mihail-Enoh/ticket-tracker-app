package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class GenerateTicketRiskReport implements Command {
    private static final double NEGL = 25.0;
    private static final double MOD = 50.0;
    private static final double SIGNF = 75.0;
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

        Map<String, Integer> typeCount = new TreeMap<>();
        Map<String, Double> riskSumsByType = new HashMap<>();

        for (String type : Arrays.asList("BUG", "FEATURE_REQUEST", "UI_FEEDBACK")) {
            typeCount.put(type, 0);
            riskSumsByType.put(type, 0.0);
        }

        Map<String, Integer> prioCount = new LinkedHashMap<>();
        prioCount.put("LOW", 0); prioCount.put("MEDIUM", 0);
        prioCount.put("HIGH", 0); prioCount.put("CRITICAL", 0);

        for (Ticket t : tickets) {
            if ("OPEN".equals(t.getStatus()) || "IN_PROGRESS".equals(t.getStatus())) {
                totalTickets++;
                String type = t.getType();
                typeCount.put(type, typeCount.get(type) + 1);

                String p = t.getBusinessPriority();
                if (prioCount.containsKey(p)) {
                    prioCount.put(p, prioCount.get(p) + 1);
                }

                double riskScore = t.calculateRiskScore();
                riskSumsByType.put(type, riskSumsByType.get(type) + riskScore);
            }
        }

        ObjectNode report = mapper.createObjectNode();
        report.put("totalTickets", totalTickets);
        report.set("ticketsByType", mapper.valueToTree(typeCount));
        report.set("ticketsByPriority", mapper.valueToTree(prioCount));

        ObjectNode riskType = mapper.createObjectNode();
        for (String type : typeCount.keySet()) {
            int count = typeCount.get(type);
            double avgRisk = (count > 0) ? riskSumsByType.get(type) / count : 0.0;
            riskType.put(type, getRiskLabel(avgRisk));
        }

        report.set("riskByType", riskType);
        outputNode.set("report", report);
        outputs.add(outputNode);
    }

    private String getRiskLabel(final double score) {
        if (score < NEGL) {
            return "NEGLIGIBLE";
        }
        if (score < MOD) {
            return "MODERATE";
        }
        if (score < SIGNF) {
            return "SIGNIFICANT";
        }
        return "MAJOR";
    }
}
