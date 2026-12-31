# InboxPilot

An email assistant built in Java that shows which emails need action.
Inspired by Mailpilot (github.com/Keer-thika/Mailpilot-assistant).

## Features
- Google sign-in (OAuth2) with per-user dashboards
- Detects emails that need action
- Finds simple deadlines (today, tomorrow, weekdays, yyyy-mm-dd)
- Gives each email a priority score with reasons
- Flags emails waiting more than 2 days for a reply
- Shows pending tasks with a Done button, saved per user

## Tools
Java 21, Spring Boot, Spring Security (OAuth2), SQLite (local) / PostgreSQL (Neon), Gmail API (read-only), Docker, Render, HTML and JavaScript

## OOP design
| Concept | Where |
|---|---|
| Encapsulation | Email, Analysis, Task |
| Abstraction | Agent and EmailSource interfaces |
| Polymorphism | Pipeline runs every Agent the same way |
| Composition | Pipeline has a list of agents |

```mermaid
classDiagram
    Agent <|.. SummaryAgent
    Agent <|.. TaskAgent
    Agent <|.. DeadlineAgent
    Agent <|.. PriorityAgent
    Agent <|.. PendingReplyAgent
    EmailSource <|.. SampleEmailSource
    EmailSource <|.. GmailEmailSource
    Pipeline o-- Agent
```

## How to run locally
1. Install JDK 21.
2. Create a Google Cloud project, enable the Gmail API, and create a **Web application** OAuth client with redirect URI `http://localhost:8080/login/oauth2/code/google`.
3. Set your OAuth environment variables and run:
   ```powershell
   $env:GOOGLE_CLIENT_ID="your-client-id"
   $env:GOOGLE_CLIENT_SECRET="your-client-secret"
   .\mvnw.cmd spring-boot:run
   ```
4. Open http://localhost:8080 and sign in with Google.

## Deployment (Render + PostgreSQL)
- Built with `Dockerfile` and hosted on Render.
- Set `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `DB_URL` (PostgreSQL JDBC URL), and `TZ=Asia/Dhaka` as environment variables.
- Add `https://YOUR-APP.onrender.com/login/oauth2/code/google` to the Google OAuth client's authorized redirect URIs.

## Limitations
- Rule-based, so it can miss tasks or flag wrong ones
- English keywords only
- Reads the latest 20 inbox emails
- Does not read times such as "5 PM"
