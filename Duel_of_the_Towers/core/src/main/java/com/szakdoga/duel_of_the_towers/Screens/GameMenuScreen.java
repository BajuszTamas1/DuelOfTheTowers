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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.szakdoga.duel_of_the_towers.APPNetworking.ClientHandler;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;
import com.szakdoga.duel_of_the_towers.Enums.Multi;
import com.szakdoga.duel_of_the_towers.Enums.PlayType;
import com.szakdoga.duel_of_the_towers.UserSession;

import java.io.IOException;

public class GameMenuScreen implements Screen {

    private final Game game;
    private final Texture background;
    private final SpriteBatch batch;
    private Stage stage;
    private Table table;
    private Table modeTable;
    private Table difficultyTable;
    private Table localMultiTable;
    private Table inputTable;
    private Label.LabelStyle labelStyle;
    private Label.LabelStyle shadowLabelStyle;
    private BitmapFont font;
    private BitmapFont inputLabelFont;
    private TextButton singlePlayerButton;
    private TextButton localMultiButton;
    private TextButton onlineMultiButton;
    private TextButton easyDifficultyButton;
    private TextButton mediumDifficultyButton;
    private TextButton hardDifficultyButton;
    private TextButton playButton;
    private PlayType playType = PlayType.SINGLE_PLAYER;
    private Difficulty difficulty = Difficulty.EASY;
    private Multi multi;
    private TextField player1NameField;
    private TextField player2NameField;
    private TextField ipField;
    private TextureRegionDrawable defaultBackground;
    private TextureRegionDrawable errorBackground;
    private ClientHandler clientHandler;

