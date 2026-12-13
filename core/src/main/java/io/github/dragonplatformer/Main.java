package io.github.dragonplatformer;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerStats;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade.EarthBreath;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade.FireBreath;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade.LightningBreath;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade.WaterBreath;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.EvadeUpgrade.DefaultEvade;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade.*;
import io.github.dragonplatformer.GameScreen.GameScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    public SpriteBatch batch;
    public BitmapFont font;
    public ExtendViewport viewport;
    public AssetManager manager;
    public LoadScreen currentLevel;
    public CharacterStatsScreen statsScreen;
    public GameScreen gameScreen;
    public PlayerStats playerStats;
    public Area currentArea;

    @Override
    public void create() {
        batch = new SpriteBatch();
        viewport = new ExtendViewport(42, 24, 60, 30, new OrthographicCamera());
        font = new BitmapFont();
        font.setUseIntegerPositions(true);
        font.getData().setScale(27f / Gdx.graphics.getHeight() * 15);
        manager = new AssetManager();

        playerStats = new PlayerStats(20, 20, 0);

        playerStats.upgrade(new WaterMelee());
        playerStats.upgrade(new WaterBreath(), 0);
        playerStats.upgrade(new DefaultEvade(1));

        currentArea = new Area();
        currentArea.loadLevel(AreaID.HUB);
        currentLevel = new LoadScreen(this, currentArea.getLevel());
        this.setScreen(currentLevel);
    }

    @Override
    public void resize(int width, int height) {
        this.screen.resize(width, height);
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void pause() {

    }

    public void loadNewArea(AreaID area) {
        currentArea.loadLevel(area);
        currentLevel = new LoadScreen(this, currentArea.getLevel());
        this.setScreen(currentLevel);
    }

    public void loadNextLevel() {
        if (currentArea.isLastFloor()) {
            currentArea.loadLevel(AreaID.HUB);
            playerStats.setHealth(playerStats.getMaxHealth());
            currentLevel = new LoadScreen(this, currentArea.getLevel());
        } else {
            currentLevel = new LoadScreen(this, currentArea.nextLevel());
        }
        this.setScreen(currentLevel);
    }

    public void returnToHub() {
        playerStats.setHealth(playerStats.getMaxHealth());
        playerStats.addCrystals(-playerStats.getCrystals());
        loadNewArea(AreaID.HUB);
    }

    public void openStats(GameScreen gameScreen) {
        if (statsScreen == null) statsScreen = new CharacterStatsScreen(this);
        this.gameScreen = gameScreen;
        this.setScreen(statsScreen);
    }

    public void closeStats() {
        this.setScreen(gameScreen);
    }

    @Override
    public void resume() {

    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
