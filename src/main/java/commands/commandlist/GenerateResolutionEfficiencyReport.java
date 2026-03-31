package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class GenerateResolutionEfficiencyReport implements Command {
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

        Map<String, Integer> typeCount = new TreeMap<>();
        Map<String, Integer> validCountByType = new HashMap<>();
        Map<String, Double> effSumsByType = new HashMap<>();

        for (String type : Arrays.asList("BUG", "FEATURE_REQUEST", "UI_FEEDBACK")) {
            typeCount.put(type, 0);
            validCountByType.put(type, 0);
            effSumsByType.put(type, 0.0);
        }

        Map<String, Integer> prioCount = new LinkedHashMap<>();
        prioCount.put("LOW", 0); prioCount.put("MEDIUM", 0);
        prioCount.put("HIGH", 0); prioCount.put("CRITICAL", 0);

        int totalTickets = 0;

        for (Ticket t : tickets) {
            if ("CLOSED".equals(t.getStatus()) || "RESOLVED".equals(t.getStatus())) {
                totalTickets++;
                String type = t.getType();
                typeCount.put(type, typeCount.get(type) + 1);

                String p = t.getBusinessPriority();
                if (prioCount.containsKey(p)) {
                    prioCount.put(p, prioCount.get(p) + 1);
                }

                String endStr = t.getSolvedAt();
                if (endStr == null || endStr.isEmpty()) {
                    endStr = t.getClosedAt();
                }

                if (t.getAssignedAt() != null && !t.getAssignedAt().isEmpty() && endStr != null
                        && !endStr.isEmpty()) {
                    long days = ChronoUnit.DAYS.between(LocalDate.parse(t.getAssignedAt()),
                            LocalDate.parse(endStr)) + 1;
                    if (days <= 0) {
                        days = 1;
                    }

                    double ticketEff = t.calculateEfficiencyScore(days);

                    effSumsByType.put(type, effSumsByType.get(type) + ticketEff);
                    validCountByType.put(type, validCountByType.get(type) + 1);
                }
            }
        }

        ObjectNode report = mapper.createObjectNode();
        report.put("totalTickets", totalTickets);
        report.set("ticketsByType", mapper.valueToTree(typeCount));
        report.set("ticketsByPriority", mapper.valueToTree(prioCount));

        Map<String, Double> effTypeOutput = new TreeMap<>();
        for (String type : typeCount.keySet()) {
            int valid = validCountByType.get(type);
            double avg = (valid > 0) ? effSumsByType.get(type) / valid : 0.0;
            effTypeOutput.put(type, round(avg));
        }

        report.set("efficiencyByType", mapper.valueToTree(effTypeOutput));
        outputNode.set("report", report);
        outputs.add(outputNode);
    }

    private double round(final double value) {
        return Math.round(value * ONE_HUNDRED) / ONE_HUNDRED;
    }
}
