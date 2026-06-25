# Setup & Execution Guide: GCS Storage CLI

This guide walks you through setting up Google Cloud Platform (GCP), authenticating locally via Google Cloud SDK (ADC), building the Java 21 compatible CLI, and running upload/download commands.

---

## 📋 Prerequisites
Make sure you have the following installed on your machine:
* **Java 21+** (JDK 21 or JDK 26)
* **Maven 3.9+**
* **Google Cloud SDK (gcloud CLI)** (Required for local authentication)

---

## 🛠️ Step 1: Google Cloud Platform (GCP) Setup (Via Console UI)

You need a GCP Project and a GCS Bucket to upload and download files.

### 1.1 Create a GCS Bucket
1. Open the [Google Cloud Console](https://console.cloud.google.com/) and sign in.
2. Select your project (e.g., `project-844a751a-8ade-4d86-907`) from the project dropdown at the top.
3. Open the navigation menu `☰` (top-left), hover over **Cloud Storage**, and click **Buckets**.
4. Click the **➕ CREATE** button near the top.
5. **Name your bucket**: Enter a unique name (e.g., `manish-test-local`). Click **CONTINUE**.
6. **Location type**: Select **Region** (e.g., `us-central1`). Click **CONTINUE**.
7. **Storage class**: Select **Standard**. Click **CONTINUE**.
8. **Access Control**: Select **Uniform** and check **Enforce public access prevention on this bucket**. Click **CONTINUE**.
9. **Protection**: Leave Google-managed encryption selected and click **CREATE** (Confirm the public warning if prompted).

### 1.2 Grant Bucket Permissions to your User Account
1. Inside your GCS Bucket detail page, click the **PERMISSIONS** tab.
2. Click the **GRANT ACCESS** button.
3. Under **New principals**, enter your Google Account email address (the one you use to sign into GCP).
4. Under **Select a role**, choose **Storage Object Admin** (`roles/storage.objectAdmin`).
5. Click **SAVE**.

---

## 🔒 Step 2: Local Developer Authentication (ADC)

This application authenticates locally using **Application Default Credentials (ADC)**. This means you do not need to download or handle static Service Account keys.

1. **Install Google Cloud SDK**: If not installed, download it from [Google Cloud SDK](https://cloud.google.com/sdk/docs/install).
2. **Login to ADC**: Run this command in your PowerShell/Terminal:
   ```bash
   gcloud auth application-default login
   ```
   *This opens a browser window. Log in using your Google account that has permissions on the bucket.*

---

## ⚙️ Step 3: Configure your `.env` File
Open the **[.env](file:///d:/Git%20Hub/gcs-storage-app/.env)** file at the root of the project and set the values:
```properties
# ── GCP Configuration ──────────────────────────────────────────────────
GCS_PROJECT_ID=project-844a751a-8ade-4d86-907
GCS_BUCKET_NAME=manish-test-local

# Set true to authenticate via user login credentials (gcloud SDK)
GCS_USE_ADC=true
```

---

## 🏗️ Step 4: Build the CLI Application
Compile and package the standalone fat JAR targeting Java 21 compatibility:
```bash
mvn clean package -DskipTests
```
This generates the executable JAR at: `target/gcs-storage-app-1.0.0-SNAPSHOT.jar`

---

## 🚀 Step 5: Run the CLI Commands (PowerShell)

Because PowerShell intercepts the `-D` flags, you must wrap them in **double quotes** when executing the command.

### 5.1 Upload a ZIP file
Creates a unique object key structured by timestamp (`zips/yyyy/MM/yyyy-MM-dd-HHmmss-SSS_filename.zip`):
```powershell
java "-Dspring.profiles.active=local" "-Dspring.cloud.vault.enabled=false" "-Dgcs.credentials.use-application-default=true" "-Dgcs.project-id=project-844a751a-8ade-4d86-907" "-Dgcs.bucket-name=manish-test-local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload "C:\Users\MANISH\OneDrive\Desktop\manish-test.zip"
```

### 5.2 Download all files
Downloads all ZIP archives from the bucket, mirroring GCS folder structure:
```powershell
java "-Dspring.profiles.active=local" "-Dspring.cloud.vault.enabled=false" "-Dgcs.credentials.use-application-default=true" "-Dgcs.project-id=project-844a751a-8ade-4d86-907" "-Dgcs.bucket-name=manish-test-local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar download "C:\\Users\\MANISH\\OneDrive\\Desktop\\downloads"
```

---

## 💻 Step 6: Standalone Deployment (No Google Cloud SDK / No Files required)

If you need to distribute the `.jar` to a standalone machine or server where you **cannot install the Google Cloud CLI (`gcloud`) or write JSON key files to disk**, you can run the application using a Base64-encoded Service Account JSON key passed directly as an argument or environment variable.

### 6.1 Generate a Base64-Encoded Key
1. Go to the [GCP IAM & Admin > Service Accounts Console](https://console.cloud.google.com/iam-admin/serviceaccounts).
2. Create or select a Service Account with the **Storage Object Admin** or **Storage Object Creator** role.
3. Click the **Keys** tab, click **Add Key > Create new key**, select **JSON**, and download the key file (e.g. `key.json`).
4. Convert this file to a Base64 string:
   * **Windows (PowerShell)**:
     ```powershell
     [Convert]::ToBase64String([System.IO.File]::ReadAllBytes("path\\to\\key.json"))
     ```
   * **Linux/macOS**:
     ```bash
     base64 -w 0 path/to/key.json
     ```

### 6.2 Run the Application using the Encoded Key
Copy only the `gcs-storage-app-1.0.0-SNAPSHOT.jar` to the target machine and execute it:

* **Upload using Command Parameter**:
  ```powershell
  java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar upload "C:\\path\\to\\your-file.zip" --gcs.credentials.encoded-key="<YOUR_BASE64_STRING>"
  ```

* **Download using Environment Variable**:
  First, set the environment variable on the target machine:
  * **Windows Cmd**: `set GCS_CREDENTIALS_ENCODED_KEY=<YOUR_BASE64_STRING>`
  * **Windows PowerShell**: `$env:GCS_CREDENTIALS_ENCODED_KEY="<YOUR_BASE64_STRING>"`
  * **Linux/macOS**: `export GCS_CREDENTIALS_ENCODED_KEY="<YOUR_BASE64_STRING>"`

  Then execute:
  ```bash
  java "-Dspring.profiles.active=local" -jar target/gcs-storage-app-1.0.0-SNAPSHOT.jar download "./downloads"
  ```
```
