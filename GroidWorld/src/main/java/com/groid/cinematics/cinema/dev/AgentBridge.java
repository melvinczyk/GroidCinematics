package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.commands.CommandSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Dev tool (-Pautoshot=agent, or -Pagent after any mode): a line protocol on 127.0.0.1 (port -Pagentport, default 25599) so an agent drives one
 * running client instead of relaunching it for every change. One request line, then reply lines, then a line holding only ".". Replies are JSON
 * where they carry data. tools/agent.py is the client; the commands are in {@link #HELP} and docs/AGENT_TESTING.md.
 */
final class AgentBridge {
    static final int PORT = Integer.getInteger("groidcine.agentport", 25599);
    private static final String HELP = String.join("\n",
            "ping                      alive? (tick, idle, world)",
            "cmd <command>             run a command as the player (op 4), on the server thread; replies with its chat output",
            "mode <name>               queue an autoshot mode's plan (its PASS/FAIL lines go to the log: agent.py log)",
            "modes                     the mode names",
            "idle                      true when no plan steps are queued",
            "waitidle [seconds]        block until the queue is empty (default 600)",
            "wait <ticks>              block for that many client ticks",
            "waitscene <key> [seconds] block until scene <key> has started and ended",
            "state                     player, dimension, screen, running scene, queue",
            "ents [radius] [match]     entities near the player: type, id, pos, hp, target, running AI goals",
            "ent <id>                  one entity in full (attributes, effects, tags, NBT size)",
            "view first|back|front     the camera: first person, third person behind (to see the player's own auras), or in front",
            "shot <name> [gui]         a screenshot to run/screenshots/<name>.png (gui: with HUD)",
            "reload                    reload resource packs (textures, models, lang, sounds)",
            "datareload                /reload (datapacks, loot, recipes, tags)",
            "use                       right-click with the main-hand item (an orb, a food), as the player would",
            "click <x> <y>              left-click the open screen at GUI-scaled x y",
            "useblock                  right-click the block in the crosshair (opens its screen)",
            "slot <n> [shift]          click slot n of the open menu (shift: shift-click); slots: list them; button <n>: press menu button n",
            "quit                      close the client");

    private static boolean started;

    private AgentBridge() {}

    static synchronized void start() {
        if (started) return;
        started = true;
        Thread t = new Thread(AgentBridge::serve, "groid-agent-bridge");
        t.setDaemon(true);
        t.start();
    }

    private static void serve() {
        try (ServerSocket ss = new ServerSocket(PORT, 4, InetAddress.getByName("127.0.0.1"))) {
            GroidCinematics.LOG.info("[agent] bridge listening on 127.0.0.1:{}", PORT);
            while (true) {
                try (Socket s = ss.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter out = new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = in.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;
                        String reply;
                        try {
                            reply = handle(line);
                        } catch (Exception e) {
                            reply = "error: " + e;
                            GroidCinematics.LOG.warn("[agent] {} failed", line, e);
                        }
                        out.println(reply);
                        out.println(".");
                    }
                } catch (Exception e) {
                    GroidCinematics.LOG.warn("[agent] connection: {}", e.toString());
                }
            }
        } catch (Exception e) {
            GroidCinematics.LOG.error("[agent] bridge could not open port {}: {}", PORT, e.toString());
        }
    }

    private static String handle(String line) throws Exception {
        String[] w = line.split("\\s+", 2);
        String op = w[0].toLowerCase(Locale.ROOT), arg = w.length > 1 ? w[1].trim() : "";
        Minecraft mc = Minecraft.getInstance();
        switch (op) {
            case "help": return HELP;
            case "ping": return onClient(() -> obj("tick", AutoShot.now(), "idle", AutoShot.idle(), "world", mc.level != null, "mode", AutoShot.mode()));
            case "modes": return String.join(" ", new java.util.TreeSet<>(modeNames()));
            case "cmd": return command(arg);
            case "mode": return onClient(() -> AutoShot.runMode(arg) ? "queued " + arg : "error: no such mode " + arg);
            case "idle": return String.valueOf(onClient(AutoShot::idle));
            case "waitidle": return waitFor(() -> AutoShot.idle(), arg.isEmpty() ? 600 : Double.parseDouble(arg));
            case "wait": {
                int until = onClient(AutoShot::now) + Integer.parseInt(arg);
                return waitFor(() -> AutoShot.now() >= until, 3600);
            }
            case "waitscene": {
                String[] a = arg.split("\\s+");
                double secs = a.length > 1 ? Double.parseDouble(a[1]) : 300;
                long end = System.currentTimeMillis() + (long) (secs * 1000);
                String r = waitFor(() -> ClientScenes.running(a[0]), secs);
                if (!r.equals("ok")) return "error: scene " + a[0] + " never started";
                return waitFor(() -> !ClientScenes.running(a[0]), Math.max(1, (end - System.currentTimeMillis()) / 1000.0));
            }
            case "state": return onClient(() -> state(mc));
            case "ents": {
                String[] a = arg.isEmpty() ? new String[0] : arg.split("\\s+", 2);
                double r = a.length > 0 ? Double.parseDouble(a[0]) : 32;
                String match = a.length > 1 ? a[1].toLowerCase(Locale.ROOT) : "";
                return onServer(p -> ents(p, r, match));
            }
            case "ent": return onServer(p -> ent(p, Integer.parseInt(arg)));
            case "view": return onClient(() -> {
                var t = arg.startsWith("back") ? net.minecraft.client.CameraType.THIRD_PERSON_BACK : arg.startsWith("front") ? net.minecraft.client.CameraType.THIRD_PERSON_FRONT : net.minecraft.client.CameraType.FIRST_PERSON;
                mc.options.setCameraType(t);
                return t.name();
            });
            case "shot": return shot(mc, arg);
            case "close": return onClient(() -> { mc.setScreen(null); return "closed"; });
            case "use": return onClient(() -> {                                   // a right-click with the main-hand item, as the player would (sent to the server)
                if (mc.player == null || mc.gameMode == null) return "error: no player";
                String held = mc.player.getMainHandItem().toString();
                return "used " + held + ": " + mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            });
            case "useblock": return onClient(() -> {   // a right-click on the block in the crosshair (opens a table's screen)
                if (mc.player == null || mc.gameMode == null || !(mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit)
                        || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return "error: no block in the crosshair";
                return "used " + hit.getBlockPos().toShortString() + ": " + mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            });
            case "slot": return onClient(() -> {   // a click on slot n of the open menu (shift: a shift-click), as the player's mouse would
                if (mc.player == null || mc.gameMode == null || mc.screen == null) return "error: no screen";
                String[] a = arg.trim().split("\\s+");
                var menu = mc.player.containerMenu;
                int n = Integer.parseInt(a[0]);
                boolean shift = a.length > 1 && a[1].startsWith("shift");
                mc.gameMode.handleInventoryMouseClick(menu.containerId, n, 0, shift ? net.minecraft.world.inventory.ClickType.QUICK_MOVE : net.minecraft.world.inventory.ClickType.PICKUP, mc.player);
                return "slot " + n + (shift ? " shift" : "") + ": " + menu.getSlot(n).getItem() + ", carried " + menu.getCarried();
            });
            case "button": return onClient(() -> {   // press menu button n of the open menu (a table's craft / cut button)
                if (mc.player == null || mc.gameMode == null) return "error: no player";
                mc.gameMode.handleInventoryButtonClick(mc.player.containerMenu.containerId, Integer.parseInt(arg.trim()));
                return "button " + arg.trim();
            });
            case "slots": return onClient(() -> {   // every slot of the open menu: index, item
                if (mc.player == null) return "error: no player";
                var menu = mc.player.containerMenu;
                StringBuilder b = new StringBuilder(menu.getClass().getSimpleName());
                for (int i = 0; i < menu.slots.size(); i++) if (!menu.getSlot(i).getItem().isEmpty() || i < 6) b.append("\n").append(i).append(": ").append(menu.getSlot(i).getItem());
                return b.toString();
            });
            case "click": return onClient(() -> {   // a left click on the open screen at GUI-scaled x y (what a mouse there would send)
                if (mc.screen == null) return "error: no screen";
                String[] xy = arg.trim().split("\s+");
                double x = Double.parseDouble(xy[0]), y = Double.parseDouble(xy[1]);
                boolean took = mc.screen.mouseClicked(x, y, 0);
                mc.screen.mouseReleased(x, y, 0);
                return "clicked " + x + " " + y + (took ? "" : " (not taken)");
            });
            case "power": return onClient(() -> {   // press power key N (0 first .. 3 fourth), as the player would
                com.groid.cinematics.core.net.CineNetwork.CHANNEL.sendToServer(new com.groid.cinematics.core.net.CineNetwork.PowerKey(Integer.parseInt(arg.trim())));
                return "pressed";
            });
            case "respawn": return onClient(() -> {   // a test player killed by what it was testing: back up, the death screen shut
                if (mc.player == null || !mc.player.isDeadOrDying()) return "alive";
                mc.player.respawn();
                mc.setScreen(null);
                return "respawned";
            });   // any open screen (a book, a menu) shut
            case "reload": {
                CompletableFuture<Void> f = onClient(mc::reloadResourcePacks);
                f.get(300, TimeUnit.SECONDS);
                return "ok";
            }
            case "datareload": return command("reload");
            case "quit": {
                mc.execute(mc::stop);
                return "bye";
            }
            default: return "error: unknown command " + op + " (help)";
        }
    }

    private static java.util.Set<String> modeNames() {
        try {
            var f = AutoShot.class.getDeclaredField("MODES");
            f.setAccessible(true);
            return ((java.util.Map<String, ?>) f.get(null)).keySet();
        } catch (ReflectiveOperationException e) {
            return java.util.Set.of();
        }
    }

    // ---- threads

    private static <T> T onClient(Callable<T> c) throws Exception {
        return Minecraft.getInstance().submit(() -> {
            try {
                return c.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).get(60, TimeUnit.SECONDS);
    }

    private interface OnPlayer {
        String run(ServerPlayer p) throws Exception;
    }

    private static String onServer(OnPlayer f) throws Exception {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return "error: no world yet";
        var id = mc.player.getUUID();
        return server.submit(() -> {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null) return "error: no server player";
            try {
                return f.run(p);
            } catch (Exception e) {
                return "error: " + e;
            }
        }).get(60, TimeUnit.SECONDS);
    }

    private interface Cond {
        boolean ok();
    }

    private static String waitFor(Cond c, double seconds) throws Exception {
        long end = System.currentTimeMillis() + (long) (seconds * 1000);
        while (System.currentTimeMillis() < end) {
            if (onClient(c::ok)) return "ok";
            Thread.sleep(100);
        }
        return "timeout";
    }

    // ---- commands

    /** Runs a command as the player and returns what it said (success and failure lines). */
    private static String command(String c) throws Exception {
        String text = c.startsWith("/") ? c.substring(1) : c;
        List<String> said = new ArrayList<>();
        CommandSource sink = new CommandSource() {
            @Override public void sendSystemMessage(Component m) { synchronized (said) { said.add(m.getString()); } }
            @Override public boolean acceptsSuccess() { return true; }
            @Override public boolean acceptsFailure() { return true; }
            @Override public boolean shouldInformAdmins() { return false; }
        };
        GroidCinematics.LOG.info("[agent] /{}", text);
        String r = onServer(p -> {
            int n = p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSource(sink), text);
            return "result " + n;
        });
        synchronized (said) {
            return said.isEmpty() ? r : r + "\n" + String.join("\n", said);
        }
    }

    private static String shot(Minecraft mc, String arg) throws Exception {
        String[] a = arg.split("\\s+");
        String name = (a[0].isEmpty() ? "agent_" + System.currentTimeMillis() : a[0]).replaceAll("[^A-Za-z0-9_.-]", "_");
        if (!name.endsWith(".png")) name += ".png";
        boolean gui = a.length > 1 && a[1].equals("gui");
        String file = name;
        CompletableFuture<String> done = new CompletableFuture<>();
        mc.execute(() -> {
            boolean was = mc.options.hideGui;
            mc.options.hideGui = !gui;
            // wait one rendered frame so the HUD change shows, then grab
            mc.tell(() -> {
                Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), m -> {});
                mc.options.hideGui = was;
                done.complete(new java.io.File(mc.gameDirectory, "screenshots/" + file).getAbsolutePath());
            });
        });
        return done.get(30, TimeUnit.SECONDS);
    }

    private static String state(Minecraft mc) {
        if (mc.player == null) return obj("world", false, "screen", mc.screen == null ? null : mc.screen.getClass().getSimpleName());
        var p = mc.player;
        SceneCtx c = ClientScenes.ctx();
        return obj("mode", AutoShot.mode(), "tick", AutoShot.now(), "idle", AutoShot.idle(),
                "dim", p.level().dimension().location().toString(),
                "pos", vec(p.getX(), p.getY(), p.getZ()), "yaw", round(p.getYRot()), "pitch", round(p.getXRot()),
                "hp", round(p.getHealth()), "maxHp", round(p.getMaxHealth()), "food", p.getFoodData().getFoodLevel(),
                "gamemode", mc.gameMode == null ? null : mc.gameMode.getPlayerMode().getName(),
                "screen", mc.screen == null ? null : mc.screen.getClass().getSimpleName(),
                "scene", c == null ? null : raw(obj("key", c.key, "t", c.t())),
                "camera", raw(vec(mc.gameRenderer.getMainCamera().getPosition().x, mc.gameRenderer.getMainCamera().getPosition().y,
                        mc.gameRenderer.getMainCamera().getPosition().z)),
                "fps", mc.getFps());
    }

    private static String ents(ServerPlayer p, double r, String match) {
        List<String> rows = new ArrayList<>();
        for (Entity e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(r))) {
            String type = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()));
            if (!match.isEmpty() && !type.contains(match) && !e.getName().getString().toLowerCase(Locale.ROOT).contains(match)) continue;
            rows.add(entity(p, e, false));
            if (rows.size() >= 60) break;
        }
        return "[" + String.join(",\n", rows) + "]";
    }

    private static String ent(ServerPlayer p, int id) {
        Entity e = p.serverLevel().getEntity(id);
        return e == null ? "error: no entity " + id : entity(p, e, true);
    }

    private static String entity(ServerPlayer p, Entity e, boolean full) {
        List<Object> kv = new ArrayList<>(java.util.Arrays.asList(
                "id", e.getId(), "type", String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(e.getType())), "name", e.getName().getString(),
                "pos", raw(vec(e.getX(), e.getY(), e.getZ())), "dist", round(e.distanceTo(p)), "alive", e.isAlive()));
        if (e instanceof LivingEntity l) {
            kv.addAll(java.util.Arrays.asList("hp", round(l.getHealth()), "maxHp", round(l.getMaxHealth())));
            if (l.getLastHurtByMob() != null) kv.addAll(java.util.Arrays.asList("hurtBy", l.getLastHurtByMob().getId()));
        }
        if (e instanceof Mob m) {
            kv.addAll(java.util.Arrays.asList("target", m.getTarget() == null ? null : m.getTarget().getId(), "noAi", m.isNoAi()));
            List<String> goals = new ArrayList<>();
            m.goalSelector.getRunningGoals().forEach(g -> goals.add(g.getGoal().getClass().getSimpleName()));
            m.targetSelector.getRunningGoals().forEach(g -> goals.add("target:" + g.getGoal().getClass().getSimpleName()));
            kv.addAll(java.util.Arrays.asList("goals", raw(strings(goals))));
            var mem = m.getBrain().getActiveNonCoreActivity();
            if (mem.isPresent()) kv.addAll(java.util.Arrays.asList("activity", mem.get().getName()));
        }
        if (full) {
            if (e instanceof LivingEntity l) {
                List<String> attrs = new ArrayList<>();
                for (var a : l.getAttributes().getSyncableAttributes())
                    attrs.add(ForgeRegistries.ATTRIBUTES.getKey(a.getAttribute()) + "=" + round(a.getValue()));
                List<String> fx = new ArrayList<>();
                for (var i : l.getActiveEffects()) fx.add(ForgeRegistries.MOB_EFFECTS.getKey(i.getEffect()) + " " + i.getAmplifier() + " " + i.getDuration());
                kv.addAll(java.util.Arrays.asList("attributes", raw(strings(attrs)), "effects", raw(strings(fx))));
            }
            kv.addAll(java.util.Arrays.asList("tags", raw(strings(new ArrayList<>(e.getTags()))), "motion", raw(vec(e.getDeltaMovement().x, e.getDeltaMovement().y, e.getDeltaMovement().z)),
                    "vehicle", e.getVehicle() == null ? null : e.getVehicle().getId(), "nbt", e.saveWithoutId(new net.minecraft.nbt.CompoundTag()).toString()));
        }
        return obj(kv.toArray());
    }

    // ---- tiny JSON

    private record Raw(String json) {}

    private static Raw raw(String json) {
        return new Raw(json);
    }

    private static double round(double v) {
        return Math.round(v * 100) / 100.0;
    }

    private static String vec(double x, double y, double z) {
        return "[" + round(x) + "," + round(y) + "," + round(z) + "]";
    }

    private static String strings(List<String> l) {
        List<String> q = new ArrayList<>();
        for (String s : l) q.add(quote(s));
        return "[" + String.join(",", q) + "]";
    }

    private static String quote(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                default -> { if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch)); else b.append(ch); }
            }
        }
        return b.append('"').toString();
    }

    private static String obj(Object... kv) {
        StringBuilder b = new StringBuilder("{");
        for (int i = 0; i + 1 < kv.length; i += 2) {
            if (i > 0) b.append(',');
            b.append(quote(String.valueOf(kv[i]))).append(':');
            Object v = kv[i + 1];
            if (v == null) b.append("null");
            else if (v instanceof Raw r) b.append(r.json);
            else if (v instanceof Number || v instanceof Boolean) b.append(v);
            else if (v instanceof String s && (s.startsWith("[") && s.endsWith("]") && kv[i].equals("pos"))) b.append(s);
            else b.append(quote(String.valueOf(v)));
        }
        return b.append('}').toString();
    }
}
