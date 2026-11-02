package com.groid.cinematics.added.stellaria;

import com.groid.cinematics.added.stellaria.entity.boss.einfarbig.Einfarbig;
import com.groid.cinematics.added.stellaria.entity.boss.einfarbig.EinfarbigStatue;
import com.groid.cinematics.added.stellaria.entity.boss.minions.einfarbig.Messier;
import com.groid.cinematics.added.stellaria.entity.boss.minions.einfarbig.StarPhantom;
import com.groid.cinematics.added.stellaria.entity.boss.minions.einfarbig.VoidDealer;
import com.groid.cinematics.added.stellaria.entity.boss.minions.zregos.CosmicSpider;
import com.groid.cinematics.added.stellaria.entity.boss.minions.zregos.Crystalius;
import com.groid.cinematics.added.stellaria.entity.boss.minions.zregos.ZregosServant;
import com.groid.cinematics.added.stellaria.entity.boss.zregos.Zregos;
import com.groid.cinematics.added.stellaria.entity.boss.zregos.ZregosBody;
import com.groid.cinematics.added.stellaria.entity.boss.zregos.ZregosTail;
import com.groid.cinematics.added.stellaria.entity.decour.zregosBoulders.ZregosBoulderNormal;
import com.groid.cinematics.added.stellaria.entity.decour.zregosBoulders.ZregosBoulderShattered;
import com.groid.cinematics.added.stellaria.entity.decour.zregosMace.ZregosMace;
import com.groid.cinematics.added.stellaria.entity.decour.zregosShatter.SpawnShatter;
import com.groid.cinematics.added.stellaria.entity.decour.zregosShatter.ZregosShatter;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.einfarbig.BunnyHat;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.einfarbig.HoleVortex;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.einfarbig.TntBunny;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.einfarbig.VoidSword;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.zregos.MaceProjectile;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.zregos.ZregosBouldersChains;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.zregos.ZregosGhost;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.zregos.ZregosProjectile;
import com.groid.cinematics.added.stellaria.entity.projectiles.boss.zregos.ZregosProjectileLaser;
import com.groid.cinematics.added.stellaria.entity.projectiles.minions.einfarbig.VoidLaserWarn.VoidLaserWarn;
import com.groid.cinematics.added.stellaria.entity.projectiles.minions.einfarbig.messierStar.MessierStar;
import com.groid.cinematics.added.stellaria.entity.projectiles.minions.einfarbig.playingCardProj.PlayingCardProjectile;
import com.groid.cinematics.added.stellaria.entity.projectiles.minions.einfarbig.voidLaser.VoidLaser;
import com.groid.cinematics.added.stellaria.entity.projectiles.minions.einfarbig.voidStar.VoidStar;
import com.groid.cinematics.added.stellaria.entity.projectiles.minions.zregos.ZregosServantProjectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: their ModEntities and ModProjectiles in one, cut to the two bosses, their minions and what they throw (no player weapons). */
public final class StellariaEntities {
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<Zregos>> ZREGOS = reg("zregos", Zregos::new, MobCategory.MONSTER, 14.0f, 14.0f);
    public static final RegistryObject<EntityType<ZregosBody>> ZREGOS_BODY = reg("zregos_body", ZregosBody::new, MobCategory.MONSTER, 9.0f, 9.0f);
    public static final RegistryObject<EntityType<ZregosTail>> ZREGOS_TAIL = reg("zregos_tail", ZregosTail::new, MobCategory.MONSTER, 9.0f, 9.0f);
    public static final RegistryObject<EntityType<Crystalius>> CRYSTALIUS = reg("crystalius", Crystalius::new, MobCategory.MONSTER, 3.0f, 3.0f);
    public static final RegistryObject<EntityType<CosmicSpider>> COSMIC_SPIDER = reg("cosmic_spider", CosmicSpider::new, MobCategory.MONSTER, 9.0f, 9.0f);
    public static final RegistryObject<EntityType<ZregosServant>> ZREGOS_SERVANT = reg("zregos_servant", ZregosServant::new, MobCategory.MONSTER, 9.0f, 9.0f);
    public static final RegistryObject<EntityType<ZregosShatter>> ZREGOS_SHATTER = reg("zregos_shatter", ZregosShatter::new, MobCategory.MISC, .1f, .1f);
    public static final RegistryObject<EntityType<SpawnShatter>> SPAWN_SHATTER = reg("spawn_shatter", SpawnShatter::new, MobCategory.MISC, .1f, .1f);
    public static final RegistryObject<EntityType<ZregosBoulderNormal>> ZREGOS_BOULDER_NORMAL = reg("zregos_boulders_normal", ZregosBoulderNormal::new, MobCategory.MISC, 9f, 9f);
    public static final RegistryObject<EntityType<ZregosBoulderShattered>> ZREGOS_BOULDER_SHATTERED = reg("zregos_boulders", ZregosBoulderShattered::new, MobCategory.MISC, 9f, 9f);
    public static final RegistryObject<EntityType<ZregosMace>> ZREGOS_MACE = reg("zregos_mace", ZregosMace::new, MobCategory.MISC, 5f, 5f);
    public static final RegistryObject<EntityType<EinfarbigStatue>> EINFARBIG_STATUE = reg("einfarbig_statue", EinfarbigStatue::new, MobCategory.MISC, 1.0f, 1.0f);
    public static final RegistryObject<EntityType<Einfarbig>> EINFARBIG = reg("einfarbig", Einfarbig::new, MobCategory.MONSTER, 15.0f, 15.0f);
    public static final RegistryObject<EntityType<StarPhantom>> STAR_PHANTOM = reg("star_phantom", StarPhantom::new, MobCategory.MONSTER, 10.0f, 10.0f);
    public static final RegistryObject<EntityType<VoidDealer>> VOID_DEALER = reg("void_dealer", VoidDealer::new, MobCategory.MONSTER, 8.0f, 8.0f);
    public static final RegistryObject<EntityType<Messier>> MESSIER = reg("messier", Messier::new, MobCategory.MONSTER, 8.0f, 8.0f);
    public static final RegistryObject<EntityType<ZregosProjectile>> ZREGOS_PROJECTILE = reg("zregos_projectile", ZregosProjectile::new, MobCategory.MISC, 2f, 2f);
    public static final RegistryObject<EntityType<ZregosProjectileLaser>> ZREGOS_PROJECTILE_LASER = reg("zregos_projectile_laser", ZregosProjectileLaser::new, MobCategory.MISC, .1f, .1f);
    public static final RegistryObject<EntityType<ZregosGhost>> ZREGOS_GHOST = reg("zregos_ghost", ZregosGhost::new, MobCategory.MISC, 8f, 8f);
    public static final RegistryObject<EntityType<ZregosBouldersChains>> ZREGOS_BOULDERS_CHAINS = reg("zregos_boulders_chains", ZregosBouldersChains::new, MobCategory.MISC, 0.1f, 0.1f);
    public static final RegistryObject<EntityType<MaceProjectile>> MACE_PROJECTILE = reg("mace_projectile", MaceProjectile::new, MobCategory.MISC, 1.4f, 1.4f);
    public static final RegistryObject<EntityType<ZregosServantProjectile>> ZREGOS_SERVANT_PROJECTILE = reg("zregos_servant_projectile", ZregosServantProjectile::new, MobCategory.MISC, 1.4f, 1.4f);
    public static final RegistryObject<EntityType<PlayingCardProjectile>> PLAYING_CARD_PROJECTILE = reg("playing_card_projectile", PlayingCardProjectile::new, MobCategory.MISC, 3.0f, 3.2f);
    public static final RegistryObject<EntityType<VoidLaser>> VOID_LASER = reg("void_laser", VoidLaser::new, MobCategory.MISC, 0.1f, 0.1f);
    public static final RegistryObject<EntityType<VoidLaserWarn>> VOID_LASER_WARN = reg("void_laser_warn", VoidLaserWarn::new, MobCategory.MISC, 0.1f, 0.1f);
    public static final RegistryObject<EntityType<MessierStar>> MESSIER_STAR = reg("messier_star", MessierStar::new, MobCategory.MISC, 0.1f, 0.1f);
    public static final RegistryObject<EntityType<VoidStar>> VOID_STAR = reg("void_star", VoidStar::new, MobCategory.MISC, 1.1f, 1.1f);
    public static final RegistryObject<EntityType<BunnyHat>> BUNNY_HAT = reg("bunny_hat", BunnyHat::new, MobCategory.MISC, 1.1f, 1.1f);
    public static final RegistryObject<EntityType<TntBunny>> TNT_BUNNY = reg("tnt_bunny", TntBunny::new, MobCategory.MISC, 1.1f, 1.1f);
    public static final RegistryObject<EntityType<HoleVortex>> HOLE_VORTEX = reg("hole_vortex", HoleVortex::new, MobCategory.MISC, 1.1f, 1.1f);
    public static final RegistryObject<EntityType<VoidSword>> VOID_SWORD = reg("void_sword", VoidSword::new, MobCategory.MISC, 5.1f, 5.1f);

    private StellariaEntities() {}

    private static <T extends Entity> RegistryObject<EntityType<T>> reg(String id, EntityType.EntityFactory<T> f, MobCategory cat, float w, float h) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(f, cat).sized(w, h).clientTrackingRange(16).build("groidcinematics:" + id));
    }
}
