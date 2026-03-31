package search;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import entities.users.User;

public interface SearchStrategy {
    /**
     * @param user utilizatorul
     * @param filters filtrele
     * @param resultsArray rezultatul cautarii
     */
    void search(User user, ObjectNode filters, ArrayNode resultsArray);
}
