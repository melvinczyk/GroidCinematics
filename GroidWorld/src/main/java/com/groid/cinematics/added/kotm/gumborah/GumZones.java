package com.groid.cinematics.added.kotm.gumborah;

import com.groid.cinematics.added.beast.MultipartWounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.entity.PartEntity;

/**
 * GROID: King Gumborah's hit boxes for the heads, wings, tail and legs, so a part can break and drop (docs/proposals/ENDGAME_REWARDS.md section 16). Its
 * model is not GeckoLib, so there is no rig to follow: the boxes sit where the model's bones stand at rest (pivots times the renderer's 0.075), turned
 * with its body, and do not follow a wing beat. They are extra: its own box stays hittable, and a blow on one passes straight on to it. Not saved.
 */
public final class GumZones {
    private static final float S = 0.075F;
    /** name, then the box centre in model units (x right, y up, z back) and its size in blocks (w, h). */
    private static final Object[][] BOXES = {
            {"center_head", 0F, 271F, -33F, 2.4F, 2.4F, 0.06F, new String[] {"head", "mouth", "jaw", "neck8"}},
            {"left_head", -35F, 257F, -34F, 2.4F, 2.4F, 0.06F, new String[] {"left_head", "left_mouth", "left_jaw", "left_neck8"}},
            {"right_head", 35F, 257F, -34F, 2.4F, 2.4F, 0.06F, new String[] {"right_head", "right_mouth", "right_jaw", "right_neck8"}},
            {"left_wing", -95F, 150F, -10F, 4.5F, 4.5F, 0.08F, new String[] {"left_wing", "left_hand"}},
            {"right_wing", 100F, 150F, -11F, 4.5F, 4.5F, 0.08F, new String[] {"right_wing", "right_hand"}},
            {"tail", 0F, 77F, 95F, 3F, 3F, 0.05F, new String[] {"tail", "tail2", "tail3", "tail4", "tail5", "tail6", "tail7", "tail8"}},
            {"left_leg", -20F, 58F, -7F, 2F, 4.5F, 0.06F, new String[] {"left_leg", "left_knee"}},
            {"right_leg", 20F, 58F, -7F, 2F, 4.5F, 0.06F, new String[] {"right_leg", "right_knee"}}};

    private final Mob mob;
    private final Zone[] zones = new Zone[BOXES.length];
    private final MultipartWounds wounds;

    GumZones(Mob mob) {
        this.mob = mob;
        String[] names = new String[BOXES.length];
        String[][] bones = new String[BOXES.length][];
        float[] pool = new float[BOXES.length];
        for (int i = 0; i < BOXES.length; i++) {
            names[i] = (String) BOXES[i][0];
            bones[i] = (String[]) BOXES[i][7];
            pool[i] = (Float) BOXES[i][6];
            this.zones[i] = new Zone(mob, i, (Float) BOXES[i][4], (Float) BOXES[i][5]);
        }
        this.wounds = new MultipartWounds(mob, names, bones, pool).clientBlood().at(i -> this.zones[i] == null ? null : this.zones[i].position().add(0, this.zones[i].getBbHeight() * 0.5, 0));
    }

    public MultipartWounds wounds() {
        return this.wounds;
    }

    public PartEntity<?>[] parts() {
        return this.zones;
    }

    /** Takes the parts a run of entity ids after its own (as the Ender Dragon's follow it), once, as it is built. */
    public void claimIds() {
        com.groid.cinematics.added.beast.BeastParts.claimIds(this.mob, this.zones);
    }

    public void setIds(int id) {
        for (int i = 0; i < this.zones.length; i++) this.zones[i].setId(id + i + 1);
    }

    /** Each tick, both sides: the boxes go where the model's bones are, turned with its body. */
    public void place() {
        float yaw = this.mob.getYRot();   // what its renderer turns by
        double cos = Math.cos(Math.toRadians(180 - yaw)), sin = Math.sin(Math.toRadians(180 - yaw));
        for (int i = 0; i < this.zones.length; i++) {
            Zone z = this.zones[i];
            double lx = (Float) BOXES[i][1] * S, ly = (Float) BOXES[i][2] * S, lz = (Float) BOXES[i][3] * S;
            double wx = lx * cos + lz * sin, wz = -lx * sin + lz * cos;
            z.xo = z.getX();
            z.yo = z.getY();
            z.zo = z.getZ();
            z.xOld = z.getX();
            z.yOld = z.getY();
            z.zOld = z.getZ();
            z.setPos(this.mob.getX() + wx, this.mob.getY() + ly - z.getBbHeight() / 2.0, this.mob.getZ() + wz);
        }
    }

    private final class Zone extends PartEntity<Mob> {
        private final int index;
        private final EntityDimensions size;

        Zone(Mob parent, int index, float w, float h) {
            super(parent);
            this.index = index;
            this.size = EntityDimensions.scalable(w, h);
            this.refreshDimensions();
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            if (this.isInvulnerableTo(source) || source.getEntity() == this.getParent()) return false;
            float before = this.getParent().getHealth();
            boolean hurt = this.getParent().hurt(source, amount);
            if (hurt && !this.level().isClientSide) wounds.hit(this.index, before - this.getParent().getHealth());
            return hurt;
        }

        @Override
        public boolean isPickable() {
            return true;
        }

        @Override
        public boolean is(Entity e) {
            return this == e || this.getParent() == e;
        }

        @Override
        public ItemStack getPickResult() {
            return this.getParent().getPickResult();
        }

        @Override
        public EntityDimensions getDimensions(Pose pose) {
            return this.size;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }

        @Override
        protected void defineSynchedData() {}

        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {}

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {}
    }
}
