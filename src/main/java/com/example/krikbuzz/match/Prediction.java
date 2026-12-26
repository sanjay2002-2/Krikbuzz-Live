package com.example.krikbuzz.match;

import jakarta.persistence.*;

@Entity
@Table(name = "predictions", uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "cycle", "innings", "overNo"}))
public class Prediction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    Long userId;
    int cycle;
    int innings;
    int overNo;
    String bucket;
    Integer points; // null until the over finishes
}
