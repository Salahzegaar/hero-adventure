package com.hero.adventure.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.hero.adventure.HeroAdventure;

public class LevelSelectScreen extends BaseScreen {
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private Rectangle[] levelButtons;
    private Rectangle backButton;
    private Vector3 touchPos;
    private int selectedLevel = -1;

    public LevelSelectScreen(HeroAdventure game) {
        super(game);
        shapeRenderer = new ShapeRenderer();
        font = game.font;
        touchPos = new Vector3();

        int levels = 10;
        int cols = 5;
        int rows = 2;
        float btnSize = 120;
        float spacing = 30;
        float startX = (WORLD_WIDTH - (cols * btnSize + (cols - 1) * spacing)) / 2;
        float startY = WORLD_HEIGHT / 2 + 50;

        levelButtons = new Rectangle[levels];
        for (int i = 0; i < levels; i++) {
            int col = i % cols;
            int row = i / cols;
            float x = startX + col * (btnSize + spacing);
            float y = startY - row * (btnSize + spacing);
            levelButtons[i] = new Rectangle(x, y, btnSize, btnSize);
        }

        backButton = new Rectangle(20, 20, 100, 50);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        handleInput();

        game.batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        drawBackground();
        drawLevelButtons();
        drawBackButton();
        drawTitle();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            for (int i = 0; i < levelButtons.length; i++) {
                if (levelButtons[i].contains(touchPos.x, touchPos.y) && (i + 1) <= game.progress.unlockedLevel) {
                    game.playMusic();
                    game.setScreen(new GameScreen(game, i + 1));
                    return;
                }
            }

            if (backButton.contains(touchPos.x, touchPos.y)) {
                game.setScreen(new MainMenuScreen(game));
            }
        }

        selectedLevel = -1;
        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(touchPos);
        for (int i = 0; i < levelButtons.length; i++) {
            if (levelButtons[i].contains(touchPos.x, touchPos.y) && (i + 1) <= game.progress.unlockedLevel) {
                selectedLevel = i;
                break;
            }
        }
    }

    private void drawBackground() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < WORLD_HEIGHT; i++) {
            float ratio = (float) i / WORLD_HEIGHT;
            shapeRenderer.setColor(0.15f + ratio * 0.25f, 0.2f + ratio * 0.15f, 0.4f + ratio * 0.25f, 1);
            shapeRenderer.rect(0, i, WORLD_WIDTH, 1);
        }
        shapeRenderer.end();
    }

    private void drawLevelButtons() {
        for (int i = 0; i < levelButtons.length; i++) {
            Rectangle btn = levelButtons[i];
            int levelNum = i + 1;
            boolean unlocked = levelNum <= game.progress.unlockedLevel;
            boolean hover = (i == selectedLevel);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

            if (!unlocked) {
                shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 0.8f);
                shapeRenderer.rect(btn.x, btn.y, btn.width, btn.height);
            } else {
                // Shadow
                shapeRenderer.setColor(0, 0, 0, 0.3f);
                shapeRenderer.rect(btn.x + 3, btn.y - 3, btn.width, btn.height);

                if (hover) {
                    float pulse = (float) Math.sin(System.currentTimeMillis() / 200.0) * 0.1f + 0.9f;
                    shapeRenderer.setColor(0.9f * pulse, 0.7f * pulse, 0.2f * pulse, 1);
                } else {
                    shapeRenderer.setColor(0.3f, 0.6f, 0.9f, 1);
                }
                shapeRenderer.rect(btn.x, btn.y, btn.width, btn.height);

                // Highlight
                shapeRenderer.setColor(1, 1, 1, 0.15f);
                shapeRenderer.rect(btn.x, btn.y + btn.height * 0.7f, btn.width, btn.height * 0.3f);

                // Stars based on performance (simplified)
                shapeRenderer.setColor(1, 0.9f, 0.1f, 1);
                for (int s = 0; s < 3; s++) {
                    float sx = btn.x + 15 + s * 30;
                    float sy = btn.y + 15;
                    drawStar(sx, sy, 8);
                }
            }

            shapeRenderer.end();

            game.batch.begin();
            font.getData().setScale(unlocked ? 1.5f : 1.2f);
            font.setColor(unlocked ? Color.WHITE : Color.GRAY);
            
            String text = unlocked ? String.valueOf(levelNum) : "🔒";
            float textWidth = font.draw(game.batch, text, 0, 0).width;
            font.draw(game.batch, text, btn.x + btn.width / 2 - textWidth / 2, btn.y + btn.height / 2 + 10);
            game.batch.end();
        }
    }

    private void drawStar(float x, float y, float size) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < 5; i++) {
            float angle = i * 4 * 3.14159f / 5 - 3.14159f / 2;
            float x1 = x + (float) Math.cos(angle) * size;
            float y1 = y + (float) Math.sin(angle) * size;
            float angle2 = (i + 0.5f) * 4 * 3.14159f / 5 - 3.14159f / 2;
            float x2 = x + (float) Math.cos(angle2) * size * 0.5f;
            float y2 = y + (float) Math.sin(angle2) * size * 0.5f;
            // Simple triangle fan for star
        }
        shapeRenderer.rect(x - size/2, y - size/2, size, size); // Simplified
        shapeRenderer.end();
    }

    private void drawBackButton() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.8f, 0.3f, 0.3f, 1);
        shapeRenderer.rect(backButton.x, backButton.y, backButton.width, backButton.height);
        shapeRenderer.end();

        game.batch.begin();
        font.getData().setScale(0.8f);
        font.setColor(Color.WHITE);
        String text = "رجوع";
        float textWidth = font.draw(game.batch, text, 0, 0).width;
        font.draw(game.batch, text, backButton.x + backButton.width / 2 - textWidth / 2, backButton.y + backButton.height / 2 + 8);
        game.batch.end();
    }

    private void drawTitle() {
        game.batch.begin();
        font.getData().setScale(2f);
        font.setColor(1, 0.9f, 0.2f, 1);
        String title = "اختر المرحلة";
        float titleWidth = font.draw(game.batch, title, 0, 0).width;
        font.draw(game.batch, title, WORLD_WIDTH / 2 - titleWidth / 2, WORLD_HEIGHT - 60);
        game.batch.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}