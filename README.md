# Krikbuzz Live

A real-time cricket match centre built with Java 21, Spring Boot, PostgreSQL and native WebSocket.

**Live:** https://krikbuzz-live-uyms.onrender.com

## Run locally
Create a `krikbuzz` database, set `DB_PASSWORD`, run `KrikbuzzApplication`, then open http://localhost:8080

## Done
- Auth with fan and admin roles
- Ball simulator, live scoreboard and reconnect replay
- Predictions and leaderboard
- Fan chat with rate limit and moderation
- AI commentary and "Ask the match"
- Responsive dark UI, deployed with Docker on Render

## Assumptions
- `over` is 0-based, as in the ball feed.
- Only the next unstarted over can be predicted.
- "3 for the next one" means the neighbouring bucket.
- The prediction lock and rate limit work for one server instance.

## AI
Set `GROQ_API_KEY` (optional `GROQ_MODEL`). Without it, commentary uses templates and moderation uses a word list.
For Q&A, the model only classifies the question and Java calculates every number.
Commentary containing digits is discarded. Free-tier limits mean some balls use the template line.

## Pending
50-client test, API contract tests, innings summary, Redis scaling.
