/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.player.Player
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.BossTalk;
import com.groid.cinematics.added.bestiary.beasts.Hooks;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class BossVoice {
    private final LivingEntity who;
    private final String name;
    private final Set<UUID> met = new HashSet<UUID>();
    private final Set<UUID> waiting = new HashSet<UUID>();
    private final Map<UUID, Set<Integer>> asked = new HashMap<UUID, Set<Integer>>();
    public int parley;
    private int barkAt = -1000;
    private boolean low;
    boolean mute;
    public static final double MEET_R = 20.0;
    public static final int PARLEY = 200;

    public BossVoice(LivingEntity who, String name) {
        this.who = who;
        this.name = name;
    }

    public void meet(Player p) {
        ServerPlayer sp;
        block5: {
            block4: {
                if (Hooks.VOICE == null || !(p instanceof ServerPlayer)) break block4;
                sp = (ServerPlayer)p;
                if (this.met.add(p.getUUID())) break block5;
            }
            return;
        }
        if (!Hooks.VOICE.meet(sp, (Mob)this.who, this.name)) {
            return;
        }
        this.parley = 200;
        this.waiting.add(p.getUUID());
    }

    public void look(ServerLevel level) {
        if (this.who.tickCount % 10 != 0 || Hooks.VOICE == null || !this.who.isAlive()) {
            return;
        }
        Player p = level.getNearestPlayer(this.who.getX(), this.who.getY(), this.who.getZ(), 20.0, e -> {
            Player q;
            return e instanceof Player && !(q = (Player)e).isCreative() && !q.isSpectator() && !this.met.contains(q.getUUID()) && q.hasLineOfSight((Entity)this.who);
        });
        if (p != null) {
            this.meet(p);
        }
    }

    public void struck(DamageSource src) {
        ServerPlayer p;
        Entity entity;
        if (this.who.level().isClientSide || !((entity = src.getEntity()) instanceof ServerPlayer) || (p = (ServerPlayer)entity).isCreative() || this.met.contains(p.getUUID())) {
            return;
        }
        this.meet((Player)p);
        this.parley = 0;
        this.waiting.remove(p.getUUID());
    }

    public void again(Player p) {
        BossTalk t;
        block3: {
            block2: {
                Hooks.Voice voice = Hooks.VOICE;
                if (!(voice instanceof BossTalk)) break block2;
                t = (BossTalk)voice;
                if (p instanceof ServerPlayer) break block3;
            }
            return;
        }
        ServerPlayer sp = (ServerPlayer)p;
        t.again(sp, (Mob)this.who, this.name);
        this.parley = 200;
        this.waiting.add(p.getUUID());
    }

    public boolean waitingOn(Player p) {
        return this.parley > 0 && this.waiting.contains(p.getUUID());
    }

    public void answer(Player p, int choice) {
        if (Hooks.VOICE == null || !(p instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer sp = (ServerPlayer)p;
        Hooks.Voice voice = Hooks.VOICE;
        if (voice instanceof BossTalk) {
            BossTalk t = (BossTalk)voice;
            if ((choice == 3 || choice == 5) && this.waiting.contains(p.getUUID())) {
                this.parley = 200;
                t.talk(sp, (Mob)this.who, this.name, choice, this.asked.computeIfAbsent(p.getUUID(), k -> new HashSet()));
                return;
            }
        }
        this.asked.remove(p.getUUID());
        this.parley = 0;
        this.waiting.remove(p.getUUID());
        if (choice >= 1) {
            Hooks.VOICE.answer(sp, (Mob)this.who, this.name, choice);
        }
    }

    void bark(String what, int variants) {
        if (this.who.tickCount - this.barkAt < 300) {
            return;
        }
        this.barkAt = this.who.tickCount;
        int v = this.who.getRandom().nextInt(Math.max(1, variants));
        this.shout(what + (v == 0 ? "" : String.valueOf(v + 1)));
    }

    void low() {
        if (this.low) {
            return;
        }
        this.low = true;
        this.barkAt = -1000;
        this.bark("low", 1);
    }

    public void waitForAnswer() {
        Object object;
        if (this.parley <= 0 || --this.parley > 0) {
            return;
        }
        if (Hooks.VOICE != null && (object = this.who.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)object;
            for (UUID id : this.waiting) {
                Player player = l.getPlayerByUUID(id);
                if (!(player instanceof ServerPlayer)) continue;
                ServerPlayer sp = (ServerPlayer)player;
                Hooks.VOICE.answer(sp, (Mob)this.who, this.name, 1);
            }
        }
        this.waiting.clear();
    }

    void shout(String line) {
    }
}

