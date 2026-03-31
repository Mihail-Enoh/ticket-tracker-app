package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.WorkflowManager;
import java.util.List;

public final class LostInvestors implements Command {
    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        WorkflowManager.getInstance().stopApplication();
    }
}
