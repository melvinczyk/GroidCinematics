package com.groid.cinematics.added.kotm.m3h;

import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * GROID: the eleven M3H Beast picks (docs/proposals/BEAST_CANDIDATES.md). Each attack is the original's: its animation, the ticks its blows land at, their damage and reach (from the
 * decompiled {@code <Mob>AttacksProcedure}, {@code <Mob>WildAssaultProcedure}, {@code <Mob>FireballProcedure}). Health is the original's times 1.75, as the KOTM beasts; Bulldrome and Popo
 * (a small boar and a passive herd beast in the original) are grown to boss size. Each also has one move of the KOTM kit for a target out of reach.
 */
public final class M3hBeasts {
    private M3hBeasts() {}

    static AttributeSupplier.Builder attrs(double speed, double health, double armor, double damage) {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.MAX_HEALTH, health).add(Attributes.ARMOR, armor).add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.ATTACK_KNOCKBACK, 1.0D);
    }

    // ---- Arzuros -----------------------------------------------------------------------------------------------------------------------------

    public static class Arzuros extends M3hBeast {
        public Arzuros(EntityType<? extends Arzuros> type, Level level) { super(type, level, 350); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.3D, 315.0D, 20.0D, 10.0D); }
        @Override protected String key() { return "arzuros"; }
        @Override protected String defaultTexture() { return "arzurosremastertexture"; }
        @Override protected String rageTexture() { return "arzurosrageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.ARZU_ROAR.get(); }
        @Override public FxPalette palette() { return FxPalette.GOLD; }
        @Override protected int deathTicks() { return 50; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("swipe", 4, 6, 60, 80, t -> { swing("arzurosattack1", 80); after(60, () -> claw(3.0, 10, 1.0, 0.5)); }));
            a.add(Attack.melee("flurry", 4, 6, 80, 80, t -> { swing("arzurosattack2", 80); after(40, () -> { claw(2.5, 6, 0.4, 0.2); bleed(2.5); }); after(50, () -> { claw(2.5, 8, 0.4, 0.2); bleed(2.5); }); after(60, () -> { claw(2.5, 12, 1.2, 0.5); bleed(2.5); }); }));
            a.add(Attack.melee("overhead", 4, 4, 120, 80, t -> { swing("arzurosattack3", 80); after(40, () -> sound(SoundEvents.POLAR_BEAR_WARNING, 4F, 0.5F)); after(60, () -> { smash(2.5, 15, 1.3, 1.0); cow(3.5, 140); }); }));
            a.add(Attack.melee("roar", 10, 2, 400, 80, t -> roar()));
            a.add(Attack.ranged("leap", 6, 30, 4, 140, 40, t -> { play("leap", 40); sound(M3hReg.FWOOSH.get(), 2F); leapAt(t, 5, 3.5, 12); }));
            a.add(Attack.ranged("honey_lob", 8, 36, 3, 160, 40, t -> { faceNow(t); swing("arzurosattack1", 40); after(20, () -> lob(t, ahead(1.5, 2.5, 0), 3, 5, 0.8F, 8, 2.5F)); }));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 110, t -> wildAssault(t, "arzuroswildassault", 110, 80, 4.5, 24)).rage());
        }
    }

    // ---- Barioth -----------------------------------------------------------------------------------------------------------------------------

    public static class Barioth extends M3hBeast {
        public Barioth(EntityType<? extends Barioth> type, Level level) { super(type, level, 1500); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.4D, 1033.0D, 30.0D, 30.0D); }
        @Override protected String key() { return "barioth"; }
        @Override protected String defaultTexture() { return "bariothremastertexture"; }
        @Override protected String rageTexture() { return "bariothrageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.BARI_ROAR.get(); }
        @Override public FxPalette palette() { return FxPalette.BLUE; }
        @Override protected int deathTicks() { return 80; }

        /** The original's wind ball: an orb of ice, leaving a frost pool. */
        private void windBall(LivingEntity t) {
            sound(SoundEvents.FIREWORK_ROCKET_SHOOT, 3F);
            shoot(t, ahead(getBbWidth() * 0.5, 1.6, 0), 1.3F, 0.9F, 18, 3F, 0.03);
            after(14, () -> KotmFx.zone(this, t.position(), 3.5, 100, 4, 4, palette()));
        }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("tail_spin", 5, 5, 90, 110, t -> { swing("bariothattack1", 110); after(55, () -> claw(3.5, 34, 0, 0.5)); after(80, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 2F); claw(4.0, 37, 1.5, 1.0); }); }));
            a.add(Attack.melee("fang_combo", 5, 6, 80, 80, t -> { swing("bariothattack2", 80); after(15, () -> claw(3.5, 30, 0.5, 0.2)); after(40, () -> { claw(3.5, 32, 0.5, 0.2); bleed(3.5); }); after(60, () -> { claw(3.5, 40, 1.0, 0.4); bleed(3.5); }); }));
            a.add(Attack.melee("pounce", 6, 4, 100, 85, t -> { swing("bariothattack3", 85); after(65, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 2F); smash(4.5, 45, 1.5, 1.5); }); }));
            a.add(Attack.melee("sweep", 5, 5, 90, 90, t -> { swing("bariothattack4", 90); after(40, () -> { sound(M3hReg.FWOOSH.get(), 2F); claw(4.0, 39, 1.5, 1.5); }); }));
            a.add(Attack.melee("body_slam", 6, 3, 140, 90, t -> { swing("bariothattack5", 90); after(40, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 3F); smash(4.5, 50, 2.0, 1.5); }); }));
            a.add(Attack.ranged("wind_ball", 6, 40, 5, 80, 60, t -> { faceNow(t); swing("bariothattack6", 60); after(25, () -> windBall(t)); }));
            a.add(Attack.ranged("ice_shot", 6, 40, 4, 100, 50, t -> { faceNow(t); swing("bariothprojectile", 50); after(25, () -> windBall(t)); }));
            a.add(Attack.ranged("leap", 6, 30, 4, 140, 40, t -> { play("leap", 40); sound(M3hReg.FWOOSH.get(), 2F); leapAt(t, 6, 4, 30); }));
            a.add(Attack.melee("roar", 12, 2, 400, 80, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 110, t -> wildAssault(t, "bariothwildassault", 110, 75, 6, 60)).rage());
        }
    }

    // ---- Basarios ----------------------------------------------------------------------------------------------------------------------------

    public static class Basarios extends M3hBeast {
        public Basarios(EntityType<? extends Basarios> type, Level level) { super(type, level, 1250); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.3D, 980.0D, 30.0D, 30.0D); }
        @Override protected String key() { return "basarios"; }
        @Override protected String defaultTexture() { return "basariosremastertexture"; }
        @Override protected String rageTexture() { return "basariosrageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.BASAR_ROAR.get(); }
        @Override public FxPalette palette() { return FxPalette.ORANGE; }
        @Override protected int deathTicks() { return 95; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("double_smash", 5, 5, 100, 110, t -> { swing("basariosattack1", 110); after(30, () -> smash(3.0, 32, 0, 0.5)); after(87, () -> smash(3.5, 35, 1.5, 0.75)); }));
            a.add(Attack.melee("head_slam", 5, 5, 100, 120, t -> { swing("basariosattack2", 120); after(50, () -> smash(3.5, 42, 2.0, 1.0)); }));
            a.add(Attack.ranged("charge", 4, 36, 4, 180, 140, t -> {
                play("basariosattack3", 140);
                sound(SoundEvents.WARDEN_SONIC_BOOM, 2F);
                sound(M3hReg.CHARGE_BIPED.get(), 3F);
                for (int i = 0; i < 4; i++) after(20 + i * 22, () -> { LivingEntity tt = getTarget(); if (tt != null) lungeAt(tt, 6, 2.2, 3.5, 25); });
            }));
            a.add(Attack.melee("tail_slam", 6, 5, 100, 90, t -> { swing("basariosattack4", 90); after(50, () -> smash(4.5, 35, 2.0, 0.4)); }));
            a.add(Attack.melee("stomps", 5, 4, 140, 125, t -> { swing("basariosattack5", 125); for (int i = 0; i < 4; i++) after(40 + i * 27, () -> smash(3.0, 25, 0, 1.0)); }));
            a.add(Attack.melee("rock_burst", 6, 4, 120, 100, t -> { swing("basariosattack6", 100); after(50, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 3F); smash(4.5, 42, 3.0, 1.0); }); }));
            a.add(Attack.ranged("fireball", 6, 40, 6, 90, 70, t -> { faceNow(t); swing("basariosprojectile", 70); after(40, () -> { sound(SoundEvents.GENERIC_EXPLODE, 2F); shoot(t, ahead(getBbWidth() * 0.5, 1.2, 0), 1.1F, 1.1F, 30, 3.5F, 0.02); }); }));
            a.add(Attack.ranged("leap", 6, 30, 3, 160, 60, t -> { play("leap", 60); sound(M3hReg.FWOOSH.get(), 2F); leapAt(t, 5, 4.5, 35); }));
            a.add(Attack.melee("roar", 12, 2, 400, 80, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 150, t -> wildAssault(t, "basarioswildassault", 150, 115, 6, 60)).rage());
        }
    }

    // ---- Bulldrome ---------------------------------------------------------------------------------------------------------------------------

    public static class Bulldrome extends M3hBeast {
        public Bulldrome(EntityType<? extends Bulldrome> type, Level level) { super(type, level, 300); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.4D, 350.0D, 12.0D, 14.0D); }
        @Override protected String key() { return "bulldrome"; }
        @Override protected String defaultTexture() { return "bulldromeremastertexture"; }
        @Override protected SoundEvent roarSound() { return SoundEvents.HOGLIN_ANGRY; }
        @Override protected SoundEvent ambient() { return SoundEvents.HOGLIN_ANGRY; }
        @Override public SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
        @Override protected String roarAnim() { return null; }
        @Override protected String loopAnim(boolean moving) { return moving ? "walk" : "idle"; }
        @Override protected String meleeAnim() { return "attack"; }
        @Override protected int deathTicks() { return 24; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("gore", 3, 6, 30, 20, t -> { swing("attack", 20); after(10, () -> strike(2.5, 14, 1.2, 0.6)); }));
            a.add(Attack.ranged("charge", 3, 32, 6, 90, 40, t -> { play("walk", 40); sound(SoundEvents.HOGLIN_ANGRY, 3F); lungeAt(t, 10, 2.6, 2.5, 18); }));
            a.add(Attack.ranged("triple_charge", 5, 32, 3, 220, 80, t -> { for (int i = 0; i < 3; i++) after(i * 24, () -> { LivingEntity tt = getTarget(); if (tt != null) { play("walk", 24); lungeAt(tt, 8, 2.6, 2.5, 16); } }); }).rage());
        }
    }

    // ---- Nargacuga ---------------------------------------------------------------------------------------------------------------------------

    public static class Nargacuga extends M3hBeast {
        public Nargacuga(EntityType<? extends Nargacuga> type, Level level) { super(type, level, 1000); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.45D, 735.0D, 25.0D, 20.0D); }
        @Override protected String key() { return "narga"; }
        @Override protected String defaultTexture() { return "nargacugatextureremaster"; }
        @Override protected String rageTexture() { return "nargacugaragetextureremaster"; }
        @Override protected SoundEvent roarSound() { return M3hReg.NARGA_ROAR.get(); }
        @Override protected SoundEvent ambient() { return M3hReg.NARGA_AMBIENT.get(); }
        @Override public SoundEvent getDeathSound() { return SoundEvents.WITHER_DEATH; }
        @Override public FxPalette palette() { return FxPalette.VIOLET; }
        @Override protected int deathTicks() { return 70; }

        /** The tail's spikes (the original's bullets): a fan of crescents. */
        private void spikes(LivingEntity t) {
            sound(M3hReg.HEAVY_SHOT.get(), 3F);
            slashFan(t, 5, 50, getBbHeight() * 0.5, 1.2F, 14);
        }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("wing_blade", 6, 6, 60, 60, t -> { swing("nargaattack1", 60); after(30, () -> { claw(5.0, 17, 0.5, 0.5); bleed(5); }); }));
            a.add(Attack.melee("tail_whip", 6, 5, 80, 80, t -> { swing("nargaattack2", 80); after(42, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 2F); claw(5.0, 30, 1.0, 0.5); bleed(5); }); }));
            a.add(Attack.melee("tail_slam", 6, 5, 80, 80, t -> { swing("nargaattack3", 80); after(50, () -> { smash(4.5, 24, 0, 1.2); bleed(4.5); }); }));
            a.add(Attack.ranged("tail_spikes", 3, 36, 6, 80, 70, t -> { faceNow(t); swing("nargaattack4", 70); after(35, () -> { spikes(t); claw(4.5, 24, 1.0, 0.5); }); }));
            a.add(Attack.melee("blade_dance", 6, 4, 120, 90, t -> { swing("nargaattack5", 90); after(27, () -> claw(4.5, 20, 0.3, 0.2)); after(45, () -> claw(4.5, 20, 0.3, 0.2)); after(71, () -> { smash(4.5, 30, 0, 1.5); bleed(4.5); }); }));
            a.add(Attack.ranged("leap", 6, 32, 5, 100, 40, t -> { play("leap", 40); sound(M3hReg.FWOOSH.get(), 2F); leapAt(t, 7, 4, 24); }));
            a.add(Attack.melee("roar", 12, 2, 400, 80, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 110, t -> { wildAssault(t, "nargawildassault", 110, 85, 6, 45); for (int i = 0; i < 4; i++) after(90 + i * 10, () -> { LivingEntity tt = getTarget(); if (tt != null) spikes(tt); }); }).rage());
        }
    }

    // ---- Plesioth ----------------------------------------------------------------------------------------------------------------------------

    public static class Plesioth extends M3hBeast {
        public Plesioth(EntityType<? extends Plesioth> type, Level level) { super(type, level, 1450); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.35D, 928.0D, 20.0D, 30.0D); }
        @Override protected String key() { return "plesioth"; }
        @Override protected String defaultTexture() { return "plesiothremastertexture"; }
        @Override protected String rageTexture() { return "plesiothrageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.PLESI_ROAR.get(); }
        @Override protected SoundEvent ambient() { return M3hReg.AMPHIBIAN_AMBIENT.get(); }
        @Override public SoundEvent getDeathSound() { return SoundEvents.WITHER_DEATH; }
        @Override public FxPalette palette() { return FxPalette.BLUE; }
        @Override protected String loopAnim(boolean moving) { return moving ? (isAggressive() ? "run" : "swim") : "idle"; }
        @Override protected int deathTicks() { return 60; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("bite", 7, 6, 70, 65, t -> { swing("plesiothattack1", 65); after(35, () -> { sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F); claw(6.5, 36, 1.0, 0); }); }));
            a.add(Attack.melee("hip_check", 7, 4, 120, 95, t -> { swing("plesiothattack2", 95); after(30, () -> strike(4.5, 10, 0, 1.0)); after(60, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 3F); smash(6.0, 55, 0, 3.0); }); }));
            a.add(Attack.melee("lunge_bite", 6, 5, 80, 65, t -> { swing("plesiothattack3", 65); after(35, () -> claw(4.0, 35, 2.0, 1.2)); }));
            a.add(Attack.melee("tail_sweep", 7, 5, 80, 70, t -> { swing("plesiothattack4", 70); after(25, () -> claw(5.0, 30, 2.0, 0)); }));
            a.add(Attack.melee("double_sweep", 7, 4, 110, 100, t -> { swing("plesiothattack5", 100); after(25, () -> claw(5.0, 30, 0.5, 0)); after(70, () -> { sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F); claw(5.5, 30, 2.0, 0); }); }));
            a.add(Attack.ranged("water_beam", 6, 36, 5, 160, 100, t -> {
                faceNow(t);
                swing("plesiothattack6", 100);
                after(40, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 3F); beamAt(getBbWidth() * 0.5, getBbHeight() * 0.6, 10, 40, 1.4F, 32, 18, 1.5F); });
                after(55, () -> strike(5.0, 100, 3.0, 0));
            }));
            a.add(Attack.ranged("dive_lunge", 6, 30, 4, 120, 40, t -> { play("run", 40); sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F); lungeAt(t, 10, 2.4, 4.5, 30); }));
            a.add(Attack.melee("roar", 12, 2, 400, 80, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 120, t -> wildAssault(t, "plesiothwildassault", 120, 80, 7, 70)).rage());
        }
    }

    // ---- Popo ----------------------------------------------------------------------------------------------------------------------------------

    public static class Popo extends M3hBeast {
        public Popo(EntityType<? extends Popo> type, Level level) { super(type, level, 300); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.25D, 300.0D, 10.0D, 14.0D); }
        @Override protected String key() { return "popo"; }
        @Override protected String defaultTexture() { return "popotexture"; }
        @Override protected SoundEvent roarSound() { return SoundEvents.COW_AMBIENT; }
        @Override protected SoundEvent ambient() { return SoundEvents.COW_AMBIENT; }
        @Override public SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource ds) { return SoundEvents.COW_HURT; }
        @Override public SoundEvent getDeathSound() { return SoundEvents.COW_DEATH; }
        @Override protected String roarAnim() { return null; }
        @Override protected String loopAnim(boolean moving) { return moving ? "walk" : "idle"; }
        @Override protected String meleeAnim() { return "popoattack"; }
        @Override public FxPalette palette() { return FxPalette.BLUE; }
        @Override protected int deathTicks() { return 70; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("tusk", 4, 6, 30, 21, t -> { swing("popoattack", 21); after(10, () -> strike(3.0, 14, 1.5, 0.5)); }));
            a.add(Attack.melee("trample", 5, 4, 90, 40, t -> { swing("popoattack", 21); after(10, () -> smash(3.5, 18, 1.0, 1.0)); after(30, () -> smash(3.5, 18, 1.0, 1.0)); }));
            a.add(Attack.ranged("stampede", 4, 30, 5, 120, 40, t -> { play("walk", 40); sound(SoundEvents.COW_AMBIENT, 3F, 0.5F); lungeAt(t, 12, 2.2, 3.5, 20); }));
        }
    }

    // ---- Rhenokaika ----------------------------------------------------------------------------------------------------------------------------

    public static class Rhenokaika extends M3hBeast {
        public Rhenokaika(EntityType<? extends Rhenokaika> type, Level level) { super(type, level, 900); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.3D, 665.0D, 28.0D, 22.0D); }
        @Override protected String key() { return "rhenokaika"; }
        @Override protected String defaultTexture() { return "rhenokaikaremastertexture"; }
        @Override protected String rageTexture() { return "rhenokaikarageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.BASAR_ROAR.get(); }   // the original has no roar of its own
        @Override public FxPalette palette() { return FxPalette.RED; }
        @Override protected int deathTicks() { return 100; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("horn_sweep", 6, 6, 80, 90, t -> { swing("rhenokaikaattack1", 90); after(60, () -> smash(4.5, 22, 1.2, 0.5)); }));
            a.add(Attack.melee("stomp", 5, 5, 80, 80, t -> { swing("rhenokaikaattack2", 80); after(50, () -> smash(2.5, 24, 0, 1.0)); }));
            a.add(Attack.melee("horn_toss", 5, 5, 90, 90, t -> { swing("rhenokaikaattack3", 90); after(50, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 2F); claw(3.0, 25, 1.2, 1.2); }); }));
            a.add(Attack.ranged("rampage", 4, 36, 5, 180, 120, t -> {
                play("rhenokaikaattack4", 120);
                sound(SoundEvents.WARDEN_SONIC_BOOM, 2F);
                sound(M3hReg.CHARGE_QUAD.get(), 3F);
                for (int i = 0; i < 4; i++) after(20 + i * 24, () -> { LivingEntity tt = getTarget(); if (tt != null) lungeAt(tt, 6, 2.4, 3.0, 25); });
            }));
            a.add(Attack.ranged("leap", 6, 30, 4, 140, 40, t -> { play("leap", 40); sound(M3hReg.FWOOSH.get(), 2F); leapAt(t, 5, 4, 25); }));
            a.add(Attack.melee("roar", 12, 2, 400, 100, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 100, t -> wildAssault(t, "rhenokaikawildassault", 100, 83, 6, 50)).rage());
        }
    }

    // ---- Tetsucabra ----------------------------------------------------------------------------------------------------------------------------

    public static class Tetsucabra extends M3hBeast {
        public Tetsucabra(EntityType<? extends Tetsucabra> type, Level level) { super(type, level, 800); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.3D, 438.0D, 25.0D, 17.0D); }
        @Override protected String key() { return "tetsucabra"; }
        @Override protected String defaultTexture() { return "tetsucabraremastertexture"; }
        @Override protected String rageTexture() { return "tetsucabrarageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.TETSU_ROAR.get(); }
        @Override protected SoundEvent ambient() { return M3hReg.AMPHIBIAN_AMBIENT.get(); }
        @Override public FxPalette palette() { return FxPalette.ORANGE; }
        @Override protected int deathTicks() { return 80; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("tusk_scoop", 5, 6, 70, 80, t -> { swing("tetsucabraattack1", 80); after(55, () -> { smash(3.5, 17, 0.5, 1.0); cow(4.5, 140); }); }));
            a.add(Attack.melee("belly_flop", 5, 5, 70, 65, t -> { swing("tetsucabraattack2", 65); after(40, () -> smash(3.5, 16, 0, 1.0)); }));
            a.add(Attack.melee("triple_smash", 6, 4, 110, 80, t -> { swing("tetsucabraattack3", 80); after(45, () -> smash(3.0, 17, 0, 0.5)); after(55, () -> { smash(3.5, 17, 1.2, 1.2); cow(4.5, 140); }); after(65, () -> smash(4.5, 16, 1.2, 1.2)); }));
            a.add(Attack.melee("hops", 6, 4, 110, 100, t -> { swing("tetsucabraattack4", 100); for (int i = 0; i < 3; i++) after(45 + i * 15, () -> { sound(M3hReg.FWOOSH.get(), 2F); strike(4.0, 16, 0.5, 0.5); }); }));
            a.add(Attack.ranged("boulder", 6, 40, 5, 110, 50, t -> { faceNow(t); swing("tetsucabraattack1", 50); boulderAt(t, 28, 3, 1.4F, 22, 3.5F, Blocks.COBBLESTONE.defaultBlockState()); }));
            a.add(Attack.ranged("leap", 6, 30, 4, 140, 40, t -> { play("leap", 40); sound(M3hReg.FWOOSH.get(), 2F); leapAt(t, 5, 4, 20); }));
            a.add(Attack.melee("roar", 12, 2, 400, 110, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 110, t -> wildAssault(t, "TETSUCABRAWILDASSAULT", 110, 80, 5.5, 40)).rage());
        }
    }

    // ---- Uragaan -------------------------------------------------------------------------------------------------------------------------------

    public static class Uragaan extends M3hBeast {
        public Uragaan(EntityType<? extends Uragaan> type, Level level) { super(type, level, 1000); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.3D, 735.0D, 30.0D, 30.0D); }
        @Override protected String key() { return "uragaan"; }
        @Override protected String defaultTexture() { return "uragaanremastertexture"; }
        @Override protected String rageTexture() { return "uragaanrageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.URAG_ROAR.get(); }
        @Override public FxPalette palette() { return FxPalette.RED; }
        @Override protected int deathTicks() { return 60; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("jaw_slam", 6, 6, 80, 90, t -> { swing("uragaanattack1", 90); after(50, () -> { smash(3.5, 35, 0.5, 1.2); cow(4.5, 140); }); }));
            a.add(Attack.melee("body_slam", 6, 5, 90, 85, t -> { swing("uragaanattack2", 85); after(50, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 2F); smash(4.5, 30, 2.0, 1.0); }); }));
            a.add(Attack.melee("tail_swing", 6, 5, 80, 80, t -> { swing("uragaanattack3", 80); after(45, () -> { sound(M3hReg.FWOOSH.get(), 2F); smash(3.5, 28, 2.0, 1.2); }); }));
            a.add(Attack.melee("triple_jaw", 6, 4, 120, 90, t -> { swing("uragaanattack4", 90); after(35, () -> smash(3.5, 22, 0, 0.5)); after(50, () -> smash(3.5, 22, 0, 0.5)); after(76, () -> { smash(3.5, 25, 0, 0.5); cow(4.5, 140); }); }));
            a.add(Attack.melee("quake_combo", 6, 3, 150, 110, t -> { swing("uragaanattack5", 110); after(40, () -> smash(3.5, 25, 0, 0.5)); after(67, () -> smash(3.5, 32, 0, 0.5)); after(99, () -> { smash(4.5, 38, 2.5, 1.2); KotmFx.wave(this, front(), 14, 0.8, 2.0, dmg(15), palette()); }); }));
            a.add(Attack.ranged("roll", 6, 40, 5, 180, 120, t -> {
                play("leap", 120);
                sound(M3hReg.BOULDER_ROLL.get(), 3F);
                for (int i = 0; i < 3; i++) after(15 + i * 30, () -> { LivingEntity tt = getTarget(); if (tt != null) lungeAt(tt, 8, 2.6, 4.0, 32); });
            }));
            a.add(Attack.ranged("magma_line", 6, 32, 3, 140, 60, t -> { faceNow(t); swing("uragaanattack2", 60); after(30, () -> spikeLineOf(t, 7, 2.2, 3, 3F, 20, Blocks.MAGMA_BLOCK.defaultBlockState())); }));
            a.add(Attack.melee("roar", 12, 2, 400, 110, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 110, t -> wildAssault(t, "uragaanwildassault", 110, 80, 7, 60)).rage());
        }
    }

    // ---- Zamtrios ------------------------------------------------------------------------------------------------------------------------------

    public static class Zamtrios extends M3hBeast {
        public Zamtrios(EntityType<? extends Zamtrios> type, Level level) { super(type, level, 1000); }
        public static AttributeSupplier.Builder createAttributes() { return attrs(0.35D, 788.0D, 20.0D, 30.0D); }
        @Override protected String key() { return "zamtrios"; }
        @Override protected String defaultTexture() { return "zamtriosremastertexture"; }
        @Override protected String rageTexture() { return "zamtriosrageremastertexture"; }
        @Override protected SoundEvent roarSound() { return M3hReg.ZAM_ROAR.get(); }
        @Override protected SoundEvent ambient() { return M3hReg.AMPHIBIAN_AMBIENT.get(); }
        @Override public FxPalette palette() { return FxPalette.BLUE; }
        @Override protected int deathTicks() { return 55; }

        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.melee("bite", 5, 6, 70, 70, t -> { swing("zamtriosattack1", 70); after(45, () -> { claw(3.0, 32, 0.5, 0); bleed(3); }); }));
            a.add(Attack.melee("spin", 5, 5, 80, 70, t -> { swing("zamtriosattack2", 70); after(30, () -> { sound(M3hReg.FWOOSH.get(), 2F); strike(3.0, 25, 0.5, 0.2); }); after(40, () -> claw(3.0, 32, 2.0, 1.0)); }));
            a.add(Attack.melee("claw", 5, 5, 80, 70, t -> { swing("zamtriosattack3", 70); after(50, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 2F); claw(3.5, 38, 2.0, 1.2); bleed(3.5); }); }));
            a.add(Attack.melee("bellow", 6, 4, 120, 85, t -> { swing("zamtriosattack4", 85); after(15, () -> { sound(roarSound(), 4F); strike(3.5, 30, 0, 1.2); cow(6, 140); }); }));
            a.add(Attack.melee("ice_armor", 7, 3, 200, 90, t -> {
                swing("zamtriosattack5", 90);
                after(20, () -> sound(SoundEvents.GLASS_BREAK, 3F));
                after(50, () -> smash(3.5, 30, 0, 0.5));
                after(68, () -> { sound(SoundEvents.WARDEN_SONIC_BOOM, 3F); smash(3.5, 45, 0, 2.5); KotmFx.zone(this, position(), 6, 120, 4, 5, palette()); });
            }));
            a.add(Attack.ranged("leap", 6, 30, 4, 140, 40, t -> { play("leap", 40); sound(M3hReg.FWOOSH.get(), 2F); leapAt(t, 5, 4, 30); }));
            a.add(Attack.ranged("ice_spikes", 6, 32, 4, 130, 50, t -> { faceNow(t); swing("zamtriosattack4", 50); after(15, () -> spikeLineOf(t, 7, 2.2, 3, 3F, 22, Blocks.PACKED_ICE.defaultBlockState())); }));
            a.add(Attack.melee("roar", 12, 2, 400, 70, t -> roar()));
            a.add(Attack.melee("wild_assault", 8, 5, 300, 120, t -> wildAssault(t, "zamtrioswildassault", 120, 93, 6, 60)).rage());
        }
    }
}
