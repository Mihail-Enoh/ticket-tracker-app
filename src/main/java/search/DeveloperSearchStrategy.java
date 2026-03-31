package search;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.users.Developer;
import entities.users.User;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DeveloperSearchStrategy implements SearchStrategy {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void search(final User user, final ObjectNode filters, final ArrayNode resultsArray) {
        if (user == null || !user.isManager()) {
            return;
        }

        List<Developer> filteredDevs = new ArrayList<>();

        for (String subName : user.getSubordinatesList()) {
            User u = Database.getInstance().getUser(subName);

            if (u != null && u.isDeveloper()) {
                Developer dev = (Developer) u;
                if (matchesFilters(dev, filters)) {
                    filteredDevs.add(dev);
                }
            }
        }

        filteredDevs.sort(Comparator.comparing(User::getUsername));

        for (Developer dev : filteredDevs) {
            ObjectNode dNode = mapper.createObjectNode();
            dNode.put("username", dev.getUsername());
            dNode.put("expertiseArea", dev.getExpertiseArea());
            dNode.put("seniority", dev.getSeniority());
            dNode.put("performanceScore", dev.getLastPerformanceScore());
            dNode.put("hireDate", dev.getHireDate());
            resultsArray.add(dNode);
        }
    }

    private boolean matchesFilters(final Developer dev, final ObjectNode filters) {
        if (filters.has("expertiseArea")) {
            if (!dev.getExpertiseArea().equals(filters.get("expertiseArea").asText())) {
                return false;
            }
        }
        if (filters.has("seniority")) {
            if (!dev.getSeniority().equals(filters.get("seniority").asText())) {
                return false;
            }
        }
        if (filters.has("performanceScoreAbove")) {
            double threshold = filters.get("performanceScoreAbove").asDouble();
            if (!(dev.getLastPerformanceScore() >= threshold)) {
                return false;
            }
        }
        if (filters.has("performanceScoreBelow")) {
            double threshold = filters.get("performanceScoreBelow").asDouble();
            return dev.getLastPerformanceScore() <= threshold;
        }
        return true;
    }
}
