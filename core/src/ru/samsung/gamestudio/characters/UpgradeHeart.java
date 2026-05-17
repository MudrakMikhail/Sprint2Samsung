package ru.samsung.gamestudio.characters;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

import java.util.Random;

public class UpgradeHeart {

    int x, y;
    final int width = 50;
    final int height = 50;
    final int speed = 10;

    Texture texture;
    public boolean isActive;


    // Для фиолетового свечения
    float pulseScale = 1.0f;
    boolean pulseUp = true;

    public UpgradeHeart(int tubeX, int gapY, int gapHeight) {

        x = tubeX;

        // Центр прохода
        y = gapY - height / 2;

        texture = new Texture("upgrade_heart.png");

        isActive = true;

        System.out.println("HEART CREATED X=" + x + " Y=" + y);
    }

    public void move() {
        x -= speed;

        // Пульсация для визуального эффекта
        if (pulseUp) {
            pulseScale += 0.05f;
            if (pulseScale >= 1.3f) pulseUp = false;
        } else {
            pulseScale -= 0.05f;
            if (pulseScale <= 1.0f) pulseUp = true;
        }
    }
    public boolean isActive() {
        return isActive;
    }
    public void draw(Batch batch) {
        if (!isActive) return;
        System.out.println("DRAW HEART X=" + x + " Y=" + y);
        // Рисуем с пульсацией
        int drawWidth = (int)(width * pulseScale);
        int drawHeight = (int)(height * pulseScale);
        int offsetX = (drawWidth - width) / 2;
        int offsetY = (drawHeight - height) / 2;

        batch.draw(texture, x - offsetX, y - offsetY, drawWidth, drawHeight);
    }

    public boolean isCollected(Bird bird) {
        if (!isActive) return false;

        // Простая проверка коллизии (прямоугольник)
        return bird.x + bird.width > x &&
                bird.x < x + width &&
                bird.y + bird.height > y &&
                bird.y < y + height;
    }

    public boolean isOffScreen() {
        return x + width < 0;
    }

    public void deactivate() {
        isActive = false;
    }

    public void dispose() {
        if (texture != null) texture.dispose();
    }
}