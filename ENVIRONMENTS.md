# GCS Storage CLI: Environment Execution Guide

This guide details how to configure and execute the compiled CLI application across **Local**, **Standalone**, and **Production (Vault)** environments.

---

## 🛠️ Compilation
Before running the application in any environment, compile and build the executable fat JAR targeting Java 21+ compatibility:
```bash
mvn clean package -DskipTests
```
The output executable is packaged at:
`target/gcs-storage-app-1.0.0-SNAPSHOT.jar`

---

## 1. 💻 Local Environment (`local`)

Use this environment for local development and testing using your personal GCP credentials.

### How it Works
- Vault is bypassed.
- The GCS client authenticates via local **Application Default Credentials (ADC)**.

### Prerequisites
1. **Install GCP CLI**: If not installed, download the [Google Cloud SDK](https://cloud.google.com/sdk/docs/install).
2. **Authenticate Local Terminal**: Run this command to authorize the GCS SDK:
   ```bash
   gcloud auth application-default login
   ```
3. **Configuration**: Open your `.env` file at the project root and configure your target project and bucket:
   ```properties
   GCS_PROJECT_ID=your-gcp-project-id
   GCS_BUCKET_NAME=your-bucket-name
   GCS_USE_ADC=true
   ```

### Execution Example (PowerShell)
```powershell
# Upload
java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload "C:\path\to\file.zip"

# Download
java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar download "C:\path\to\output-dir"
```

---

## 2. 🔌 Standalone Environment (No GCP CLI / Direct SA Keys)

Use this environment when deploying to client machines or VMs where installing the `gcloud` CLI or storing configuration/key files on disk is not allowed or wanted.

### How it Works
- Vault is bypassed.
- A Base64-encoded GCP Service Account Key JSON is passed directly via program arguments or environment variables.

### Prerequisites
1. Generate and download a Service Account JSON Key from GCP Console (**IAM & Admin > Service Accounts > Keys**).
2. Convert the JSON file into a Base64-encoded string:
   * **Windows (PowerShell)**:
     ```powershell
     [Convert]::ToBase64String([System.IO.File]::ReadAllBytes("path\to\key.json"))
     ```
   * **Linux/macOS**:
     ```bash
     base64 -w 0 path/to/key.json
     ```

### Execution Option A: Command Argument
Pass the Base64 key directly when executing the JAR:
```bash
# Upload
java -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload "file.zip" --gcs.credentials.encoded-key="<BASE64_KEY_STRING>"

# Download
java -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar download "./downloads" --gcs.credentials.encoded-key="<BASE64_KEY_STRING>"
```

### Execution Option B: Environment Variable
Alternatively, set the environment variable on the host machine before executing:
* **Windows Command Prompt**:
  ```cmd
  set GCS_CREDENTIALS_ENCODED_KEY=<BASE64_KEY_STRING>
  ```
* **Linux/macOS**:
  ```bash
  export GCS_CREDENTIALS_ENCODED_KEY="<BASE64_KEY_STRING>"
  ```
Then run the JAR directly:
```bash
java -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload "file.zip"
```

---

## 3. 🛡️ Production Environment (`prod`)

Use this environment for standard enterprise deployments where configuration coordinates and GCP keys are stored securely inside HashiCorp Vault.

### How it Works
- The application automatically connects to Vault during bootstrap.
- All secrets (project ID, bucket name, GCP service account key) are pulled from Vault path `secret/gcs-storage-app/prod`.
- If the application cannot connect to Vault, it will **fail-fast** and abort startup immediately.

### Prerequisites
1. Ensure your HashiCorp Vault instance is running and has secrets populated at path `secret/gcs-storage-app/prod`:
   ```json
   {
     "gcs.projectId": "prod-gcp-project-id",
     "gcs.bucketName": "prod-bucket-name",
     "gcs.credentials.encodedKey": "prod-base64-service-account-key"
   }
   ```
2. Make sure the host has `VAULT_ADDR` and `VAULT_TOKEN` environment variables set.

### Execution Example
```bash
# Set Vault Address and Token
export VAULT_ADDR="http://your-vault-host:8200"
export VAULT_TOKEN="your-vault-access-token"

# Run Upload
java "-Dspring.profiles.active=prod" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload "file.zip"

# Run Download
java "-Dspring.profiles.active=prod" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar download "./downloads"
```