    public GameMenuScreen(Game game) {
        this.game = game;
        this.background = new Texture(Gdx.files.internal("background.png"));
        this.batch = new SpriteBatch();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Skin skin = new Skin();
        skin.addRegions(new TextureAtlas(Gdx.files.internal("uiskin.atlas")));

        font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        font.getData().setScale(0.4f);
        BitmapFont largeFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        largeFont.getData().setScale(1.2f);
        inputLabelFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        inputLabelFont.getData().setScale(0.4f);

        BitmapFont shadowFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        shadowFont.getData().setScale(1.2f);
        shadowFont.setColor(Color.BLACK);

        labelStyle = new Label.LabelStyle();
        labelStyle.font = largeFont;
        labelStyle.fontColor = Color.WHITE;

        Label.LabelStyle backStyle = new Label.LabelStyle();
        backStyle.font = new BitmapFont(Gdx.files.internal("Fonts/verdana-white.fnt"));
        backStyle.fontColor = Color.WHITE;

        Label.LabelStyle inputLabelStyle = new Label.LabelStyle();
        inputLabelStyle.font = inputLabelFont;
        inputLabelStyle.fontColor = Color.WHITE;

        shadowLabelStyle = new Label.LabelStyle();
        shadowLabelStyle.font = shadowFont;
        shadowLabelStyle.fontColor = Color.BLACK;

        BitmapFont inputFont = new BitmapFont(Gdx.files.internal("Fonts/verdana.fnt"));
        inputFont.getData().setScale(1f);
        inputFont.setColor(Color.BLACK);

        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = inputFont;
        textFieldStyle.fontColor = Color.BLACK;
        textFieldStyle.focusedFontColor = Color.BLACK;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        defaultBackground = new TextureRegionDrawable(new Texture(pixmap));
        textFieldStyle.background = defaultBackground;
        textFieldStyle.cursor = new TextureRegionDrawable(new Texture(pixmap));
        textFieldStyle.selection = new TextureRegionDrawable(new Texture(pixmap));

        Pixmap errorPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        errorPixmap.setColor(Color.SALMON);
        errorPixmap.fill();
        errorBackground = new TextureRegionDrawable(new Texture(errorPixmap));

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = skin.getDrawable("default-round");
        buttonStyle.down = skin.getDrawable("default-round-down");
        buttonStyle.checked = skin.getDrawable("default-round");

        TextButton.TextButtonStyle backButtonStyle = new TextButton.TextButtonStyle();
        backButtonStyle.font = inputFont;
        backButtonStyle.fontColor = Color.WHITE;
        backButtonStyle.up = skin.getDrawable("default-round");
        backButtonStyle.down = skin.getDrawable("default-round-down");
        backButtonStyle.checked = skin.getDrawable("default-round");

        TextButton.TextButtonStyle selectedButtonStyle = new TextButton.TextButtonStyle(buttonStyle);
        selectedButtonStyle.up = skin.getDrawable("default-round");
        selectedButtonStyle.down = skin.getDrawable("default-round-down");
        selectedButtonStyle.checked = skin.getDrawable("default-round");
        selectedButtonStyle.checkedFontColor = Color.RED;

        singlePlayerButton = new TextButton("Single Player", buttonStyle);
        localMultiButton = new TextButton("Local Multiplayer", buttonStyle);
        onlineMultiButton = new TextButton("Online Multiplayer", buttonStyle);

        easyDifficultyButton = new TextButton("Easy", buttonStyle);
        mediumDifficultyButton = new TextButton("Medium", buttonStyle);
        hardDifficultyButton = new TextButton("Hard", buttonStyle);

        playButton = new TextButton("PLAY", buttonStyle);

        Label backButtonLabel = new Label("<-", backStyle);
        Container<Label> backContainer = new Container<>(backButtonLabel);
        backContainer.pad(0, 10, 0, 10);
        TextButton backButton = new TextButton("", backButtonStyle);
        backButton.add(backContainer);

        ButtonGroup<TextButton> modeButtonGroup = new ButtonGroup<>(singlePlayerButton, localMultiButton,
                onlineMultiButton);
        modeButtonGroup.setMaxCheckCount(1);
        modeButtonGroup.setMinCheckCount(1);
        modeButtonGroup.setUncheckLast(true);
        modeButtonGroup.setChecked(playType == PlayType.SINGLE_PLAYER ? "Single Player"
            : playType == PlayType.LOCAL_MULTIPLAYER ? "Local Multiplayer" : "Online Multiplayer");

        ButtonGroup<TextButton> difficultyButtonGroup = new ButtonGroup<>(easyDifficultyButton,
                mediumDifficultyButton,
                hardDifficultyButton);
        difficultyButtonGroup.setMaxCheckCount(1);
        difficultyButtonGroup.setMinCheckCount(1);
        difficultyButtonGroup.setUncheckLast(true);
        difficultyButtonGroup.setChecked(
            difficulty == Difficulty.EASY ? "Easy" : difficulty == Difficulty.MEDIUM ? "Medium" : "Hard");


        player1NameField = new TextField(UserSession.getLoggedInUser(), textFieldStyle);
        player1NameField.setDisabled(true);
        player2NameField = new TextField("", textFieldStyle);

        localMultiTable = new Table();
        localMultiTable.add(new Label("Player 1 name:", inputLabelStyle)).padRight(10);
        localMultiTable.add(player1NameField).width(200).height(50).padRight(20);
        localMultiTable.add(new Label("Player 2 name:", inputLabelStyle)).padRight(10);
        localMultiTable.add(player2NameField).width(200).height(50);

        ipField = new TextField("", textFieldStyle);
        inputTable = new Table();
        inputTable.add(new Label("IP:", new Label.LabelStyle(inputLabelFont, Color.WHITE))).padRight(10);
        inputTable.add(ipField).width(200).height(50).padRight(20);

        modeTable = new Table();
        modeTable.add(singlePlayerButton).width(250).height(75).pad(10).padBottom(30);
        modeTable.add(localMultiButton).width(250).height(75).pad(10).padBottom(30);
        modeTable.add(onlineMultiButton).width(250).height(75).pad(10).padBottom(30);

        difficultyTable = new Table();
        difficultyTable.add(easyDifficultyButton).width(125).height(50).pad(10).padBottom(30);
        difficultyTable.add(mediumDifficultyButton).width(125).height(50).pad(10).padBottom(30);
        difficultyTable.add(hardDifficultyButton).width(125).height(50).pad(10).padBottom(30);

        Table backTable = new Table();
        backTable.top().left();
        backTable.setFillParent(true);
        backTable.add(backButton).width(50).height(50).pad(20);
        stage.addActor(backTable);

        singlePlayerButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playType = PlayType.SINGLE_PLAYER;
                updateTable();
                updateButtonStyles();
            }
        });

        localMultiButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playType = PlayType.LOCAL_MULTIPLAYER;
                updateTable();
                updateButtonStyles();
            }
        });

        onlineMultiButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playType = PlayType.ONLINE_MULTIPLAYER;
                updateTable();
                updateButtonStyles();
            }
        });

        easyDifficultyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                difficulty = Difficulty.EASY;
                updateButtonStyles();
            }
        });

        mediumDifficultyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                difficulty = Difficulty.MEDIUM;
                updateButtonStyles();
            }
        });

        hardDifficultyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                difficulty = Difficulty.HARD;
                updateButtonStyles();
            }
        });


        playButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String player1Name = player1NameField.getText();
                String player2Name = player2NameField.getText();
                boolean valid = true;
                if (player2Name.isEmpty() && playType == PlayType.LOCAL_MULTIPLAYER) {
                    player2NameField.getStyle().background = errorBackground;
                    valid = false;
                } else {
                    player2NameField.getStyle().background = defaultBackground;
                }
                if (valid) {
                    if (playType == PlayType.SINGLE_PLAYER || playType == PlayType.LOCAL_MULTIPLAYER) {
                        game.setScreen(new GameScreen(game, difficulty, playType, player1Name, player2Name));
                    } else {
                        if (multi == Multi.JOIN) {
                            String ip = ipField.getText();
                            if (!ip.isEmpty()) {
                                clientHandler = new ClientHandler();
                                try {
                                    clientHandler.connect("ws."+ip, 54555);
                                    clientHandler.sendUsername(UserSession.getLoggedInUser());
                                    game.setScreen(new ReadyScreen(game, clientHandler));
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                }
            }
        });

        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
            }
        });

        updateTable();
        updateButtonStyles();
    }

    private void updateTable() {
        if (table != null) {
            table.remove();
        }
        Label shadowLabel = new Label("Menu", shadowLabelStyle);
        Label titleLabel = new Label("Menu", labelStyle);

        table = new Table();
        table.setFillParent(true);
        table.add(shadowLabel).padBottom(20).pad(20, 115, 10, -115);
        table.add(titleLabel).padBottom(20).pad(10, -400, 10, 400);
        table.row();

        table.add(modeTable).padTop(20).pad(0, 115, 0, -115);
        table.row();
        if (null != playType) {
            switch (playType) {
                case SINGLE_PLAYER:
                    table.add(difficultyTable).padTop(20).pad(0, 115, 0, -115);
                    table.row();
                    multi = null;
                    break;
                case LOCAL_MULTIPLAYER:
                    table.add(localMultiTable).padTop(20).pad(0, 115, 0, -115);
                    table.row();
                    multi = null;
                    break;
                case ONLINE_MULTIPLAYER:
                    table.add(new Label("Available servers: " + "duelofthetowers.eu", new Label.LabelStyle(inputLabelFont, Color.WHITE)))
                        .padTop(20).pad(0, 115, 0, -115);
                    table.row();
                    multi = Multi.JOIN;
                    break;
                default:
                    break;
            }
        }
        if (multi == Multi.JOIN) {
            table.add(inputTable).padTop(20).pad(0, 115, 0, -115);
            table.row();
        }
        table.add(playButton).width(150).height(75).pad(50, 115, 10, -115);
        table.row();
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
    }

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
    }

    private void updateButtonStyles() {
        singlePlayerButton.getLabel().setColor(singlePlayerButton.isChecked() ? Color.RED : Color.WHITE);
        localMultiButton.getLabel().setColor(localMultiButton.isChecked() ? Color.RED : Color.WHITE);
        onlineMultiButton.getLabel().setColor(onlineMultiButton.isChecked() ? Color.RED : Color.WHITE);

        easyDifficultyButton.getLabel().setColor(easyDifficultyButton.isChecked() ? Color.RED : Color.WHITE);
        mediumDifficultyButton.getLabel().setColor(mediumDifficultyButton.isChecked() ? Color.RED : Color.WHITE);
        hardDifficultyButton.getLabel().setColor(hardDifficultyButton.isChecked() ? Color.RED : Color.WHITE);
    }
}
