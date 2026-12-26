package com.example.krikbuzz;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(unique = true, nullable = false) String email;
    @Column(nullable = false) String passwordHash;
    @Column(nullable = false) String name;
    @Column(nullable = false) String role = "fan";
}
