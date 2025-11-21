package com.example.demo.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Board;
import com.example.demo.service.GameService;

@RestController
@RequestMapping("/api/game")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public Map<String, Object> state() {
        Board b = gameService.getBoard();
        Map<String, Object> result = new HashMap<>();
        result.put("grid", b.getGrid());
        result.put("prevGrid", b.getPreviousGrid());
        result.put("score", b.getScore());
        result.put("highScore", gameService.getHighScore());
        result.put("gameOver", b.isGameOver());
        result.put("nextTarget", b.getNextTarget());
        result.put("justAchieved", b.consumeJustAchieved());
        result.put("highTile", gameService.getHighTile());
        return result;
    }




    @PostMapping("/move")
    public Map<String, Object> move(@RequestParam String dir) {
        gameService.move(dir);
        return state();
    }

    @PostMapping("/reset")
    public Map<String, Object> reset() {
        gameService.reset();
        return state();
    }
    
    @Controller
    public class PageController {
        @GetMapping("/")
        public String gamePage() {
            return "game"; // templates/game.html を表示
        }
    }
    
    
    
    
}
