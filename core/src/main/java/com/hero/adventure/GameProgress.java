package com.hero.adventure;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;

public class GameProgress {
    private static final String PREFS_NAME = "hero_adventure_progress";
    private static final String KEY_HIGH_SCORE = "high_score";
    private static final String KEY_TOTAL_COINS = "total_coins";
    private static final String KEY_UNLOCKED_LEVEL = "unlocked_level";
    private static final String KEY_MUSIC_VOLUME = "music_volume";
    private static final String KEY_SOUND_VOLUME = "sound_volume";
    private static final String KEY_CURRENT_LEVEL = "current_level";
    private static final String KEY_LIVES = "lives";

    public int highScore = 0;
    public int totalCoins = 0;
    public int unlockedLevel = 1;
    public int currentLevel = 1;
    public int lives = 3;
    public float musicVolume = 0.5f;
    public float soundVolume = 0.7f;

    private Preferences prefs;
    private Json json;

    public GameProgress() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        json = new Json();
    }

    public void load() {
        highScore = prefs.getInteger(KEY_HIGH_SCORE, 0);
        totalCoins = prefs.getInteger(KEY_TOTAL_COINS, 0);
        unlockedLevel = prefs.getInteger(KEY_UNLOCKED_LEVEL, 1);
        currentLevel = prefs.getInteger(KEY_CURRENT_LEVEL, 1);
        lives = prefs.getInteger(KEY_LIVES, 3);
        musicVolume = prefs.getFloat(KEY_MUSIC_VOLUME, 0.5f);
        soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.7f);
    }

    public void save() {
        prefs.putInteger(KEY_HIGH_SCORE, highScore);
        prefs.putInteger(KEY_TOTAL_COINS, totalCoins);
        prefs.putInteger(KEY_UNLOCKED_LEVEL, unlockedLevel);
        prefs.putInteger(KEY_CURRENT_LEVEL, currentLevel);
        prefs.putInteger(KEY_LIVES, lives);
        prefs.putFloat(KEY_MUSIC_VOLUME, musicVolume);
        prefs.putFloat(KEY_SOUND_VOLUME, soundVolume);
        prefs.flush();
    }

    public void addCoins(int coins) {
        totalCoins += coins;
        save();
    }

    public void updateHighScore(int score) {
        if (score > highScore) {
            highScore = score;
            save();
        }
    }

    public void unlockNextLevel() {
        if (currentLevel >= unlockedLevel && currentLevel < 10) {
            unlockedLevel = currentLevel + 1;
            save();
        }
    }

    public void setCurrentLevel(int level) {
        currentLevel = level;
        save();
    }

    public void setLives(int lives) {
        this.lives = lives;
        save();
    }

    public void resetLives() {
        lives = 3;
        save();
    }

    public void setVolumes(float music, float sound) {
        musicVolume = music;
        soundVolume = sound;
        save();
    }

    public void resetAll() {
        highScore = 0;
        totalCoins = 0;
        unlockedLevel = 1;
        currentLevel = 1;
        lives = 3;
        musicVolume = 0.5f;
        soundVolume = 0.7f;
        save();
    }
}