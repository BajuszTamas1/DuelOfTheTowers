package com.szakdoga.duel_of_the_towers.Model;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Hitbox {
    public final Rectangle box;
    public Vector2 position;

    public Hitbox(Vector2 initialPosition, int w, int h) {
        this.position = new Vector2(initialPosition);
        this.box = new Rectangle(position.x, position.y, w, h);
    }

    private void synchronizeBoundingBoxPosition() {
        if (this.position != null) {
            this.box.setPosition(this.position);
        }
    }

    public boolean isCollided(Hitbox other) {
        return this.box.overlaps(other.box);
    }

    public void update(Vector2 newPosition) {
        this.position = new Vector2(newPosition);
        synchronizeBoundingBoxPosition();
    }
}
