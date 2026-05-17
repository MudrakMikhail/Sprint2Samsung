package ru.samsung.gamestudio.screens;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

import ru.samsung.gamestudio.characters.Bird;
import ru.samsung.gamestudio.components.MovingBackground;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.PointCounter;
import ru.samsung.gamestudio.characters.Tube;
import ru.samsung.gamestudio.characters.UpgradeHeart;
import java.util.ArrayList;

public class ScreenGame implements Screen {

    final int pointCounterMarginTop = 60;
    final int pointCounterMarginRight = 400;

    MyGdxGame myGdxGame;

    Bird bird;
    PointCounter pointCounter;
    MovingBackground background;

    boolean flag = false;

    int tubeCount = 3;
    int heartCount = 3;
    Tube[] tubes;
    ArrayList<UpgradeHeart> upgradeHearts;
    int gamePoints;
    boolean isGameOver;
    Texture[] hearts;

    public ScreenGame(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        initHearts();
        initTubes();
        background = new MovingBackground("backgrounds/game_bg.png");
        bird = new Bird(20, SCR_HEIGHT / 2, 10, 250, 200, heartCount);
        pointCounter = new PointCounter(SCR_WIDTH - pointCounterMarginRight, SCR_HEIGHT - pointCounterMarginTop);
    }


    @Override
    public void show() {
        gamePoints = 0;
        bird.setLives(heartCount);
        isGameOver = false;
        bird.setY(SCR_HEIGHT / 2);
        initTubes();
        upgradeHearts = new ArrayList<>();
        upgradeHearts.clear();
        initHearts();
    }

    @Override
    public void render(float delta) {

        if (isGameOver) {
            myGdxGame.screenRestart.gamePoints = gamePoints;
            myGdxGame.setScreen(myGdxGame.screenRestart);
        }

        if (Gdx.input.justTouched()) {
            bird.onClick();
        }

        background.move();
        bird.fly();
        if (!bird.isInField()) {
            System.out.println("not in field");
            bird.setLives(0);
            isGameOver = bird.isDead();
        }
        if (flag){
            initTubes();
            flag = false;
        }

        for (Tube tube : tubes) {
            tube.move();
            if (tube.isHit(bird)) {
                deleteTubes();
                bird.setLives(bird.getLives() - 1);
                getHeartDamage(bird.getLives());
                isGameOver = bird.isDead();
                System.out.println("hit" + bird.getLives());
                flag = true;
            } // Начисление очков
            // Спавн сердца ДО пролета трубы
            if (!tube.heartSpawned && tube.getX() < SCR_WIDTH - 300) {

                tube.heartSpawned = true;

                if (Math.random() < 0.5) {

                    UpgradeHeart heart = new UpgradeHeart(
                            tube.getX() + 100,
                            tube.getGapY(),
                            tube.getGapHeight()
                    );

                    upgradeHearts.add(heart);

                    System.out.println("💜 HEART SPAWNED!");
                }
            }

            // Начисление очков
            if (tube.needAddPoint(bird)) {

                gamePoints += 1;

                tube.setPointReceived();

                System.out.println("POINT ADDED");
            }

        }

        ScreenUtils.clear(1, 0, 0, 1);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        myGdxGame.batch.begin();

        background.draw(myGdxGame.batch);
        bird.draw(myGdxGame.batch);
        for (Tube tube : tubes) tube.draw(myGdxGame.batch);
        // Отрисовка и проверка сбора улучшений
        for (int i = 0; i < upgradeHearts.size(); i++) {
            UpgradeHeart heart = upgradeHearts.get(i);

            if (heart.isActive) {
                heart.move();
                heart.draw(myGdxGame.batch);

                // Проверка сбора птицей
                if (heart.isCollected(bird)) {
                    // Полное лечение + 1 доп. жизнь
                    // Лечение на 1 HP
                    if (bird.getLives() < heartCount) {

                        bird.setLives(bird.getLives() + 1);

                        hearts[bird.getLives() - 1] = new Texture("hearts.png");

                        System.out.println("HP RESTORED");
                    }

                    heart.deactivate();
                    upgradeHearts.remove(i);

                    System.out.println("Upgrade collected! Full heal +1 life");
                    continue;
                }

                // Удаляем если улетел за экран
                if (heart.isOffScreen()) {
                    heart.dispose();
                    upgradeHearts.remove(i--);
                }
            }
        }
        pointCounter.draw(myGdxGame.batch, gamePoints);
        int hX = 0;
        for (Texture heart : hearts){
            myGdxGame.batch.draw(heart, hX, SCR_HEIGHT-50, 50, 50);
            hX+=60;
        }
        myGdxGame.batch.end();
    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        bird.dispose();
        background.dispose();
        pointCounter.dispose();
        for (int i = 0; i < tubeCount; i++) {
            tubes[i].dispose();
        }
        for (UpgradeHeart heart : upgradeHearts) {
            heart.dispose();
        }
        upgradeHearts.clear();
    }

    void initTubes() {
        tubes = new Tube[tubeCount];
        for (int i = 0; i < tubeCount; i++) {
            tubes[i] = new Tube(tubeCount, i);
        }
    }
    void deleteTubes(){
        tubes = new Tube[tubeCount];
        for (int i = 0; i < tubeCount; i++) {
            tubes[i] = new Tube(tubeCount, i, 0);
        }
    }
    void initHearts(){
        hearts = new Texture[heartCount];
        for (int i = 0; i < hearts.length; i++){
            hearts[i] = new Texture("hearts.png");
        }
    }
    void getHeartDamage(int index){
        hearts[index] = new Texture("black_heart.png");
    }

}
