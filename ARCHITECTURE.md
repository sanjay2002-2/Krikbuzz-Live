# Krikbuzz Live: Architecture

One Spring Boot app (Java 21) serves the web page, REST API and WebSocket. Data is in PostgreSQL. Groq provides the LLM.

## Diagram

```mermaid
flowchart LR
  B[Browser] -->|REST| API[Controllers + Spring Security]
  B <-->|WebSocket /ws| HUB[LiveHub]
  SIM[Simulator, every 2 s] -->|1. save ball| DB[(PostgreSQL)]
  SIM -->|2. broadcast| HUB
  SIM -->|3. queue| COM[Commentator thread]
  SIM -->|score finished over| PRED[PredictionService]
  HUB -->|replay missed balls| DB
  API --> DB
  PRED --> DB
  COM --> LLM[Groq]
  COM -->|commentary message| HUB
  API -->|moderation, question type| LLM
```

## Data model

```mermaid
erDiagram
  USERS ||--o{ PREDICTIONS : makes
  USERS ||--o{ CHAT_MESSAGES : sends
  USERS {
    long id
    string email UK
    string passwordHash
    string name
    string role
  }
  BALLS {
    long id
    string matchId
    long seq
    int cycle
    int innings
    int overNo
    int ballNo
    string batter
    string bowler
    int runs
    int batRuns
    string extra
    boolean wicket
    int totalRuns
    int wickets
    int legalBalls
    int target
    string commentary
  }
  PREDICTIONS {
    long id
    long userId
    int cycle
    int innings
    int overNo
    string bucket
    int points
  }
  CHAT_MESSAGES {
    long id
    long userId
    string name
    string text
  }
```

- `balls` is unique on (`matchId`, `seq`). It also stores `strikerIdx` and `nonStrikerIdx` for the simulator.
- `predictions` is unique on (`userId`, `cycle`, `innings`, `overNo`). `cycle` counts restarts of the demo match.
- The user links are by `userId`; no foreign keys are declared.

## Key flows

**Reconnect:** the client sends its last `seq`. It joins the live list first, then missed balls are read from the database. Live balls wait in its queue, and duplicates are skipped.

**Predictions:** only the next unstarted over is open. A lock shared with the simulator prevents the over starting during a save.

**Ask the match:** the LLM only picks the question type. Java calculates the numbers from stored balls.

## Trade-offs

| Choice | Why | Cost |
|---|---|---|
| One app instance | Quick to build and deploy | Single point of failure. Lock and rate limit are in memory |
| No Redis | Not needed for one instance | Cannot scale WebSockets out |
| Native WebSocket | Matches the required contract | Fan-out and reconnect are our own code |
| Queue and virtual thread per client | A slow client does not delay others | Memory per client. Over 500 queued messages disconnects it |
| Running score stored on each ball | Each message is self-contained | Duplicated data |
| Plain HTML and JavaScript | One project, one deployment | Harder to grow. A refresh logs the user out |
| Moderation before saving | Abuse never appears | Chat waits for the LLM. If it fails, only a small word list applies |
| Template commentary fallback | Every ball gets a line despite API limits | Many lines may not be AI written |

## Limitations

- The 50-client, 1 second target has not been load tested yet.
- Replay size is not limited, and stored balls grow forever.
- `ddl-auto=update` is used instead of database migrations.
- No API contract tests, innings summary or Redis scaling.

## Scaling to 100,000 fans

Run several instances with Redis pub/sub, run only one simulator, share the locks and rate limits, cache recent balls and limit replay.
