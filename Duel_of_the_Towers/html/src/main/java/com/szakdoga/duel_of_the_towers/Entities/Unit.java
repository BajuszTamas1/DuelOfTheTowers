package com.szakdoga.duel_of_the_towers.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;
import com.szakdoga.duel_of_the_towers.Model.Hitbox;

import java.util.LinkedList;

public class Unit extends Entity {

    public final Hitbox range;
    public final Texture[] moveSprites;
    public final Texture[] attackSprites;
    public double speed;
    public double damage;
    public double killReward;
    public long atkSpeed;
    public long startedAttackTime;
    public Entity target;
    public Texture currSprite;
    public int currMoveIdx;
    public int currAtkIdx;
    public boolean idling = false;

    public Unit(int team, int type, Texture[] moveSprites, Texture[] attackSprites, Difficulty difficulty) {
        super(team, type, difficulty);
        this.moveSprites = moveSprites;
        this.attackSprites = attackSprites;
        this.currSprite = this.moveSprites[0];
        this.currMoveIdx = 0;
        int range2 = initializeAttributes(type, difficulty);
        this.range = initializeRange(team, range2);
    }

    private int initializeAttributes(int type, Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return initializeEasyAttributes(type);
            case MEDIUM:
                return initializeMediumAttributes(type);
            case HARD:
                return initializeHardAttributes(type);
            default:
                throw new IllegalArgumentException("Invalid difficulty level: " + difficulty);
        }
    }

    private int initializeEasyAttributes(int type) {
        return setAttributes(type, 1.0);
    }

    private int initializeMediumAttributes(int type) {
        return setAttributes(type, 1.1);
    }

    private int initializeHardAttributes(int type) {
        return setAttributes(type, 1.2);
    }

    private int setAttributes(int type, double multiplier) {
        switch (type) {
            case MELEE:
                return
                    setTypeAttributes(MELEE_DAMAGE, MELEE_SPEED, MELEE_ATTACK_SPEED, MELEE_REWARD, MELEE_RANGE, multiplier);
            case ARCHER:
                return
                    setTypeAttributes(ARCHER_DAMAGE, ARCHER_SPEED, ARCHER_ATTACK_SPEED, ARCHER_REWARD, ARCHER_RANGE, multiplier);
            case SHIELD:
                return
                    setTypeAttributes(SHIELD_DAMAGE, SHIELD_SPEED, SHIELD_ATTACK_SPEED, SHIELD_REWARD, SHIELD_RANGE, multiplier);
            default:
                throw new IllegalArgumentException("Invalid unit type: " + type);
        }
    }

    private int setTypeAttributes(double baseDamage, double baseSpeed, long baseAtkSpeed, double baseGold, int baseRange, double multiplier) {
        this.damage = baseDamage * multiplier;
        this.speed = baseSpeed * this.team * multiplier;
        this.atkSpeed = baseAtkSpeed;
        this.killReward = baseGold;
        return baseRange;
    }

    private Hitbox initializeRange(int team, int range2) {
        Vector2 pos = calculateRangePosition(team, range2);
        return new Hitbox(pos, range2, range2);
    }

    private Vector2 calculateRangePosition(int team, int range2) {
        return team == LEFT_TEAM
            ? new Vector2(this.position.x + this.width, this.position.y)
            : new Vector2(this.position.x - range2, this.position.y);
    }

    public void attack(Entity target) {
        this.target = target;
        updateAttackSprite();
        target.takeDamage(this.damage);
        this.startedAttackTime = System.currentTimeMillis();
    }

    private void updateAttackSprite() {
        this.currAtkIdx = (this.currAtkIdx == 2) ? 0 : this.currAtkIdx + 1;
        this.currSprite = this.attackSprites[this.currAtkIdx];
    }

    public void move() {
        updateMoveSprite();
        updatePositions();
    }

    private void updateMoveSprite() {
        this.currMoveIdx = (this.currMoveIdx == 7) ? 0 : this.currMoveIdx + 1;
        this.currSprite = this.moveSprites[currMoveIdx];
    }

    public void updatePositions() {
        Vector2 unitPos = this.position;
        Vector2 hitboxPos = this.hitbox.position;
        Vector2 rangePos = this.range.position;

        updatePosition(unitPos, hitboxPos, rangePos);
    }

    private void updatePosition(Vector2 unitPos, Vector2 hitboxPos, Vector2 rangePos) {
        float speed = (float) this.speed;
        unitPos.x += speed;
        hitboxPos.x += speed;
        rangePos.x += speed;

        this.position = unitPos;
        this.hitbox.update(hitboxPos);
        this.range.update(rangePos);
    }

    public Unit getClosestFriendlyInFront(Player self) {
        LinkedList<Unit> units = self.activeUnits;
        return units.indexOf(this) > 0 ? units.get(units.indexOf(this) - 1) : null;
    }

    public void draw(SpriteBatch batch) {
        if (this.idling) {
            this.currSprite = this.moveSprites[0];
        }
        if (this.currSprite != null) {
            batch.draw(this.currSprite, this.position.x, this.position.y, 60, 60);
        }
    }
}
