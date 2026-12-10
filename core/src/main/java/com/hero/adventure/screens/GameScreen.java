package com.hero.adventure.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.hero.adventure.HeroAdventure;

public class GameScreen extends BaseScreen {
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    
    // Player
    private float playerX = 100, playerY = 100;
    private float playerVx = 0, playerVy = 0;
    private float playerWidth = 40, playerHeight = 50;
    private boolean isGrounded = false;
    private boolean isFacingRight = true;
    private float walkAnimTime = 0;
    
    // Level
    private int levelNumber;
    private float levelLength = 3000;
    private float cameraX = 0;
    private boolean isPaused = false;
    private boolean isGameOver = false;
    private boolean isLevelCleared = false;
    
    // Game stats
    private int score = 0;
    private int coins = 0;
    private int lives = 3;
    
    // Entities (simple arrays for coins, enemies, platforms)
    private Platform[] platforms;
    private Coin[] gameCoins;
    private Enemy[] enemies;
    private Rectangle finishLine;
    
    // Controls
    private Rectangle leftBtn, rightBtn, jumpBtn, pauseBtn;
    private Rectangle resumeBtn, restartBtn, menuBtn;
    private Vector3 touchPos;
    private boolean moveLeft = false, moveRight = false, jumpPressed = false;

    public GameScreen(HeroAdventure game, int levelNumber) {
        super(game);
        this.levelNumber = levelNumber;
        shapeRenderer = new ShapeRenderer();
        font = game.font;
        touchPos = new Vector3();
        lives = game.progress.lives;

        initLevel();
        initControls();
    }

    private void initControls() {
        leftBtn = new Rectangle(20, 20, 80, 80);
        rightBtn = new Rectangle(120, 20, 80, 80);
        jumpBtn = new Rectangle(WORLD_WIDTH - 100, 20, 80, 80);
        pauseBtn = new Rectangle(WORLD_WIDTH - 60, WORLD_HEIGHT - 60, 40, 40);

        resumeBtn = new Rectangle(WORLD_WIDTH / 2 - 100, WORLD_HEIGHT / 2 + 20, 200, 50);
        restartBtn = new Rectangle(WORLD_WIDTH / 2 - 100, WORLD_HEIGHT / 2 - 40, 200, 50);
        menuBtn = new Rectangle(WORLD_WIDTH / 2 - 100, WORLD_HEIGHT / 2 - 100, 200, 50);
    }

    private void initLevel() {
        levelLength = 2000 + levelNumber * 500;
        finishLine = new Rectangle(levelLength - 100, 80, 40, 200);

        // Generate platforms
        int platCount = 10 + levelNumber * 3;
        platforms = new Platform[platCount];
        platforms[0] = new Platform(0, 0, levelLength, 80); // Ground

        for (int i = 1; i < platCount; i++) {
            float x = 300 + i * (levelLength / platCount);
            float y = 120 + (i % 3) * 70;
            float w = 120 - levelNumber * 2;
            platforms[i] = new Platform(x, y, Math.max(60, w), 20);
        }

        // Generate coins
        int coinCount = 15 + levelNumber * 5;
        gameCoins = new Coin[coinCount];
        for (int i = 0; i < coinCount; i++) {
            float x = 200 + i * 150;
            float y = 150 + (i % 4) * 60;
            gameCoins[i] = new Coin(x, y);
        }

        // Generate enemies
        int enemyCount = 3 + levelNumber * 2;
        enemies = new Enemy[enemyCount];
        for (int i = 0; i < enemyCount; i++) {
            float x = 500 + i * 400;
            enemies[i] = new Enemy(x, 80, 40, 40);
        }
    }

