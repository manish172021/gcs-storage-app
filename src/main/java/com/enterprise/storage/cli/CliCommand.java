package com.enterprise.storage.cli;

import java.util.List;

/**
 * Interface representing a CLI command handler.
 * Adheres to the Open/Closed Principle (OCP) for command routing.
 */
public interface CliCommand {

    /**
     * Gets the command keyword/name (e.g., "upload", "download").
     *
     * @return the command name
     */
    String getName();

    /**
     * Executes the command with the provided non-option arguments.
     *
     * @param args the command-line arguments (including the command name itself)
     */
    void execute(List<String> args);
}
