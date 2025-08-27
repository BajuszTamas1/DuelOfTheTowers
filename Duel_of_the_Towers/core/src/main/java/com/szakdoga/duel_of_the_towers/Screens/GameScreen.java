package com.szakdoga.duel_of_the_towers.Screens;

import com.badlogic.gdx.*;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.szakdoga.duel_of_the_towers.APPNetworking.ClientHandler;
import com.szakdoga.duel_of_the_towers.Constants.Constants;
import com.szakdoga.duel_of_the_towers.Entities.Unit;
import com.szakdoga.duel_of_the_towers.Entities.Player;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;
import com.szakdoga.duel_of_the_towers.Enums.PlayType;
import com.szakdoga.duel_of_the_towers.Model.DrawIcons;
import com.szakdoga.duel_of_the_towers.UserService;
import com.szakdoga.duel_of_the_towers.UserSession;

public class GameScreen implements Screen, Constants {
    private static Difficulty difficulty = null;
    private static Player player1;
    private static Player player2;
    private static String player1Name;
    private static String player2Name;
    private static Texture background;
    private static BitmapFont font;
    private static AssetManager assetManager;
    private static boolean assetsLoaded = false;
    private static boolean isGameOver;
    private static final Texture[][] moveSpriteL = new Texture[3][8];
    private static final Texture[][] attackSpriteL = new Texture[3][3];
    private static Texture arrowSpriteL;
    private static Texture towerSpriteL;
    private static final Texture[][] moveSpriteR = new Texture[3][8];
    private static final Texture[][] attackSpriteR = new Texture[3][3];
    private static Texture arrowSpriteR;
    private static Texture towerSpriteR;
    private static final Texture[] menuSprites = new Texture[2];
    private static final Texture[] unitIcons = new Texture[4];
    private final Game game;
    private final PlayType playType;
    private final DrawIcons drawIcons;
    private final UserService userService;
    private ShapeRenderer shapeRenderer;
    private Stage stage;
    private SpriteBatch batch;
    private int cost;
    private float elapsedTime = 0;
    private ClientHandler clientHandler;

    public GameScreen(Game game, Difficulty diff, final PlayType playType, String player1Name, String player2Name) {
        this.game = game;
        difficulty = diff;
        this.playType = playType;
        this.shapeRenderer = new ShapeRenderer();
        this.stage = new Stage(new ScreenViewport());
        this.batch = new SpriteBatch();
        background = new Texture(Gdx.files.internal("background.png"));
        font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        font.getData().setScale(0.6f);
        this.userService = new UserService();
        assetManager = new AssetManager();
        loadAssets();
        player1 = new Player(LEFT_TEAM, player1Name, moveSpriteL, attackSpriteL, arrowSpriteL, towerSpriteL, Difficulty.EASY);
        player2 = new Player(RIGHT_TEAM, player2Name, moveSpriteR, attackSpriteR, arrowSpriteR, towerSpriteR, difficulty);
        player1.gold = 200;
        player2.gold = 200;
        GameScreen.player1Name = player1Name;
        if (playType == PlayType.SINGLE_PLAYER) {
            GameScreen.player2Name = "DOTT BOT";
        } else {
            GameScreen.player2Name = player2Name;
        }
        this.clientHandler = new ClientHandler();
        this.drawIcons = new DrawIcons();
        isGameOver = false;
        startTimers();
    }

    public GameScreen(Game game, Difficulty diff, final PlayType playType, String player1Name, String player2Name, ClientHandler clientHandler) {
        this.game = game;
        difficulty = diff;
        this.playType = playType;
        this.shapeRenderer = new ShapeRenderer();
        this.stage = new Stage(new ScreenViewport());
        this.batch = new SpriteBatch();
        background = new Texture(Gdx.files.internal("background.png"));
        font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        font.getData().setScale(0.6f);
        this.userService = new UserService();
        assetManager = new AssetManager();
        loadAssets();
        player1 = new Player(LEFT_TEAM, player1Name, moveSpriteL, attackSpriteL, arrowSpriteL, towerSpriteL, Difficulty.EASY);
        player2 = new Player(RIGHT_TEAM, player2Name, moveSpriteR, attackSpriteR, arrowSpriteR, towerSpriteR, difficulty);
        player1.gold = 200;
        player2.gold = 200;
        GameScreen.player1Name = player1Name;
        GameScreen.player2Name = player2Name;
        this.clientHandler = clientHandler;
        this.drawIcons = new DrawIcons();
        isGameOver = false;
        startTimers();
    }

    public static void loadAssets() {
        loadUnitAssets();
        loadArrowAssets();
        loadMiscAssets();
        initializeObjects();
    }

