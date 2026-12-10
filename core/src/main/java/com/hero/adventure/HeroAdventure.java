package com.hero.adventure;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.I18NBundle;
import com.hero.adventure.screens.MainMenuScreen;

public class HeroAdventure extends Game {
    public SpriteBatch batch;
    public AssetManager assetManager;
    public BitmapFont font;
    public I18NBundle strings;
    public GameProgress progress;
    public Sound jumpSound, coinSound, hurtSound, powerupSound;
    public Music backgroundMusic;
    public float musicVolume = 0.5f;
    public float soundVolume = 0.7f;

    @Override
    public void create() {
        batch = new SpriteBatch();
        assetManager = new AssetManager();
        progress = new GameProgress();
        progress.load();
        
        loadAssets();
        setScreen(new MainMenuScreen(this));
    }

    private void loadAssets() {
        assetManager.load("fonts/arabic.fnt", BitmapFont.class);
        assetManager.load("sounds/jump.ogg", Sound.class);
        assetManager.load("sounds/coin.ogg", Sound.class);
        assetManager.load("sounds/hurt.ogg", Sound.class);
        assetManager.load("sounds/powerup.ogg", Sound.class);
        assetManager.load("music/level1.ogg", Music.class);
        assetManager.finishLoading();

        font = assetManager.get("fonts/arabic.fnt");
        jumpSound = assetManager.get("sounds/jump.ogg");
        coinSound = assetManager.get("sounds/coin.ogg");
        hurtSound = assetManager.get("sounds/hurt.ogg");
        powerupSound = assetManager.get("sounds/powerup.ogg");
        backgroundMusic = assetManager.get("music/level1.ogg");
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(musicVolume);
    }

    public void playMusic() {
        if (backgroundMusic != null && !backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void stopMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    public void setMusicVolume(float volume) {
        musicVolume = volume;
        if (backgroundMusic != null) {
            backgroundMusic.setVolume(volume);
        }
    }

    public void setSoundVolume(float volume) {
        soundVolume = volume;
    }

    @Override
    public void dispose() {
        batch.dispose();
        assetManager.dispose();
        if (font != null) font.dispose();
        if (jumpSound != null) jumpSound.dispose();
        if (coinSound != null) coinSound.dispose();
        if (hurtSound != null) hurtSound.dispose();
        if (powerupSound != null) powerupSound.dispose();
        if (backgroundMusic != null) backgroundMusic.dispose();
    }
}