package com.groid.cinematics.added.slopstrocity.content.entity.base;

public interface WrappedMonster {
    public static final byte NO_ATTACK_ID = 0;

    public byte getAttackId();

    public void setAttackId(byte var1);

    default public void resetAttackId() {
        this.setAttackId((byte)0);
    }

    public boolean isAttacking();

    default public boolean isAttackingStatically() {
        return this.getAttackId() != 0;
    }

    public float getAttackTick();

    public void setAttackTick(float var1);

    default public void resetAttackTick() {
        this.setAttackTick(0.0f);
    }

    default public void incrementAttackTick() {
        this.setAttackTick(this.getAttackTick() + 1.0f);
    }
}

