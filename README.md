# WhatsApp Chatbot Backend Simulation

> A production-ready **Spring Boot 3** application that simulates a WhatsApp chatbot webhook.  
> Built with **Java 21**, **Gradle (Kotlin DSL)**, **H2 in-memory database**, and **Lombok**.  
> Deployable to **Render** via a multi-stage Docker image.

---

## 📐 Architecture

```
POST /webhook (JSON)
        │
        ▼
WebhookController          ← HTTP layer (Spring MVC @RestController)
        │
        ▼
ChatbotService             ← Business logic (reply generation + DB persistence)
        │
        ├── generateReply()   → switch-expression on message text
        └── persistMessage()  → saves to H2 via MessageLogRepository
                │
                ▼
        MessageLogRepository  ← Spring Data JPA interface
                │
                ▼
        MessageLog (Entity)   ← H2 `message_log` table
```

### Database Schema — `message_log`

| Column            | Type          | Constraints                  |
|-------------------|---------------|------------------------------|
| `id`              | BIGINT        | PK, auto-increment           |
| `sender`          | VARCHAR(255)  | NOT NULL                     |
| `message_content` | TEXT          | NOT NULL                     |
| `response_sent`   | TEXT          | NOT NULL                     |
| `timestamp`       | TIMESTAMP     | NOT NULL, set on INSERT       |

---

## 🚀 Running Locally

