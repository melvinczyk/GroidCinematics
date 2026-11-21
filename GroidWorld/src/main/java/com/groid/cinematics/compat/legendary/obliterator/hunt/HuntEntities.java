package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.wisp.Wisps;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The Hunt's own mobs (GeckoLib bodies, so only when GeckoLib is installed): registered here, put in the world by {@link #tick} for marked players.
 * Everything outside this class and the two mobs finds them by registry name, so nothing else loads GeckoLib classes.
 */
public final class HuntEntities {
    public static final String LANCE = "sky_lance", DRONE = "seeker_drone", ALPHA = AnnihilationAlpha.ID, BEAM = "alpha_beam";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);
    private static RegistryObject<EntityType<SkyLance>> SKY_LANCE;
    private static RegistryObject<EntityType<SeekerDrone>> SEEKER_DRONE;
    private static RegistryObject<EntityType<AnnihilationAlpha>> ANNIHILATION_ALPHA;
    private static RegistryObject<EntityType<AlphaBeam>> ALPHA_BEAM;
    private static final Map<UUID, Long> NEXT_LANCE = new HashMap<>(), NEXT_DRONE = new HashMap<>();

    private HuntEntities() {}

    public static boolean available() {
        return ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(GroidCinematics.MOD_ID, LANCE));
    }

    /** The Annihilation Alpha (a Pursuer: needs only Legendary Monsters), if registered. */
    public static EntityType<?> alphaType() {
        return ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(GroidCinematics.MOD_ID, ALPHA));
    }

    /** The Alpha's laser beams (GeckoLib), or null if they are not registered. */
    public static EntityType<?> beamType() {
        ResourceLocation id = new ResourceLocation(GroidCinematics.MOD_ID, BEAM);
        return ForgeRegistries.ENTITY_TYPES.containsKey(id) ? ForgeRegistries.ENTITY_TYPES.getValue(id) : null;
    }

    public static void init(IEventBus modBus) {
        boolean gecko = ModList.get().isLoaded("geckolib");
        ANNIHILATION_ALPHA = ENTITIES.register(ALPHA, () -> EntityType.Builder.<AnnihilationAlpha>of(AnnihilationAlpha::new, MobCategory.MONSTER)
                .sized(1.5F, 5.0F).fireImmune().clientTrackingRange(10).build(GroidCinematics.MOD_ID + ":" + ALPHA));
        if (!gecko) {
            ENTITIES.register(modBus);
            modBus.addListener((EntityAttributeCreationEvent e) -> e.put(ANNIHILATION_ALPHA.get(), net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity.createAttributes().build()));
            return;
        }
        ALPHA_BEAM = ENTITIES.register(BEAM, () -> EntityType.Builder.<AlphaBeam>of(AlphaBeam::new, MobCategory.MISC)
                .sized(0.5F, 0.5F).fireImmune().clientTrackingRange(16).updateInterval(1).build(GroidCinematics.MOD_ID + ":" + BEAM));
        SKY_LANCE = ENTITIES.register(LANCE, () -> EntityType.Builder.<SkyLance>of(SkyLance::new, MobCategory.MONSTER)
                .sized(1.3F, 3.9F).fireImmune().clientTrackingRange(16).build(GroidCinematics.MOD_ID + ":" + LANCE));
        SEEKER_DRONE = ENTITIES.register(DRONE, () -> EntityType.Builder.<SeekerDrone>of(SeekerDrone::new, MobCategory.MONSTER)
                .sized(0.9F, 1.0F).fireImmune().clientTrackingRange(12).build(GroidCinematics.MOD_ID + ":" + DRONE));
        ENTITIES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(SKY_LANCE.get(), SkyLance.attributes().build());
            e.put(SEEKER_DRONE.get(), SeekerDrone.attributes().build());
            e.put(ANNIHILATION_ALPHA.get(), net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity.createAttributes().build());
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(HuntEntities.class);
    }

    @SuppressWarnings("unchecked")
    public static EntityType<? extends Monster> type(String name) {
        return (EntityType<? extends Monster>) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(GroidCinematics.MOD_ID, name));
    }

    // ------------------------------------------------------------------ putting them in the world

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.getGameTime() % 20 != 11) return;
        if (!CineConfig.on(CineConfig.HUNT) || !available() || !HuntState.on(level.getServer())) return;
        long now = level.getGameTime();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative()) continue;
            int mark = Mark.get(p);
            if (mark >= Mark.HUNTED && now >= NEXT_LANCE.getOrDefault(p.getUUID(), 0L) && count(level, p, SkyLance.class) == 0) {
                Mob m = spawn(level, p, LANCE, 30, 44, false);
                NEXT_LANCE.put(p.getUUID(), now + 20L * (m != null ? 70 : 10));
                if (m != null) Wisps.warn(p, Wisps.Kind.HUNT_LANCE, m);
            }
            if (mark >= 1 && mark < Mark.MAX && now >= NEXT_DRONE.getOrDefault(p.getUUID(), 0L) && count(level, p, SeekerDrone.class) == 0) {
                Mob m = spawn(level, p, DRONE, 14, 22, true);
                NEXT_DRONE.put(p.getUUID(), now + (m != null ? droneGap(level) / (mark == Mark.DRONES ? 2 : 1) : 20L * 10));   // Mark 3: twice as often
                if (m != null) Wisps.warn(p, Wisps.Kind.HUNT_DRONE, m);
            }
        }
    }

    private static int count(ServerLevel level, ServerPlayer p, Class<? extends HuntMob> type) {
        int n = 0;
        for (HuntMob m : level.getEntitiesOfClass(HuntMob.class, p.getBoundingBox().inflate(160), e -> type.isInstance(e) && e.isAlive())) if (m.ownedBy(p)) n++;
        return n;
    }

    /**
     * Ticks until the next Seeker Drone in this world, after one is sent: the End (their own ground) 10 to 14 minutes (config: huntDroneEndMinMinutes / huntDroneEndMaxMinutes, in /groid config; it was 4 to 6 before 0.148.4), all of them times huntDroneGapScale, the Overworld 8 to 15, the
     * Twilight Forest 12 to 17, the Nether 20, any other world 10 to 15.
     */
    static long droneGap(ServerLevel level) {
        var dim = level.dimension();
        int lo, hi;
        if (dim == net.minecraft.world.level.Level.END) { lo = CineConfig.HUNT_DRONE_END_MIN.get(); hi = Math.max(lo, CineConfig.HUNT_DRONE_END_MAX.get()); }
        else if (dim == net.minecraft.world.level.Level.OVERWORLD) { lo = 8; hi = 15; }
        else if (dim == net.minecraft.world.level.Level.NETHER) { lo = 20; hi = 20; }
        else if (dim.location().toString().equals("twilightforest:twilight_forest")) { lo = 12; hi = 17; }
        else { lo = 10; hi = 15; }
        return Math.round((20L * 60 * lo + level.random.nextInt(20 * 60 * (hi - lo) + 1)) * CineConfig.HUNT_DRONE_SCALE.get());
    }

    /** One of ours {@code near} to {@code far} blocks from {@code p}: on open floor, or (flying) in the air above it. */
    public static Mob spawn(ServerLevel level, ServerPlayer p, String name, double near, double far, boolean air) {
        EntityType<? extends Monster> type = type(name);
        if (type == null) return null;
        for (int tries = 0; tries < 30; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = near + level.random.nextDouble() * (far - near);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * r), z = (int) Math.floor(p.getZ() + Math.sin(a) * r);
            BlockPos at = air ? new BlockPos(x, (int) p.getY() + 4, z) : Pursuers.floor(level, p, x, z);
            if (at == null || !level.hasChunkAt(at) || !(type.create(level) instanceof HuntMob m)) continue;
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) (Math.toDegrees(Math.atan2(p.getZ() - at.getZ(), p.getX() - at.getX())) - 90), 0);
            if (!level.noCollision(m)) continue;
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.TRIGGERED, null, null);
            m.setPersistenceRequired();
            m.setOwner(p);
            level.addFreshEntity(m);
            return m;
        }
        return null;
    }
}