    @Override
    public void render(float delta) {
        super.render(delta);

        if (!isPaused && !isGameOver && !isLevelCleared) {
            updateGame(delta);
        }

        handleInput();

        // Camera follow player
        cameraX = playerX - WORLD_WIDTH / 3;
        cameraX = Math.max(0, Math.min(cameraX, levelLength - WORLD_WIDTH));
        camera.position.set(cameraX + WORLD_WIDTH / 2, WORLD_HEIGHT / 2, 0);
        camera.update();

        // Render world
        game.batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        drawBackground();
        drawLevel();
        drawPlayer();
        drawEntities();

        // Render UI
        camera.position.set(WORLD_WIDTH / 2, WORLD_HEIGHT / 2, 0);
        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        drawUI();

        if (isPaused) drawPauseOverlay();
        if (isGameOver) drawGameOverOverlay();
        if (isLevelCleared) drawVictoryOverlay();
    }

    private void updateGame(float delta) {
        walkAnimTime += delta;

        // Player physics
        float speed = 300;
        playerVx = 0;
        if (moveLeft) { playerVx = -speed; isFacingRight = false; }
        if (moveRight) { playerVx = speed; isFacingRight = true; }

        playerVy -= 900 * delta; // Gravity
        playerX += playerVx * delta;
        playerY += playerVy * delta;

        // Collision with platforms
        isGrounded = false;
        Rectangle playerRect = new Rectangle(playerX, playerY, playerWidth, playerHeight);
        
        for (Platform p : platforms) {
            Rectangle pRect = new Rectangle(p.x, p.y, p.width, p.height);
            if (playerRect.overlaps(pRect)) {
                // Landing on top
                if (playerVy < 0 && playerY + playerVy * delta <= p.y + p.height - 15) {
                    playerY = p.y + p.height;
                    playerVy = 0;
                    isGrounded = true;
                }
            }
        }

        // Boundaries
        if (playerX < 0) playerX = 0;
        if (playerX > levelLength - playerWidth) playerX = levelLength - playerWidth;

        // Pit fall
        if (playerY < -50) {
            playerLoseLife();
        }

        // Coin collection
        for (Coin c : gameCoins) {
            if (!c.collected && playerRect.overlaps(c.getBounds())) {
                c.collected = true;
                coins += 1;
                score += 100;
                game.coinSound.play(game.soundVolume);
            }
        }

        // Enemy collision
        for (Enemy e : enemies) {
            e.update(delta);
            if (playerRect.overlaps(e.getBounds())) {
                // Jump on enemy
                if (playerVy < 0 && playerY > e.y + e.height / 2) {
                    playerVy = 450;
                    e.y = -100; // Remove enemy
                    score += 200;
                    game.powerupSound.play(game.soundVolume);
                } else {
                    playerLoseLife();
                }
            }
        }

        // Finish line
        if (playerRect.overlaps(finishLine)) {
            isLevelCleared = true;
            game.progress.unlockNextLevel();
            game.progress.addCoins(coins);
            game.progress.updateHighScore(score);
        }
    }

    private void playerLoseLife() {
        lives--;
        game.hurtSound.play(game.soundVolume);
        if (lives <= 0) {
            isGameOver = true;
        } else {
            playerX = 100;
            playerY = 200;
            playerVy = 0;
        }
    }

    private void handleInput() {
        moveLeft = false;
        moveRight = false;

        if (Gdx.input.isTouched()) {
            for (int i = 0; i < 5; i++) {
                if (Gdx.input.isTouched(i)) {
                    touchPos.set(Gdx.input.getX(i), Gdx.input.getY(i), 0);
                    viewport.unproject(touchPos);

                    if (isPaused || isGameOver || isLevelCleared) {
                        if (Gdx.input.justTouched()) {
                            handleOverlayInput(touchPos.x, touchPos.y);
                        }
                    } else {
                        if (leftBtn.contains(touchPos.x, touchPos.y)) moveLeft = true;
                        if (rightBtn.contains(touchPos.x, touchPos.y)) moveRight = true;
                        if (jumpBtn.contains(touchPos.x, touchPos.y) && isGrounded) {
                            playerVy = 500;
                            isGrounded = false;
                            game.jumpSound.play(game.soundVolume);
                        }
                        if (pauseBtn.contains(touchPos.x, touchPos.y) && Gdx.input.justTouched()) {
                            isPaused = true;
                        }
                    }
                }
            }
        }
    }

