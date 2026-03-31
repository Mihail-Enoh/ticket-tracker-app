package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.Milestone;
import entities.tickets.Ticket;
import entities.users.User;
import java.time.LocalDate;
import java.util.List;

public final class ChangeStatus implements Command {

    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        String command = input.get("command").asText();
        String username = input.get("username").asText();

        int ticketId = -1;
        if (input.has("ticketId")) {
            ticketId = input.get("ticketId").asInt();
        } else if (input.has("ticketID")) {
            ticketId = input.get("ticketID").asInt();
        }

        String timestamp = input.get("timestamp").asText();

        Database.getInstance().updateTicketPriorities(timestamp);
        User user = Database.getInstance().getUser(username);
        Ticket ticket = Database.getInstance().getTicketById(ticketId);

        if (user == null || ticket == null) {
            return;
        }

        if (!username.equals(ticket.getAssignedTo())) {
            ObjectNode out = mapper.createObjectNode();
            out.put("command", command);
            out.put("username", username);
            out.put("timestamp", timestamp);

            String errorMsg = "Ticket " + ticketId + " is not assigned to developer "
                    + username + ".";
            out.put("error", errorMsg);
            outputs.add(out);
            return;
        }

        String oldStatus = ticket.getStatus();
        String newStatus = null;

        if ("IN_PROGRESS".equals(oldStatus)) {
            newStatus = "RESOLVED";
            ticket.setStatus("RESOLVED");
            ticket.setSolvedAt(timestamp);
        } else if ("RESOLVED".equals(oldStatus)) {
            newStatus = "CLOSED";
            ticket.setStatus("CLOSED");
            ticket.setClosedAt(timestamp);
        }

        if (newStatus != null) {
            ObjectNode log = mapper.createObjectNode();
            log.put("from", oldStatus);
            log.put("to", newStatus);
            log.put("by", username);
            log.put("timestamp", timestamp);
            log.put("action", "STATUS_CHANGED");
            ticket.addHistoryLog(log);

            if ("CLOSED".equals(newStatus)) {
                handleMilestoneUnblocking(ticketId, timestamp);
            }
        }
    }

    private void handleMilestoneUnblocking(final int ticketId, final String currentTimestamp) {
        String finishedMilestoneName = Database.getInstance()
                .getMilestoneNameForTicketId(ticketId);
        Milestone finishedM = Database.getInstance().getMilestone(finishedMilestoneName);

        if (finishedM == null || !isMilestoneFullyClosed(finishedM)) {
            return;
        }

        LocalDate now = LocalDate.parse(currentTimestamp);

        if (finishedM.getBlockingFor() != null) {
            for (String blockedName : finishedM.getBlockingFor()) {
                Milestone targetM = Database.getInstance().getMilestone(blockedName);
                if (targetM != null) {
                    LocalDate targetDue = LocalDate.parse(targetM.getDueDate());

                    if (now.isAfter(targetDue)) {
                        continue;
                    }

                    if (!isBlockedByOthers(targetM, finishedMilestoneName)) {
                        for (String devName : targetM.getAssignedDevs()) {
                            User u = Database.getInstance().getUser(devName);
                            if (u != null) {
                                String msg = "Milestone " + targetM.getName()
                                        + " is now unblocked as ticket " + ticketId
                                        + " has been CLOSED.";
                                u.addNotification(msg);
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isMilestoneFullyClosed(final Milestone m) {
        for (Integer tid : m.getTickets()) {
            Ticket t = Database.getInstance().getTicketById(tid);
            if (!"CLOSED".equals(t.getStatus())) {
                return false;
            }
        }
        return true;
    }

    private boolean isBlockedByOthers(final Milestone target, final String currentBlockerName) {
        for (Milestone m : Database.getInstance().getMilestones()) {
            if (m.getName().equals(currentBlockerName)) {
                continue;
            }
            if (m.getBlockingFor() != null && m.getBlockingFor().contains(target.getName())) {
                if (!isMilestoneFullyClosed(m)) {
                    return true;
                }
            }
        }
        return false;
    }
}
