# GCS Storage CLI

Standalone executable JAR that uploads a ZIP file to, or downloads all files from, a **Google Cloud Storage** bucket.
Authentication is handled cleanly using Google's **Application Default Credentials (ADC)**.

---

## How It Works

```powershell
java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload  <path/to/file.zip>
java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar download <output/directory>
```

No web server. No HTTP. Just run → do work → exit.

---

## Architecture

```
CLI args
    │
    ▼
StorageApplication (ApplicationRunner)
    │
    ▼
CliRouter — routes to UploadCommand or DownloadCommand
    │
    ▼
StorageService         ← Business logic (ZIP validation, object key generation)
    │
    ▼
GcsStorageAdapter      ← Adapter Pattern (wraps GCS SDK)
   + Retry / Circuit Breaker (Resilience4j)
    │
    ▼
Google Cloud Storage
```

### Design Patterns

| Pattern | Class | Purpose |
|---------|-------|---------|
| **Adapter** | `GcsStorageAdapter` | Only class touching the GCS SDK |
| **Factory** | `GcsClientFactory` | Builds GCS Storage client using local credentials |
| **Circuit Breaker** | Resilience4j on adapter | Opens on repeated GCS failures |

---

## Project Structure

```
src/main/java/com/enterprise/storage/
├── StorageApplication.java       ← Entry point (ApplicationRunner)
├── cli/
│   ├── CliRouter.java            ← Parses args, routes to command
│   ├── UploadCommand.java        ← Handles "upload <file>"
│   └── DownloadCommand.java      ← Handles "download <output-dir>"
├── service/
│   └── StorageService.java       ← ZIP validation + object key logic
├── gcs/
│   ├── GcsClientFactory.java     ← Factory Pattern: builds Storage client
│   └── GcsStorageAdapter.java    ← Adapter + Circuit Breaker
├── properties/
│   └── GcsProperties.java        ← Bound from YAML / Env vars
├── config/
│   └── GcsConfig.java            ← Registers Storage bean
└── exception/
    ├── StorageException.java
    ├── StorageFileNotFoundException.java
    └── InvalidZipFileException.java

src/main/resources/
└── application.yml               ← Application Configuration
```

---

## Quick Start (Local)

1. **Configure your `.env` file**:
   ```properties
   GCS_PROJECT_ID=your-gcp-project-id
   GCS_BUCKET_NAME=your-bucket-name
   GCS_USE_ADC=true
   ```
2. **Log in to GCP**:
   ```bash
   gcloud auth application-default login
   ```
3. **Build the fat JAR**:
   ```bash
   mvn clean package -DskipTests
   ```
4. **Run**:
   * **Upload**:
     ```powershell
     java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload ./reports.zip
     ```
   * **Download**:
     ```powershell
     java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar download ./downloads
     ```

---

## 💻 Standalone Deployment (No CLI / No File Setup)
If running on a machine without the Google Cloud SDK or write access to key files:
1. Encode your GCP Service Account JSON key to Base64.
2. Run the JAR passing the key directly:
   ```bash
   java -jar gcs-storage-app-1.0.0-SNAPSHOT.jar upload "file.zip" --gcs.credentials.encoded-key="<YOUR_BASE64_STRING>"
   ```

For detailed setup, see **[SETUP.md](file:///d:/Git%20Hub/gcs-storage-app/SETUP.md#L90-L130)**.
