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
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class GameOverScreen implements Screen {
    private final Stage stage;
    private final Texture background;
    private final Texture leftTowerSprite;
    private final Texture rightTowerSprite;
    private final Texture whiteTexture;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;

    public GameOverScreen(Game game,String winner) {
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

        Label winnerLabel = new Label("The winner of this game is: " + winner, labelStyle);
        winnerLabel.setPosition(350, 400);
        stage.addActor(winnerLabel);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        this.whiteTexture = new Texture(pixmap);
        pixmap.dispose();

        Skin skin = new Skin();
        skin.add("default-font", font);
        skin.addRegions(new TextureAtlas(Gdx.files.internal("uiskin.atlas")));
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = skin.getFont("default-font");
        textButtonStyle.up = skin.getDrawable("default-round");
        textButtonStyle.down = skin.getDrawable("default-round-down");
        textButtonStyle.checked = skin.getDrawable("default-round");

        Label menuLabel = new Label("MENU", labelStyle);
        Container<Label> menuContainer = new Container<>(menuLabel);
        menuContainer.pad(-1, -30, 1, 30);

        TextButton menuButton = new TextButton("", textButtonStyle);
        menuButton.setPosition(550, 250);
        menuButton.setWidth(200);
        menuButton.setHeight(75);
        menuButton.add(menuContainer);
        menuButton.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ChangeListener() {
            @Override
            public void changed(com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                game.setScreen(new GameMenuScreen(game));
            }
        });

        stage.addActor(menuButton);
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
