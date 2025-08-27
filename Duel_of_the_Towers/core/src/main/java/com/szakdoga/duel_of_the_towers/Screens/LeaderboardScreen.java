package com.szakdoga.duel_of_the_towers.Screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.net.HttpStatus;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.szakdoga.duel_of_the_towers.Model.LeaderboardEntry;
import com.szakdoga.duel_of_the_towers.UserService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LeaderboardScreen implements Screen {

    private final Game game;
    private final Texture background;
    private final SpriteBatch batch;
    private Stage stage;
    private BitmapFont font;
    private BitmapFont boardDataFont;
    private Table scrollTable;
    private final UserService userService;
    private final List<LeaderboardEntry> allEntries;
    private final SelectBox.SelectBoxStyle selectBoxStyle = new SelectBox.SelectBoxStyle();
    private SelectBox<String> difficultySelectBox;
    private SelectBox<String> platformSelectBox;

    public LeaderboardScreen(Game game) {
        this.game = game;
        this.background = new Texture(Gdx.files.internal("background.png"));
        this.batch = new SpriteBatch();
        this.userService = new UserService();
        this.allEntries = new ArrayList<>();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Skin skin = new Skin();
        skin.addRegions(new TextureAtlas(Gdx.files.internal("uiskin.atlas")));

        font = new BitmapFont(Gdx.files.internal("Fonts/verdana39.fnt"));
        font.getData().setScale(0.8f);
        BitmapFont largeFont = new BitmapFont(Gdx.files.internal("Fonts/verdana-white.fnt"));
        largeFont.getData().setScale(1.0f);

        BitmapFont titleFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        titleFont.getData().setScale(1.2f);

        BitmapFont boardFont = new BitmapFont(Gdx.files.internal("Fonts/verdana39.fnt"));

        boardDataFont = new BitmapFont(Gdx.files.internal("Fonts/verdana-white.fnt"));
        boardDataFont.getData().setScale(0.8f);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = largeFont;
        labelStyle.fontColor = Color.WHITE;

        Label.LabelStyle titleLabelStyle = new Label.LabelStyle();
        titleLabelStyle.font = titleFont;
        titleLabelStyle.fontColor = Color.WHITE;

        Label.LabelStyle shadowLabelStyle = new Label.LabelStyle();
        shadowLabelStyle.font = titleFont;
        shadowLabelStyle.fontColor = Color.BLACK;

        Label.LabelStyle boardLabelStyle = new Label.LabelStyle();
        boardLabelStyle.font = boardFont;
        boardLabelStyle.fontColor = Color.WHITE;

        Pixmap pixmapUP = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pixmapUP.setColor(Color.GRAY);
        pixmapUP.fill();

        Pixmap pixmapDOWN = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pixmapDOWN.setColor(Color.DARK_GRAY);
        pixmapDOWN.fill();

        TextButton.TextButtonStyle backButtonStyle = new TextButton.TextButtonStyle();
        backButtonStyle.font = largeFont;
        backButtonStyle.fontColor = Color.WHITE;
        backButtonStyle.up = skin.getDrawable("default-round");
        backButtonStyle.down = skin.getDrawable("default-round-down");
        backButtonStyle.checked = skin.getDrawable("default-round");

        Label shadow = new Label("Leaderboard", shadowLabelStyle);
        Label title = new Label("Leaderboard", titleLabelStyle);

        Label nameLabel = new Label("Name", boardLabelStyle);
        Label timeLabel = new Label("Time", boardLabelStyle);
        Label platformLabel = new Label("Platform", boardLabelStyle);
        Label difficultyLabel = new Label("Difficulty", boardLabelStyle);

        Label backLabel = new Label("<-", labelStyle);
        Container<Label> backContainer = new Container<>(backLabel);
        backContainer.pad(0, 10, 0, 10);

        TextButton backButton = new TextButton("", backButtonStyle);
        backButton.add(backContainer);
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
            }
        });

        selectBoxStyle.font = boardDataFont;
        selectBoxStyle.fontColor = Color.WHITE;
        selectBoxStyle.background = new TextureRegionDrawable(new Texture(pixmapDOWN));
        selectBoxStyle.scrollStyle = new ScrollPane.ScrollPaneStyle();
        selectBoxStyle.listStyle = new com.badlogic.gdx.scenes.scene2d.ui.List.ListStyle();
        selectBoxStyle.listStyle.font = boardDataFont;
        selectBoxStyle.listStyle.fontColorSelected = Color.WHITE;
        selectBoxStyle.listStyle.fontColorUnselected = Color.GRAY;
        selectBoxStyle.listStyle.selection = new TextureRegionDrawable(new Texture(pixmapUP));

        difficultySelectBox = new SelectBox<>(selectBoxStyle);
        difficultySelectBox.setItems("All", "Easy", "Medium", "Hard");
        difficultySelectBox.setSelected("All");
        difficultySelectBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                filterLeaderboard();
            }
        });

        platformSelectBox = new SelectBox<>(selectBoxStyle);
        platformSelectBox.setItems("All", "App", "Web");
        platformSelectBox.setSelected("All");
        platformSelectBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                filterLeaderboard();
            }
        });

        Table table = new Table();
        table.top();
        table.setFillParent(true);
        table.add(shadow).pad(10, 380, 0, -380);
        table.add(title).pad(0, -80, 0, 80);
        table.row();
        table.add(difficultySelectBox).pad(10, 535, 0, -535);
        table.add(platformSelectBox).pad(10, 345, 0, -345);
        table.row();
        table.add(nameLabel).pad(10, -50, 0, 50);
        table.add(timeLabel).pad(10, -250, 0, 250);
        table.add(difficultyLabel).pad(10, -250, 0, 250);
        table.add(platformLabel).pad(10, -150, 0, 150);
        table.row();

        scrollTable = new Table();
        ScrollPane scrollPane = new ScrollPane(scrollTable);
        table.add(scrollPane).colspan(4).width(1280);
        table.row();

        stage.addActor(table);

        Table backTable = new Table();
        backTable.top().left();
        backTable.setFillParent(true);
        backTable.add(backButton).width(50).height(50).pad(20);
        stage.addActor(backTable);

        showLeaderboardData();
    }

    public void addRow(String name, int score, String platform, String difficulty) {
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = boardDataFont;
        labelStyle.fontColor = Color.WHITE;

        int min = score / 60;
        int sec = score % 60;
        String time = (min < 10 ? "0" : "") + min + ":" + (sec < 10 ? "0" : "") + sec;

        Label nameLabel = new Label(name, labelStyle);
        Label timeLabel = new Label(time, labelStyle);
        Label platformLabel = new Label(platform, labelStyle);
        Label difficultyLabel = new Label(difficulty, labelStyle);
        nameLabel.setWidth(200);
        timeLabel.setWidth(200);
        platformLabel.setWidth(200);
        difficultyLabel.setWidth(200);

        nameLabel.setAlignment(1);
        timeLabel.setAlignment(1);
        platformLabel.setAlignment(1);
        difficultyLabel.setAlignment(1);


        scrollTable.add(nameLabel).width(100).pad(0, -310, 0, 310).center();
        scrollTable.add(timeLabel).width(100).pad(0, -135, 0, 135).center();
        scrollTable.add(difficultyLabel).width(100).pad(0, 80, 0, -80).center();
        scrollTable.add(platformLabel).width(100).pad(0, 255, 0, -255).center();
        scrollTable.row();
    }

    public void showLeaderboardData() {
        userService.getAllLeaderboardEntries(new HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                if (httpResponse.getStatus().getStatusCode() == HttpStatus.SC_OK) {
                    String response = httpResponse.getResultAsString();
                    String temp = response.substring(1, response.length() - 1);
                    String[] sepEntries = temp.split("},");
                    List<LeaderboardEntry> entries = new ArrayList<>();
                    for (int i = 0; i < sepEntries.length; i++) {
                        String entry = sepEntries[i];
                        if (i != sepEntries.length - 1) {
                            entry += "}";
                        }
                        String[] split = entry.substring(1, entry.length() - 1).split(",");
                        String username = split[0].split(":")[1].substring(1, split[0].split(":")[1].length() - 1);
                        int time = Integer.parseInt(split[3].split(":")[1]);
                        String platform = split[1].split(":")[1].substring(1, split[1].split(":")[1].length() - 1);
                        String difficulty = split[2].split(":")[1].substring(1, split[2].split(":")[1].length() - 1);
                        entries.add(new LeaderboardEntry(username, time, platform, difficulty));
                    }
                    Gdx.app.log("LeaderboardScreen", "Entries: " + entries);
                    allEntries.clear();
                    allEntries.addAll(entries);
                    allEntries.sort(Comparator.comparingInt(LeaderboardEntry::getTime));

                    filterLeaderboard();
                } else {

                    Gdx.app.error("LeaderboardScreen", "Failed to get leaderboard data: "
                        + httpResponse.getStatus().getStatusCode() + " - " + httpResponse.getResultAsString());
                    Gdx.app.postRunnable(() -> showLeaderboardData());
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.log("LeaderboardScreen", "Failed to get leaderboard data", t);
                Gdx.app.postRunnable(() -> showLeaderboardData());
            }

            @Override
            public void cancelled() {
                Gdx.app.log("LeaderboardScreen", "Request cancelled");
            }
        });
    }

    private void filterLeaderboard() {
        scrollTable.clearChildren();

        String selectedDifficulty = difficultySelectBox.getSelected();
        String selectedPlatform = platformSelectBox.getSelected();

        for (LeaderboardEntry entry : allEntries) {
            if ((selectedDifficulty.equals("All") || entry.getDifficulty().equalsIgnoreCase(selectedDifficulty))
                && (selectedPlatform.equals("All") || entry.getPlatform().equalsIgnoreCase(selectedPlatform))) {
                addRow(entry.getUsername(), entry.getTime(), entry.getPlatform(), entry.getDifficulty());
            }
        }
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
}
