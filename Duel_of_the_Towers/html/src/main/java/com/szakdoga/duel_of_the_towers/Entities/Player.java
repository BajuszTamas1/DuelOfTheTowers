package com.szakdoga.duel_of_the_towers.Entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.szakdoga.duel_of_the_towers.Constants.Constants;
import com.szakdoga.duel_of_the_towers.Enums.Difficulty;
import com.szakdoga.duel_of_the_towers.Enums.PlayType;

import java.util.LinkedList;
import java.util.Queue;

public class Player implements Constants {

    public final Tower tower;
    private final int team;
    public final LinkedList<Unit> activeUnits = new LinkedList<>();
    public final Queue<Unit> spawnBuffer = new LinkedList<>();
    private final String playerName;
    private final Texture[][] moveSprites;
    private final Texture[][] attackSprites;
    private final Texture arrowSprite;
    private final BitmapFont font;
    private final Difficulty difficulty;
    public double gold;

    public Player(int team, String playerName, Texture[][] moveSprites, Texture[][] attackSprites, Texture arrowSprite, Texture towerSprite, Difficulty difficulty) {
        this.team = team;
        this.playerName = playerName;
        this.moveSprites = moveSprites;
        this.attackSprites = attackSprites;
        this.arrowSprite = arrowSprite;
        this.gold = 200;
        this.difficulty = difficulty;
        this.tower = new Tower(team, 3, towerSprite, difficulty);
        this.font = new BitmapFont(Gdx.files.internal("Fonts/NewRocker-white20.fnt"));
    }

    public void queueUnit(int cost, int type) {
        if (this.spawnBuffer.size() < 4 && this.gold >= cost) {
            this.gold -= cost;
            Unit unit = typeSelect(type);
            if(unit != null) {
                this.spawnBuffer.add(unit);
            }
        }
    }

    public Unit typeSelect(int type){
        Unit unit;
        if (type == MELEE || type == SHIELD) {
            unit = new Unit(team, type, moveSprites[type], attackSprites[type], difficulty);
        } else {
            unit = new Archer(team, type, moveSprites[type], attackSprites[type], this.arrowSprite, difficulty);
        }
        return unit;
    }

    public void draw(SpriteBatch batch, ShapeRenderer shapeRenderer, PlayType playType) {
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        batch.end();
        batch.begin();
        this.tower.draw(shapeRenderer, batch);

        for (Unit unit : this.activeUnits) {
            unit.draw(batch);
        }
        if(playType == PlayType.SINGLE_PLAYER) {
            drawSinglePlayerNames(batch);
        } else {
            drawPlayerName(batch);
        }
        drawUnitQueue(shapeRenderer, playType);
    }

    private void drawUnitQueue(ShapeRenderer shapeRenderer, PlayType playType) {
        if (this.team == LEFT_TEAM) {
            drawLeftQueue(shapeRenderer);
        } else {
            if(playType == PlayType.LOCAL_MULTIPLAYER) {
                drawRightQueue(shapeRenderer);
            }
        }
    }

