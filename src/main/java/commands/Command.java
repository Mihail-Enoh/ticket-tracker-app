package commands;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;

// interfata pentru patternul Command
public interface Command {
    /**
     * @param input parametrii de intrare respectivei comenzi
     * @param outputs ce adaugam in rezultat
     */
    void execute(ObjectNode input, List<ObjectNode> outputs);
}
