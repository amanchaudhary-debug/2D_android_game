package com.example.android_game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.Random;

public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    private GameThread thread;
    private Player player;
    private ArrayList<Enemy> enemies;
    private int score = 0;
    private boolean isGameOver = false;

    // here I use Constructor used when created in JAVA (not in XML)
    public GameView(Context context) {
        super(context);
        initGame();
    }

    // now the Constructor is Required when using GameView inside xml
    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initGame();
    }

    // this is my common initialization method
    private void initGame() {
        getHolder().addCallback(this);

        player = new Player(150, 400);
        enemies = new ArrayList<>();

        Random random = new Random();
        for (int i = 0; i < 4; i++) {
            enemies.add(new Enemy(1000, random.nextInt(900)));
        }

        thread = new GameThread(getHolder(), this);
        setFocusable(true);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        thread.setRunning(true);
        thread.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {}

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);

        if (canvas == null) return;

        canvas.drawColor(Color.BLACK);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(60);

        // Score Show karega ye
        if (!isGameOver) {
            score++;
            canvas.drawText("Score: " + score, 50, 80, textPaint);
        }

        // Player
        player.draw(canvas);

        // Enemies
        for (Enemy e : enemies) {
            e.draw(canvas);
            e.update();

            if (player.isColliding(e)) {
                isGameOver = true;
            }
        }

        // Game Over
        if (isGameOver) {
            textPaint.setTextSize(90);
            canvas.drawText("GAME OVER", 260, 400, textPaint);
            canvas.drawText("Tap to Restart", 230, 520, textPaint);

            thread.setRunning(false);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (isGameOver) {
            resetGame();
        } else {
            player.setY((int) event.getY());
        }

        return true;
    }

    private void resetGame() {
        score = 0;
        isGameOver = false;
        player.setY(400);

        for (Enemy e : enemies) {
            e.reset();
        }

        thread = new GameThread(getHolder(), this);
        thread.setRunning(true);
        thread.start();
    }
}
