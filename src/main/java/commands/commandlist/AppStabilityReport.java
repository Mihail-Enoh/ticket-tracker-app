package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import engine.WorkflowManager;
import entities.tickets.Ticket;
import entities.users.User;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AppStabilityReport implements Command {

    private static final double LOW = 25.0;
    private static final double MED = 50.0;
    private static final double HIGH = 75.0;
    private static final double MAX_IMP = 50.0;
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

        User user = Database.getInstance().getUser(username);
        if (!user.isManager()) {
            return;
        }

        List<Ticket> tickets = Database.getInstance().getTickets();
        int totalOpenTickets = 0;

        Map<String, Integer> openTicketsByType = new LinkedHashMap<>();
        Map<String, Double> riskSumsByType = new LinkedHashMap<>();
        Map<String, Double> impactSumsByType = new LinkedHashMap<>();

        for (String type : Arrays.asList("BUG", "FEATURE_REQUEST", "UI_FEEDBACK")) {
            openTicketsByType.put(type, 0);
            riskSumsByType.put(type, 0.0);
            impactSumsByType.put(type, 0.0);
        }

        Map<String, Integer> openTicketsByPriority = new LinkedHashMap<>();
        openTicketsByPriority.put("LOW", 0);
        openTicketsByPriority.put("MEDIUM", 0);
        openTicketsByPriority.put("HIGH", 0);
        openTicketsByPriority.put("CRITICAL", 0);

        for (Ticket t : tickets) {
            if ("OPEN".equals(t.getStatus()) || "IN_PROGRESS".equals(t.getStatus())) {
                totalOpenTickets++;

                String type = t.getType();
                openTicketsByType.put(type, openTicketsByType.get(type) + 1);

                String p = t.getBusinessPriority();
                if (openTicketsByPriority.containsKey(p)) {
                    openTicketsByPriority.put(p, openTicketsByPriority.get(p) + 1);
                }

                riskSumsByType.put(type, riskSumsByType.get(type) + t.calculateRiskScore());
                impactSumsByType.put(type, impactSumsByType.get(type) + t.calculateImpactScore());
            }
        }

        Map<String, Double> avgImpactByType = new LinkedHashMap<>();
        Map<String, String> riskLabelsByType = new LinkedHashMap<>();

        for (String type : openTicketsByType.keySet()) {
            int count = openTicketsByType.get(type);
            double avgRisk = getAvg(riskSumsByType.get(type), count);
            avgImpactByType.put(type, getAvg(impactSumsByType.get(type), count));
            riskLabelsByType.put(type, getRiskLabel(avgRisk));
        }

        String stability = determineStability(totalOpenTickets, riskLabelsByType, avgImpactByType);

        ObjectNode reportNode = mapper.createObjectNode();
        reportNode.put("totalOpenTickets", totalOpenTickets);
        reportNode.set("openTicketsByType", mapper.valueToTree(openTicketsByType));
        reportNode.set("openTicketsByPriority", mapper.valueToTree(openTicketsByPriority));

        ObjectNode riskMap = mapper.createObjectNode();
        riskLabelsByType.forEach(riskMap::put);
        reportNode.set("riskByType", riskMap);

        ObjectNode impactMap = mapper.createObjectNode();
        avgImpactByType.forEach((type, val) -> impactMap.put(type, round(val)));
        reportNode.set("impactByType", impactMap);

        reportNode.put("appStability", stability);

        outputNode.set("report", reportNode);
        outputs.add(outputNode);

        if ("STABLE".equals(stability)) {
            WorkflowManager.getInstance().stopApplication();
        }
    }

    private String determineStability(final int total, final Map<String, String> risks,
                                      final Map<String, Double> impacts) {
        if (total == 0) {
            return "STABLE";
        }

        boolean anySignificantOrMajor = risks.values().stream()
                .anyMatch(this::isSignificantOrWorse);
        if (anySignificantOrMajor) {
            return "UNSTABLE";
        }

        boolean allNegligible = risks.values().stream()
                .allMatch("NEGLIGIBLE"::equals);
        boolean allLowImpact = impacts.values().stream()
                .allMatch(val -> val < MAX_IMP);

        if (allNegligible && allLowImpact) {
            return "STABLE";
        }

        return "PARTIALLY STABLE";
    }

    private double getAvg(final double sum, final int count) {
        return count > 0 ? sum / count : 0.0;
    }

    private double round(final double value) {
        return Math.round(value * ONE_HUNDRED) / ONE_HUNDRED;
    }

    private String getRiskLabel(final double score) {
        if (score < LOW) {
            return "NEGLIGIBLE";
        }
        if (score < MED) {
            return "MODERATE";
        }
        if (score < HIGH) {
            return "SIGNIFICANT";
        }
        return "MAJOR";
    }

    private boolean isSignificantOrWorse(final String label) {
        return "SIGNIFICANT".equals(label) || "MAJOR".equals(label);
    }
}