### Prerequisites
- **JDK 21** ([Eclipse Temurin](https://adoptium.net/))
- **Gradle 8+** (or use the wrapper `./gradlew`)

### Start the application

```bash
# From the project root
./gradlew bootRun
```

The server starts on **http://localhost:8080**.

---

## 🧪 Testing the Webhook with cURL

### 1. Health check (GET)

```bash
curl -X GET http://localhost:8080/webhook
```

**Expected response:**
```json
{"status":"Chatbot webhook is active"}
```

---

### 2. Send a greeting — "Hi"

```bash
curl -X POST http://localhost:8080/webhook \
     -H "Content-Type: application/json" \
     -d '{"sender": "+1234567890", "text": "Hi"}'
```

**Expected response:**
```json
{
  "recipient": "+1234567890",
  "text": "Hello! 👋 How can I help you today?"
}
```

---

### 3. Send a farewell — "Bye"

```bash
curl -X POST http://localhost:8080/webhook \
     -H "Content-Type: application/json" \
     -d '{"sender": "+1234567890", "text": "Bye"}'
```

**Expected response:**
```json
{
  "recipient": "+1234567890",
  "text": "Goodbye! 👋 Have a great day!"
}
```

---

### 4. Send an unknown message

```bash
curl -X POST http://localhost:8080/webhook \
     -H "Content-Type: application/json" \
     -d '{"sender": "+9876543210", "text": "What are your hours?"}'
```

**Expected response:**
```json
{
  "recipient": "+9876543210",
  "text": "Message received. ✅ Our team will get back to you shortly."
}
```

---

### 5. Send a help request

```bash
curl -X POST http://localhost:8080/webhook \
     -H "Content-Type: application/json" \
     -d '{"sender": "+1111111111", "text": "help"}'
```

---

### Windows PowerShell equivalent

```powershell
Invoke-RestMethod -Uri http://localhost:8080/webhook `
    -Method POST `
    -ContentType "application/json" `
    -Body '{"sender": "+1234567890", "text": "Hi"}'
```

---

## 🗃️ Viewing Message Logs in the H2 Console

1. Start the application (`./gradlew bootRun`).
2. Open your browser at: **http://localhost:8080/h2-console**

| Field          | Value                                 |
|----------------|---------------------------------------|
| JDBC URL       | `jdbc:h2:mem:chatbotdb`               |
| Username       | `sa`                                  |
| Password       | *(leave blank)*                       |

3. Click **Connect**.
4. Run the query:

```sql
SELECT * FROM MESSAGE_LOG ORDER BY TIMESTAMP DESC;
```

You will see every request/response pair that has been processed since startup.

### ✨ Option B — Easy Browser Viewer (New!)
If you want to skip the database console login, just go to:
**[http://localhost:8080/logs](http://localhost:8080/logs)**

This will return all message logs as a clean JSON list directly in your browser.

> ⚠️ **Note:** H2 is an **in-memory** database. All data is lost when the application stops. This is by design for a simulation environment.

---

## 🐳 Docker — Build & Run Locally

### Build the image

```bash
docker build -t whatsapp-chatbot-backend:latest .
```

### Run the container

```bash
docker run -p 8080:8080 --name chatbot whatsapp-chatbot-backend:latest
```

### Stop & remove

```bash
docker stop chatbot && docker rm chatbot
```

---

## ☁️ Deploying to Render

### Option A — Blueprint (recommended, one-click)

1. Push this repository to **GitHub**.
2. Go to [https://dashboard.render.com](https://dashboard.render.com) → **New** → **Blueprint**.
3. Connect your GitHub repository.
4. Render automatically detects `render.yaml` and provisions the service.
5. Wait ~3 minutes for the first deploy to complete.
6. Your webhook URL will be: `https://<your-service>.onrender.com/webhook`

### Option B — Manual Docker deploy

1. In the Render dashboard click **New** → **Web Service**.
2. Choose **Docker** as the runtime.
3. Set **Dockerfile Path** to `./Dockerfile`.
4. Set **Port** to `8080`.
5. Add environment variable `SPRING_PROFILES_ACTIVE=default`.
6. Click **Deploy**.

### Post-deploy cURL test

```bash
curl -X POST https://<your-service>.onrender.com/webhook \
     -H "Content-Type: application/json" \
     -d '{"sender": "+1234567890", "text": "Hi"}'
```

> 💡 On Render's free tier the service **spins down after 15 minutes of inactivity**. The first request after sleep may take ~30 seconds to respond as it spins back up.

---

## 📁 Project Structure

```
whatsapp-chatbot-backend/
├── build.gradle.kts
├── settings.gradle.kts
├── Dockerfile
├── render.yaml
├── README.md
└── src/
    └── main/
        ├── java/com/chatbot/
        │   ├── ChatbotApplication.java
        │   ├── controller/
        │   │   └── WebhookController.java
        │   ├── service/
        │   │   └── ChatbotService.java
        │   ├── repository/
        │   │   └── MessageLogRepository.java
        │   ├── entity/
        │   │   └── MessageLog.java
        │   └── dto/
        │       ├── WhatsAppRequest.java
        │       └── WhatsAppResponse.java
        └── resources/
            └── application.properties
```

---

## 🤖 Supported Commands

| Message (case-insensitive) | Bot Response                                             |
|----------------------------|----------------------------------------------------------|
| `hi`, `hello`, `hey`       | `Hello! 👋 How can I help you today?`                   |
| `bye`, `goodbye`, `see you`| `Goodbye! 👋 Have a great day!`                          |
| `help`                     | Shows list of supported commands                         |
| *anything else*            | `Message received. ✅ Our team will get back to you shortly.` |
| `GET /logs`                | View all saved messages as JSON list                     |
| `GET /`                    | View the beautiful system landing page                   |

---

## 🛠️ Tech Stack

| Technology          | Version | Purpose                          |
|---------------------|---------|----------------------------------|
| Java                | 21      | Language (switch expressions)    |
| Spring Boot         | 3.2.5   | Web framework + auto-config      |
| Spring Data JPA     | 3.2.x   | ORM / repository layer           |
| H2 Database         | 2.x     | In-memory SQL for dev/simul.     |
| Lombok              | 1.18.x  | Boilerplate reduction            |
| Gradle (Kotlin DSL) | 8.7     | Build system                     |
| Eclipse Temurin     | 21 JRE  | Docker runtime image             |
| Render              | —       | Cloud deployment platform        |