    public void drawLeftQueue(ShapeRenderer shapeRenderer) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < this.spawnBuffer.size(); j++) {
                shapeRenderer.set(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.rect(10 + (j * 60) + 5, 20, 50, 30);
            }
        }
        for (int i = 0; i < 4; i++) {
            shapeRenderer.set(ShapeRenderer.ShapeType.Line);
            shapeRenderer.rect(10 + (i * 60) + 5, 20, 50, 30);
        }
    }

    public void drawRightQueue(ShapeRenderer shapeRenderer) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < this.spawnBuffer.size(); j++) {
                shapeRenderer.set(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.rect(V_WIDTH - 250 + (j * 60), 20, 50, 30);
            }
        }
        for (int i = 0; i < 4; i++) {
            shapeRenderer.set(ShapeRenderer.ShapeType.Line);
            shapeRenderer.rect(V_WIDTH - 250 + (i * 60), 20, 50, 30);
        }
    }

    public void drawPlayerName(SpriteBatch batch) {
        BitmapFont nameFont = new BitmapFont(Gdx.files.internal("Fonts/verdana-white.fnt"));
        if (this.team == LEFT_TEAM) {
            batch.end();
            batch.begin();
            nameFont.draw(batch, this.playerName, 80, 320);
            batch.end();
        } else {
            batch.end();
            batch.begin();
            nameFont.draw(batch, this.playerName, 1280 - 162, 320);
            batch.end();
        }
        batch.begin();
    }

    public void drawSinglePlayerNames(SpriteBatch batch) {
        BitmapFont nameFont = new BitmapFont(Gdx.files.internal("Fonts/verdana-white.fnt"));
        if (this.team == LEFT_TEAM) {
            batch.end();
            batch.begin();
            nameFont.draw(batch, this.playerName, 80, 320);
            batch.end();
        } else {
            batch.end();
            batch.begin();
            nameFont.draw(batch, "DOTT BOT", 1280 - 200, 320);
            batch.end();
        }
        batch.begin();
    }

    @SuppressWarnings("null")
    public void simulate(Player enemy) {
        for (int i = 0; i < this.activeUnits.size(); i++) {
            Unit unit = this.activeUnits.get(i);
            Entity target = setActiveTarget(unit, enemy);
            Unit friendly = (i != 0) ? unit.getClosestFriendlyInFront(this) : null;

            if (unit instanceof Archer) {
                Archer archer = (Archer) unit;
                simulateArcher(archer, unit);
            }

            if (unit.range.isCollided(target.hitbox)) {
                handleAttack(unit, target);
            } else {
                handleMovement(unit, friendly, i);
            }
        }
    }

    private Entity setActiveTarget(Unit unit, Player enemy) {
        Entity target = unit.getClosestEnemyInFront(enemy);
        unit.target = target;
        return target;
    }

    private void handleAttack(Unit unit, Entity target) {
        long currTime = System.currentTimeMillis();
        long elapsedTime = currTime - unit.startedAttackTime;

        if (unit.startedAttackTime == 0 || (elapsedTime >= unit.atkSpeed)) {
            unit.attack(target);
            unit.idling = false;
        }
    }

    private void handleMovement(Unit unit, Unit friendly, int index) {
        if (index == 0) {
            unit.move();
            unit.idling = false;
        } else {
            handleUnitMovement(unit, friendly);
        }
    }

    private void simulateArcher(Archer archer, Unit unit) {
        for (int j = archer.arrows.size() - 1; j >= 0; j--) {
            Arrow arrow = archer.arrows.get(j);
            arrow.move();

            handleCollidedArrow(arrow, archer, unit, j);

            if (unit.team == LEFT_TEAM) {
                handleLeftArrow(arrow, archer, j);
            }

            if (unit.team == RIGHT_TEAM) {
                handleRightArrow(arrow, archer, j);
            }
        }
    }

    private void handleCollidedArrow(Arrow arrow, Archer archer, Unit unit, int j) {
        if (arrow.isCollided(unit.target)) {
            unit.target.takeDamage(unit.damage);
            if (j < archer.arrows.size()) {
                archer.arrows.remove(j);
            }
        }
    }

    private void handleLeftArrow(Arrow arrow, Archer archer, int j) {
        if (arrow.pos.x - arrow.initPos.x > archer.range.box.getWidth()) {
            if (j < archer.arrows.size()) {
                archer.arrows.remove(j);
            }
        }
    }

    private void handleRightArrow(Arrow arrow, Archer archer, int j) {
        if (arrow.initPos.x - arrow.pos.x > archer.range.box.getWidth()) {
            if (j < archer.arrows.size()) {
                archer.arrows.remove(j);
            }
        }
    }

    private void handleUnitMovement(Unit unit, Unit friendly) {
        if (this.team == LEFT_TEAM) {
            leftUnitMove(unit, friendly);
        } else {
            rightUnitMove(unit, friendly);
        }
    }

    private void leftUnitMove(Unit unit, Unit friendly) {
        if ((unit.position.x + unit.width + unit.speed < friendly.position.x)) {
            unit.move();
            unit.idling = false;
        } else {
            unit.idling = true;
            unit.currSprite = unit.moveSprites[0];
        }
    }

    private void rightUnitMove(Unit unit, Unit friendly) {
        if ((unit.position.x - unit.speed > friendly.position.x + friendly.width)) {
            unit.move();
            unit.idling = false;
        } else {
            unit.idling = true;
            unit.currSprite = unit.moveSprites[0];
        }
    }
}