    private static void loadUnitAssets() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 8; j++) {
                loadAsset("Sprites/Left/Move/" + i + "/" + j + ".png");
                loadAsset("Sprites/Right/Move/" + i + "/" + j + ".png");
            }
            for (int j = 0; j < 3; j++) {
                loadAsset("Sprites/Left/Attack/" + i + "/" + j + ".png");
                loadAsset("Sprites/Right/Attack/" + i + "/" + j + ".png");
            }
        }
        for (int i = 0; i < 3 + 1; i++) {
            loadAsset("UnitIcons/" + i + ".png");
        }
    }

    private static void loadArrowAssets() {
        for (int i = 0; i < 1; i++) {
            loadAsset("Sprites/Left/Arrow/0.png");
            loadAsset("Sprites/Right/Arrow/0.png");
        }
    }

    private static void loadMiscAssets() {
        assetManager.load("GameIcons/heart.png", Texture.class);
        assetManager.load("GameIcons/gold.png", Texture.class);
        assetManager.load("Sprites/Left/Tower/0.png", Texture.class);
        assetManager.load("Sprites/Right/Tower/0.png", Texture.class);
        assetManager.load("Fonts/NewRocker-white.fnt", BitmapFont.class);
        assetManager.load("background.png", Texture.class);
    }

    private static void loadAsset(String path) {
        if (Gdx.files.internal(path).exists()) {
            assetManager.load(path, Texture.class);
        } else {
            Gdx.app.error("AssetLoader", "File not found: " + path);
        }
    }

    private static void initializeObjects() {
        if (assetManager.update()) {
            assetsLoaded = true;
            initializeUnitTextures();
            initializeMiscTextures();
            initializePlayers();
        }
    }

    private static void initializeUnitTextures() {
        loadTexturesFromAssetManager(assetManager, moveSpriteL, "Sprites/Left/Move", "move");
        loadTexturesFromAssetManager(assetManager, attackSpriteL, "Sprites/Left/Attack", "attack");
        loadTexturesFromAssetManager(assetManager, moveSpriteR, "Sprites/Right/Move", "move");
        loadTexturesFromAssetManager(assetManager, attackSpriteR, "Sprites/Right/Attack", "attack");
    }

    private static void initializeMiscTextures() {
        towerSpriteL = assetManager.get("Sprites/Left/Tower/0.png", Texture.class);
        towerSpriteR = assetManager.get("Sprites/Right/Tower/0.png", Texture.class);
        arrowSpriteL = assetManager.get("Sprites/Left/Arrow/0.png", Texture.class);
        arrowSpriteR = assetManager.get("Sprites/Right/Arrow/0.png", Texture.class);
        menuSprites[0] = assetManager.get("GameIcons/heart.png", Texture.class);
        menuSprites[1] = assetManager.get("GameIcons/gold.png", Texture.class);
        loadUnitIconsFromAssetManager(assetManager);
        font = assetManager.get("Fonts/NewRocker-white.fnt", BitmapFont.class);
        font.getData().setScale(0.6f);
        background = assetManager.get("background.png", Texture.class);
    }

    private static void initializePlayers() {
        player1 = new Player(LEFT_TEAM, player1Name, moveSpriteL, attackSpriteL, arrowSpriteL, towerSpriteL, Difficulty.EASY);
        player2 = new Player(RIGHT_TEAM, player2Name, moveSpriteR, attackSpriteR, arrowSpriteR, towerSpriteR, difficulty);
        player1.gold = 200;
        player2.gold = 200;
    }

    private static void loadUnitIconsFromAssetManager(AssetManager assetManager) {
        for (int i = 0; i < 3 + 1; i++) {
            unitIcons[i] = assetManager.get("UnitIcons" + "/" + i + ".png", Texture.class);
        }
    }

    private static void loadTexturesFromAssetManager(AssetManager assetManager, Texture[][] targetArray, String path, String type) {
        for (int i = 0; i < 3; i++) {
            if (type.equals("move")) {
                for (int j = 0; j < 8; j++) {
                    targetArray[i][j] = assetManager.get(path + "/" + i + "/" + j + ".png", Texture.class);
                }
            } else if (type.equals("attack")) {
                for (int j = 0; j < 3; j++) {
                    targetArray[i][j] = assetManager.get(path + "/" + i + "/" + j + ".png", Texture.class);
                }
            }
        }
    }

    private void startTimers() {
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                Gdx.app.postRunnable(() -> render(Gdx.graphics.getDeltaTime()));
            }
        }, 0, 1);

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                Gdx.app.postRunnable(() -> {
                    if (!player1.spawnBuffer.isEmpty()) {
                        player1.activeUnits.add(player1.spawnBuffer.poll());
                    }
                    if (!player2.spawnBuffer.isEmpty()
                        && (playType == PlayType.LOCAL_MULTIPLAYER || playType == PlayType.ONLINE_MULTIPLAYER)) {
                        player2.activeUnits.add(player2.spawnBuffer.poll());

                    } else if (playType == PlayType.SINGLE_PLAYER) {
                        singlePlayerEnemy();
                    }
                });
            }
        }, 0, 4);

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                Gdx.app.postRunnable(() -> {
                    player1.gold += 50;
                    player2.gold += 50;
                });
            }
        }, 0, 5);
    }

    private void singlePlayerEnemy() {
        int random = (int) (Math.random() * 3);
        int unitCost = getCostForRandomUnit(random);
        if (player2.gold >= unitCost) {
            player2.queueUnit(unitCost, random);
            player2.activeUnits.add(player2.spawnBuffer.poll());
        }
    }

    private int getCostForRandomUnit(int random) {
        return switch (random) {
            case 0 -> MELEE_COST;
            case 1 -> ARCHER_COST;
            case 2 -> SHIELD_COST;
            default -> 0;
        };
    }

    @Override
    public void show() {
        clientHandler.setMessageConsumer(this::handleIncomingMessage);
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ESCAPE) {
                    isGameOver = true;
                    Timer.instance().clear();
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                if (playType == PlayType.SINGLE_PLAYER) {
                    handleSinglePlayerKeysPressed(keycode);
                } else if (playType == PlayType.LOCAL_MULTIPLAYER) {
                    handleLocalMultiplayerKeysPressed(keycode);
                } else if (playType == PlayType.ONLINE_MULTIPLAYER) {
                    handleOnlineMultiplayerKeysPressed(keycode, clientHandler);
                }
                return false;
            }
        });
    }

    private void handleSinglePlayerKeysPressed(int keycode) {
        switch (keycode) {
            case Input.Keys.NUM_1:
                Gdx.app.log("Input", "1");
                cost = MELEE_COST;
                player1.queueUnit(cost, MELEE);
                break;
            case Input.Keys.NUM_2:
                Gdx.app.log("Input", "2");
                cost = ARCHER_COST;
                player1.queueUnit(cost, ARCHER);
                break;
            case Input.Keys.NUM_3:
                Gdx.app.log("Input", "3");
                cost = SHIELD_COST;
                player1.queueUnit(cost, SHIELD);
                break;
        }
    }

    private void handleLocalMultiplayerKeysPressed(int keycode) {
        switch (keycode) {
            case Input.Keys.NUM_1:
                Gdx.app.log("Input", "1");
                cost = MELEE_COST;
                player1.queueUnit(cost, MELEE);
                break;
            case Input.Keys.NUM_2:
                Gdx.app.log("Input", "2");
                cost = ARCHER_COST;
                player1.queueUnit(cost, ARCHER);
                break;
            case Input.Keys.NUM_3:
                Gdx.app.log("Input", "3");
                cost = SHIELD_COST;
                player1.queueUnit(cost, SHIELD);
                break;
            case Input.Keys.NUM_7:
                Gdx.app.log("Input", "7");
                cost = MELEE_COST;
                player2.queueUnit(cost, MELEE);
                break;
            case Input.Keys.NUM_8:
                Gdx.app.log("Input", "8");
                cost = ARCHER_COST;
                player2.queueUnit(cost, ARCHER);
                break;
            case Input.Keys.NUM_9:
                Gdx.app.log("Input", "9");
                cost = SHIELD_COST;
                player2.queueUnit(cost, SHIELD);
                break;
        }
    }

    private void handleOnlineMultiplayerKeysPressed(int keycode, ClientHandler clientHandler) {
        switch (keycode) {
            case Input.Keys.NUM_1:
                Gdx.app.log("Input", "1");
                cost = MELEE_COST;
                player1.queueUnit(cost, MELEE);
                clientHandler.sendMessage("1");
                break;
            case Input.Keys.NUM_2:
                Gdx.app.log("Input", "2");
                cost = ARCHER_COST;
                player1.queueUnit(cost, ARCHER);
                clientHandler.sendMessage("2");
                break;
            case Input.Keys.NUM_3:
                Gdx.app.log("Input", "3");
                cost = SHIELD_COST;
                player1.queueUnit(cost, SHIELD);
                clientHandler.sendMessage("3");
                break;
        }
    }

    @Override
    public void render(float delta) {
        if (isGameOver) {
            Timer.instance().clear();
            return;
        }
        if (!assetsLoaded) {
            loadAssets();
        } else {
            clearScreen();
            drawUIBackground();
            drawBackground();
            drawIcons();
            drawPlayers();

            updateGold();
            updateElapsedTime(delta);
            String time = formatElapsedTime();
            drawElapsedTime(time);
            drawStage(delta);

            handleGameLogic();
        }
    }

    private void updateElapsedTime(float delta) {
        elapsedTime += delta;
    }

    private String formatElapsedTime() {
        int minutes = (int) elapsedTime / 60;
        int seconds = (int) elapsedTime % 60;
        return (minutes < 10 ? "0" : "") + minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }

    private void drawUIBackground() {
        batch.begin();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.GRAY);
        shapeRenderer.rect(0, 0, V_WIDTH, 75);
        batch.end();
        shapeRenderer.end();
    }

    private void drawBackground() {
        batch.begin();
        float backgroundHeight = V_HEIGHT - 75;
        batch.draw(background, 0, 75, V_WIDTH, backgroundHeight);
        batch.end();
    }

    private void drawIcons() {
        batch.begin();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawIcons.draw(batch, shapeRenderer, menuSprites, unitIcons, player1, player2, playType);
        shapeRenderer.end();
        batch.end();
    }

    private void clearScreen() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void handleGameLogic() {
        player1.simulate(player2);
        boolean p2Lose = player2.tower.health <= 0;
        if (p2Lose) {
            handlePlayer2Losing();
        }

        player2.simulate(player1);
        boolean p1Lose = player1.tower.health <= 0;
        if (p1Lose) {
            handlePlayer1Losing();
        }
    }

    private void handlePlayer2Losing() {
        if (playType == PlayType.SINGLE_PLAYER) {
            handleLeaderboard(elapsedTime);
        } else if (playType == PlayType.ONLINE_MULTIPLAYER) {
            clientHandler = null;
        }
        isGameOver = true;
        game.setScreen(new GameOverScreen(game, player1Name));
    }

    private void handlePlayer1Losing() {
        if (playType == PlayType.ONLINE_MULTIPLAYER) {
            clientHandler = null;
        }
        isGameOver = true;
        game.setScreen(new GameOverScreen(game, player2Name));
    }

    private void updateGold() {
        for (int i = 0; i < player1.activeUnits.size(); i++) {
            if (player1.activeUnits.get(i).health <= 0) {
                Unit unit = player1.activeUnits.remove(i);
                player2.gold += (int) unit.killReward;
            }
        }

        for (int i = 0; i < player2.activeUnits.size(); i++) {
            if (player2.activeUnits.get(i).health <= 0) {
                Unit unit = player2.activeUnits.remove(i);
                player1.gold += (int) unit.killReward;
            }
        }
    }

    private void drawPlayers() {
        batch.begin();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (player1 != null) {
            player1.draw(batch, shapeRenderer, playType);
        } else {
            Gdx.app.log("Player1", "is null");
        }
        if (player2 != null) {
            player2.draw(batch, shapeRenderer, playType);
        } else {
            Gdx.app.log("Player2", "is null");
        }
        shapeRenderer.end();
        batch.end();
    }

    private void drawElapsedTime(String time) {
        batch.begin();
        font.draw(batch, time, (float) V_WIDTH / 2 - 50, V_HEIGHT - 10);
        batch.end();
    }

    private void drawStage(float delta) {
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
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
        Timer.instance().clear();
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
            shapeRenderer = null;
        }
        if (batch != null) {
            batch.dispose();
            batch = null;
        }
        if (stage != null) {
            stage.dispose();
            stage = null;
        }
        if (background != null) {
            background.dispose();
            background = null;
        }
        if (assetManager != null) {
            assetManager.dispose();
            assetManager = null;
        }
    }

    public void handleLeaderboard(float elapsedTime) {
        String username = UserSession.getLoggedInUser();
        String platform = UserSession.getPlatform();
        String playDifficulty = difficulty.toString();
        Long time = (long) elapsedTime;
        userService.addLeaderboardEntry(username, platform, playDifficulty, time, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                Gdx.app.log("Leaderboard", "Entry added successfully");
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.log("Leaderboard", "Failed to add entry: " + t.getMessage());
            }

            @Override
            public void cancelled() {
                Gdx.app.log("Leaderboard", "Cancelled");
            }
        });
    }

    private void handleIncomingMessage(String message) {
        Gdx.app.log("Client", "Received message: " + message);
        switch (message) {
            case "1" -> {
                cost = MELEE_COST;
                player2.queueUnit(cost, MELEE);
            }
            case "2" -> {
                cost = ARCHER_COST;
                player2.queueUnit(cost, ARCHER);
            }
            case "3" -> {
                cost = SHIELD_COST;
                player2.queueUnit(cost, SHIELD);
            }
        }
    }
}
