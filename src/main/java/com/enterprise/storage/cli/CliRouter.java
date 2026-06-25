package com.enterprise.storage.cli;

import com.enterprise.storage.exception.StorageException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Routes CLI arguments to the correct command handler.
 * Uses Dependency Inversion and Open/Closed Principles by injecting all available {@link CliCommand} beans.
 */
@Slf4j
@Component
public class CliRouter {

    private final Map<String, CliCommand> commandMap;

    public CliRouter(List<CliCommand> commands) {
        this.commandMap = commands.stream()
            .collect(Collectors.toMap(
                cmd -> cmd.getName().toLowerCase(),
                Function.identity()
            ));
    }

    public void route(ApplicationArguments args) {
        List<String> nonOptionArgs = args.getNonOptionArgs();

        if (nonOptionArgs.isEmpty()) {
            printUsage();
            return;
        }

        String commandName = nonOptionArgs.get(0).toLowerCase();
        CliCommand command = commandMap.get(commandName);

        if (command == null) {
            System.err.printf("[ERROR] Unknown command: '%s'%n", commandName);
            printUsage();
            return;
        }

        try {
            command.execute(nonOptionArgs);
        } catch (StorageException e) {
            System.err.printf("%n[ERROR] %s (code: %s)%n", e.getMessage(), e.getErrorCode());
            log.debug("Stack trace:", e);
        } catch (Exception e) {
            System.err.printf("%n[ERROR] Unexpected error: %s%n", e.getMessage());
            log.debug("Stack trace:", e);
        }
    }

    private void printUsage() {
        System.out.println("""
                
                ╔══════════════════════════════════════════════════════════╗
                ║          GCS ZIP Storage CLI — Usage                    ║
                ╠══════════════════════════════════════════════════════════╣
                ║                                                          ║
                ║  UPLOAD a ZIP file to Google Cloud Storage:              ║
                ║    java -jar gcs-storage-app.jar upload <file.zip>       ║
                ║                                                          ║
                ║  DOWNLOAD all files from the GCS bucket:                 ║
                ║    java -jar gcs-storage-app.jar download <output-dir>   ║
                ║                                                          ║
                ║  Set profile (local | dev | prod):                       ║
                ║    -Dspring.profiles.active=local                        ║
                ║                                                          ║
                ╚══════════════════════════════════════════════════════════╝
                """);
    }
}
