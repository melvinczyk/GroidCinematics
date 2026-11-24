package com.groid.cinematics.core.net;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Groid World's own messages: barks, Helvar's world, the Wisp, the powers, the settings screen. A scene's own messages (start, stop, its
 * subject, the skip vote) are the engine's ({@code com.groid.cine.net.CineNet}).
 */
public final class CineNetwork {
    private static final String VERSION = "3";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(GroidCinematics.id("main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private CineNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(4, Bark.class, (m, b) -> {
            b.writeUtf(m.bank());
            b.writeUtf(m.line());
        }, b -> new Bark(b.readUtf(), b.readUtf()), Bark::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(5, HelvarSpeak.class, (m, b) -> {
            b.writeUtf(m.line());
            b.writeUtf(m.laugh());
            b.writeBoolean(m.face());
        }, b -> new HelvarSpeak(b.readUtf(), b.readUtf(), b.readBoolean()), HelvarSpeak::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(6, LedgerWrite.class, (m, b) -> {
            b.writeUtf(m.mob());
            b.writeDouble(m.x());
            b.writeDouble(m.y());
            b.writeDouble(m.z());
            b.writeByte(m.kind());
        }, b -> new LedgerWrite(b.readUtf(), b.readDouble(), b.readDouble(), b.readDouble(), b.readByte()), LedgerWrite::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(7, RogueRise.class, (m, b) -> {
            b.writeDouble(m.x());
            b.writeDouble(m.y());
            b.writeDouble(m.z());
            b.writeFloat(m.scale());
        }, b -> new RogueRise(b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat()), RogueRise::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(8, CampSky.class, (m, b) -> {
            b.writeDouble(m.x());
            b.writeDouble(m.z());
            b.writeFloat(m.r());
        }, b -> new CampSky(b.readDouble(), b.readDouble(), b.readFloat()), CampSky::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(9, EnteredState.class, (m, b) -> b.writeBoolean(m.on()), b -> new EnteredState(b.readBoolean()), EnteredState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(10, Fetching.class, (m, b) -> b.writeBoolean(m.on()), b -> new Fetching(b.readBoolean()), Fetching::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(12, WispClick.class, (m, b) -> b.writeVarInt(m.entity()), b -> new WispClick(b.readVarInt()), WispClick::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(13, WispPhoto.class, (m, b) -> {}, b -> new WispPhoto(), WispPhoto::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(11, PaleOmen.class, (m, b) -> b.writeFloat(m.strength()), b -> new PaleOmen(b.readFloat()), PaleOmen::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(14, RegardState.class, (m, b) -> b.writeBoolean(m.on()), b -> new RegardState(b.readBoolean()), RegardState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(15, EyeState.class, (m, b) -> b.writeVarInt(m.state()), b -> new EyeState(b.readVarInt()), EyeState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(16, DawnLedger.class, (m, b) -> b.writeVarInt(m.kept()), b -> new DawnLedger(b.readVarInt()), DawnLedger::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(17, LedgerDream.class, (m, b) -> b.writeUtf(m.name()), b -> new LedgerDream(b.readUtf()), LedgerDream::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(19, FightMove.class, (m, b) -> {
            b.writeVarInt(m.entity());
            b.writeUtf(m.clip());
            b.writeVarInt(m.ticks());
        }, b -> new FightMove(b.readVarInt(), b.readUtf(), b.readVarInt()), FightMove::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(18, KingStir.class, (m, b) -> b.writeVarInt(m.ticks()), b -> new KingStir(b.readVarInt()), KingStir::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(20, PowerKey.class, (m, b) -> b.writeByte(m.slot()), b -> new PowerKey(b.readByte()), PowerKey::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(21, PowerJet.class, (m, b) -> b.writeBoolean(m.on()), b -> new PowerJet(b.readBoolean()), PowerJet::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(22, PowerCd.class, (m, b) -> {
            b.writeByte(m.slot());
            b.writeVarInt(m.ticks());
        }, b -> new PowerCd(b.readByte(), b.readVarInt()), PowerCd::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(23, PowerAnim.class, (m, b) -> {
            b.writeVarInt(m.entity());
            b.writeUtf(m.anim());
        }, b -> new PowerAnim(b.readVarInt(), b.readUtf()), PowerAnim::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(24, PowerShake.class, (m, b) -> {
            b.writeDouble(m.at().x);
            b.writeDouble(m.at().y);
            b.writeDouble(m.at().z);
            b.writeFloat(m.radius());
            b.writeFloat(m.magnitude());
            b.writeVarInt(m.ticks());
        }, b -> new PowerShake(new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readFloat(), b.readFloat(), b.readVarInt()), PowerShake::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(25, PowerHarvest.class, (m, b) -> {
            b.writeUtf(m.mob());
            b.writeDouble(m.x());
            b.writeDouble(m.y());
            b.writeDouble(m.z());
            b.writeVarInt(m.wearer());
        }, b -> new PowerHarvest(b.readUtf(), b.readDouble(), b.readDouble(), b.readDouble(), b.readVarInt()), PowerHarvest::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(26, PowerActor.class, (m, b) -> {
            b.writeUtf(m.type());
            for (Vec3 v : new Vec3[] {m.from(), m.to()}) {
                b.writeDouble(v.x);
                b.writeDouble(v.y);
                b.writeDouble(v.z);
            }
            b.writeFloat(m.yaw());
            b.writeVarInt(m.still());
            b.writeVarInt(m.move());
            b.writeVarInt(m.life());
            b.writeFloat(m.scale());
        }, b -> new PowerActor(b.readUtf(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                b.readFloat(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readFloat()), PowerActor::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(27, WeaponCd.class, (m, b) -> {
            b.writeUtf(m.weapon());
            b.writeByte(m.move());
            b.writeVarInt(m.ticks());
        }, b -> new WeaponCd(b.readUtf(), b.readByte(), b.readVarInt()), WeaponCd::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(28, SealBoxes.class, (m, b) -> b.writeVarIntArray(m.boxes()), b -> new SealBoxes(b.readVarIntArray()), SealBoxes::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(73, FarBorder.class, (m, b) -> {
            b.writeVarInt(m.dist());
            b.writeVarInt(m.ramp());
        }, b -> new FarBorder(b.readVarInt(), b.readVarInt()), FarBorder::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(29, ConfigData.class, (m, b) -> {
            b.writeBoolean(m.canEdit());
            b.writeVarInt(m.entries().size());
            for (var e : m.entries()) {
                b.writeUtf(e.path());
                b.writeUtf(e.category());
                b.writeUtf(e.name());
                b.writeByte(e.type());
                b.writeUtf(e.value());
                b.writeUtf(e.def());
                b.writeUtf(e.comment());
                b.writeUtf(e.min());
                b.writeUtf(e.max());
                b.writeBoolean(e.restart());
            }
        }, b -> {
            boolean edit = b.readBoolean();
            int n = b.readVarInt();
            java.util.List<com.groid.cinematics.core.config.ConfigSync.Entry> list = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++)
                list.add(new com.groid.cinematics.core.config.ConfigSync.Entry(b.readUtf(), b.readUtf(), b.readUtf(), b.readByte(), b.readUtf(), b.readUtf(), b.readUtf(32767), b.readUtf(), b.readUtf(), b.readBoolean()));
            return new ConfigData(list, edit);
        }, ConfigData::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(30, ConfigSet.class, (m, b) -> {
            b.writeUtf(m.path());
            b.writeUtf(m.value());
        }, b -> new ConfigSet(b.readUtf(), b.readUtf()), ConfigSet::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(31, ConfigResult.class, (m, b) -> {
            b.writeUtf(m.path());
            b.writeBoolean(m.ok());
            b.writeUtf(m.message());
            b.writeUtf(m.value());
            b.writeBoolean(m.restart());
        }, b -> new ConfigResult(b.readUtf(), b.readBoolean(), b.readUtf(), b.readUtf(), b.readBoolean()), ConfigResult::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(32, TitanDown.class, (m, b) -> {
            b.writeVarInt(m.entity());
            b.writeVarInt(m.ticks());
        }, b -> new TitanDown(b.readVarInt(), b.readVarInt()), TitanDown::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(33, TitanStomp.class, (m, b) -> {
            b.writeDouble(m.x());
            b.writeDouble(m.y());
            b.writeDouble(m.z());
            b.writeFloat(m.strength());
        }, b -> new TitanStomp(b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat()), TitanStomp::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(35, com.groid.cinematics.openhand.HandCast.class, com.groid.cinematics.openhand.HandCast::encode,
                com.groid.cinematics.openhand.HandCast::decode, com.groid.cinematics.openhand.HandCast::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(36, com.groid.cinematics.compat.azazel.SkyWheel.Show.class, com.groid.cinematics.compat.azazel.SkyWheel.Show::encode,
                com.groid.cinematics.compat.azazel.SkyWheel.Show::decode, com.groid.cinematics.compat.azazel.SkyWheel.Show::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(37, com.groid.cinematics.dragon.DragonNet.Anim.class, com.groid.cinematics.dragon.DragonNet.Anim::encode,
                com.groid.cinematics.dragon.DragonNet.Anim::decode, com.groid.cinematics.dragon.DragonNet.Anim::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(38, com.groid.cinematics.dragon.DragonNet.Beam.class, com.groid.cinematics.dragon.DragonNet.Beam::encode,
                com.groid.cinematics.dragon.DragonNet.Beam::decode, com.groid.cinematics.dragon.DragonNet.Beam::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(41, com.groid.cinematics.compat.eeeab.realm.RealmFx.Msg.class, com.groid.cinematics.compat.eeeab.realm.RealmFx.Msg::encode,
                com.groid.cinematics.compat.eeeab.realm.RealmFx.Msg::decode, com.groid.cinematics.compat.eeeab.realm.RealmFx.Msg::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(42, com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.Msg.class, com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.Msg::encode,
                com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.Msg::decode, com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.Msg::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(43, SoloList.class, (m, b) -> {
            b.writeUtf(m.boss());
            b.writeVarInt(m.names().size());
            for (int i = 0; i < m.names().size(); i++) {
                b.writeUtf(m.names().get(i));
                b.writeUUID(m.ids().get(i));
                b.writeLong(m.times().get(i));
            }
            b.writeVarInt(m.hold());
            b.writeBoolean(m.solo());
        }, b -> {
            String boss = b.readUtf();
            int n = b.readVarInt();
            java.util.List<String> names = new java.util.ArrayList<>();
            java.util.List<java.util.UUID> ids = new java.util.ArrayList<>();
            java.util.List<Long> times = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) {
                names.add(b.readUtf());
                ids.add(b.readUUID());
                times.add(b.readLong());
            }
            int hold = b.readVarInt();
            return new SoloList(boss, names, ids, times, hold, b.readBoolean());
        }, SoloList::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(46, ViewState.class, (m, b) -> {
            b.writeBoolean(m.on());
            b.writeVarInt(m.entity());
            b.writeUtf(m.name());
        }, b -> new ViewState(b.readBoolean(), b.readVarInt(), b.readUtf()), ViewState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(47, ViewHud.class, (m, b) -> {
            for (ItemStack i : m.hotbar()) b.writeItem(i);
            b.writeItem(m.offhand());
            b.writeVarInt(m.selected());
            b.writeVarInt(m.mode());
            b.writeVarInt(m.food());
            b.writeFloat(m.saturation());
            b.writeVarInt(m.xpLevel());
            b.writeFloat(m.xpProgress());
            b.writeFloat(m.attack());
            b.writeVarInt(m.armor());
            b.writeFloat(m.absorption());
            b.writeVarInt(m.effects().size());
            for (var e : m.effects()) {
                b.writeResourceLocation(net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getKey(e.getEffect()));
                b.writeVarInt(e.getAmplifier());
                b.writeVarInt(e.getDuration());
                b.writeByte((e.isAmbient() ? 1 : 0) | (e.isVisible() ? 2 : 0) | (e.showIcon() ? 4 : 0));
            }
        }, b -> {
            java.util.List<ItemStack> items = new java.util.ArrayList<>();
            for (int i = 0; i < 9; i++) items.add(b.readItem());
            ItemStack off = b.readItem();
            int sel = b.readVarInt(), mode = b.readVarInt(), food = b.readVarInt();
            float sat = b.readFloat();
            int xp = b.readVarInt();
            float progress = b.readFloat(), attack = b.readFloat();
            int armor = b.readVarInt();
            float absorption = b.readFloat();
            int n = b.readVarInt();
            java.util.List<net.minecraft.world.effect.MobEffectInstance> fx = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) {
                var e = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(b.readResourceLocation());
                int amp = b.readVarInt(), dur = b.readVarInt(), flags = b.readByte();
                if (e != null) fx.add(new net.minecraft.world.effect.MobEffectInstance(e, dur, amp, (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0));
            }
            return new ViewHud(items, off, sel, mode, food, sat, xp, progress, attack, armor, absorption, fx);
        }, ViewHud::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(44, FightResult.class, (m, b) -> {
            b.writeUtf(m.boss());
            b.writeLong(m.ms());
            b.writeFloat(m.share());
            b.writeVarInt(m.fighters());
            b.writeBoolean(m.solo());
            b.writeLong(m.saved());
        }, b -> new FightResult(b.readUtf(), b.readLong(), b.readFloat(), b.readVarInt(), b.readBoolean(), b.readLong()), FightResult::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(45, BossStats.class, (m, b) -> {
            b.writeUtf(m.boss());
            b.writeVarInt(m.total());
            b.writeVarInt(m.rows().size());
            for (var r : m.rows()) {
                b.writeUtf(r.name());
                b.writeUUID(r.id());
                b.writeVarInt(r.kills());
                b.writeLong(r.best());
                b.writeLong(r.solo());
            }
        }, b -> {
            String boss = b.readUtf();
            int total = b.readVarInt(), n = b.readVarInt();
            java.util.List<com.groid.cinematics.solo.SoloBoard.Stat> rows = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) rows.add(new com.groid.cinematics.solo.SoloBoard.Stat(b.readUtf(), b.readUUID(), b.readVarInt(), b.readLong(), b.readLong()));
            return new BossStats(boss, total, rows);
        }, BossStats::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(34, TitanBolt.class, (m, b) -> {
            b.writeVarInt(m.kind());
            b.writeVarInt(m.by());
            b.writeDouble(m.x());
            b.writeDouble(m.y());
            b.writeDouble(m.z());
            b.writeVarInt(m.delay());
            b.writeFloat(m.width());
            b.writeFloat(m.height());
            b.writeBoolean(m.down());
        }, b -> new TitanBolt(b.readVarInt(), b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble(), b.readVarInt(), b.readFloat(), b.readFloat(), b.readBoolean()),
                TitanBolt::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(49, Watchers.class, (m, b) -> b.writeVarInt(m.count()), b -> new Watchers(b.readVarInt()), Watchers::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(50, BoardData.class, (m, b) -> {
            b.writeVarInt(m.standings().size());
            for (var r : m.standings()) {
                b.writeUtf(r.name());
                b.writeUUID(r.id());
                for (int x : new int[]{r.rank(), r.score(), r.records(), r.kills(), r.solos(), r.firsts(), r.assists(), r.bosses()}) b.writeVarInt(x);
                b.writeVarIntArray(r.stars());
                b.writeVarInt(r.gear().size());
                for (var st : r.gear()) b.writeItem(st);
            }
            b.writeVarInt(m.bosses().size());
            for (var bb : m.bosses()) {
                b.writeUtf(bb.boss());
                b.writeUtf(bb.name());
                b.writeVarInt(bb.tier() + 2);                                                          // a phase is -2
                b.writeVarInt(bb.kills());
                b.writeVarInt(bb.abandoned());
                b.writeLong(bb.fastest());
                b.writeLong(bb.recordAt());
                b.writeCollection(bb.firstBy(), net.minecraft.network.FriendlyByteBuf::writeUtf);
                b.writeLong(bb.firstAt());
                b.writeVarInt(bb.total());
                b.writeVarInt(bb.rows().size());
                for (var r : bb.rows()) {
                    b.writeUtf(r.name());
                    b.writeUUID(r.id());
                    b.writeVarInt(r.kills());
                    b.writeLong(r.best());
                    b.writeLong(r.solo());
                }
            }
            b.writeVarInt(m.feed().size());
            for (var e : m.feed()) {
                b.writeVarInt(e.kind());
                b.writeUtf(e.who());
                b.writeUUID(e.id());
                b.writeUtf(e.boss());
                b.writeLong(e.ms());
                b.writeUtf(e.from());
                b.writeLong(e.fromMs());
                b.writeLong(e.at());
            }
        }, b -> {
            java.util.List<Standing> standings = new java.util.ArrayList<>();
            for (int i = b.readVarInt(); i > 0; i--) {
                String name = b.readUtf();
                UUID id = b.readUUID();
                int[] n = new int[8];
                for (int j = 0; j < n.length; j++) n[j] = b.readVarInt();
                int[] stars = b.readVarIntArray(6);
                java.util.List<net.minecraft.world.item.ItemStack> gear = new java.util.ArrayList<>();
                for (int j = b.readVarInt(); j > 0; j--) gear.add(b.readItem());
                standings.add(new Standing(name, id, n[0], n[1], n[2], n[3], n[4], n[5], n[6], n[7], stars, gear));
            }
            java.util.List<BossBoard> bosses = new java.util.ArrayList<>();
            for (int i = b.readVarInt(); i > 0; i--) {
                String boss = b.readUtf(), name = b.readUtf();
                int tier = b.readVarInt() - 2, kills = b.readVarInt(), abandoned = b.readVarInt();
                long fastest = b.readLong(), recordAt = b.readLong();
                java.util.List<String> firstBy = b.readList(net.minecraft.network.FriendlyByteBuf::readUtf);
                long firstAt = b.readLong();
                int total = b.readVarInt();
                java.util.List<com.groid.cinematics.solo.SoloBoard.Stat> rows = new java.util.ArrayList<>();
                for (int j = b.readVarInt(); j > 0; j--) rows.add(new com.groid.cinematics.solo.SoloBoard.Stat(b.readUtf(), b.readUUID(), b.readVarInt(), b.readLong(), b.readLong()));
                bosses.add(new BossBoard(boss, name, tier, kills, abandoned, fastest, recordAt, firstBy, firstAt, total, rows));
            }
            java.util.List<com.groid.cinematics.board.BoardFeed.Event> feed = new java.util.ArrayList<>();
            for (int i = b.readVarInt(); i > 0; i--)
                feed.add(new com.groid.cinematics.board.BoardFeed.Event(b.readVarInt(), b.readUtf(), b.readUUID(), b.readUtf(), b.readLong(), b.readUtf(), b.readLong(), b.readLong()));
            return new BoardData(standings, bosses, feed);
        }, BoardData::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(51, BoardNote.class, (m, b) -> {
            b.writeVarInt(m.kind());
            b.writeUtf(m.title());
            b.writeUtf(m.line());
            b.writeUtf(m.boss());
        }, b -> new BoardNote(b.readVarInt(), b.readUtf(), b.readUtf(), b.readUtf()), BoardNote::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(53, MarkState.class, (m, b) -> b.writeVarInt(m.mark()), b -> new MarkState(b.readVarInt()), MarkState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(52, DreadState.class, (m, b) -> b.writeVarInt(m.level()), b -> new DreadState(b.readVarInt()), DreadState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(54, OpenPick.class, (m, b) -> {
            b.writeVarInt(m.id());
            b.writeUtf(m.title());
            b.writeVarInt(m.wallet());
            b.writeVarInt(m.reroll());
            b.writeVarInt(m.skip());
            b.writeVarInt(m.cards().size());
            for (PickCard c : m.cards()) {
                b.writeUtf(c.kind());
                b.writeItem(c.icon());
                b.writeUtf(c.name());
                b.writeInt(c.color());
                b.writeVarInt(c.tier());
                b.writeUtf(c.label());
                b.writeUtf(c.text());
                b.writeVarInt(c.tags().size());
                for (String t : c.tags()) b.writeUtf(t);
                b.writeUtf(c.note());
            }
        }, b -> {
            int id = b.readVarInt();
            String title = b.readUtf();
            int wallet = b.readVarInt(), reroll = b.readVarInt(), skip = b.readVarInt();
            java.util.List<PickCard> cards = new java.util.ArrayList<>();
            for (int i = b.readVarInt(); i > 0; i--) {
                String kind = b.readUtf();
                net.minecraft.world.item.ItemStack icon = b.readItem();
                String name = b.readUtf();
                int color = b.readInt(), tier = b.readVarInt();
                String label = b.readUtf(), text = b.readUtf();
                java.util.List<String> tags = new java.util.ArrayList<>();
                for (int n = b.readVarInt(); n > 0; n--) tags.add(b.readUtf());
                cards.add(new PickCard(kind, icon, name, color, tier, label, text, tags, b.readUtf()));
            }
            return new OpenPick(id, title, wallet, reroll, skip, cards);
        }, OpenPick::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(55, PickChoice.class, (m, b) -> {
            b.writeVarInt(m.id());
            b.writeVarInt(m.index());
        }, b -> new PickChoice(b.readVarInt(), b.readVarInt()), PickChoice::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(57, OpenRemembrance.class, (m, b) -> b.writeUtf(m.json(), 262144), b -> new OpenRemembrance(b.readUtf(262144)), OpenRemembrance::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(58, RemembranceBuy.class, (m, b) -> b.writeUtf(m.id(), 64), b -> new RemembranceBuy(b.readUtf(64)), RemembranceBuy::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(59, DelveBuildKey.class, (m, b) -> {}, b -> new DelveBuildKey(), DelveBuildKey::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(60, DelveClock.class, (m, b) -> b.writeVarInt(m.secondsLeft()), b -> new DelveClock(b.readVarInt()), DelveClock::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(74, DelveMap.class, (m, b) -> {
            for (int x : new int[]{m.x0(), m.z0(), m.x1(), m.z1(), m.rooms().size()}) b.writeVarInt(x);
            for (MapRoom r : m.rooms()) {
                for (int x : new int[]{r.x0(), r.z0(), r.x1(), r.z1()}) b.writeVarInt(x);
                b.writeBoolean(r.cleared());
                b.writeBoolean(r.boss());
                b.writeVarIntArray(r.doors().stream().mapToInt(Integer::intValue).toArray());
            }
        }, b -> {
            int x0 = b.readVarInt(), z0 = b.readVarInt(), x1 = b.readVarInt(), z1 = b.readVarInt(), n = b.readVarInt();
            List<MapRoom> rooms = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                int rx0 = b.readVarInt(), rz0 = b.readVarInt(), rx1 = b.readVarInt(), rz1 = b.readVarInt();
                boolean cleared = b.readBoolean(), boss = b.readBoolean();
                rooms.add(new MapRoom(rx0, rz0, rx1, rz1, cleared, boss, Arrays.stream(b.readVarIntArray()).boxed().toList()));
            }
            return new DelveMap(x0, z0, x1, z1, rooms);
        }, DelveMap::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(61, OpenDelveBook.class, (m, b) -> {
            b.writeByte(m.page());
            b.writeUtf(m.json(), 262144);
        }, b -> new OpenDelveBook(b.readByte(), b.readUtf(262144)), OpenDelveBook::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        // GROID: the effect library (vfx/Vfx, docs/VFX.md); ids from 70 so branches adding messages after 61 do not collide
        CHANNEL.registerMessage(70, com.groid.cinematics.vfx.Vfx.Msg.class, com.groid.cinematics.vfx.Vfx.Msg::encode, com.groid.cinematics.vfx.Vfx.Msg::decode,
                com.groid.cinematics.vfx.Vfx.Msg::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(71, com.groid.cinematics.vfx.Vfx.Stop.class, com.groid.cinematics.vfx.Vfx.Stop::encode, com.groid.cinematics.vfx.Vfx.Stop::decode,
                com.groid.cinematics.vfx.Vfx.Stop::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(72, HuntSync.class, (m, b) -> {   // the Hunt: a beast's act, limp, part wounds, theme flags
            b.writeVarInt(m.entity());
            b.writeByte(m.act());
            b.writeByte(m.limp());
            b.writeByteArray(m.parts());
            b.writeVarInt(m.flags());
        }, b -> new HuntSync(b.readVarInt(), b.readByte(), b.readByte(), b.readByteArray(), b.readVarInt()), HuntSync::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(56, DelveHud.class, (m, b) -> {
            b.writeBoolean(m.active());
            b.writeUtf(m.theme());
            b.writeUtf(m.room());
            b.writeUtf(m.mutator());
            for (int x : new int[]{m.floor(), m.floors(), m.fragments(), m.done(), m.quota(), m.fights(), m.foes(), m.boons(), m.curses()}) b.writeVarInt(x);
            b.writeBoolean(m.open());
            b.writeBoolean(m.fighting());
            b.writeUtf(m.setId());
        }, b -> {
            boolean active = b.readBoolean();
            String theme = b.readUtf(), room = b.readUtf(), mut = b.readUtf();
            return new DelveHud(active, theme, room, mut, b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean(), b.readUtf());
        }, DelveHud::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(3, Choose.class, (m, b) -> {
            b.writeVarInt(m.entity());
            b.writeVarInt(m.action());
        }, b -> new Choose(b.readVarInt(), b.readVarInt()), Choose::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void send(ServerPlayer player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    /** A boss's line in the fight itself ({@code voice.<bank>.<line>}), heard by those near. */
    public record Bark(String bank, String line) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.CineSound.bark(bank, line)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Helvar speaks outside a fight (the Sanctum candles, a rogue soul): maybe a laugh first, maybe his face for a moment. */
    public record HelvarSpeak(String line, String laugh, boolean face) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.HelvarClient.speak(line, laugh, face)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** One of Helvar's kept falls at (x, y, z): its soul is drawn into his ledger there. {@code mob}: the entity type's description id. */
    /** One of Helvar's fell at (x, y, z): {@code kind} {@link #KEPT} (his host, his camps, raised echoes), {@link #ROGUE}, {@link #BEARER}. */
    public record LedgerWrite(String mob, double x, double y, double z, int kind) {
        public static final int KEPT = 0, ROGUE = 1, BEARER = 2;

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.KeptFx.death(mob, new Vec3(x, y, z), kind)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A rogue soul is rising at (x, y, z): his seal burns into the ground and the earth shakes. */
    public record RogueRise(double x, double y, double z, float scale) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.KeptFx.rise(new Vec3(x, y, z), scale)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The nearest camp of Helvar's is at (x, z) with its ground turned out to {@code r} blocks ({@code r} 0: none near): the sky goes dark blue toward it. */
    public record CampSky(double x, double z, float r) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.CampSky.set(x, z, r)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Whether the local player's name is written in Helvar's ledger (the Soul Clerk's page shows it). */
    public record EnteredState(boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.ClerkFx.setEntered(on)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Fetching begins or ends in the Overworld: the world darkens (or lifts) and the souls rise. */
    public record Fetching(boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.FetchingFx.set(on)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Helvar's Regard is on or off (the death and loading quotes change with it). */
    public record RegardState(boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.lore.client.LoreQuotes.setRegard(on)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The local player's Obliterator Mark (0 to 7), for the stars above the hunger bar. */
    public record MarkState(int mark) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.legendary.obliterator.hunt.client.MarkHud.set(mark)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Labyrinth's score: 0 the hunters roam, 1 one is searching or near, 2 one is locked on (memory/client/DreadMusic). */
    public record DreadState(int level) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.DreadMusic.set(level)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Eye over the local player: {@code state} 0 closed (or they are not in the Overworld), 1 open and they are under cover, 2 open and it sees them. */
    public record EyeState(int state) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.EyeFx.set(state)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Ledger at dawn: faint script drifts over the clouds for a minute, with a tally of {@code kept} marks. */
    public record DawnLedger(int kept) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.LedgerDawnFx.start(kept)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A wordless dream on waking: a page of the ledger with {@code name} half written. */
    public record LedgerDream(String name) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.DreamFx.start(name)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The King stirs: the Nether shakes and ash falls for {@code ticks}. */
    /** The Divine Chariot does a move in his fight: the client poses him with our clip {@code clip} over {@code ticks} ticks (AzazelCineModel). */
    public record FightMove(int entity, String clip, int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.azazel.client.FightMoves.start(entity, clip, ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A titan fell to its knees for {@code ticks} (0: it is up again). */
    public record TitanDown(int entity, int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.core.titan.client.TitanClient.down(entity, ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A titan's foot (or stomp) came down here: the ground shakes. */
    public record TitanStomp(double x, double y, double z, float strength) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.CineFx.shake(new Vec3(x, y, z), 28F, strength, 10 + Math.round(strength * 10))));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A titan's breath as a bolt up out of the ground or down out of the sky at a spot, drawn with its own beam ({@code core.titan.client.TitanBolts}). */
    public record TitanBolt(int kind, int by, double x, double y, double z, int delay, float width, float height, boolean down) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    com.groid.cinematics.core.titan.client.TitanBolts.add(kind, by, x, y, z, delay, width, height, down)));
            ctx.get().setPacketHandled(true);
        }

        /** To everyone within 256 blocks of it. */
        public static void send(net.minecraft.server.level.ServerLevel level, TitanBolt bolt) {
            for (net.minecraft.server.level.ServerPlayer p : level.players())
                if (p.distanceToSqr(bolt.x, bolt.y, bolt.z) < 256 * 256) CineNetwork.send(p, bolt);
        }
    }

    public record KingStir(int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.KingStirFx.start(ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A Pale Rider is sent for the local player, or tolls near them: the ground shakes and the world goes dark with ash and soul-light for a while. {@code strength} 1 is the full omen. */
    /** The Hunt: one beast's state for its client (act, limp, each part's wound state, its theme's flags). */
    public record HuntSync(int entity, int act, int limp, byte[] parts, int flags) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.added.beast.Hunt.received(entity, act, limp, parts, flags)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record PaleOmen(float strength) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.PaleOmenFx.start(strength)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Wisp counts down and the player's client takes the picture (camera in front, HUD hidden, screenshot, back). */
    public record WispPhoto() {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.wisp.client.WispPhotoFx.start()));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the player clicked a Wisp (found by the client's own ray, since a Wisp is never the crosshair's target). */
    public record WispClick(int entity) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender != null && sender.level().getEntity(entity) instanceof com.groid.cinematics.wisp.Wisp w && w.distanceToSqr(sender) < 8 * 8) w.click(sender);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: a power key was pressed ({@code slot} 0 the set's first move, 1 its second; armor/power/Powers). */
    public record PowerKey(int slot) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender != null) com.groid.cinematics.gear.armor.power.Powers.key(sender, slot);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the Harbinger's thrusters lit or cut (the flight itself is the client's own movement). */
    public record PowerJet(boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender != null) com.groid.cinematics.gear.armor.power.Powers.jet(sender, on);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** The server's settings and move damage, for the operator's settings screen ({@code /groid config}). */
    public record ConfigData(java.util.List<com.groid.cinematics.core.config.ConfigSync.Entry> entries, boolean canEdit) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.core.config.client.ConfigClient.data(entries, canEdit)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The settings screen changes one setting (or, for {@code moves.*prefix}, every move under a prefix). */
    public record ConfigSet(String path, String value) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                var r = com.groid.cinematics.core.config.ConfigSync.apply(p, path, value);
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ConfigResult(path, r.ok(), r.message(), r.value(), r.restart()));
                if (r.ok() && (path.startsWith("moves.*") || path.equals("caps.add") || path.equals("caps.remove"))) com.groid.cinematics.core.config.ConfigSync.open(p);   // many lines moved at once: the screen is sent fresh
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** What came of a {@link ConfigSet}. */
    public record ConfigResult(String path, boolean ok, String message, String value, boolean restart) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.core.config.client.ConfigClient.result(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A power's move is ready again in {@code ticks} (the wearer's HUD). */
    public record PowerCd(int slot, int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.gear.armor.power.client.PowerHud.cooldown(slot, ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A player moves as their armor's power does ({@code anim} a player animation, "" to stop the one looping). */
    public record PowerAnim(int entity, String anim) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.gear.armor.power.client.PowerClient.anim(entity, anim)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A power's blow shakes the ground at {@code at}. */
    public record PowerShake(Vec3 at, float radius, float magnitude, int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.CineFx.shake(at, radius, magnitude, ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Something fell near a wearer of Helvar's armor: its soul goes into their own ledger ({@code mob} the entity type's description id). */
    public record PowerHarvest(String mob, double x, double y, double z, int wearer) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.helvar.client.KeptFx.harvest(mob, new Vec3(x, y, z), wearer)));
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * A power's visual: a boss mod's own model ({@code type}, an entity type id: the Roaring Knight's blades and slashes, which only work
     * for a mob of his) drawn as a client-only actor at {@code from}, holding still {@code still} ticks, then flying to {@code to} over
     * {@code move}, gone at {@code life}. What it strikes is the power's business, on the server.
     */
    public record PowerActor(String type, Vec3 from, Vec3 to, float yaw, int still, int move, int life, float scale) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.gear.armor.power.client.PowerActors.add(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A boss weapon's move ({@code weapon} its item id and form, "id#form") is ready again in {@code ticks} (the holder's HUD). */
    /** The boxes (minX, minY, minZ, maxX, maxY, maxZ each) of Azazel's mansion that this player may not enter: the client draws the border around them. Empty clears it. */
    public record SealBoxes(int[] boxes) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.azazel.client.SealVeil.set(boxes)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The receiver's far border: its distance from the origin on the square norm (0: this level has none) and how many blocks before it the cap fades in. The client draws the border and the warp. */
    public record FarBorder(int dist, int ramp) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.farland.client.FarClient.set(dist, ramp)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record WeaponCd(String weapon, int move, int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.gear.weapon.client.WeaponHud.cooldown(weapon, move, ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The players who have soloed the boss the receiver is fighting, fastest first, with each one's best solo time in ms (-1: untimed); shown top left for {@code hold} seconds. */
    public record SoloList(String boss, java.util.List<String> names, java.util.List<java.util.UUID> ids, java.util.List<Long> times, int hold, boolean solo) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.solo.client.SoloHud.set(boss, names, ids, times, hold, solo)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The receiver's part in a boss fight just logged: its time in ms (-1: untimed), their damage share, how many fought, and whether they soloed it. */
    public record FightResult(String boss, long ms, float share, int fighters, boolean solo, long saved) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.solo.client.FightResultHud.show(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A trophy's stats: every player's record against its boss (the first rows of {@code total}), shown for a few seconds. */
    public record BossStats(String boss, int total, java.util.List<com.groid.cinematics.solo.SoloBoard.Stat> rows) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.trophy.client.TrophyStatsHud.show(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * One boss on the projector: its name and tier, kills and abandoned fights, the fastest kill (ms, -1 none), when its record was set and who
     * drew first blood when (epoch ms, -1 never), and its ranked rows, soloists first (the first {@code rows} of {@code total}).
     */
    public record BossBoard(String boss, String name, int tier, int kills, int abandoned, long fastest, long recordAt, java.util.List<String> firstBy,
                            long firstAt, int total, java.util.List<com.groid.cinematics.solo.SoloBoard.Stat> rows) {}

    /**
     * One player in the standings ({@code boss.BossLedger.PlayerSum}): their badges ({@code stars} by tier, first kills, assists) and what
     * they last wore ({@code board.BoardGear.SLOTS} order; empty when never seen).
     */
    public record Standing(String name, UUID id, int rank, int score, int records, int kills, int solos, int firsts, int assists, int bosses,
                           int[] stars, java.util.List<net.minecraft.world.item.ItemStack> gear) {}

    /** The projector: the standings (rank 1 is shown in its screen), every boss of tiers 1 to 5, and the newest records ({@code board.BoardFeed}). */
    public record BoardData(java.util.List<Standing> standings, java.util.List<BossBoard> bosses, java.util.List<com.groid.cinematics.board.BoardFeed.Event> feed) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.board.client.BoardClient.set(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A rivalry toast ({@code board.Rivalry}): on record pace, behind it, a record lost; or {@code FLASH}, the projectors' screens flashing gold. */
    public record BoardNote(int kind, String title, String line, String boss) {
        /** {@code KILL}: a boss killed, told to everyone; its toast takes the boss's tier colour. */
        public static final int PACE = 0, BEHIND = 1, FELL = 2, FLASH = 3, KILL = 4;

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.board.client.BoardClient.note(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** How many players are viewing this one now (battle view): the eye in the corner. */
    public record Watchers(int count) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.view.client.WatchedEye.set(count)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** One card of a Delve pick: a piece of gear, a relic or a boon. {@code tier} 0 common to 4 legendary (the colour and the sound), {@code text} what it does (a relic's or boon's; gear shows its own tooltip). */
    public record PickCard(String kind, net.minecraft.world.item.ItemStack icon, String name, int color, int tier, String label, String text, java.util.List<String> tags, String note) {}

    /** What a delve's HUD shows, top left: the room set, the floor, Fragments, how many fight rooms are cleared against the quota that opens the way, where the player is and what it holds. {@code active} false takes it down. */
    public record DelveHud(boolean active, String theme, String room, String mutator, int floor, int floors, int fragments, int done, int quota, int fights, int foes, int boons, int curses, boolean open, boolean fighting, String setId) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ui.DelveHud.set(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the Build key was pressed. */
    public record DelveBuildKey() {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                var d = sender == null ? null : com.groid.cinematics.memory.delve.Delve.of(sender);
                if (d != null) d.buildScreen(sender);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * Server to client: a delve floor's map, for the HUD. Only the rooms the player has been in are listed (rooms not yet entered never leave the server); {@code x0..z1}
     * is the whole floor's extent so the map keeps its scale. A door is {@code x, z, known} triples: known when the room behind it has been entered too. Empty takes the map down.
     */
    public record DelveMap(int x0, int z0, int x1, int z1, List<MapRoom> rooms) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ui.DelveHud.map(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** One visited room: its block box (x0, z0 to x1, z1 inclusive), whether it is cleared, whether it is a boss room, its doorways as {@code x, z, known} triples. */
    public record MapRoom(int x0, int z0, int x1, int z1, boolean cleared, boolean boss, List<Integer> doors) {}

    /** Server to client: a delve's clock, for the HUD. */
    public record DelveClock(int secondsLeft) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ui.DelveHud.clock(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server to client: the Build screen ({@code page} 0) or the run summary (1), as JSON. */
    public record OpenDelveBook(int page, String json) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ui.DelveBookScreen.open(page, json)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A Delve pick opens on the player's screen: three cards to take one of, a reroll ({@code reroll} Fragments, 0 none), a skip worth {@code skip} Fragments (-1 none). No cards: closes it. */
    public record OpenPick(int id, String title, int wallet, int reroll, int skip, java.util.List<PickCard> cards) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ui.PickScreen.open(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server to client: the Remembrance screen's view (docs/delve/ROGUELIKE.md §10), as JSON: echoes, unlocks with state, codex, history. */
    public record OpenRemembrance(String json) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ui.RemembranceScreen.open(json)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: buy a Remembrance unlock (only inside a delve; the server checks the price). */
    public record RemembranceBuy(String id) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                var d = sender == null ? null : com.groid.cinematics.memory.delve.Delve.of(sender);
                if (d != null) d.buy(sender, id);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the card taken ({@code index} 0..), -1 the skip, -2 the reroll. */
    public record PickChoice(int id, int index) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender == null) return;
                if (id >= com.groid.cinematics.memory.SmithShop.ID_BASE) com.groid.cinematics.memory.SmithShop.choose(sender, id, index);   // the Memory Hall smith
                else com.groid.cinematics.memory.delve.Delve.choose(sender, id, index);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the answer to the True Azazel's offer ({@code action} 0 bow, 1 refuse). */
    public record Choose(int entity, int action) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender != null) com.groid.cinematics.compat.azazel.AzazelTrueDirector.choose(sender, entity, action);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Battle view begins or ends for this viewer: the entity they are looking through and its name. */
    public record ViewState(boolean on, int entity, String name) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.view.client.ViewClient.state(on, entity, name)));
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * What the viewed player's own HUD shows that other clients never have: the hotbar (nine slots), offhand, selected slot, game mode (-1 for a mob),
     * food and saturation (-1 food for a mob), experience, attack charge, armor and absorption (neither is synced to other clients) and effects.
     * Health and air are on the entity already.
     */
    public record ViewHud(java.util.List<ItemStack> hotbar, ItemStack offhand, int selected, int mode, int food, float saturation, int xpLevel,
                          float xpProgress, float attack, int armor, float absorption, java.util.List<net.minecraft.world.effect.MobEffectInstance> effects) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.view.client.ViewClient.hud(this)));
            ctx.get().setPacketHandled(true);
        }
    }
}
