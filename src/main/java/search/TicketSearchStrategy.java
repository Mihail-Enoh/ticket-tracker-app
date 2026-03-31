package search;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.Developer;
import entities.users.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TicketSearchStrategy implements SearchStrategy {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void search(final User user, final ObjectNode filters, final ArrayNode resultsArray) {
        List<Ticket> allTickets = Database.getInstance().getTickets();
        List<Ticket> filteredTickets = new ArrayList<>();

        String role = user.getRole();
        List<Ticket> candidateTickets;

        if ("MANAGER".equals(role)) {
            candidateTickets = new ArrayList<>(allTickets);
        } else if ("DEVELOPER".equals(role)) {
            candidateTickets = new ArrayList<>();
            List<Milestone> milestones = Database.getInstance().getMilestones();
            for (Milestone m : milestones) {
                if (m.getAssignedDevs() != null
                        && m.getAssignedDevs().contains(user.getUsername())) {
                    for (Integer tid : m.getTickets()) {
                        Ticket t = Database.getInstance().getTicketById(tid);
                        if (t != null && "OPEN".equals(t.getStatus())) {
                            candidateTickets.add(t);
                        }
                    }
                }
            }
        } else {
            return;
        }

        for (Ticket t : candidateTickets) {
            if (matchesFilters(t, filters, user)) {
                filteredTickets.add(t);
            }
        }

        filteredTickets.sort(Comparator.comparing(Ticket::getCreatedAt)
                .thenComparingInt(Ticket::getId));

        for (Ticket t : filteredTickets) {
            ObjectNode tNode = mapper.createObjectNode();
            tNode.put("id", t.getId());
            tNode.put("type", t.getType());
            tNode.put("title", t.getTitle());
            tNode.put("businessPriority", t.getBusinessPriority());
            tNode.put("status", t.getStatus());
            tNode.put("createdAt", t.getCreatedAt());
            tNode.put("solvedAt", t.getSolvedAt());
            tNode.put("reportedBy", t.getReportedBy());

            if ("MANAGER".equals(role)) {
                List<String> matches = new ArrayList<>();
                if (filters.has("keywords")) {
                    List<String> keywords = new ArrayList<>();
                    for (JsonNode k : filters.get("keywords")) {
                        keywords.add(k.asText().toLowerCase());
                    }
                    matches = getMatchingWords(t, keywords);
                }
                tNode.set("matchingWords", mapper.valueToTree(matches));
            }

            resultsArray.add(tNode);
        }
    }

    private boolean matchesFilters(final Ticket t, final ObjectNode filters, final User user) {
        if (filters.has("businessPriority")) {
            String filterPrio = filters.get("businessPriority").asText();
            if (!t.getBusinessPriority().equals(filterPrio)) {
                return false;
            }
        }
        if (filters.has("type")) {
            if (!t.getType().equals(filters.get("type").asText())) {
                return false;
            }
        }
        if (filters.has("createdAt")) {
            if (!t.getCreatedAt().equals(filters.get("createdAt").asText())) {
                return false;
            }
        }
        if (filters.has("createdBefore")) {
            String date = filters.get("createdBefore").asText();
            if (t.getCreatedAt().compareTo(date) >= 0) {
                return false;
            }
        }
        if (filters.has("createdAfter")) {
            String date = filters.get("createdAfter").asText();
            if (t.getCreatedAt().compareTo(date) <= 0) {
                return false;
            }
        }
        if (filters.has("availableForAssignment")
                && filters.get("availableForAssignment").asBoolean()) {
            if (!"DEVELOPER".equals(user.getRole())) {
                return false;
            }
            if (!isAssignableTo((Developer) user, t)) {
                return false;
            }
        }
        if (filters.has("keywords")) {
            List<String> keywords = new ArrayList<>();
            for (JsonNode k : filters.get("keywords")) {
                keywords.add(k.asText().toLowerCase());
            }
            if (getMatchingWords(t, keywords).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private List<String> getMatchingWords(final Ticket t, final List<String> keywords) {
        Set<String> foundSet = new HashSet<>();
        String desc = t.getDescription() == null ? "" : t.getDescription();
        String fullText = t.getTitle() + " " + desc;

        String[] words = fullText.split("[^a-zA-Z0-9]+");

        for (String word : words) {
            String wordLower = word.toLowerCase();
            for (String k : keywords) {
                if (wordLower.contains(k)) {
                    foundSet.add(wordLower);
                }
            }
        }

        List<String> foundList = new ArrayList<>(foundSet);
        Collections.sort(foundList);
        return foundList;
    }

    private boolean isAssignableTo(final Developer dev, final Ticket t) {
        if (!"OPEN".equals(t.getStatus())) {
            return false;
        }
        if (!hasExpertise(dev.getExpertiseArea(), t.getExpertiseArea())) {
            return false;
        }
        if (!hasSeniority(dev.getSeniority(), t.getBusinessPriority())) {
            return false;
        }
        Milestone m = findMilestoneForTicket(t.getId());
        if (m == null) {
            return false;
        }
        if (!m.getAssignedDevs().contains(dev.getUsername())) {
            return false;
        }
        return !isMilestoneBlocked(m);
    }

    private Milestone findMilestoneForTicket(final int tid) {
        for (Milestone m : Database.getInstance().getMilestones()) {
            if (m.getTickets().contains(tid)) {
                return m;
            }
        }
        return null;
    }

    private boolean isMilestoneBlocked(final Milestone m) {
        for (Milestone other : Database.getInstance().getMilestones()) {
            if (other.getName().equals(m.getName())) {
                continue;
            }
            if (other.getBlockingFor() != null
                    && other.getBlockingFor().contains(m.getName())) {
                for (Integer tid : other.getTickets()) {
                    Ticket t = Database.getInstance().getTicketById(tid);
                    if (t != null && !"CLOSED".equals(t.getStatus())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean hasExpertise(final String devExp, final String ticketArea) {
        if ("FULLSTACK".equals(devExp)) {
            return true;
        }
        if (devExp.equals(ticketArea)) {
            return true;
        }
        if ("FRONTEND".equals(devExp) && "DESIGN".equals(ticketArea)) {
            return true;
        }
        if ("DESIGN".equals(devExp) && "FRONTEND".equals(ticketArea)) {
            return true;
        }
        if ("BACKEND".equals(devExp) && "DB".equals(ticketArea)) {
            return true;
        }
        return "DB".equals(devExp) && "BACKEND".equals(ticketArea);
    }

    private boolean hasSeniority(final String seniority, final String priority) {
        if ("SENIOR".equals(seniority)) {
            return true;
        }
        if ("MID".equals(seniority)) {
            return !"CRITICAL".equals(priority);
        }
        if ("JUNIOR".equals(seniority)) {
            return "LOW".equals(priority) || "MEDIUM".equals(priority);
        }
        return false;
    }
}
