package com.example.snakedemo;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.LinkedList;
import java.util.Random;

public class Main extends Application {

    private static final int TILE_SIZE = 20;
    private static final int WIDTH = 600;
    private static final int HEIGHT = 400;

    private LinkedList<Rectangle> snake;
    private Rectangle food;
    private boolean gameOver;
    private KeyCode currentDirection = KeyCode.RIGHT;
    private Timeline timeline;
    private Random random;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        Pane root = new Pane();
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        random = new Random();
        snake = new LinkedList<>();
        gameOver = false;

        // Initialize snake body
        Rectangle head = new Rectangle(TILE_SIZE, TILE_SIZE, Color.GREEN);
        head.setX(WIDTH / 2);
        head.setY(HEIGHT / 2);
        snake.add(head);
        root.getChildren().add(head);

        // Add snake's tail
        for (int i = 1; i < 5; i++) {
            Rectangle tail = new Rectangle(TILE_SIZE, TILE_SIZE, Color.DARKGREEN);
            tail.setX(WIDTH / 2 - i * TILE_SIZE);
            tail.setY(HEIGHT / 2);
            snake.add(tail);
            root.getChildren().add(tail);
        }

        // Initialize food
        food = new Rectangle(TILE_SIZE, TILE_SIZE, Color.RED);
        spawnFood(root);

        // Set up key event handlers for movement
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.UP && currentDirection != KeyCode.DOWN) {
                currentDirection = KeyCode.UP;
            } else if (event.getCode() == KeyCode.DOWN && currentDirection != KeyCode.UP) {
                currentDirection = KeyCode.DOWN;
            } else if (event.getCode() == KeyCode.LEFT && currentDirection != KeyCode.RIGHT) {
                currentDirection = KeyCode.LEFT;
            } else if (event.getCode() == KeyCode.RIGHT && currentDirection != KeyCode.LEFT) {
                currentDirection = KeyCode.RIGHT;
            }
        });

        // Game loop (animation)
        timeline = new Timeline(new KeyFrame(Duration.millis(100), e -> gameLoop(root)));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        primaryStage.setTitle("Snake Game");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void gameLoop(Pane root) {
        if (gameOver) {
            timeline.stop();
            return;
        }

        // Move the snake's head
        Rectangle head = snake.getFirst();
        double newX = head.getX();
        double newY = head.getY();

        switch (currentDirection) {
            case UP -> newY -= TILE_SIZE;
            case DOWN -> newY += TILE_SIZE;
            case LEFT -> newX -= TILE_SIZE;
            case RIGHT -> newX += TILE_SIZE;
        }

        // Check collision with wall
        if (newX < 0 || newX >= WIDTH || newY < 0 || newY >= HEIGHT) {
            gameOver = true;
            return;
        }

        // Check collision with itself
        for (Rectangle segment : snake) {
            if (segment.getX() == newX && segment.getY() == newY) {
                gameOver = true;
                return;
            }
        }

        // Move the snake
        Rectangle newHead = new Rectangle(TILE_SIZE, TILE_SIZE, Color.GREEN);
        newHead.setX(newX);
        newHead.setY(newY);
        snake.addFirst(newHead);
        root.getChildren().add(newHead);

        // Check if the snake eats the food
        if (newHead.getX() == food.getX() && newHead.getY() == food.getY()) {
            // Spawn new food and extend snake
            spawnFood(root);
        } else {
            // Remove the tail
            Rectangle tail = snake.removeLast();
            root.getChildren().remove(tail);
        }
    }

    private void spawnFood(Pane root) {
        int x = random.nextInt(WIDTH / TILE_SIZE) * TILE_SIZE;
        int y = random.nextInt(HEIGHT / TILE_SIZE) * TILE_SIZE;

        food.setX(x);
        food.setY(y);
        root.getChildren().remove(food);  // Remove old food before adding new
        root.getChildren().add(food);  // Add new food
    }
}
