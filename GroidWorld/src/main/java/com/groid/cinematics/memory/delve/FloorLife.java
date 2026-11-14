package com.groid.cinematics.memory.delve;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What a floor holds between its fights (docs/delve/FIGHTS.md, "Between the fights", 2026-11-12): the owner's brief was that walking from room to room gave no
 * reason to look. Laid out once when a floor is built, then run every tick:
 * <ul>
 * <li><b>Breakables</b>: the set's urns, drums and barrels along the walls; hit one and it breaks for a few Fragments. One in twelve is a <b>mimic</b>: it
 * wakes as a foe and pays three times as much. One holds the floor's key when no cracked wall does.</li>
 * <li><b>Traps</b> in passages and halls: a pressure plate is the tell; step on it and darts fly from the walls, or fire bursts from the floor.</li>
 * <li><b>Patrols</b>: packs that walk the floor's halls from room to room, and fight what they meet.</li>
 * <li><b>Cracked walls</b>: a crack in a wall (and dust falling from it) is the tell; strike it open and there is a nook behind with a secret find.</li>
 * <li><b>Challenges</b>: unlit braziers to light in time (right-click each), or a bell that calls a wave down on the one who rings it; either pays a find.</li>
 * <li><b>A locked room</b>: a dead end barred shut, its key hidden on the floor (in a cracked wall's nook or a breakable); behind it a major find.</li>
 * <li><b>The tally</b>: the floor's discoveries (walls, challenges, the locked room), on the HUD as "Found 2/5"; all of them pay a major find.</li>
 * </ul>
 * About one non-fight room in five is left calm: nothing but the room (a breather that makes the rest land).
 */
final class FloorLife {
    /** What the floor's owner (Delve) does for it. */
    interface Host {
        void award(int fragments, Vec3 at);

        void find(BlockPos at, Shrines.Tier tier);

        void dropKey(Vec3 at);

        boolean spendKey(ServerPlayer p);

        @Nullable Mob spawn(BlockPos at, boolean elite, ServerPlayer p);

        int depth();

        /** A fight or the boss is on: no wanderers come then. */
        boolean fighting();
    }

    private final ServerLevel level;
    private final Host host;
    private final Theme theme;
    private final RandomSource r;

    private record Breakable(BlockPos at, boolean mimic, boolean key) {}

    private record Trap(BlockPos at, Direction across, boolean darts) {}

    private static final class Wall {
        final BlockPos face;
        final Direction in;
        final Shrines.Tier tier;
        boolean key, open;

        Wall(BlockPos face, Direction in, Shrines.Tier tier) {
            this.face = face;
            this.in = in;
            this.tier = tier;
        }
    }

    private static final class Challenge {
        final Floor.Chamber room;
        final List<BlockPos> braziers = new ArrayList<>();
        @Nullable BlockPos bell;
        int lit, deadline = -1;
        final List<Mob> called = new ArrayList<>();
        boolean rung, done;

        Challenge(Floor.Chamber room) {
            this.room = room;
        }
    }

    private static final class Patrol {
        final List<Mob> mobs = new ArrayList<>();
        final List<BlockPos> route;
        int leg;

        Patrol(List<BlockPos> route) {
            this.route = route;
        }
    }

    private final Map<BlockPos, Breakable> breakables = new HashMap<>();
    private final List<Trap> traps = new ArrayList<>();
    private final Map<BlockPos, Integer> trapCool = new HashMap<>();
    private final List<Wall> walls = new ArrayList<>();
    private final List<Challenge> challenges = new ArrayList<>();
    private final List<Patrol> patrols = new ArrayList<>();
    private final List<Mob> mimics = new ArrayList<>();
    @Nullable private Floor.Chamber locked;
    @Nullable private BlockPos lockAt;
    private final List<BlockPos> bars = new ArrayList<>();
    private int found, total, age;
    private boolean bonusPaid;
    @Nullable private BlockPos bonusAt;

    FloorLife(ServerLevel level, Host host, Theme theme, RandomSource r) {
        this.level = level;
        this.host = host;
        this.theme = theme;
        this.r = r;
    }

    /** "Found 2/5", or empty when the floor holds nothing to find. */
    String tally() {
        return total == 0 ? "" : "Found " + found + "/" + total;
    }

    // ---- laying out ----

    /** Lays the floor out; {@code patrolCount}: how many packs walk it. */
    void setup(Floor floor, int floorNo, ServerPlayer p) {
        List<Floor.Chamber> quiet = new ArrayList<>();
        for (Floor.Chamber c : floor.rooms) {
            if (c.idx < 2 || c.kind == RoomKind.BOSS || c.kind == RoomKind.GUARDIAN || c.kind == RoomKind.NEMESIS || c.kind == RoomKind.MINIBOSS) continue;
            if (!c.kind.fights && c.kind != RoomKind.TREASURE && c.kind != RoomKind.SHOP && c.kind != RoomKind.SMITH && r.nextInt(8) == 0) {
                c.calm = true;                                                                     // one in eight: a breather (was five; the floor felt empty, 2026-11-13)
                continue;
            }
            breakables(c, c.kind == RoomKind.PASSAGE ? 1 + r.nextInt(2) : 2 + r.nextInt(4));
            if ((c.kind == RoomKind.PASSAGE || c.kind == RoomKind.HALL) && r.nextInt(100) < 40) traps(c, 1 + r.nextInt(2));
            if (!c.kind.fights && c.low.size() >= 80) quiet.add(c);
        }
        cracks(floor, 3 + r.nextInt(3));
        java.util.Collections.shuffle(quiet, new java.util.Random(r.nextLong()));
        for (int i = 0; i < Math.min(2, quiet.size()); i++) challenge(quiet.get(i), i == 0 ? r.nextBoolean() : !challenges.get(0).braziers.isEmpty());
        lock(floor);
        patrols(floor, 2 + 2 * floorNo, floorNo, p);
        lurkers(floor, floorNo, p);
        this.floor = floor;
        this.floorNo = floorNo;
        total = walls.size() + challenges.size() + (locked != null ? 1 : 0);
        bonusAt = floor.rooms.get(1).center;
        int calm = 0;
        for (Floor.Chamber c : floor.rooms) if (c.calm) calm++;
        com.groid.cinematics.GroidCinematics.LOG.info("[delve-life] floor {}: {} breakables, {} traps, {} cracked walls, {} challenges, locked {}, {} patrols, {} calm of {} rooms",
                floorNo + 1, breakables.size(), traps.size(), walls.size(), challenges.size(), locked == null ? "none" : locked.piece == null ? "?" : locked.piece.id(),
                patrols.size(), calm, floor.rooms.size());
    }

    private void breakables(Floor.Chamber c, int n) {
        List<BlockPos> edge = new ArrayList<>();
        for (BlockPos b : c.low) if (nearDoor(c, b) == false && againstWall(b) && level.getBlockState(b).isAir() && level.getBlockState(b.above()).isAir()) edge.add(b);
        for (int i = 0; i < n && !edge.isEmpty(); i++) {
            BlockPos b = edge.remove(r.nextInt(edge.size()));
            level.setBlock(b, urn(), 2);
            breakables.put(b, new Breakable(b, r.nextInt(12) == 0, false));
        }
    }

    private BlockState urn() {
        List<String> pool = switch (theme.id()) {
            case "toxic" -> List.of("alexscaves:waste_drum", "alexscaves:metal_barrel");
            case "magnetic" -> List.of("alexscaves:metal_barrel", "minecraft:decorated_pot");
            case "copper", "dwemer" -> List.of("minecraft:barrel", "minecraft:decorated_pot");
            case "sanctum" -> List.of("minecraft:decorated_pot", "netherexp:stacked_bones");
            default -> List.of("minecraft:decorated_pot");
        };
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(pool.get(r.nextInt(pool.size()))));
        return b == null || b == Blocks.AIR ? Blocks.DECORATED_POT.defaultBlockState() : b.defaultBlockState();
    }

    private void traps(Floor.Chamber c, int n) {
        if (c.low.isEmpty()) return;                                                                 // a room with no open floor (a shaft) holds no plate; it threw and lost the whole floor's life
        for (int i = 0; i < n; i++) {
            BlockPos b = c.low.get(r.nextInt(c.low.size()));
            if (nearDoor(c, b) || !level.getBlockState(b).isAir() || breakables.containsKey(b)) continue;
            level.setBlock(b, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE.defaultBlockState(), 2);       // the tell: a plate in the floor
            traps.add(new Trap(b, r.nextBoolean() ? Direction.EAST : Direction.SOUTH, r.nextBoolean()));
        }
    }

    /** Cracked walls: a wall cell with solid rock three deep behind it, inside no other room, gets a crack; a nook is cut when it is struck open. */
    private void cracks(Floor floor, int n) {
        int tries = 0;
        while (walls.size() < n && tries++ < 400) {
            Floor.Chamber c = floor.rooms.get(2 + r.nextInt(Math.max(1, floor.rooms.size() - 2)));
            if (c.calm || c.low.isEmpty() || c.kind == RoomKind.BOSS) continue;
            BlockPos b = c.low.get(r.nextInt(c.low.size()));
            if (nearDoor(c, b)) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos face = b.relative(d);
                if (!solidRock(face) || !solidRock(face.above()) || !level.getBlockState(b.above()).isAir()) continue;
                boolean ok = true;
                for (int k = 1; k <= 4 && ok; k++)                                                        // the nook (3 deep, 3 wide, 2 high) and a skin of rock round it
                    for (int s = -2; s <= 2 && ok; s++)
                        for (int y = -1; y <= 2 && ok; y++)
                            if (!solidRock(face.relative(d, k).relative(d.getClockWise(), s).above(y))) ok = false;
                if (!ok) continue;
                Shrines.Tier t = r.nextInt(4) == 0 ? Shrines.Tier.RARE : Shrines.Tier.UNCOMMON;
                walls.add(new Wall(face, d, t));
                crack(face);
                crack(face.above());
                break;
            }
        }
    }

    private void crack(BlockPos q) {
        BlockState s = level.getBlockState(q);
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(s.getBlock());
        Block cracked = id == null ? null : ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id.getNamespace(), "cracked_" + id.getPath()));
        if (cracked == null || cracked == Blocks.AIR) cracked = id != null && id.getPath().contains("deepslate") ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.CRACKED_STONE_BRICKS;
        level.setBlock(q, cracked.defaultBlockState(), 2);
    }

    private void challenge(Floor.Chamber c, boolean braziers) {
        Challenge ch = new Challenge(c);
        List<BlockPos> cells = new ArrayList<>(c.low);
        cells.removeIf(b -> nearDoor(c, b) || !level.getBlockState(b).isAir() || breakables.containsKey(b));
        if (cells.size() < 8) return;
        if (braziers) {
            BlockState fire = (theme.id().equals("sanctum") || theme.id().equals("archaion") ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE).defaultBlockState().setValue(CampfireBlock.LIT, false);
            for (int i = 0; i < 4 && !cells.isEmpty(); i++) {
                BlockPos far = cells.get(0);
                for (BlockPos b : cells) {
                    double near = Double.MAX_VALUE;
                    for (BlockPos o : ch.braziers) near = Math.min(near, o.distSqr(b));
                    double nearF = Double.MAX_VALUE;
                    for (BlockPos o : ch.braziers) nearF = Math.min(nearF, o.distSqr(far));
                    if (ch.braziers.isEmpty() ? b.distSqr(c.center) > far.distSqr(c.center) : near > nearF) far = b;
                }
                cells.remove(far);
                level.setBlock(far, fire, 2);
                ch.braziers.add(far);
            }
        } else {
            BlockPos b = c.center;
            if (!level.getBlockState(b).isAir()) b = cells.get(0);
            level.setBlock(b, Blocks.BELL.defaultBlockState(), 2);
            ch.bell = b;
        }
        challenges.add(ch);
    }

    /** A dead end off the way on, barred; its key goes into a cracked wall's nook (or a breakable). */
    private void lock(Floor floor) {
        for (Floor.Chamber c : floor.rooms) {
            if (c.idx < 2 || c.kind.fights || c.kind == RoomKind.TREASURE || c.kind == RoomKind.SHOP || c.kind == RoomKind.SMITH || c.calm || c.low.size() < 30 || c.piece != null && c.piece.id().startsWith("flow_")) continue;
            int links = 0, door = -1;
            for (int d = 0; d < c.at.link.length; d++) if (c.at.link[d] >= 0) {
                links++;
                door = d;
            }
            if (links != 1 || door >= c.openings.size()) continue;
            locked = c;
            for (BlockPos q : c.openings.get(door)) {
                level.setBlock(q, Blocks.IRON_BARS.defaultBlockState(), 2 | 16);
                bars.add(q);
            }
            lockAt = c.openings.get(door).isEmpty() ? c.center : c.openings.get(door).get(0);
            if (!walls.isEmpty()) walls.get(r.nextInt(walls.size())).key = true;
            else if (!breakables.isEmpty()) {
                BlockPos k = breakables.keySet().iterator().next();
                breakables.put(k, new Breakable(k, false, true));
            }
            return;
        }
    }

    /** The halls, passages and quiet rooms were dead (2026-11-13): a few foes stand in each, idle until the player comes near. */
    private final List<Mob> lurk = new ArrayList<>();

    private void lurkers(Floor floor, int floorNo, ServerPlayer p) {
        int made = 0;
        for (Floor.Chamber c : floor.rooms) {
            if (c.idx < 2 || c.calm || c == locked || c.low.size() < 10) continue;
            int n = switch (c.kind) {
                case HALL -> 2 + r.nextInt(3);
                case EXPLORE -> 1 + r.nextInt(3);
                case PASSAGE -> 1 + r.nextInt(2);
                case EVENT, TREASURE -> 1 + r.nextInt(2);
                default -> 0;
            };
            for (int i = 0; i < n; i++) {
                BlockPos at = c.low.get(r.nextInt(c.low.size()));
                if (at.distSqr(c.center) < 4 && c.low.size() > 8) continue;
                Mob m = host.spawn(at, false, p);
                if (m != null) {
                    m.setTarget(null);
                    lurk.add(m);
                    made++;
                }
            }
        }
        com.groid.cinematics.GroidCinematics.LOG.info("[delve-life] floor {}: {} lurkers", floorNo + 1, made);
    }

    /**
     * Wanderers (2026-11-13: "you can go through huge parts of the dungeon without seeing a mob"): every five seconds out of a fight, when fewer than two foes are
     * alive within 28 blocks, a band of two to four comes out of a room 18-44 blocks off, out of the player's sight, and walks toward where the player was heard.
     * Capped by the floor, never in a calm room, the entrance or a fight room.
     */
    private final List<Mob> roam = new ArrayList<>();
    @Nullable private Floor floor;
    private int floorNo, roamQuiet;

    private void wanderers(ServerPlayer p) {
        if (floor == null || host.fighting()) return;
        roam.removeIf(m -> !m.isAlive());
        for (Mob m : roam) if (m.getTarget() == null && m.getNavigation().isDone() && m.distanceToSqr(p) < 60 * 60)
            m.getNavigation().moveTo(p.getX(), p.getY(), p.getZ(), 0.85);                                   // still drifting toward the noise
        if (roam.size() >= 6 + 2 * floorNo) return;
        java.util.function.Predicate<Mob> near = m -> m.isAlive() && m.distanceToSqr(p) < 28 * 28;
        int close = (int) roam.stream().filter(near).count() + (int) lurk.stream().filter(near).count();
        for (Patrol pt : patrols) close += (int) pt.mobs.stream().filter(near).count();
        if (close >= 2) {
            roamQuiet = 0;
            return;
        }
        if (++roamQuiet < 2) return;                                                                    // ten quiet seconds first
        List<Floor.Chamber> from = new ArrayList<>();
        for (Floor.Chamber c : floor.rooms) {
            if (c.idx < 2 || c.calm || c.kind.fights || c == locked || c.low.isEmpty()) continue;
            double d = c.center.distSqr(p.blockPosition());
            if (d < 18 * 18 || d > 44 * 44) continue;
            from.add(c);
        }
        if (from.isEmpty()) return;
        Floor.Chamber c = from.get(r.nextInt(from.size()));
        List<BlockPos> cells = new ArrayList<>(c.low);
        Vec3 eye = p.getEyePosition();
        cells.removeIf(b -> level.clip(new net.minecraft.world.level.ClipContext(eye, Vec3.atCenterOf(b).add(0, 0.5, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() == net.minecraft.world.phys.HitResult.Type.MISS);   // only where the player cannot see them come
        if (cells.isEmpty()) return;
        roamQuiet = 0;
        for (int i = 0, n = 2 + r.nextInt(2) + (floorNo >= 2 ? 1 : 0); i < n; i++) {
            Mob m = host.spawn(cells.get(r.nextInt(cells.size())), false, p);
            if (m == null) continue;
            m.setTarget(null);
            m.getNavigation().moveTo(p.getX(), p.getY(), p.getZ(), 0.85);
            roam.add(m);
        }
    }

    private void patrols(Floor floor, int n, int floorNo, ServerPlayer p) {
        List<BlockPos> halls = new ArrayList<>();
        for (Floor.Chamber c : floor.rooms) if (c.idx >= 2 && !c.kind.fights && !c.calm && c != locked && !c.low.isEmpty()) halls.add(c.center);
        if (halls.size() < 3) return;
        for (int i = 0; i < n; i++) {
            List<BlockPos> route = new ArrayList<>();
            int start = r.nextInt(halls.size()), legs = Math.min(5, halls.size());
            for (int k = 0; k < legs; k++) route.add(halls.get((start + k * Math.max(1, halls.size() / legs)) % halls.size()));
            Patrol pt = new Patrol(route);
            for (int k = 0, m = 3 + r.nextInt(3) + Math.min(2, floorNo); k < m; k++) {
                Mob mob = host.spawn(route.get(0), false, p);
                if (mob != null) {
                    mob.setTarget(null);
                    pt.mobs.add(mob);
                }
            }
            if (!pt.mobs.isEmpty()) patrols.add(pt);
        }
    }

    // ---- the player's hands ----

    /** A left-click on a block: a breakable breaks, a crack opens, a bell rings. True when it was one of ours. */
    boolean strike(ServerPlayer p, BlockPos pos) {
        Breakable b = breakables.remove(pos);
        if (b != null) {
            level.levelEvent(2001, pos, Block.getId(level.getBlockState(pos)));
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            Vec3 at = Vec3.atCenterOf(pos);
            if (b.mimic) {
                level.playSound(null, pos, SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1f, 0.6f);
                Mob m = host.spawn(pos, true, p);
                if (m != null) mimics.add(m);
                else host.award(3, at);
            } else {
                level.playSound(null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1f, 0.9f + r.nextFloat() * 0.2f);
                host.award(2 + r.nextInt(3) + host.depth() / 4, at);
            }
            if (b.key) host.dropKey(at);
            return true;
        }
        for (Wall w : walls) if (!w.open && (pos.equals(w.face) || pos.equals(w.face.above()))) {
            open(w);
            return true;
        }
        for (Challenge ch : challenges) if (ch.bell != null && pos.equals(ch.bell) && !ch.rung && !ch.done) {
            ring(ch, p);
            return true;
        }
        return false;
    }

    /** A right-click on a block: a brazier is lit, a lock is opened with a key, a bell rung. True when it was one of ours. */
    boolean use(ServerPlayer p, BlockPos pos) {
        for (Challenge ch : challenges) {
            if (ch.done) continue;
            if (ch.bell != null && pos.equals(ch.bell) && !ch.rung) {
                ring(ch, p);
                return true;
            }
            int i = ch.braziers.indexOf(pos);
            if (i >= 0) {
                BlockState s = level.getBlockState(pos);
                if (s.hasProperty(CampfireBlock.LIT) && !s.getValue(CampfireBlock.LIT)) {
                    level.setBlock(pos, s.setValue(CampfireBlock.LIT, true), 3);
                    level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1f, 1f);
                    ch.lit++;
                    if (ch.deadline < 0) ch.deadline = age + 20 * 30;                                     // thirty seconds from the first
                    if (ch.lit == ch.braziers.size()) {
                        ch.done = true;
                        discovered(ch.room.center, Shrines.Tier.RARE);
                    }
                }
                return true;
            }
        }
        if (locked != null && bars.contains(pos)) {
            if (!host.spendKey(p)) {
                level.playSound(null, pos, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1f, 0.6f);         // locked: the bars rattle
                return true;
            }
            for (BlockPos q : bars) level.setBlock(q, Blocks.AIR.defaultBlockState(), 3);
            level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.7f);
            bars.clear();
            discovered(locked.center, Shrines.Tier.MAJOR);
            locked = null;
            return true;
        }
        return false;
    }

    private void open(Wall w) {
        w.open = true;
        level.levelEvent(2001, w.face, Block.getId(level.getBlockState(w.face)));
        level.playSound(null, w.face, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.2f, 0.7f);
        level.setBlock(w.face, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(w.face.above(), Blocks.AIR.defaultBlockState(), 3);
        BlockPos mid = w.face.relative(w.in, 2);
        for (int k = 1; k <= 3; k++)
            for (int s = -1; s <= 1; s++)
                for (int y = 0; y <= 1; y++) level.setBlock(w.face.relative(w.in, k).relative(w.in.getClockWise(), s).above(y), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(w.face.relative(w.in, 3).relative(w.in.getClockWise(), 1), Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true), 3);
        level.playSound(null, w.face, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.2f, 0.6f);
        if (w.key) host.dropKey(Vec3.atCenterOf(mid));
        discovered(mid, w.tier);
    }

    private void ring(Challenge ch, ServerPlayer p) {
        ch.rung = true;
        level.playSound(null, ch.bell, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2f, 0.6f);
        level.playSound(null, ch.bell, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 1.5f, 1.0f);
        List<BlockPos> cells = new ArrayList<>(ch.room.low);
        cells.removeIf(b -> b.distSqr(p.blockPosition()) < 49);
        for (int i = 0, n = 5 + host.depth() / 3; i < n && !cells.isEmpty(); i++) {
            Mob m = host.spawn(cells.get(r.nextInt(cells.size())), i == 0 && host.depth() >= 4, p);
            if (m != null) {
                m.setTarget(p);
                ch.called.add(m);
            }
        }
    }

    /** One of the floor's discoveries: its find, and the tally; all of them pay the bonus. */
    private void discovered(BlockPos at, Shrines.Tier t) {
        host.find(at, t);
        found++;
        if (found >= total && total > 0 && !bonusPaid && bonusAt != null) {
            bonusPaid = true;
            host.find(bonusAt, Shrines.Tier.MAJOR);
            level.playSound(null, bonusAt, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1f, 1f);
        }
    }

    // ---- the tick ----

    void tick(ServerPlayer p) {
        age++;
        if (age % 40 == 0) for (Wall w : walls) if (!w.open && w.face.distSqr(p.blockPosition()) < 400)          // the tell: dust falls from a crack
            level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, level.getBlockState(w.face)), w.face.getX() + 0.5, w.face.getY() + 1.9, w.face.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0);
        traps(p);
        if (age % 100 == 0) wanderers(p);
        for (Challenge ch : challenges) {
            if (ch.done) continue;
            if (ch.deadline >= 0 && age > ch.deadline) {                                                // too slow: they go out
                for (BlockPos b : ch.braziers) {
                    BlockState s = level.getBlockState(b);
                    if (s.hasProperty(CampfireBlock.LIT)) level.setBlock(b, s.setValue(CampfireBlock.LIT, false), 3);
                }
                level.playSound(null, ch.room.center, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1f, 0.8f);
                ch.lit = 0;
                ch.deadline = -1;
            }
            if (ch.rung && !ch.called.isEmpty() && ch.called.stream().noneMatch(Entity::isAlive)) {
                ch.done = true;
                discovered(ch.room.center, Shrines.Tier.RARE);
            }
        }
        for (var it = mimics.iterator(); it.hasNext(); ) {
            Mob m = it.next();
            if (m.isAlive()) continue;
            it.remove();
            if (m.deathTime > 0) host.award(10 + host.depth(), m.position());
        }
        if (age % 60 == 0) for (Patrol pt : patrols) {
            pt.mobs.removeIf(m -> !m.isAlive());
            if (pt.mobs.isEmpty()) continue;
            Mob lead = pt.mobs.get(0);
            if (lead.getTarget() != null) continue;
            BlockPos to = pt.route.get(pt.leg);
            if (lead.blockPosition().distSqr(to) < 16) pt.leg = (pt.leg + 1) % pt.route.size();
            for (Mob m : pt.mobs) m.getNavigation().moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.9);
        }
    }

    private void traps(ServerPlayer p) {
        trapCool.replaceAll((k, v) -> v - 1);
        for (Trap t : traps) {
            if (!p.blockPosition().equals(t.at) || trapCool.getOrDefault(t.at, 0) > 0) continue;
            trapCool.put(t.at, 60);
            level.playSound(null, t.at, SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, SoundSource.BLOCKS, 1f, 0.6f);
            if (t.darts) {
                for (int side : new int[]{-1, 1}) {
                    Vec3 from = Vec3.atCenterOf(t.at.relative(t.across, side * 4)).add(0, 0.6, 0);
                    Arrow a = new Arrow(level, from.x, from.y, from.z);
                    Vec3 v = Vec3.atCenterOf(t.at).add(0, 0.6, 0).subtract(from);
                    a.shoot(v.x, v.y, v.z, 1.6f, 2f);
                    a.setBaseDamage(2 + host.depth() * 0.25);
                    a.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
                    level.addFreshEntity(a);
                }
                level.playSound(null, t.at, SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 1f, 1.2f);
            } else {
                level.sendParticles(ParticleTypes.FLAME, t.at.getX() + 0.5, t.at.getY() + 0.2, t.at.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0.05);
                level.playSound(null, t.at, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 1f, 0.8f);
                p.setSecondsOnFire(3);
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, true));
            }
        }
    }

    /** Everything it raised goes: foes it called, mimics and patrols (blocks go with the floor). */
    void clear() {
        for (Patrol pt : patrols) for (Mob m : pt.mobs) m.discard();
        for (Mob m : mimics) m.discard();
        for (Mob m : lurk) m.discard();
        lurk.clear();
        for (Mob m : roam) m.discard();
        roam.clear();
        for (Challenge ch : challenges) for (Mob m : ch.called) m.discard();
        patrols.clear();
        mimics.clear();
        challenges.clear();
    }

    // ---- helpers ----

    private static boolean nearDoor(Floor.Chamber c, BlockPos b) {
        for (List<BlockPos> o : c.openings) for (BlockPos q : o) if (q.distSqr(b) < 16) return true;
        return false;
    }

    private boolean againstWall(BlockPos b) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (solidRock(b.relative(d))) return true;
        return false;
    }

    private boolean solidRock(BlockPos q) {
        BlockState s = level.getBlockState(q);
        return s.isSolidRender(level, q) && !s.hasBlockEntity();
    }

}
