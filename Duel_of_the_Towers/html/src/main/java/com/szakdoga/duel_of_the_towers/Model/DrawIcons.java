package com.szakdoga.duel_of_the_towers.Model;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.szakdoga.duel_of_the_towers.Constants.Constants;
import com.szakdoga.duel_of_the_towers.Entities.Player;
import com.szakdoga.duel_of_the_towers.Enums.PlayType;

public class DrawIcons implements Constants{
    private final BitmapFont font;
    private final BitmapFont numberFont;
    private final BitmapFont costFont;
    private final int GiconW = 40;
    private final int GiconH = 40;
    private final int iconW = 50;
    private final int iconH = 50;

    public DrawIcons() {
        this.font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white20.fnt"));
        this.numberFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white20.fnt"));
        numberFont.getData().setScale(1.5f);
        this.costFont = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white20.fnt"));
        costFont.getData().setScale(1.2f);
    }

    public void draw(SpriteBatch batch, ShapeRenderer shapeRenderer, Texture[] menuTextures, Texture[] unitTextures, Player player1, Player player2, PlayType playType) {
        shapeRenderer.setAutoShapeType(true);
        shapeRenderer.set(ShapeRenderer.ShapeType.Line);
        drawTeamShapes(shapeRenderer, playType);
        drawLeftTeam(batch, menuTextures, unitTextures, player1);
        drawRightTeam(batch, menuTextures, unitTextures, player2, playType);
        shapeRenderer.set(ShapeRenderer.ShapeType.Filled);
    }

    private void drawTeamShapes(ShapeRenderer shapeRenderer, PlayType playType) {
        for (int i = 0; i < 3; i++) {
            shapeRenderer.rect(35 + (i * 65) + 5, 650, 50, 50);
            if(playType == PlayType.LOCAL_MULTIPLAYER) {
                shapeRenderer.rect(1055 + (i * 65) + 5, 650, 50, 50);
            }
        }
    }

    private void drawLeftTeam(SpriteBatch batch, Texture[] menuTextures, Texture[] unitTextures, Player player1) {
        if (menuTextures[0] != null) {
            batch.draw(menuTextures[0], 20, 255, GiconW, GiconH);
        }
        if (menuTextures[1] != null) {
            batch.draw(menuTextures[1], 470, 25, GiconW, GiconH);
        }
        font.draw(batch, "" + (int) player1.gold, 430, 46);

        if (unitTextures[0] != null) {
            batch.draw(unitTextures[0], 44, 646, iconW, iconH);
            costFont.draw(batch, MELEE_COST + "$", 40, 640);
            numberFont.draw(batch, "1", 55, 610);
        }
        if (unitTextures[1] != null) {
            batch.draw(unitTextures[1], 105, 650, iconW, iconH);
            costFont.draw(batch, ARCHER_COST + "$", 105, 640);
            numberFont.draw(batch, "2", 125, 610);
        }
        if (unitTextures[2] != null) {
            batch.draw(unitTextures[2], 170, 655, iconW, iconH);
            costFont.draw(batch, SHIELD_COST + "$", 170, 640);
            numberFont.draw(batch, "3", 187, 610);
        }
    }

    private void drawRightTeam(SpriteBatch batch, Texture[] menuTextures, Texture[] unitTextures, Player player2, PlayType playType) {
        if (menuTextures[0] != null) {
            batch.draw(menuTextures[0], 1210, 255, GiconW, GiconH);
        }
        if(playType == PlayType.LOCAL_MULTIPLAYER) {
            if (menuTextures[1] != null) {
                batch.draw(menuTextures[1], 770, 25, GiconW, GiconH);
            }
            font.draw(batch, "" + (int) player2.gold, 820, 46);
        }
        batch.end();

        batch.begin();
        if(playType == PlayType.LOCAL_MULTIPLAYER) {
            if (unitTextures[0] != null) {
                batch.draw(unitTextures[0], 1066, 646, iconW, iconH);
                costFont.draw(batch, MELEE_COST + "$", 1060, 640);
                numberFont.draw(batch, "7", 1075, 610);
            }
            if (unitTextures[1] != null) {
                batch.draw(unitTextures[1], 1125, 650, iconW, iconH);
                costFont.draw(batch, ARCHER_COST + "$", 1125, 640);
                numberFont.draw(batch, "8", 1145, 610);
            }
            if (unitTextures[3] != null) {
                batch.draw(unitTextures[3], 1190, 655, iconW, iconH);
                costFont.draw(batch, SHIELD_COST + "$", 1190, 640);
                numberFont.draw(batch, "9", 1207, 610);
            }
        }
        batch.end();
        batch.begin();
    }

}
