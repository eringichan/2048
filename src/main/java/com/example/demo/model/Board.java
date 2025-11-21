package com.example.demo.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import lombok.Data;

@Data
public class Board {
    private static final int SIZE = 4;
    private int[][] grid = new int[SIZE][SIZE];
    private int score = 0;
    private Random rand = new Random();
    private int highTile = 0;
    
    public int getHighTile() { return highTile; }

    public Board() {
        addRandomTile();
        addRandomTile();
        updateHighTile(); 
    }

    
    // 目標設定
    public int getNextTarget() {
        int max = getMaxTile();
        if (max < 128) return 128;
        return max * 2;
    }
    
    public int getMaxTile() {
        int max = 0;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] > max) {
                    max = grid[i][j];
                }
            }
        }
        return max;
    }
    
    // 目標達成メッセージ
    private int justAchieved = 0;

    public int getJustAchieved() {
        return justAchieved;
    }
    
    // 達成メッセージの表示回数 
    public int consumeJustAchieved() {
        int tmp = justAchieved;
        justAchieved = 0;
        return tmp;
    }
    
    private int[][] previousGrid = new int[SIZE][SIZE];

    private void savePreviousState() {
        for (int i = 0; i < SIZE; i++) {
            previousGrid[i] = Arrays.copyOf(grid[i], SIZE);
        }
    }

    public int[][] getPreviousGrid() {
        return previousGrid;
    }


    
    


    // 移動処理
    public void move(String dir) {
    	savePreviousState(); 
        boolean moved = false;
        switch (dir) {
            case "left" -> moved = moveLeft();
            case "right" -> moved = moveRight();
            case "up" -> moved = moveUp();
            case "down" -> moved = moveDown();
        }
        if (moved) addRandomTile();
        
        updateHighTile();; //最大タイル更新
    }
    
    // 最大タイルを計算して highTile に反映するユーティリティ
    private void updateHighTile() {
        int currentMax = 0;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] > currentMax) currentMax = grid[i][j];
            }
        }
        if (currentMax > highTile) {
            highTile = currentMax;
        }
    }


    // --- 左移動 ---
    private boolean moveLeft() {
        boolean moved = false;
        for (int i = 0; i < SIZE; i++) {
            int[] newRow = compressAndMerge(grid[i]);
            if (!Arrays.equals(newRow, grid[i])) {
                grid[i] = newRow;
                moved = true;
            }
        }
        return moved;
    }

    // --- 右移動 ---
    private boolean moveRight() {
        boolean moved = false;
        for (int i = 0; i < SIZE; i++) {
            int[] reversed = reverse(grid[i]);
            int[] newRow = compressAndMerge(reversed);
            newRow = reverse(newRow);
            if (!Arrays.equals(newRow, grid[i])) {
                grid[i] = newRow;
                moved = true;
            }
        }
        return moved;
    }

    // --- 上移動 ---
    private boolean moveUp() {
        boolean moved = false;
        for (int j = 0; j < SIZE; j++) {
            int[] col = new int[SIZE];
            for (int i = 0; i < SIZE; i++) col[i] = grid[i][j];
            int[] newCol = compressAndMerge(col);
            for (int i = 0; i < SIZE; i++) {
                if (grid[i][j] != newCol[i]) moved = true;
                grid[i][j] = newCol[i];
            }
        }
        return moved;
    }

    // --- 下移動 ---
    private boolean moveDown() {
        boolean moved = false;
        for (int j = 0; j < SIZE; j++) {
            int[] col = new int[SIZE];
            for (int i = 0; i < SIZE; i++) col[i] = grid[i][j];
            int[] reversed = reverse(col);
            int[] newCol = compressAndMerge(reversed);
            newCol = reverse(newCol);
            for (int i = 0; i < SIZE; i++) {
                if (grid[i][j] != newCol[i]) moved = true;
                grid[i][j] = newCol[i];
            }
        }
        return moved;
    }

    // 圧縮＋合体処理
    private int[] compressAndMerge(int[] line) {
        List<Integer> list = new ArrayList<>();
        for (int n : line) if (n != 0) list.add(n);

        for (int i = 0; i < list.size() - 1; i++) {
            if (list.get(i).equals(list.get(i + 1))) {
                int merged = list.get(i) * 2;
                list.set(i, merged);
                score += merged;

                // 達成チェック
                if (merged >= getNextTarget() && justAchieved < merged) {
                    justAchieved = merged;
                }


                list.remove(i + 1);
            }
        }

        while (list.size() < SIZE) list.add(0);
        return list.stream().mapToInt(Integer::intValue).toArray();
    }


    // 配列を逆順にする
    private int[] reverse(int[] arr) {
        int[] newArr = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            newArr[i] = arr[arr.length - 1 - i];
        }
        return newArr;
    }

    // 新しいタイルを追加
    private void addRandomTile() {
        List<int[]> empty = new ArrayList<>();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == 0) empty.add(new int[]{i, j});
            }
        }
        if (!empty.isEmpty()) {
            int[] pos = empty.get(rand.nextInt(empty.size()));
            grid[pos[0]][pos[1]] = rand.nextDouble() < 0.9 ? 2 : 4;
        }
    }
    
    public boolean isGameOver() {
        // 空きマスがあるならまだ続けられる
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == 0) return false;
            }
        }

        // 横方向で合体できるか
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE - 1; j++) {
                if (grid[i][j] == grid[i][j + 1]) return false;
            }
        }

        // 縦方向で合体できるか
        for (int j = 0; j < SIZE; j++) {
            for (int i = 0; i < SIZE - 1; i++) {
                if (grid[i][j] == grid[i + 1][j]) return false;
            }
        }

        // 空きも合体もできない → ゲームオーバー
        return true;
    }
    
    

}
