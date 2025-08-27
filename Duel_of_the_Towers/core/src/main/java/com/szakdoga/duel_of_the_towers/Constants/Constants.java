package com.szakdoga.duel_of_the_towers.Constants;

import com.badlogic.gdx.math.Vector2;

public interface Constants {
    int V_WIDTH = 1280;
    int V_HEIGHT = 720;

    int LEFT_TEAM = 1;
    Vector2 LEFT_TOWER_POSITION = new Vector2(20, 75);
    Vector2 LEFT_UNIT_SPAWN = new Vector2(125, 75);

    int RIGHT_TEAM = -1;
    Vector2 RIGHT_TOWER_POSITION = new Vector2(V_WIDTH - 220, 75);
    Vector2 RIGHT_UNIT_SPAWN = new Vector2(V_WIDTH - 150, 75);

    int TOWER_HEALTH = 1000;

    int MELEE = 0;
    int MELEE_COST = 200;
    double MELEE_REWARD = MELEE_COST * 0.75;
    int MELEE_HP = 200;
    int MELEE_DAMAGE = 15;
    int MELEE_RANGE = 3;
    int MELEE_SPEED = 3;
    long MELEE_ATTACK_SPEED = 500;

    int ARCHER = 1;
    int ARCHER_COST = 300;
    double ARCHER_REWARD = ARCHER_COST * 0.75;
    int ARCHER_HP = 100;
    int ARCHER_DAMAGE = 10;
    int ARCHER_RANGE = 150;
    int ARCHER_SPEED = 3;
    long ARCHER_ATTACK_SPEED = 400;

    int SHIELD = 2;
    int SHIELD_COST = 500;
    double SHIELD_REWARD = SHIELD_COST * 0.75;
    int SHIELD_HP = 400;
    int SHIELD_DAMAGE = 20;
    int SHIELD_RANGE = 2;
    int SHIELD_SPEED = 2;
    long SHIELD_ATTACK_SPEED = 700;

    int ARROW_SPEED = 4;
}
