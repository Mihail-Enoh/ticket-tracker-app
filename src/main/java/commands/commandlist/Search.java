package commands.commandlist;

import commands.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import engine.Database;
import entities.users.User;
import search.DeveloperSearchStrategy;
import search.SearchStrategy;
import search.TicketSearchStrategy;
import java.util.List;

public final class Search implements Command {
    @Override
    public void execute(final ObjectNode input, final List<ObjectNode> outputs) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode outputNode = mapper.createObjectNode();

        String command = input.get("command").asText();
        String username = input.get("username").asText();
        String timestamp = input.get("timestamp").asText();

        ObjectNode filters = input.has("filters")
                ? (ObjectNode) input.get("filters") : mapper.createObjectNode();

        Database.getInstance().updateTicketPriorities(timestamp);

        outputNode.put("command", command);
        outputNode.put("username", username);
        outputNode.put("timestamp", timestamp);

        User user = Database.getInstance().getUser(username);
        if (user == null) {
            outputNode.put("error", "The user " + username + " does not exist.");
            outputs.add(outputNode);
            return;
        }

        String searchType = filters.has("searchType")
                ? filters.get("searchType").asText() : "TICKET";
        outputNode.put("searchType", searchType);

        ArrayNode resultsArray = mapper.createArrayNode();
        SearchStrategy strategy = null;

        if ("TICKET".equals(searchType)) {
            strategy = new TicketSearchStrategy();
        } else if ("DEVELOPER".equals(searchType)) {
            strategy = new DeveloperSearchStrategy();
        }

        if (strategy != null) {
            strategy.search(user, filters, resultsArray);
        }

        outputNode.set("results", resultsArray);
        outputs.add(outputNode);
    }
}
