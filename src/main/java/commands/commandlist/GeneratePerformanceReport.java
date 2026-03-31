package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.tickets.Ticket;
import entities.users.Developer;
import entities.users.User;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class GeneratePerformanceReport implements Command {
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

        if (user == null || !user.isManager()) {
            return;
        }

        LocalDate cmdDate = LocalDate.parse(timestamp);
        YearMonth targetMonth = YearMonth.from(cmdDate).minusMonths(1);

        ArrayNode reportArray = mapper.createArrayNode();
        List<Developer> teamDevs = new ArrayList<>();

        for (String subName : user.getSubordinatesList()) {
            User u = Database.getInstance().getUser(subName);
            if (u != null && u.isDeveloper()) {
                teamDevs.add((Developer) u);
            }
        }

        teamDevs.sort(Comparator.comparing(User::getUsername));

        for (Developer dev : teamDevs) {
            int closedInMonth = 0;
            int bugCount = 0, featCount = 0, uiCount = 0;
            int highPrioCount = 0;
            double totalResolutionDays = 0;

            for (Ticket t : Database.getInstance().getTickets()) {
                if ("CLOSED".equals(t.getStatus())
                        && dev.getUsername().equals(t.getAssignedTo())
                        && t.getClosedAt() != null && !t.getClosedAt().isEmpty()) {

                    LocalDate closedDate = LocalDate.parse(t.getClosedAt());
                    if (YearMonth.from(closedDate).equals(targetMonth)) {
                        closedInMonth++;

                        String type = t.getType();
                        if ("BUG".equals(type)) {
                            bugCount++;
                        } else if ("FEATURE_REQUEST".equals(type)) {
                            featCount++;
                        } else if ("UI_FEEDBACK".equals(type)) {
                            uiCount++;
                        }

                        String prio = t.getBusinessPriority();
                        if ("HIGH".equals(prio) || "CRITICAL".equals(prio)) {
                            highPrioCount++;
                        }

                        if (t.getAssignedAt() != null && !t.getAssignedAt().isEmpty()) {
                            String endDateStr = t.getSolvedAt();
                            if (endDateStr == null || endDateStr.isEmpty()) {
                                endDateStr = t.getClosedAt();
                            }
                            LocalDate endDate = LocalDate.parse(endDateStr);
                            LocalDate startDate = LocalDate.parse(t.getAssignedAt());
                            totalResolutionDays += (ChronoUnit.DAYS.between(startDate, endDate)
                                    + 1);
                        }
                    }
                }
            }

            double avgResTime = (closedInMonth > 0) ? totalResolutionDays / closedInMonth : 0.0;
            double score = 0.0;

            if (closedInMonth > 0) {
                score = dev.calculateScore(closedInMonth, highPrioCount,
                        avgResTime, bugCount, featCount, uiCount);
                dev.setLastPerformanceScore(round(score));
            } else {
                dev.setLastPerformanceScore(0.0);
            }

            ObjectNode devNode = mapper.createObjectNode();
            devNode.put("username", dev.getUsername());
            devNode.put("closedTickets", closedInMonth);
            devNode.put("averageResolutionTime", round(avgResTime));
            devNode.put("performanceScore", round(score));
            devNode.put("seniority", dev.getSeniority());
            reportArray.add(devNode);
        }

        outputNode.set("report", reportArray);
        outputs.add(outputNode);
    }

    private double round(final double value) {
        return Math.round(value * ONE_HUNDRED) / ONE_HUNDRED;
    }
}
