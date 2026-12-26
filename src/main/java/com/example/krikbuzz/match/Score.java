package com.example.krikbuzz.match;

/** Scorecard rules. Wides and no-balls add runs but are not legal balls. */
public record Score(int runs, int wickets, int legalBalls) {
    public static final Score ZERO = new Score(0, 0, 0);

    public Score add(int ballRuns, String extra, boolean wicket) {
        return new Score(runs + ballRuns, wickets + (wicket ? 1 : 0), legalBalls + (extra == null ? 1 : 0));
    }

    public String overs() { return legalBalls / 6 + "." + legalBalls % 6; }

    public double runRate() { return legalBalls == 0 ? 0 : Math.round(runs * 600.0 / legalBalls) / 100.0; }

    public boolean inningsOver() { return wickets >= 10 || legalBalls >= 120; }
}
