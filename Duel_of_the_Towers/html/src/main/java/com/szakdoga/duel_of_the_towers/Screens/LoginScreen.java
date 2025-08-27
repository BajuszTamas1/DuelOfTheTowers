package com.szakdoga.duel_of_the_towers.Screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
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
import com.szakdoga.duel_of_the_towers.UserService;
import com.szakdoga.duel_of_the_towers.UserSession;

public class LoginScreen implements Screen {
    private final Stage stage;
    private final UserService userService;
    private final Texture background;
    private final SpriteBatch batch;
    private final TextField usernameField;
    private final TextField passwordField;

    public LoginScreen(final Game game, String platform) {
        UserSession.setPlatform(platform);
        stage = new Stage();
        userService = new UserService();
        batch = new SpriteBatch();
        background = new Texture(Gdx.files.internal("background.png"));

        Skin skin = new Skin();
        skin.addRegions(new TextureAtlas(Gdx.files.internal("uiskin.atlas")));

        BitmapFont font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        font.getData().setScale(0.75f);
        font.setColor(Color.WHITE);
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;

        BitmapFont buttonFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white.fnt"));
        buttonFont.getData().setScale(0.6f);
        buttonFont.setColor(Color.WHITE);
        Label.LabelStyle buttonLabelStyle = new Label.LabelStyle();
        buttonLabelStyle.font = buttonFont;

        BitmapFont inputFont = new BitmapFont(Gdx.files.internal("Fonts/verdana.fnt"));
        inputFont.getData().setScale(1.3f);
        inputFont.setColor(Color.BLACK);

        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = inputFont;
        textFieldStyle.fontColor = Color.BLACK;
        textFieldStyle.focusedFontColor = Color.BLACK;

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = buttonFont;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = skin.getDrawable("default-round");
        buttonStyle.down = skin.getDrawable("default-round-down");
        buttonStyle.checked = skin.getDrawable("default-round");

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        textFieldStyle.background = new TextureRegionDrawable(new Texture(pixmap));
        textFieldStyle.cursor = new TextureRegionDrawable(new Texture(pixmap));
        textFieldStyle.selection = new TextureRegionDrawable(new Texture(pixmap));

        Table table = new Table();
        table.setFillParent(true);

        Label usernameLabel = new Label("Username:", labelStyle);
        Label passwordLabel = new Label("Password:", labelStyle);

        usernameField = new TextField("", textFieldStyle);
        passwordField = new TextField("", textFieldStyle);
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        Label loginLabel = new Label("Login", buttonLabelStyle);
        Container<Label> loginContainer = new Container<Label>(loginLabel);
        loginContainer.pad(0, -50, 10, 50);
        TextButton loginButton = new TextButton("", buttonStyle);
        loginButton.add(loginContainer);

        Label registerLabel = new Label("Register", buttonLabelStyle);
        Container<Label> registerContainer = new Container<Label>(registerLabel);
        registerContainer.pad(0, -15, 10, 15);
        TextButton registerButton = new TextButton("", buttonStyle);
        registerButton.add(registerContainer);

        loginButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                userService.loginUser(usernameField.getText(), passwordField.getText(), UserSession.getPlatform(), new Net.HttpResponseListener() {
                    @Override
                    public void handleHttpResponse(Net.HttpResponse httpResponse) {
                        if (httpResponse.getStatus().getStatusCode() == 200) {
                            usernameField.setColor(Color.WHITE);
                            passwordField.setColor(Color.WHITE);
                            Gdx.app.postRunnable(new Runnable() {
                                @Override
                                public void run() {
                                    UserSession.setLoggedInUser(usernameField.getText());
                                    game.setScreen(new MainMenuScreen(game));
                                }
                            });
                        } else {
                            System.out.println("Login failed: " + httpResponse.getResultAsString());
                            usernameField.setColor(Color.RED);
                            passwordField.setColor(Color.RED);
                        }
                    }

                    @Override
                    public void failed(Throwable t) {
                        System.out.println("Login request failed: " + t.getMessage());
                    }

                    @Override
                    public void cancelled() {
                        System.out.println("Login request cancelled");
                    }
                });
            }
        });

        registerButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                userService.registerUser(usernameField.getText(), passwordField.getText(), UserSession.getPlatform(), new Net.HttpResponseListener() {
                    @Override
                    public void handleHttpResponse(Net.HttpResponse httpResponse) {
                        if (httpResponse.getStatus().getStatusCode() == 201) {
                            System.out.println("Registration successful");
                            usernameField.setColor(Color.WHITE);
                            passwordField.setColor(Color.WHITE);
                        } else {
                            System.out.println("Registration failed: " + httpResponse.getResultAsString());
                            usernameField.setColor(Color.RED);
                            passwordField.setColor(Color.RED);
                        }
                    }

                    @Override
                    public void failed(Throwable t) {
                        System.out.println("Registration request failed: " + t.getMessage());
                    }

                    @Override
                    public void cancelled() {
                        System.out.println("Registration request cancelled");
                    }
                });
            }
        });

        table.add(usernameLabel);
        table.add(usernameField).width(200).pad(10).padTop(20);
        table.row();
        table.add(passwordLabel);
        table.add(passwordField).width(200).pad(10).padTop(20);
        table.row();
        table.add(loginButton).width(200).height(75).pad(10).padTop(20);
        table.add(registerButton).width(200).height(75).pad(10).padTop(20);

        stage.addActor(table);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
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
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
