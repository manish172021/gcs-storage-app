package com.enterprise.storage;

import com.enterprise.storage.cli.CliRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Standalone CLI application entry point.
 *
 * No web server — runs a command, then exits.
 *
 * Usage:
 *   java -jar gcs-storage-app.jar upload  <path/to/file.zip>
 *   java -jar gcs-storage-app.jar download <output/directory>
 *
 * Profile selection:
 *   java -Dspring.profiles.active=local   -jar gcs-storage-app.jar upload file.zip
 *   java -Dspring.profiles.active=dev     -jar gcs-storage-app.jar download ./out
 *   java -Dspring.profiles.active=prod    -jar gcs-storage-app.jar download ./out
 */
@Slf4j
@SpringBootApplication
@RequiredArgsConstructor
public class StorageApplication implements ApplicationRunner {

    private final CliRouter cliRouter;

    public static void main(String[] args) {
        // Exit the JVM with the result code returned by the CLI
        int exitCode = SpringApplication.exit(
            SpringApplication.run(StorageApplication.class, args)
        );
        System.exit(exitCode);
    }

    @Override
    public void run(ApplicationArguments args) {
        cliRouter.route(args);
    }
}
