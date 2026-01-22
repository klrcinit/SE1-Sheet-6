package at.aau.serg.exercises.gamelogic.gameboard;

import java.util.List;
import java.util.Random;

public class GameBoard {

    private final Type[][] board;
    private final double[][] damageMultiplier, walkingmultiplier;
    private final List<Enemy> enemyList;

    public GameBoard(List<Enemy> enemies) {
        board = new Type[5][5];
        damageMultiplier = new double[5][5];
        walkingmultiplier = new double[5][5];

        enemyList = enemies;
        initialize(enemies);
    }

    private void initialize(List<Enemy> enemies) {
        Random random = new Random();
        initializeBoard(random);
        printBoard();
        placeEnemies(enemies, random);
    }

    private void initializeBoard(Random random) {
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                board[row][col] = Type.values()[random.nextInt(Type.values().length)];

                walkingmultiplier[row][col] = 1;
                damageMultiplier[row][col] = 1;

                switch (board[row][col]) {
                    case WOODS:
                        walkingmultiplier[row][col] = 0.7;
                        damageMultiplier[row][col] = 1.2;
                        break;
                    case SPECIAL:
                        damageMultiplier[row][col] = 2;
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private void printBoard() {
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                System.out.print(board[row][col] + ", ");
            }
            System.out.println();
        }
    }

    private void placeEnemies(List<Enemy> enemies, Random random) {
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);

            if (!enemy.isAlive()) {
                continue;
            }

            int x = random.nextInt(5);
            int y = random.nextInt(5);
            enemy.setPos(new Position(x, y));

            enemy.applyFieldMultipliers(damageMultiplier[x][y], walkingmultiplier[x][y]);
        }
    }


    // Enum for the field types
    public enum Type {
        GRASS,
        WOODS,
        ROCK,
        SPECIAL
    }

}

