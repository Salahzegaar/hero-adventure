package com.hero.adventure.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.hero.adventure.HeroAdventure;

public class MainMenuScreen extends BaseScreen {
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private Rectangle playButton, levelsButton, settingsButton, exitButton;
    private Vector3 touchPos;
    private float buttonAnimTime = 0;
    private int selectedButton = -1;
    private float bgOffset = 0;

    public MainMenuScreen(HeroAdventure game) {
        super(game);
        shapeRenderer = new ShapeRenderer();
        font = game.font;
        touchPos = new Vector3();

        float btnWidth = 300, btnHeight = 70;
        float startY = WORLD_HEIGHT / 2 + 50;
        float spacing = 90;

        playButton = new Rectangle(WORLD_WIDTH / 2 - btnWidth / 2, startY, btnWidth, btnHeight);
        levelsButton = new Rectangle(WORLD_WIDTH / 2 - btnWidth / 2, startY - spacing, btnWidth, btnHeight);
        settingsButton = new Rectangle(WORLD_WIDTH / 2 - btnWidth / 2, startY - 2 * spacing, btnWidth, btnHeight);
        exitButton = new Rectangle(WORLD_WIDTH / 2 - btnWidth / 2, startY - 3 * spacing, btnWidth, btnHeight);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        buttonAnimTime += delta;
        bgOffset += delta * 20;

        handleInput();

        game.batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        drawBackground();
        drawButtons();
        drawTitle();
        drawStats();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            if (playButton.contains(touchPos.x, touchPos.y)) {
                game.playMusic();
                game.setScreen(new GameScreen(game, game.progress.currentLevel));
            } else if (levelsButton.contains(touchPos.x, touchPos.y)) {
                game.setScreen(new LevelSelectScreen(game));
            } else if (settingsButton.contains(touchPos.x, touchPos.y)) {
                game.setScreen(new SettingsScreen(game));
            } else if (exitButton.contains(touchPos.x, touchPos.y)) {
                Gdx.app.exit();
            }
        }

        selectedButton = -1;
        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(touchPos);
        if (playButton.contains(touchPos.x, touchPos.y)) selectedButton = 0;
        else if (levelsButton.contains(touchPos.x, touchPos.y)) selectedButton = 1;
        else if (settingsButton.contains(touchPos.x, touchPos.y)) selectedButton = 2;
        else if (exitButton.contains(touchPos.x, touchPos.y)) selectedButton = 3;
    }

    private void drawBackground() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Sky gradient
        for (int i = 0; i < WORLD_HEIGHT; i++) {
            float ratio = (float) i / WORLD_HEIGHT;
            shapeRenderer.setColor(0.2f + ratio * 0.3f, 0.3f + ratio * 0.2f, 0.5f + ratio * 0.3f, 1);
            shapeRenderer.rect(0, i, WORLD_WIDTH, 1);
        }

        // Moving clouds
        shapeRenderer.setColor(1, 1, 1, 0.3f);
        for (int i = 0; i < 5; i++) {
            float x = (bgOffset + i * 200) % (WORLD_WIDTH + 100) - 50;
            float y = 350 + i * 30;
            drawCloud(x, y, 80 + i * 10);
        }

        // Ground
        shapeRenderer.setColor(0.2f, 0.6f, 0.2f, 1);
        shapeRenderer.rect(0, 0, WORLD_WIDTH, 80);

        // Grass pattern
        shapeRenderer.setColor(0.15f, 0.5f, 0.15f, 1);
        for (int i = 0; i < WORLD_WIDTH; i += 20) {
            shapeRenderer.rect(i, 80, 10, 15);
        }

        shapeRenderer.end();
    }

    private void drawCloud(float x, float y, float size) {
        shapeRenderer.circle(x, y, size);
        shapeRenderer.circle(x + size * 0.7f, y, size * 0.8f);
        shapeRenderer.circle(x + size * 0.3f, y + size * 0.5f, size * 0.6f);
        shapeRenderer.rect(x, y - size * 0.3f, size * 1.5f, size * 0.6f);
    }

    private void drawButtons() {
        Rectangle[] buttons = {playButton, levelsButton, settingsButton, exitButton};
        String[] labels = {"ابدأ المغامرة", "المراحل", "الإعدادات", "خروج"};

        for (int i = 0; i < buttons.length; i++) {
            Rectangle btn = buttons[i];
            boolean hover = (i == selectedButton);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

            // Button shadow
            shapeRenderer.setColor(0, 0, 0, 0.3f);
            shapeRenderer.rect(btn.x + 4, btn.y - 4, btn.width, btn.height);

            // Button background
            if (hover) {
                float pulse = (float) Math.sin(buttonAnimTime * 3) * 0.1f + 0.9f;
                shapeRenderer.setColor(0.2f * pulse, 0.7f * pulse, 0.3f * pulse, 1);
            } else {
                shapeRenderer.setColor(0.2f, 0.5f, 0.8f, 1);
            }
            shapeRenderer.rect(btn.x, btn.y, btn.width, btn.height);

            // Button highlight
            shapeRenderer.setColor(1, 1, 1, hover ? 0.2f : 0.1f);
            shapeRenderer.rect(btn.x, btn.y + btn.height * 0.6f, btn.width, btn.height * 0.4f);

            shapeRenderer.end();

            // Button text
            game.batch.begin();
            font.getData().setScale(1.2f);
            font.setColor(Color.WHITE);
            float textWidth = font.draw(game.batch, labels[i], 0, 0).width;
            font.draw(game.batch, labels[i], btn.x + btn.width / 2 - textWidth / 2, btn.y + btn.height / 2 + 10);
            game.batch.end();
        }
    }

    private void drawTitle() {
        game.batch.begin();
        font.getData().setScale(2.5f);
        
        String title = "مغامرة البطل";
        float titleWidth = font.draw(game.batch, title, 0, 0).width;
        
        // Shadow
        font.setColor(0, 0, 0, 0.5f);
        font.draw(game.batch, title, WORLD_WIDTH / 2 - titleWidth / 2 + 4, WORLD_HEIGHT - 80 + 4);
        
        // Main
        font.setColor(1, 0.9f, 0.2f, 1);
        font.draw(game.batch, title, WORLD_WIDTH / 2 - titleWidth / 2, WORLD_HEIGHT - 80);
        
        // Subtitle
        font.getData().setScale(0.8f);
        font.setColor(1, 1, 1, 0.8f);
        String subtitle = "اجمع العملات وتجنب العقبات!";
        float subWidth = font.draw(game.batch, subtitle, 0, 0).width;
        font.draw(game.batch, subtitle, WORLD_WIDTH / 2 - subWidth / 2, WORLD_HEIGHT - 130);
        
        game.batch.end();
    }

    private void drawStats() {
        game.batch.begin();
        font.getData().setScale(0.7f);
        font.setColor(1, 1, 1, 0.7f);
        
        String highScore = "أعلى نتيجة: " + game.progress.highScore;
        String totalCoins = "إجمالي العملات: " + game.progress.totalCoins;
        
        font.draw(game.batch, highScore, 20, 40);
        font.draw(game.batch, totalCoins, 20, 70);
        game.batch.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}