package com.szakdoga.duel_of_the_towers.Screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.szakdoga.duel_of_the_towers.APPNetworking.ClientHandler;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;
import com.szakdoga.duel_of_the_towers.Enums.PlayType;
import com.szakdoga.duel_of_the_towers.UserSession;

public class ReadyScreen implements Screen {
    private final Game game;
    private final ClientHandler clientHandler;
    private final Stage stage;
    private final Label opponentLabel;
    private final Texture background;
    private final Texture leftTowerSprite;
    private final Texture rightTowerSprite;
    private final Texture whiteTexture;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private boolean isReady = false;
    public static String opponentUsername;

    public ReadyScreen(Game game, final ClientHandler clientHandler) {
        this.game = game;
        this.clientHandler = clientHandler;
        this.stage = new Stage(new ScreenViewport());
        this.batch = new SpriteBatch();
        this.shapeRenderer = new ShapeRenderer();
        this.background = new Texture(Gdx.files.internal("background.png"));
        this.leftTowerSprite = new Texture(Gdx.files.internal("Sprites/Left/Tower/0.png"));
        this.rightTowerSprite = new Texture(Gdx.files.internal("Sprites/Right/Tower/0.png"));
        Gdx.input.setInputProcessor(stage);
        BitmapFont font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        font.getData().setScale(0.6f);
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;

        opponentLabel = new Label("Waiting for opponent...", labelStyle);
        opponentLabel.setPosition(450, 400);
        stage.addActor(opponentLabel);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        this.whiteTexture = new Texture(pixmap);
        pixmap.dispose();

        Skin skin = new Skin();
        skin.add("default-font", font);
        skin.addRegions(new TextureAtlas(Gdx.files.internal("uiskin.atlas")));
        TextButtonStyle textButtonStyle = new TextButtonStyle();
        textButtonStyle.font = skin.getFont("default-font");
        textButtonStyle.up = skin.getDrawable("default-round");
        textButtonStyle.down = skin.getDrawable("default-round-down");
        textButtonStyle.checked = skin.getDrawable("default-round");

        Label readyLabel = new Label("READY", labelStyle);
        Container<Label> readyContainer = new Container<>(readyLabel);
        readyContainer.pad(-1, -15, 1, 15);

        TextButton readyButton = new TextButton("", textButtonStyle);
        readyButton.add(readyContainer);
        readyButton.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ChangeListener() {
            @Override
            public void changed(com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                isReady = true;
                clientHandler.sendReadyMessage(isReady);
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.add(readyButton).width(200).height(75).padTop(100);
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        batch.begin();
        batch.draw(background, 0, 75, 1280, 720);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.GRAY);
        shapeRenderer.rect(0, 0, 1280, 75);
        batch.draw(leftTowerSprite, 35, 75);
        batch.draw(rightTowerSprite, 1280 - 240, 75);
        batch.setColor(0, 0, 0, 0.5f);
        batch.draw(whiteTexture, 0, 0, 1280, 720);
        batch.setColor(1, 1, 1, 1);
        batch.end();
        shapeRenderer.end();
        stage.draw();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        if(opponentUsername != null){
            opponentLabel.setText("Opponent: " + opponentUsername);
            if (clientHandler.isGameReady()) {
                game.setScreen(new GameScreen(game, Difficulty.EASY, PlayType.ONLINE_MULTIPLAYER, UserSession.getLoggedInUser(), ClientHandler.getOpponentUsername(),
                    clientHandler));
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void hide() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }
}
