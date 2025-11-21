package com.example.demo.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.example.demo.model.HighScore;

@Mapper
public interface HighScoreMapper {
    void insert(HighScore highScore);
    Integer selectMaxScore();
}