    private void handleOverlayInput(float x, float y) {
        if (isPaused) {
            if (resumeBtn.contains(x, y)) isPaused = false;
            else if (restartBtn.contains(x, y)) game.setScreen(new GameScreen(game, levelNumber));
            else if (menuBtn.contains(x, y)) game.setScreen(new MainMenuScreen(game));
        } else if (isGameOver) {
            if (restartBtn.contains(x, y)) game.setScreen(new GameScreen(game, levelNumber));
            else if (menuBtn.contains(x, y)) game.setScreen(new MainMenuScreen(game));
        } else if (isLevelCleared) {
            if (restartBtn.contains(x, y)) {
                if (levelNumber < 10) game.setScreen(new GameScreen(game, levelNumber + 1));
                else game.setScreen(new LevelSelectScreen(game));
            } else if (menuBtn.contains(x, y)) game.setScreen(new MainMenuScreen(game));
        }
    }

    private void drawBackground() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Sky
        for (int i = 0; i < WORLD_HEIGHT; i++) {
            float ratio = (float) i / WORLD_HEIGHT;
            shapeRenderer.setColor(0.2f + ratio * 0.3f, 0.4f + ratio * 0.2f, 0.6f + ratio * 0.3f, 1);
            shapeRenderer.rect(cameraX, i, WORLD_WIDTH, 1);
        }
        shapeRenderer.end();
    }

    private void drawLevel() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Platforms
        for (Platform p : platforms) {
            if (p.x + p.width >= cameraX && p.x <= cameraX + WORLD_WIDTH) {
                shapeRenderer.setColor(0.3f, 0.6f, 0.2f, 1);
                shapeRenderer.rect(p.x, p.y, p.width, p.height);
                // Grass top
                shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 1);
                shapeRenderer.rect(p.x, p.y + p.height - 5, p.width, 5);
            }
        }

        // Finish line flag
        shapeRenderer.setColor(0.9f, 0.9f, 0.9f, 1);
        shapeRenderer.rect(finishLine.x, finishLine.y, finishLine.width, finishLine.height);
        shapeRenderer.setColor(1, 0.2f, 0.2f, 1);
        shapeRenderer.triangle(finishLine.x, finishLine.y + finishLine.height, 
                               finishLine.x + 60, finishLine.y + finishLine.height - 30, 
                               finishLine.x, finishLine.y + finishLine.height - 60);

        shapeRenderer.end();
    }

    private void drawPlayer() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Body (Hero character)
        shapeRenderer.setColor(0.9f, 0.3f, 0.3f, 1);
        shapeRenderer.rect(playerX, playerY, playerWidth, playerHeight);

        // Head
        shapeRenderer.setColor(1.0f, 0.8f, 0.6f, 1);
        shapeRenderer.circle(playerX + playerWidth / 2, playerY + playerHeight + 10, 15);

        // Eyes / Cap
        shapeRenderer.setColor(0.2f, 0.2f, 0.8f, 1);
        shapeRenderer.rect(playerX + (isFacingRight ? 20 : 5), playerY + playerHeight + 15, 15, 10);

        shapeRenderer.end();
    }

    private void drawEntities() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Coins
        for (Coin c : gameCoins) {
            if (!c.collected && c.x + c.size >= cameraX && c.x <= cameraX + WORLD_WIDTH) {
                shapeRenderer.setColor(1, 0.8f, 0, 1);
                shapeRenderer.circle(c.x + c.size / 2, c.y + c.size / 2, c.size / 2);
            }
        }

        // Enemies
        for (Enemy e : enemies) {
            if (e.x + e.width >= cameraX && e.x <= cameraX + WORLD_WIDTH) {
                shapeRenderer.setColor(0.6f, 0.1f, 0.6f, 1);
                shapeRenderer.rect(e.x, e.y, e.width, e.height);
            }
        }

        shapeRenderer.end();
    }

    private void drawUI() {
        // Controls
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 1, 1, 0.3f);
        shapeRenderer.rect(leftBtn.x, leftBtn.y, leftBtn.width, leftBtn.height);
        shapeRenderer.rect(rightBtn.x, rightBtn.y, rightBtn.width, rightBtn.height);
        shapeRenderer.rect(jumpBtn.x, jumpBtn.y, jumpBtn.width, jumpBtn.height);
        shapeRenderer.rect(pauseBtn.x, pauseBtn.y, pauseBtn.width, pauseBtn.height);
        shapeRenderer.end();

        // UI Text
        game.batch.begin();
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        font.draw(game.batch, "النقاط: " + score, 20, WORLD_HEIGHT - 20);
        font.draw(game.batch, "العملات: " + coins + " 🪙", 200, WORLD_HEIGHT - 20);
        font.draw(game.batch, "القلوب: " + "❤️".repeat(Math.max(0, lives)), 400, WORLD_HEIGHT - 20);
        font.draw(game.batch, "⏸", pauseBtn.x + 10, pauseBtn.y + 30);
        game.batch.end();
    }

    private void drawPauseOverlay() {
        drawOverlayBox("اللعبة متوقفة مؤقتاً");
        drawMenuButton(resumeBtn, "استئناف");
        drawMenuButton(restartBtn, "إعادة المحاولة");
        drawMenuButton(menuBtn, "القائمة الرئيسية");
    }

    private void drawGameOverOverlay() {
        drawOverlayBox("انتهت اللعبة!");
        drawMenuButton(restartBtn, "إعادة المحاولة");
        drawMenuButton(menuBtn, "القائمة الرئيسية");
    }

    private void drawVictoryOverlay() {
        drawOverlayBox("أحسنت! أنهيت المرحلة");
        drawMenuButton(restartBtn, "المرحلة التالية");
        drawMenuButton(menuBtn, "القائمة الرئيسية");
    }

    private void drawOverlayBox(String title) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);
        shapeRenderer.rect(0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        
        shapeRenderer.setColor(0.15f, 0.15f, 0.3f, 1);
        shapeRenderer.rect(WORLD_WIDTH / 2 - 200, WORLD_HEIGHT / 2 - 150, 400, 300);
        shapeRenderer.end();

        game.batch.begin();
        font.getData().setScale(1.5f);
        font.setColor(Color.YELLOW);
        float width = font.draw(game.batch, title, 0, 0).width;
        font.draw(game.batch, title, WORLD_WIDTH / 2 - width / 2, WORLD_HEIGHT / 2 + 110);
        game.batch.end();
    }

    private void drawMenuButton(Rectangle btn, String text) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.2f, 0.5f, 0.8f, 1);
        shapeRenderer.rect(btn.x, btn.y, btn.width, btn.height);
        shapeRenderer.end();

        game.batch.begin();
        font.getData().setScale(0.9f);
        font.setColor(Color.WHITE);
        float textWidth = font.draw(game.batch, text, 0, 0).width;
        font.draw(game.batch, text, btn.x + btn.width / 2 - textWidth / 2, btn.y + btn.height / 2 + 8);
        game.batch.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }

    // Helper classes
    private static class Platform {
        float x, y, width, height;
        Platform(float x, float y, float w, float h) { this.x = x; this.y = y; this.width = w; this.height = h; }
    }

    private static class Coin {
        float x, y, size = 20;
        boolean collected = false;
        Coin(float x, float y) { this.x = x; this.y = y; }
        Rectangle getBounds() { return new Rectangle(x, y, size, size); }
    }

    private static class Enemy {
        float x, y, width, height, vx = 50;
        float minX, maxX;
        Enemy(float x, float y, float w, float h) {
            this.x = x; this.y = y; this.width = w; this.height = h;
            this.minX = x - 100; this.maxX = x + 100;
        }
        void update(float delta) {
            x += vx * delta;
            if (x < minX || x > maxX) vx = -vx;
        }
        Rectangle getBounds() { return new Rectangle(x, y, width, height); }
    }
}