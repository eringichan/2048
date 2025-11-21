//package com.example.demo.service;
//
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.example.demo.mapper.HighScoreMapper;
//import com.example.demo.mapper.HighTileMapper;
//import com.example.demo.model.Board;
//import com.example.demo.model.HighScore;
//
//import lombok.RequiredArgsConstructor;
//
//@Service
//@RequiredArgsConstructor
//public class GameService {
//    private Board board = new Board();
//    private final HighScoreMapper highScoreMapper;
//    private final HighTileMapper highTileMapper;
//
//
//    public Board getBoard() { return board; }
//    public int getHighScore() { return highScoreMapper.selectMaxScore(); }
//
//    @Transactional
//    public void move(String dir) {
//        board.move(dir);
//        if (board.getScore() > getHighScore()) {
//            highScoreMapper.insert(new HighScore(board.getScore()));
//        }
//    }
//
//    public void reset() {
//        board = new Board();
//    }
//    
//    
//}
package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.mapper.HighScoreMapper;
import com.example.demo.mapper.HighTileMapper;
import com.example.demo.model.Board;
import com.example.demo.model.HighScore;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GameService {

    private Board board = new Board();
    private final HighScoreMapper highScoreMapper;
    private final HighTileMapper highTileMapper;

    // 現在のボード取得
    public Board getBoard() {
        return board;
    }

    // 現在のハイスコア（DBから）
    public int getHighScore() {
        return highScoreMapper.selectMaxScore();
    }

    // 現在のハイタイル（DBから）
    public int getHighTile() {
        return highTileMapper.selectMaxTile();
    }

    // --- 移動処理 ---
    @Transactional
    public void move(String dir) {
        board.move(dir);

        // スコア更新チェック
        if (board.getScore() > getHighScore()) {
            highScoreMapper.insert(new HighScore(board.getScore()));
        }

        // ハイタイル更新チェック
        int currentTile = board.getHighTile();
        if (currentTile > getHighTile()) {
            highTileMapper.insert(currentTile);
        }
    }

    // --- ゲームリセット ---
    public void reset() {
        board = new Board();
    }
}
