package com.enterprise.storage.cli;

import com.enterprise.storage.exception.FileValidationException;
import com.enterprise.storage.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Handles the {@code upload} command.
 *
 * Validates that the given file is a real ZIP (magic bytes),
 * then uploads it to GCS. Prints the resulting object key on success.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UploadCommand implements CliCommand {

    private final StorageService storageService;

    @Override
    public String getName() {
        return "upload";
    }

    /**
     * @param args all CLI positional args — args[0]="upload", args[1]=filePath
     */
    public void execute(List<String> args) {
        if (args.size() < 2) {
            System.err.println("[ERROR] Missing file path.");
            System.err.println("        Usage: upload <path-to-zip-file>");
            return;
        }

        Path filePath = Paths.get(args.get(1)).toAbsolutePath().normalize();

        if (!Files.exists(filePath)) {
            throw new FileValidationException("File does not exist: " + filePath);
        }

        System.out.printf("%n► Uploading: %s%n", filePath);

        String objectKey = storageService.upload(filePath);

        System.out.printf("""
                %n✅ Upload successful!
                   Object key  : %s
                   Local file  : %s
                   Size        : %s bytes
                %n""",
            objectKey, filePath, fileSizeOf(filePath));
    }

    private long fileSizeOf(Path path) {
        try { return Files.size(path); }
        catch (IOException e) { return -1; }
    }
}
