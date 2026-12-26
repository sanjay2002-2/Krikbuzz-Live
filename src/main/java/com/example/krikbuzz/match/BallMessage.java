package com.example.krikbuzz.match;

/** What clients receive, over both REST and WebSocket. */
public record BallMessage(String type, long seq, String matchId, int innings, int over, int ball,
        String battingTeam, String batter, String bowler, int runs, String extra, boolean wicket,
        int totalRuns, int wickets, String overs, double runRate, Integer target, String commentary) {

    static BallMessage of(Ball b) {
        Score s = b.score();
        return new BallMessage("ball", b.seq, b.matchId, b.innings, b.overNo, b.ballNo,
                Teams.name(b.innings), b.batter, b.bowler, b.runs, b.extra, b.wicket,
                s.runs(), s.wickets(), s.overs(), s.runRate(), b.target, b.commentary);
    }
}
