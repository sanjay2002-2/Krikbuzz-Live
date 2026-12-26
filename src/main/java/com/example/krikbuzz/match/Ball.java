package com.example.krikbuzz.match;

import jakarta.persistence.*;

@Entity
@Table(name = "balls", uniqueConstraints = @UniqueConstraint(columnNames = {"matchId", "seq"}))
public class Ball {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    String matchId;
    long seq;
    int cycle;          // how many times the demo match has restarted
    int innings;
    int overNo;         // starts at 0
    int ballNo;         // position in the over
    String batter;
    String bowler;
    int runs;           // includes the extra run
    int batRuns;
    String extra;       // null, "WIDE" or "NOBALL"
    boolean wicket;
    int strikerIdx;     // who faces the next ball
    int nonStrikerIdx;
    int totalRuns;
    int wickets;
    int legalBalls;
    @Column(length = 250) String commentary;
    Integer target;     // only in the second innings

    Score score() { return new Score(totalRuns, wickets, legalBalls); }
}
