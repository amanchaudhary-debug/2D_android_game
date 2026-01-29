package com.example.android_game;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Player {

    private int x, y, radius = 60;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void draw(Canvas canvas) {
        Paint p = new Paint();
        p.setColor(Color.GREEN);
        canvas.drawCircle(x, y, radius, p);
    }

    public void setY(int y) {
        this.y = y;
    }

    public boolean isColliding(Enemy e) {
        int dx = x - e.getX();
        int dy = y - e.getY();
        int distance = (dx * dx) + (dy * dy);

        int radSum = radius + e.getRadius();

        return distance <= radSum * radSum;
    }
}
