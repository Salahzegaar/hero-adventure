package com.hero.adventure.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.hero.adventure.HeroAdventure;

public class SettingsScreen extends BaseScreen {
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private Rectangle backButton;
    private Rectangle musicSliderBg, musicSliderHandle;
    private Rectangle soundSliderBg, soundSliderHandle;
    private Rectangle resetButton;
    private Vector3 touchPos;
    private boolean draggingMusic = false, draggingSound = false;
    private float animTime = 0;

    public SettingsScreen(HeroAdventure game) {
        super(game);
        shapeRenderer = new ShapeRenderer();
        font = game.font;
        touchPos = new Vector3();

        float sliderWidth = 400, sliderHeight = 20;
        float centerX = WORLD_WIDTH / 2 - sliderWidth / 2;

        musicSliderBg = new Rectangle(centerX, WORLD_HEIGHT / 2 + 50, sliderWidth, sliderHeight);
        musicSliderHandle = new Rectangle(centerX + sliderWidth * game.progress.musicVolume - 10, WORLD_HEIGHT / 2 + 45, 20, 30);

        soundSliderBg = new Rectangle(centerX, WORLD_HEIGHT / 2 - 30, sliderWidth, sliderHeight);
        soundSliderHandle = new Rectangle(centerX + sliderWidth * game.progress.soundVolume - 10, WORLD_HEIGHT / 2 - 35, 20, 30);

        backButton = new Rectangle(20, 20, 100, 50);
        resetButton = new Rectangle(WORLD_WIDTH / 2 - 100, WORLD_HEIGHT / 2 - 120, 200, 50);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        animTime += delta;
        handleInput();

        game.batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        drawBackground();
        drawSliders();
        drawButtons();
        drawTitle();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            if (musicSliderHandle.contains(touchPos.x, touchPos.y) || 
                (musicSliderBg.contains(touchPos.x, touchPos.y) && Gdx.input.justTouched())) {
                draggingMusic = true;
            }
            if (soundSliderHandle.contains(touchPos.x, touchPos.y) || 
                (soundSliderBg.contains(touchPos.x, touchPos.y) && Gdx.input.justTouched())) {
                draggingSound = true;
            }

            if (draggingMusic) {
                float relX = touchPos.x - musicSliderBg.x;
                float volume = Math.max(0, Math.min(1, relX / musicSliderBg.width));
                game.setMusicVolume(volume);
                game.progress.musicVolume = volume;
                musicSliderHandle.x = musicSliderBg.x + musicSliderBg.width * volume - 10;
            }

            if (draggingSound) {
                float relX = touchPos.x - soundSliderBg.x;
                float volume = Math.max(0, Math.min(1, relX / soundSliderBg.width));
                game.setSoundVolume(volume);
                game.progress.soundVolume = volume;
                soundSliderHandle.x = soundSliderBg.x + soundSliderBg.width * volume - 10;
            }
        } else {
            if (draggingMusic || draggingSound) {
                game.progress.save();
            }
            draggingMusic = false;
            draggingSound = false;
        }

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            if (backButton.contains(touchPos.x, touchPos.y)) {
                game.setScreen(new MainMenuScreen(game));
            } else if (resetButton.contains(touchPos.x, touchPos.y)) {
                game.progress.resetAll();
                game.setMusicVolume(0.5f);
                game.setSoundVolume(0.7f);
            }
        }
    }

    private void drawBackground() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < WORLD_HEIGHT; i++) {
            float ratio = (float) i / WORLD_HEIGHT;
            shapeRenderer.setColor(0.1f + ratio * 0.2f, 0.15f + ratio * 0.15f, 0.3f + ratio * 0.25f, 1);
            shapeRenderer.rect(0, i, WORLD_WIDTH, 1);
        }
        shapeRenderer.end();
    }

    private void drawSliders() {
        // Music slider
        drawSlider(musicSliderBg, musicSliderHandle, "موسيقى", game.progress.musicVolume);
        
        // Sound slider
        drawSlider(soundSliderBg, soundSliderHandle, "مؤثرات", game.progress.soundVolume);
    }

    private void drawSlider(Rectangle bg, Rectangle handle, String label, float value) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Background track
        shapeRenderer.setColor(0.2f, 0.2f, 0.3f, 1);
        shapeRenderer.rect(bg.x, bg.y, bg.width, bg.height);

        // Filled portion
        shapeRenderer.setColor(0.2f, 0.7f, 0.3f, 1);
        shapeRenderer.rect(bg.x, bg.y, bg.width * value, bg.height);

        // Handle
        shapeRenderer.setColor(1, 1, 1, 1);
        shapeRenderer.rect(handle.x, handle.y, handle.width, handle.height);

        // Handle highlight
        shapeRenderer.setColor(1, 1, 1, 0.3f);
        shapeRenderer.rect(handle.x, handle.y + handle.height * 0.6f, handle.width, handle.height * 0.4f);

        shapeRenderer.end();

        // Label
        game.batch.begin();
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        font.draw(game.batch, label + ": " + (int)(value * 100) + "%", bg.x, bg.y + bg.height + 30);
        game.batch.end();
    }

    private void drawButtons() {
        // Back button
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.3f, 0.5f, 0.8f, 1);
        shapeRenderer.rect(backButton.x, backButton.y, backButton.width, backButton.height);
        shapeRenderer.end();

        game.batch.begin();
        font.getData().setScale(0.8f);
        font.setColor(Color.WHITE);
        String text = "رجوع";
        float textWidth = font.draw(game.batch, text, 0, 0).width;
        font.draw(game.batch, text, backButton.x + backButton.width / 2 - textWidth / 2, backButton.y + backButton.height / 2 + 8);
        game.batch.end();

        // Reset button
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.8f, 0.3f, 0.3f, 1);
        shapeRenderer.rect(resetButton.x, resetButton.y, resetButton.width, resetButton.height);
        shapeRenderer.end();

        game.batch.begin();
        font.getData().setScale(0.8f);
        font.setColor(Color.WHITE);
        text = "إعادة تعيين";
        textWidth = font.draw(game.batch, text, 0, 0).width;
        font.draw(game.batch, text, resetButton.x + resetButton.width / 2 - textWidth / 2, resetButton.y + resetButton.height / 2 + 8);
        game.batch.end();
    }

    private void drawTitle() {
        game.batch.begin();
        font.getData().setScale(2f);
        font.setColor(1, 0.9f, 0.2f, 1);
        String title = "الإعدادات";
        float titleWidth = font.draw(game.batch, title, 0, 0).width;
        font.draw(game.batch, title, WORLD_WIDTH / 2 - titleWidth / 2, WORLD_HEIGHT - 60);
        game.batch.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}