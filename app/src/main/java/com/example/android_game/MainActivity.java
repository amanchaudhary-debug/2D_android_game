package com.example.android_game;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);


        gameView = new GameView(this);
        root.addView(gameView);

        Button jumpBtn = new Button(this);
        jumpBtn.setText("JUMP");
        FrameLayout.LayoutParams jumpParams =
                new FrameLayout.LayoutParams(300, 180);
        jumpParams.leftMargin = 50;
        jumpParams.topMargin = 1000;
        jumpBtn.setLayoutParams(jumpParams);
        jumpBtn.setOnClickListener(v -> gameView.jump());
        root.addView(jumpBtn);

        Button restartBtn = new Button(this);
        restartBtn.setText("RESTART");
        FrameLayout.LayoutParams restartParams =
                new FrameLayout.LayoutParams(350, 180);
        restartParams.leftMargin = 400;
        restartParams.topMargin = 1000;
        restartBtn.setLayoutParams(restartParams);
        restartBtn.setOnClickListener(v -> gameView.restartGame());
        root.addView(restartBtn);

        setContentView(root);
    }

    class GameView extends View {

        Paint paint = new Paint();

        float playerX = 200;
        float playerY = 800;
        float radius = 50;

        float velocityY = 0;
        float gravity = 1.6f;

        boolean gameOver = false;

        int score = 0;
        int highScore = 0;

        float obstacleSpeed = 12;

        ArrayList<Obstacle> obstacles = new ArrayList<>();
        Random random = new Random();

        SharedPreferences prefs;

        public GameView(Context context) {
            super(context);

            prefs = context.getSharedPreferences("GAME_DATA", MODE_PRIVATE);
            highScore = prefs.getInt("HIGH_SCORE", 0);

            for (int i = 0; i < 3; i++) {
                obstacles.add(new Obstacle(1000 + i * 500));
            }

            post(gameLoop);
        }

        Runnable gameLoop = new Runnable() {
            @Override
            public void run() {
                if (!gameOver) {
                    update();
                    invalidate();
                    postDelayed(this, 30);
                }
            }
        };

        void update() {
            // Gravity
            velocityY += gravity;
            playerY += velocityY;

            if (playerY > 800) {
                playerY = 800;
                velocityY = 0;
            }

            // iss se hum difficulty increase kardege
            obstacleSpeed += 0.002f;

            for (Obstacle o : obstacles) {
                o.x -= obstacleSpeed;

                if (o.x + o.width < 0) {
                    o.x = 1200 + random.nextInt(400);
                    score++;

                    if (score > highScore) {
                        highScore = score;
                        prefs.edit().putInt("HIGH_SCORE", highScore).apply();
                    }
                }

                if (collision(o)) {
                    gameOver = true;
                    Toast.makeText(getContext(),
                            "Game Over!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        }

        boolean collision(Obstacle o) {
            float closestX = clamp(playerX, o.x, o.x + o.width);
            float closestY = clamp(playerY, o.y - o.height, o.y);

            float dx = playerX - closestX;
            float dy = playerY - closestY;

            return (dx * dx + dy * dy) < (radius * radius);
        }

        float clamp(float v, float min, float max) {
            return Math.max(min, Math.min(max, v));
        }

        void jump() {
            if (playerY >= 800 && !gameOver) {
                velocityY = -28;
            }
        }

        void restartGame() {
            score = 0;
            obstacleSpeed = 12;
            gameOver = false;
            playerY = 800;
            velocityY = 0;

            for (int i = 0; i < obstacles.size(); i++) {
                obstacles.get(i).x = 1000 + i * 500;
            }

            post(gameLoop);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(Color.CYAN);

            // Player
            paint.setColor(Color.RED);
            canvas.drawCircle(playerX, playerY, radius, paint);

            // Obstacles
            paint.setColor(Color.GREEN);
            for (Obstacle o : obstacles) {
                canvas.drawRect(o.x, o.y - o.height,
                        o.x + o.width, o.y, paint);
            }

            // Text
            paint.setColor(Color.BLACK);
            paint.setTextSize(50);
            canvas.drawText("Score: " + score, 40, 70, paint);
            canvas.drawText("High: " + highScore, 40, 130, paint);

            if (gameOver) {
                paint.setTextSize(80);
                canvas.drawText("GAME OVER", 250, 500, paint);
            }
        }

        class Obstacle {
            float x;
            float y = 800;
            float width = 60;
            float height = 100;

            Obstacle(float x) {
                this.x = x;
            }
        }
    }
}
