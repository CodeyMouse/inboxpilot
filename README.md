# InboxPilot

An email assistant built in Java that shows which emails need action.
Inspired by Mailpilot (github.com/Keer-thika/Mailpilot-assistant).

## Features
- Detects emails that need action
- Finds simple deadlines (today, tomorrow, weekdays, yyyy-mm-dd)
- Gives each email a priority score with reasons
- Flags emails waiting more than 2 days for a reply
- Shows pending tasks with a Done button

## Tools
Java 21, Spring Boot, SQLite, Gmail API (read-only), HTML and JavaScript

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

## How to run
1. Install JDK 21.
2. Create a Google Cloud project and enable the Gmail API.
3. Create a Desktop app OAuth client.
4. Save the file as `credentials.json` next to `pom.xml`.
5. Run `.\mvnw.cmd spring-boot:run`
6. Open http://localhost:8080

To run without Gmail, use `SampleEmailSource` in `DashboardController`.

## Limitations
- Rule-based, so it can miss tasks or flag wrong ones
- English keywords only
- Reads the latest 20 inbox emails
- Does not read times such as "5 PM"
