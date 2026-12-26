package com.example.krikbuzz.match;

import java.util.List;

/** Fictional demo teams. */
final class Teams {
    private static final List<String> A = List.of("Arjun Rao", "Kabir Sen", "Rohan Das", "Vikram Nair",
            "Aman Gill", "Dev Malik", "Nikhil Roy", "Sameer Khan", "Irfan Ali", "Yash Jain", "Tarun Bose");
    private static final List<String> B = List.of("Karan Shah", "Ravi Iyer", "Manav Sethi", "Adil Sheikh",
            "Pranav Kulkarni", "Harsh Vora", "Zaid Mirza", "Naveen Pillai", "Gaurav Bedi", "Lokesh Reddy", "Omkar Patil");

    static String name(int innings) { return innings == 1 ? "Kolkata Comets" : "Mumbai Mariners"; }
    static String batter(int innings, int i) { return (innings == 1 ? A : B).get(i); }
    static String bowler(int innings, int over) { return (innings == 1 ? B : A).get(6 + over % 5); }
}
