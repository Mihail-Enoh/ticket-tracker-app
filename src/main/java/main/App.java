package main;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import commands.Command;
import commands.CommandFactory;
import engine.Database;
import engine.WorkflowManager;
import entities.users.User;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * main.App represents the main application logic that processes input commands,
 * generates outputs, and writes them to a file
 */
public final class App {
    private App() {
    }


    private static final String INPUT_USERS_FIELD = "input/database/users.json";

    private static final ObjectWriter WRITER =
            new ObjectMapper().writer().withDefaultPrettyPrinter();

    /**
     * Runs the application: reads commands from an input file,
     * processes them, generates results, and writes them to an output file
     *
     * @param inputPath path to the input file containing commands
     * @param outputPath path to the file where results should be written
     */
    public static void run(final String inputPath, final String outputPath) {
        // feel free to change this if needed
        // however keep 'outputs' variable name to be used for writing
        List<ObjectNode> outputs = new ArrayList<>();

        /*
        TODO 1 :
         Load initial user data and commands. we strongly recommend using jackson library.
         you can use the reading from hw1 as a reference.
         however you can use some of the more advanced features of
         jackson library, available here: https://www.baeldung.com/jackson-annotations.
        */
        Database.getInstance().reset();
        WorkflowManager.getInstance().reset();

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        try {
            File usersFile = new File(INPUT_USERS_FIELD);
            List<User> users = mapper.readValue(usersFile, new TypeReference<List<User>>() { });
            Database.getInstance().loadUsers(users);

            // Citire Comenzi
            File inputFile = new File(inputPath);
            JsonNode inputRoot = mapper.readTree(inputFile);

            // TODO 2: process commands.

            if (inputRoot.isArray()) {
                ArrayNode commandsArray = (ArrayNode) inputRoot;

                for (JsonNode commandNode : commandsArray) {
                    if (!WorkflowManager.getInstance().isRunning()) {
                        break;
                    }

                    if (commandNode.has("timestamp")) {
                        String currentTimestamp = commandNode.get("timestamp").asText();

                        Database.getInstance().updateTicketPriorities(currentTimestamp);
                    }

                    String commandName = commandNode.get("command").asText();
                    Command command = CommandFactory.getCommand(commandName);
                    if (command != null) {
                        command.execute((ObjectNode) commandNode, outputs);
                    } else {
                        System.err.println("Warning: Unknown command encountered -> "
                                + commandName);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        // TODO 3: create ObjectNodes for output, add them to outputs list.
        // done in partea a 2 a

        // DO NOT CHANGE THIS SECTION IN ANY WAY
        try {
            File outputFile = new File(outputPath);
            outputFile.getParentFile().mkdirs();
            WRITER.withDefaultPrettyPrinter().writeValue(outputFile, outputs);
        } catch (IOException e) {
            System.out.println("error writing to output file: " + e.getMessage());
        }
    }
}
