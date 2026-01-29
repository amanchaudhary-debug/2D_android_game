package com.example.android_game;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import java.util.Random;

public class Enemy {

    private int x, y, radius = 50;
    private int speed = 12;

    public Enemy(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update() {
        x -= speed;

        if (x < -100) {
            reset();
        }
    }

    public void reset() {
        Random r = new Random();
        x = 1100;
        y = r.nextInt(900);
    }

    public void draw(Canvas canvas) {
        Paint p = new Paint();
        p.setColor(Color.RED);
        canvas.drawCircle(x, y, radius, p);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getRadius() { return radius; }
}
