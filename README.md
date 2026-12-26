# Krikbuzz Live

Java 21, Spring Boot, PostgreSQL, native WebSocket.

## Run
Create a `krikbuzz` database, set `DB_PASSWORD`, run `KrikbuzzApplication`, open http://localhost:8080

## Done
Auth and roles, ball simulator, replay, live scoreboard, predictions, leaderboard.

## Assumptions
- `over` is 0-based, as in the ball feed.
- Only the next unstarted over can be predicted.
- "3 for the next one" means the neighbouring bucket.
- The prediction lock works for one server instance.

## AI
Set `GROQ_API_KEY` (optional `GROQ_MODEL`). Without it, commentary uses templates and moderation uses a word list.
Q&A: the model only classifies the question; Java calculates every number.
Commentary containing digits is discarded. Free-tier limits mean some balls use the template line.

## Pending
Deployment, 50-client test, API contract tests, innings summary.
