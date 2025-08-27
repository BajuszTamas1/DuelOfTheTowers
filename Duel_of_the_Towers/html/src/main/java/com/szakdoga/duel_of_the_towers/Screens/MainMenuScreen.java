package com.szakdoga.duel_of_the_towers.Screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.szakdoga.duel_of_the_towers.UserSession;

public class MainMenuScreen implements Screen {
    private final Texture background;
    private final SpriteBatch batch;
    private final Game game;
    private Stage stage;
    private BitmapFont font;

    public MainMenuScreen(Game game) {
        this.game = game;
        this.background = new Texture(Gdx.files.internal("background.png"));
        this.batch = new SpriteBatch();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        font.getData().setScale(0.6f);

        Skin skin = new Skin();
        skin.addRegions(new TextureAtlas(Gdx.files.internal("uiskin.atlas")));

        BitmapFont largeFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        largeFont.getData().setScale(1.2f);

        BitmapFont shadowFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        shadowFont.getData().setScale(1.2f);
        shadowFont.setColor(Color.BLACK);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = largeFont;
        labelStyle.fontColor = Color.WHITE;

        Label.LabelStyle shadowLabelStyle = new Label.LabelStyle();
        shadowLabelStyle.font = shadowFont;
        shadowLabelStyle.fontColor = Color.BLACK;

        Label.LabelStyle buttonLabelStyle = new Label.LabelStyle();
        buttonLabelStyle.font = font;
        buttonLabelStyle.fontColor = Color.WHITE;


        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = skin.getDrawable("default-round");
        buttonStyle.down = skin.getDrawable("default-round-down");
        buttonStyle.checked = skin.getDrawable("default-round");

        Label shadowLabel = new Label("Duel of the Towers", shadowLabelStyle);
        Label titleLabel = new Label("Duel of the Towers", labelStyle);

        Label menuLabel = new Label("Menu", buttonLabelStyle);
        Container<Label> playContainer = new Container<>(menuLabel);
        playContainer.pad(0, -65, 10, 65);
        TextButton playButton = new TextButton("", buttonStyle);
        playButton.add(playContainer);
        playButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new GameMenuScreen(game));
            }
        });

        Label leaderboardLabel = new Label("Leaderboard", buttonLabelStyle);
        Container<Label> leaderboardContainer = new Container<>(leaderboardLabel);
        leaderboardContainer.pad(0, -10, 10, 10);

        TextButton leaderboardButton = new TextButton("", buttonStyle);
        leaderboardButton.add(leaderboardContainer);
        leaderboardButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                System.out.println("Leaderboard button clicked");
                game.setScreen(new LeaderboardScreen(game));
            }
        });

        Label logoutLabel = new Label("Logout", buttonLabelStyle);
        Container<Label> logoutContainer = new Container<>(logoutLabel);
        logoutContainer.pad(0, -60, 10, 60);

        TextButton logoutButton = new TextButton("", buttonStyle);
        logoutButton.add(logoutContainer);
        logoutButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                System.out.println("Logout button clicked");
                UserSession.logout();
                game.setScreen(new LoginScreen(game, UserSession.getPlatform()));
            }
        });

        Table buttonTable = new Table();
        buttonTable.add(playButton).width(250).height(75).pad(50, 10, 10, 10);
        buttonTable.add(leaderboardButton).width(250).height(75).pad(50, 10, 10, 10);

        Table table = new Table();
        table.setFillParent(true);
        table.add(shadowLabel).pad(-50, 350, 50, -350);
        table.add(titleLabel).pad(-60, -350, 50, 350);
        table.row();
        table.add(buttonTable).pad(50, 350, 10, -350);
        table.row();
        table.add(logoutButton).width(250).height(75).pad(50, 350, -50, -350);

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        batch.draw(background, 0, 0, 1280, 720);
        batch.end();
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
        stage.dispose();
        batch.dispose();
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
        font.dispose();
    }
}
