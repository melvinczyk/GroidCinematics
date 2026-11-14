/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.fml.loading.FMLPaths
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.NeoForge;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.loading.FMLPaths;

public final class FightLog {
    public static boolean on;
    private static final Map<Integer, Writer> OPEN;

    private FightLog() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener((com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingDamageEvent.Post e) -> {
            LivingEntity patt1309$temp;
            if (!on || !((patt1309$temp = e.getEntity()) instanceof Player)) {
                return;
            }
            Player p = (Player)patt1309$temp;
            LivingEntity patt1377$temp = FightLog.owner(e.getSource());
            if (patt1377$temp instanceof Beast) {
                Beast b = (Beast)patt1377$temp;
                FightLog.row(b, "pdmg", p.getName().getString(), e.getSource().getMsgId(), FightLog.f(e.getNewDamage()), FightLog.f(p.getHealth()));
            }
        });
    }

    private static LivingEntity owner(DamageSource src) {
        Entity entity = src.getEntity();
        if (entity instanceof Beast) {
            Beast b = (Beast)entity;
            return b;
        }
        entity = src.getDirectEntity();
        if (entity instanceof Beast) {
            Beast b = (Beast)entity;
            return b;
        }
        return null;
    }

    public static String f(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    public static void row(Beast b, String event, Object ... fields) {
        if (!on || b.level().isClientSide || !b.isAlive() && !event.equals("death") && !OPEN.containsKey(b.getId())) {
            return;
        }
        Writer w = OPEN.computeIfAbsent(b.getId(), id -> FightLog.open(b));
        if (w == null) {
            return;
        }
        StringBuilder s = new StringBuilder();
        s.append(b.level().getGameTime()).append(',').append(event).append(',').append(b.stateName(b.state())).append(',').append(b.phase()).append(',').append(FightLog.f(b.getHealth()));
        for (Object o : fields) {
            s.append(',').append(String.valueOf(o).replace(',', ';'));
        }
        try {
            w.write(s.append('\n').toString());
            if (event.equals("death")) {
                FightLog.close(b);
            }
        }
        catch (IOException ex) {
            FightLog.close(b);
        }
    }

    private static Writer open(Beast b) {
        try {
            Path dir = FMLPaths.GAMEDIR.get().resolve("fightlogs");
            Files.createDirectories(dir, new FileAttribute[0]);
            Path file = dir.resolve(b.name() + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".csv");
            BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8, new OpenOption[0]);
            w.write("tick,event,state,phase,hp,a,b,c,d,e\n");
            Beasts.LOG.info("fight log: {}", file);
            return w;
        }
        catch (IOException ex) {
            Beasts.LOG.warn("fight log not opened", (Throwable)ex);
            return null;
        }
    }

    public static void close(Beast b) {
        Writer w = OPEN.remove(b.getId());
        if (w != null) {
            try {
                w.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    public static void closeAll() {
        for (Writer w : OPEN.values()) {
            try {
                w.close();
            }
            catch (IOException iOException) {}
        }
        OPEN.clear();
    }

    static {
        OPEN = new HashMap<Integer, Writer>();
    }
}

