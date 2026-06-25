package com.enterprise.storage.cli;

import com.enterprise.storage.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Handles the {@code download} command.
 *
 * Downloads ALL files from the GCS bucket into a local output directory.
 * Preserves the GCS object-key path structure on disk.
 *
 * Example:
 *   GCS object:  zips/2026/06/uuid_reports.zip
 *   Saved to:    ./downloads/zips/2026/06/uuid_reports.zip
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DownloadCommand implements CliCommand {

    private final StorageService storageService;

    @Override
    public String getName() {
        return "download";
    }

    /**
     * @param args all CLI positional args — args[0]="download", args[1]=outputDir (optional, default=".")
     */
    public void execute(List<String> args) {
        String outputDirStr = (args.size() > 1) ? args.get(1) : ".";
        Path outputDir = Paths.get(outputDirStr).toAbsolutePath().normalize();

        System.out.printf("%n► Downloading all files from GCS bucket...%n");
        System.out.printf("  Output directory: %s%n%n", outputDir);

        int downloaded = storageService.downloadAll(outputDir);

        if (downloaded == 0) {
            System.out.println("⚠  No files found in bucket.");
        } else {
            System.out.printf("%n✅ Downloaded %d file(s) to: %s%n%n", downloaded, outputDir);
        }
    }
}
