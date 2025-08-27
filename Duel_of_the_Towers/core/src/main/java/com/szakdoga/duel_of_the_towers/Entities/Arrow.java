package com.szakdoga.duel_of_the_towers.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.szakdoga.duel_of_the_towers.Constants.Constants;
import com.szakdoga.duel_of_the_towers.Model.Hitbox;

public class Arrow implements Constants {

    private final Hitbox hitbox;
    public final Vector2 pos;
    public final Vector2 initPos;
    private final double speed;
    private final Texture sprite;

    public Arrow(int team, Vector2 pos, Texture sprite) {
        this.pos = pos;
        this.initPos = new Vector2(this.pos);
        this.speed = ARROW_SPEED * team;
        this.sprite = sprite;
        this.hitbox = new Hitbox(this.pos, 30, 10);
    }

    public void move() {
        updatePosition();
        this.hitbox.update(this.pos);
    }

    private void updatePosition() {
        this.pos.x += (float) this.speed;
    }

    public boolean isCollided(Entity entity) {
        return entity != null && this.hitbox.isCollided(entity.hitbox);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(this.sprite, this.pos.x, this.pos.y);
    }
}
