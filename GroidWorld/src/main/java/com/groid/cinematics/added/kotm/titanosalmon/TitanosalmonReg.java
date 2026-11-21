package com.groid.cinematics.added.kotm.titanosalmon;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Titanosalmon's registrations (KOTM Earth and Water by Kody P), and the two things its original ran from global events: the jukebox dance and the footfall camera shake. */
public final class TitanosalmonReg {
    // the original's 2 x 2.1 doubled by its getDimensions
    public static final RegistryObject<EntityType<TitanosalmonEntity>> TITANOSALMON = KotmRegistry.mob("titanosalmon", TitanosalmonEntity::new, 4.0F, 4.2F, TitanosalmonEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("earth", "titano_idle");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("earth", "titano_hurt");
    public static final RegistryObject<SoundEvent> DEAD = KotmRegistry.sound("earth", "titano_dead");
    public static final RegistryObject<SoundEvent> WALK = KotmRegistry.sound("earth", "monster_walk");

    private TitanosalmonReg() {}

    /** Touches this class, so the statics above register. */
    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerInteractEvent.RightClickBlock.class, TitanosalmonReg::onRightClickBlock);
    }

    /** A record used on a jukebox makes the nearest one within the box dance. */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock e) {
        Level level = e.getLevel();
        Player p = e.getEntity();
        if (level.isClientSide || e.getHand() != InteractionHand.MAIN_HAND || !(p.getMainHandItem().getItem() instanceof RecordItem) || !level.getBlockState(e.getPos()).is(Blocks.JUKEBOX)) return;
        level.getEntitiesOfClass(TitanosalmonEntity.class, AABB.ofSize(p.position(), 15.0D, 15.0D, 15.0D)).stream()
                .min(Comparator.comparingDouble(t -> t.distanceToSqr(p))).ifPresent(t -> t.runMove("dance"));
    }

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(TITANOSALMON.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("earth", "titanosalmon", "neck"), 1.5F, 2.0F, KotmModel.texture("earth", "titansalmon_e")));
            MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ViewportEvent.ComputeCameraAngles.class, Client::shake);
        }

        /** The ground shakes while one moves within 40 blocks, more the closer, and several add up. */
        private static void shake(ViewportEvent.ComputeCameraAngles e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;
            double shake = 0.0D;
            for (Entity t : mc.level.entitiesForRendering()) {
                if (!(t instanceof TitanosalmonEntity) || t.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D) continue;
                double d = mc.player.distanceTo(t);
                if (d <= 40.0D) shake += 1.0D - d / 40.0D;
            }
            if (shake <= 0.0D) return;
            float amount = (float) (Math.sin(System.currentTimeMillis() * 0.03D) * shake * 0.8F);
            e.setPitch(e.getPitch() + amount);
            e.setYaw(e.getYaw() + amount * 0.4F);
        }
    }
}
