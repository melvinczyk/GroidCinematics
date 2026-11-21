package com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian;

import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackGoal;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.iron.AbstractSpellCastingMob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages;
import org.joml.Vector3f;

/**
 * The Dungeon Guardian (docs/delve/ENCOUNTERS.md): Zaevorath's body, AI and fight under its own id, given a {@link GuardianProfile} by the delve set it
 * guards (named for it: Keeper of the Toxic Caves). The profile reorders which element pool each phase fights with (its shield, its mini-ultimate and its attacks follow), recolours every effect
 * that takes the boss's colour, reweighs its attacks, and picks its skin. Zaevorath's own sounds and music, pitched for the set; no speech. Zaevorath himself is the Memory Hall's boss.
 */
public class DungeonGuardianEntity extends ZaevorathBossEntity {
    private static final EntityDataAccessor<String> PROFILE = SynchedEntityData.defineId(DungeonGuardianEntity.class, EntityDataSerializers.STRING);

    public DungeonGuardianEntity(EntityType<? extends AbstractSpellCastingMob> type, Level level) {
        super(type, level);
    }

    public DungeonGuardianEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(LabEntities.DUNGEON_GUARDIAN.get(), level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PROFILE, GuardianProfile.DEFAULT);
    }

    private final KeeperAttacks.State keeper = new KeeperAttacks.State();

    /** The state of its signature attacks (docs/delve/KEEPERS.md). */
    public KeeperAttacks.State keeper() {
        return keeper;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide) KeeperAttacks.clear(this);
        super.remove(reason);
    }

    public GuardianProfile profile() {
        return GuardianProfile.of(this.entityData.get(PROFILE));
    }

    /** Takes the set's profile: an unknown set keeps the default. Called as the delve spawns it, before its fight begins. */
    public void setProfile(String set) {
        this.entityData.set(PROFILE, GuardianProfile.known(set) ? set : GuardianProfile.DEFAULT);
        if (this.isPhase(Phase.FIRST)) this.setShieldElement(this.profile().pool(0));
        this.renameBars(this.getDisplayName());
    }

    /** 0, 1 or 2: the phase being fought, or the one a transition leads into. */
    public int phaseIndex() {
        if (this.isPhase(Phase.FIRST)) return 0;
        if (this.isPhase(Phase.SECOND) || this.isPhase(Phase.TRANSITION_1)) return 1;
        return 2;
    }

    private boolean fighting(Phase phase, ShieldElement pool) {
        return this.isPhase(phase) && this.profile().pool(this.phaseIndex()) == pool;
    }

    private boolean pool(ShieldElement pool) {
        return fighting(Phase.FIRST, pool) || fighting(Phase.SECOND, pool) || fighting(Phase.THIRD, pool);
    }

    @Override
    public boolean isNaturePhase() {
        return pool(ShieldElement.NATURE);
    }

    @Override
    public boolean isFirePhase() {
        return pool(ShieldElement.FIRE);
    }

    @Override
    public boolean isAquaPhase() {
        return pool(ShieldElement.AQUA);
    }

    /** Zaevorath raises Fire then Aqua as her phases turn; the Guardian raises its own phase's element instead. */
    @Override
    public void setElementalShield(ShieldElement element, float amount) {
        super.setElementalShield(this.profile().pool(this.phaseIndex()), amount);
    }

    @Override
    public int getShieldColorHex() {
        return this.isLunarColor() ? this.profile().lunar() : this.profile().color(this.phaseIndex());
    }

    @Override
    public Vector3f getShieldColorVector3f() {
        return TOGeneralUtils.hexToVector3f(this.getShieldColorHex());
    }

    @Override
    public int getNextPhaseShieldColorHex() {
        return this.getShieldColorHex();
    }

    /** Zaevorath's own sounds, pitched for its set (a deep Asterion bull, a high Sanctum soul). */
    @Override
    public void playSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        super.playSound(sound, volume, pitch * this.profile().pitch());
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount % 20 == 1) this.renameBars(this.getDisplayName());   // however it came into the world
        if (!this.level().isClientSide && this.isAlive()) KeeperAttacks.step(this);
    }

    @Override
    public int attackWeight(ZaevorathAttackGoal.AttackType attack, int weight) {
        return this.profile().weigh(attack, weight);
    }

    @Override
    protected Component getTypeName() {
        return Component.literal(this.profile().name());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("GuardianProfile", this.entityData.get(PROFILE));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GuardianProfile")) this.entityData.set(PROFILE, tag.getString("GuardianProfile"));
        if (this.isPhase(Phase.FIRST)) this.setShieldElement(this.profile().pool(0));   // summoned with a profile in its NBT: open on its set's element
        this.renameBars(this.getDisplayName());
    }
}
