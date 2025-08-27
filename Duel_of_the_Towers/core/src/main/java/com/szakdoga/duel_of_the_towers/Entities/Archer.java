package com.szakdoga.duel_of_the_towers.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;

import java.util.LinkedList;

public class Archer extends Unit {

    public final LinkedList<Arrow> arrows = new LinkedList<>();
    private final Texture arrowSprite;

    public Archer(int team, int type, Texture[] moveSprites, Texture[] attackSprites, Texture arrowSprite, Difficulty difficulty) {
        super(team, type, moveSprites, attackSprites, difficulty);
        this.arrowSprite = arrowSprite;
    }

    @Override
    public void attack(Entity target) {
        this.target = target;
        setAttackIndexAndSprite();
        Vector2 arrowPos = calculateArrowPosition();
        createAndAddArrow(arrowPos);
        this.startedAttackTime = System.currentTimeMillis();
    }

    private void setAttackIndexAndSprite() {
        this.currAtkIdx = ((this.currAtkIdx == 2) ? 0 : this.currAtkIdx + 1);
        this.currSprite = this.attackSprites[this.currAtkIdx];
    }

    private Vector2 calculateArrowPosition() {
        return (this.team == LEFT_TEAM)
            ? new Vector2(this.position.x + 60, this.position.y + 13)
            : new Vector2(this.position.x, this.position.y + 13);
    }

    private void createAndAddArrow(Vector2 arrowPos) {
        Arrow arrow = new Arrow(this.team, arrowPos, arrowSprite);
        this.arrows.add(arrow);
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(this.currSprite, this.position.x, this.position.y, 60, 60);
        for (Arrow arrow : this.arrows) {
            arrow.draw(batch);
        }
    }
}
