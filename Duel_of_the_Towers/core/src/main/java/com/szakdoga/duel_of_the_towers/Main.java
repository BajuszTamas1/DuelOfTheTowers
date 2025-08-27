package com.szakdoga.duel_of_the_towers;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.szakdoga.duel_of_the_towers.Enums.Difficulty;
import com.szakdoga.duel_of_the_towers.Enums.PlayType;
import com.szakdoga.duel_of_the_towers.Screens.*;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    public SpriteBatch batch;
    public String platform;

    public Main(String platform){
        this.platform = platform;
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        setScreen(new LoginScreen(this, platform));
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
