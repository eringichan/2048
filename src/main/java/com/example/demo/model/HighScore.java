package com.example.demo.model;

import lombok.Data;

@Data
public class HighScore {
    private int id;
    private int score;

    public HighScore() {}
    public HighScore(int score) { this.score = score; }

}
