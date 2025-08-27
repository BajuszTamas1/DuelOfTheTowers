package com.szakdoga.duel_of_the_towers.Entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;

public class Tower extends Entity {
    private final Texture sprite;

    public Tower(int team, int type, Texture towerSprite, Difficulty difficulty) {
        super(team, type, difficulty);
        this.sprite = towerSprite;
    }

    public void draw(ShapeRenderer shapeRenderer, SpriteBatch batch) {
        drawHealthBar(shapeRenderer);
        if(this.sprite != null) {
            batch.draw(this.sprite, this.position.x, this.position.y, 200, 185);
        }
    }

    private void drawHealthBar(ShapeRenderer shapeRenderer) {
        int percentage = (int) ((this.health * 100.0f) / TOWER_HEALTH);
        double fullBar = 100;

        if (this.team == LEFT_TEAM) {
            drawLeftBar(shapeRenderer, percentage, fullBar);
        } else {
            drawRightBar(shapeRenderer, percentage, fullBar);
        }
    }

    private void drawLeftBar(ShapeRenderer shapeRenderer, int percentage, double fullBar){
        int healthBar = (int) (fullBar * percentage / 100.0);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(this.position.x + 50, this.position.y + 190, healthBar, 25);
    }

    private void drawRightBar(ShapeRenderer shapeRenderer, int percentage, double fullBar){
        int healthBar = (int) (fullBar * percentage / 100.0);
        float healthBarX = this.position.x + 200 - healthBar - 2;
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(healthBarX - 50, this.position.y + 190, healthBar - 2, 25);
    }
}
