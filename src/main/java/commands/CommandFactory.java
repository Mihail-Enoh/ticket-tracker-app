package commands;

import commands.commandlist.AddComment;
import commands.commandlist.AppStabilityReport;
import commands.commandlist.AssignTicket;
import commands.commandlist.ChangeStatus;
import commands.commandlist.CreateMilestone;
import commands.commandlist.GenerateCustomerImpactReport;
import commands.commandlist.GeneratePerformanceReport;
import commands.commandlist.GenerateResolutionEfficiencyReport;
import commands.commandlist.GenerateTicketRiskReport;
import commands.commandlist.LostInvestors;
import commands.commandlist.ReportTicket;
import commands.commandlist.Search;
import commands.commandlist.StartTestingPhase;
import commands.commandlist.UndoAddComment;
import commands.commandlist.UndoAssignTicket;
import commands.commandlist.UndoChangeStatus;
import commands.commandlist.ViewAssignedTickets;
import commands.commandlist.ViewMilestones;
import commands.commandlist.ViewNotifications;
import commands.commandlist.ViewTicketHistory;
import commands.commandlist.ViewTickets;

// clasa in care am patternu factory
public final class CommandFactory {
    private CommandFactory() { }
    /**
     * in functie de fiecare comanda primita returnam instanta dupa ce o rezolvam
     * @param commandName numele comenzii primite
     * @return instanta "raspunsului"
     */
    public static Command getCommand(final String commandName) {
        switch (commandName) {
            case "assignTicket":
                return new AssignTicket();
            case "undoAssignTicket":
                return new UndoAssignTicket();
            case "viewAssignedTickets":
                return new ViewAssignedTickets();
            case "startTestingPhase":
                return new StartTestingPhase();
            case "lostInvestors":
                return new LostInvestors();
            case "reportTicket":
                return new ReportTicket();
            case "viewTickets":
                return new ViewTickets();
            case "createMilestone":
                return new CreateMilestone();
            case "viewMilestones":
                return new ViewMilestones();
            case "addComment":
                return new AddComment();
            case "undoAddComment":
                return new UndoAddComment();
            case "changeStatus":
                return new ChangeStatus();
            case "undoChangeStatus":
                return new UndoChangeStatus();
            case "viewTicketHistory":
                return new ViewTicketHistory();
            case "search":
                return new Search();
            case "viewNotifications":
                return new ViewNotifications();
            case "generatePerformanceReport":
                return new GeneratePerformanceReport();
            case "generateTicketRiskReport":
                return new GenerateTicketRiskReport();
            case "generateResolutionEfficiencyReport":
                return new GenerateResolutionEfficiencyReport();
            case "generateCustomerImpactReport":
                return new GenerateCustomerImpactReport();
            case "appStabilityReport":
                return new AppStabilityReport();
            default:
                return null;
        }
    }
}
