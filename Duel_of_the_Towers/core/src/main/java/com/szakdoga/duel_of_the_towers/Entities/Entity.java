package com.szakdoga.duel_of_the_towers.Entities;

import com.badlogic.gdx.math.Vector2;
import com.szakdoga.duel_of_the_towers.Constants.Constants;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;
import com.szakdoga.duel_of_the_towers.Model.Hitbox;

import java.util.LinkedList;

public abstract class Entity implements Constants {

    public final int team;
    public Vector2 position;
    public final Hitbox hitbox;
    public final int width;
    public final int height;
    public double health;

    public Entity(int team, int type, Difficulty difficulty) {
        this.team = team;
        this.position = initializePosition(team, type);
        this.health = initializeHealth(type, difficulty);
        this.width = determineWidth(type);
        this.height = determineHeight(type);
        this.hitbox = new Hitbox(new Vector2(this.position), this.width, this.height);
    }

    private Vector2 initializePosition(int team, int type) {
        return isTower(type) ? getTowerPosition(team) : getSpawnPosition(team);
    }

    private Vector2 getTowerPosition(int team) {
        return team == LEFT_TEAM ? new Vector2(LEFT_TOWER_POSITION) : new Vector2(RIGHT_TOWER_POSITION);
    }

    private Vector2 getSpawnPosition(int team) {
        return team == LEFT_TEAM ? new Vector2(LEFT_UNIT_SPAWN) : new Vector2(RIGHT_UNIT_SPAWN);
    }

    private double initializeHealth(int type, Difficulty difficulty) {
        return isTower(type) ? getTowerHealth(difficulty) : getUnitHealth(type, difficulty);
    }

    private double getTowerHealth(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> TOWER_HEALTH;
            case MEDIUM -> TOWER_HEALTH * 1.25;
            case HARD -> TOWER_HEALTH * 1.5;
        };
    }

    private double getUnitHealth(int type, Difficulty difficulty) {
        double baseHealth = getBaseHealth(type);
        return applyDifficultyMultiplier(baseHealth, difficulty);
    }

    private double getBaseHealth(int type) {
        return switch (type) {
            case MELEE -> MELEE_HP;
            case ARCHER -> ARCHER_HP;
            case SHIELD -> SHIELD_HP;
            default -> throw new IllegalArgumentException("Invalid entity type: " + type);
        };
    }

    private double applyDifficultyMultiplier(double baseHealth, Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> baseHealth;
            case MEDIUM -> baseHealth * 1.25;
            case HARD -> baseHealth * 1.5;
        };
    }

    private int determineWidth(int type) {
        return isTower(type) ? 200 : 60;
    }

    private int determineHeight(int type) {
        return isTower(type) ? 185 : 60;
    }

    private boolean isTower(int type) {
        return type == 3;
    }

    public void takeDamage(double damage) {
        this.health -= damage;
    }

    public Entity getClosestEnemyInFront(Player other) {
        LinkedList<Unit> units = other.activeUnits;
        return units.isEmpty() ? other.tower : getClosestEnemy(units, other.tower);
    }

    private Entity getClosestEnemy(LinkedList<Unit> units, Entity tower) {
        Unit firstUnit = units.getFirst();
        return isEnemyCloserToTower(firstUnit, tower) ? firstUnit : tower;
    }

    private boolean isEnemyCloserToTower(Unit unit, Entity tower) {
        return this.team == LEFT_TEAM
            ? unit.position.x < tower.position.x
            : unit.position.x > tower.position.x;
    }
}
