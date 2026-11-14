package com.groid.cinematics.core.config.client;

import com.groid.cinematics.core.config.ConfigSync;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * {@code /groid config}: every setting the mod has and every move's damage, for an operator to change while the game runs. The sections down the left,
 * a search box, the settings of a section down the middle (a switch, or a box for a number, a word or a list, and a reset to its default), what a
 * change came to along the bottom. A change is made the moment it is entered (Enter, leaving the box, another tab, or closing the screen; a damage cap as soon as the
 * typing stops) and saved by the server; one that only takes
 * hold after a restart says so. The "Move damage" section sets how hard each move of each armor and weapon hits, as a percent of the wearer's real hit,
 * and the line at the head of each group sets all of that group's moves at once.
 */
public final class ConfigScreen extends Screen {
    private static final int ROW = 22, TAB_W = 118, PAD = 8;

    private List<ConfigSync.Entry> entries;
    private final Map<String, String> values = new HashMap<>();
    private boolean canEdit;
    private String tab = "";
    private String filter = "";
    private double scroll, tabScroll;
    private String status = "";
    private int statusColor = 0xA0A0A0;
    private boolean restart;
    private EditBox search;
    private final List<Row> rows = new ArrayList<>();
    /** The groups opened by hand in this tab (a tab with many settings starts with its groups folded: {@link #FOLD_OVER}). */
    private final java.util.Set<String> opened = new java.util.HashSet<>();
    private static final int FOLD_OVER = 14;
    private final List<Button> tabButtons = new ArrayList<>();
    private final List<EditBox> boxes = new ArrayList<>();
    private final Map<EditBox, Boolean> focusWas = new HashMap<>();
    /** When a damage cap's box was last typed in: it is sent once typing stops for {@link #LIVE_MS}, without Enter. */
    private final Map<EditBox, Long> typedAt = new HashMap<>();
    private static final long LIVE_MS = 600;
    private int viewTop, viewBottom, viewLeft, viewRight;
    /** The "Add a boss" box and the mobs its text finds (id, name, already capped). */
    private EditBox capBox;
    private final List<String[]> capHits = new ArrayList<>();
    private int capMatches;
    private static final int CAP_LIST_W = 340, CAP_LINE = 12, CAP_LINES = 8;

    /** One line of the list: a header (with a box that sets its whole group, for moves) or a setting. */
    private static final class Row {
        ConfigSync.Entry entry;          // null for a header
        String label, tip, group;        // group: the prefix a header's box sets, or null
        String fold;                     // a header that folds: its group's category
        List<AbstractWidget> widgets = new ArrayList<>();
        AbstractWidget main, reset;
    }

    public ConfigScreen(List<ConfigSync.Entry> entries, boolean canEdit) {
        super(Component.literal("Groid Cinematics settings"));
        this.canEdit = canEdit;
        load(entries);
    }

    private void load(List<ConfigSync.Entry> list) {
        this.entries = list;
        values.clear();
        for (var e : list) values.put(e.path(), e.value());
        if (tab.isEmpty() || tabs().stream().noneMatch(tab::equals)) tab = tabs().isEmpty() ? "" : tabs().get(0);
    }

    /** The server sent everything again (after a change to many moves): the screen keeps where it was. */
    void update(List<ConfigSync.Entry> list, boolean canEdit) {
        this.canEdit = canEdit;
        load(list);
        rebuildWidgets();
    }

    void result(CineNetwork.ConfigResult r) {
        status = (r.ok() ? "" : "Not changed: ") + r.message() + (r.path().startsWith("moves.*") || r.path().equals("caps.add") || r.path().equals("caps.remove") ? "" : " - " + pretty(r.path().substring(r.path().lastIndexOf('.') + 1)));
        statusColor = r.ok() ? 0x7CFC7C : 0xFF6B6B;
        if (r.ok() && r.restart()) restart = true;
        if (!r.path().startsWith("moves.*")) {
            values.put(r.path(), r.value());
            for (Row row : rows) if (row.entry != null && row.entry.path().equals(r.path())) show(row);
        }
    }

    // ------------------------------------------------------------------ what there is

    private static String first(String category) {
        int j = category.indexOf(" > ");
        return j >= 0 ? category.substring(0, j) : category;
    }

    private List<String> tabs() {
        List<String> out = new ArrayList<>();
        for (var e : entries) if (!out.contains(first(e.category()))) out.add(first(e.category()));
        return out;
    }

    private static String section(String s) {
        return s;
    }

    /** A name for people: "huntScanSeconds" and "hunt_scan_seconds" are "Hunt scan seconds". */
    static String pretty(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '_' || c == '.') sb.append(' ');
            else if (Character.isUpperCase(c) && i > 0 && Character.isLowerCase(s.charAt(i - 1))) sb.append(' ').append(Character.toLowerCase(c));
            else sb.append(i == 0 ? Character.toUpperCase(c) : c);
        }
        return sb.toString();
    }

    private boolean matches(ConfigSync.Entry e) {
        if (filter.isEmpty()) return first(e.category()).equals(tab);
        String f = filter.toLowerCase(Locale.ROOT);
        return e.path().toLowerCase(Locale.ROOT).contains(f) || pretty(e.name()).toLowerCase(Locale.ROOT).contains(f) || e.comment().toLowerCase(Locale.ROOT).contains(f);
    }

    // ------------------------------------------------------------------ building

    @Override
    protected void init() {
        flush();
        rows.clear();
        tabButtons.clear();
        boxes.clear();
        focusWas.clear();
        int top = 46, bottom = height - 30;
        viewLeft = TAB_W + PAD * 2;
        viewRight = width - PAD - 6;
        viewTop = top;
        viewBottom = bottom;

        search = new EditBox(font, viewLeft, 8, Math.min(220, viewRight - viewLeft - 70), 18, Component.literal("Search"));
        search.setHint(Component.literal("Search every setting..."));
        search.setValue(filter);
        search.setResponder(v -> {
            filter = v;
            scroll = 0;
            buildRows();
        });
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(width - PAD - 70, height - 26, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reload file"), b -> send("moves.reload", "")).bounds(width - PAD - 70 - 80, height - 26, 76, 20).build());

        int y = 46;
        for (String t : tabs()) {
            Button b = Button.builder(Component.literal(section(t)), x -> {
                tab = t;
                opened.clear();
                filter = "";
                search.setValue("");
                scroll = 0;
                buildRows();
                refreshTabs();
            }).bounds(PAD, y, TAB_W, 18).build();
            tabButtons.add(b);
            addRenderableWidget(b);
            y += 20;
        }
        refreshTabs();
        buildRows();
    }

    private void refreshTabs() {
        List<String> tabs = tabs();
        int y = 46 - (int) tabScroll;
        for (int i = 0; i < tabButtons.size(); i++) {
            Button b = tabButtons.get(i);
            b.setY(y);
            b.visible = y >= viewTop - 2 && y + 18 <= viewBottom + 2;
            b.active = !tabs.get(i).equals(tab) || !filter.isEmpty();
            y += 20;
        }
    }

    private void buildRows() {
        flush();
        for (Row r : rows) for (var w : r.widgets) removeWidget(w);
        rows.clear();
        boxes.clear();
        focusWas.clear();
        typedAt.clear();
        capBox = null;
        capHits.clear();
        String lastGroup = null;
        boolean moves = filter.isEmpty() && tab.equals("Armor & weapons");
        if (moves) {
            rows.add(header("Every move at once", "moves.*"));
            rows.add(header("All armor moves", "moves.*armor."));
            rows.add(header("All weapon moves", "moves.*weapon."));
        }
        if (filter.isEmpty() && tab.equals("Boss fights")) rows.add(capHeader("Add a boss", "search any mob...", "Add", null));
        Map<String, Integer> sizes = new LinkedHashMap<>();
        int shown = 0;
        for (var e : entries) if (matches(e)) {
            sizes.merge(e.category(), 1, Integer::sum);
            shown++;
        }
        boolean folds = filter.isEmpty() && sizes.size() > 1 && shown > FOLD_OVER;       // a short tab, or a search, lists everything
        for (var e : entries) {
            if (!matches(e)) continue;
            String group = e.category();
            boolean folded = folds && !opened.contains(group);
            if (!group.equals(lastGroup)) {
                lastGroup = group;
                String sub = group.contains(" > ") ? group.substring(group.indexOf(" > ") + 3) : group;
                String title = filter.isEmpty() ? sub : first(group) + " / " + sub;
                String bulk = e.type() == ConfigSync.MOVE ? "moves.*" + e.path().substring(6, e.path().lastIndexOf('.') + 1) : null;
                if (e.path().startsWith(ConfigSync.CAPS) && filter.isEmpty()) {
                    String id = e.path().substring(ConfigSync.CAPS.length(), e.path().lastIndexOf('.'));
                    rows.add(capHeader("Caps: " + mobName(id), null, "Remove", id));
                } else rows.add(header(title, filter.isEmpty() && !folded ? bulk : null));
                if (folds) {
                    Row h = rows.get(rows.size() - 1);
                    h.fold = group;
                    h.label = (folded ? "+ " : "- ") + h.label + (folded ? "  (" + sizes.get(group) + ")" : "");
                    if (h.tip == null) h.tip = folded ? "Click to open" : "Click to fold";
                }
            }
            if (folded) continue;
            rows.add(setting(e));
        }
        layout();
    }

    private Row header(String label, String bulkPath) {
        Row r = new Row();
        r.label = label;
        r.group = bulkPath;
        if (bulkPath != null && canEdit) {
            EditBox box = new EditBox(font, 0, 0, 50, 16, Component.literal(label));
            box.setHint(Component.literal("%"));
            box.setMaxLength(9);
            Button go = Button.builder(Component.literal("Set all"), b -> {
                String v = box.getValue().trim();
                if (valid(ConfigSync.MOVE, v, "-1", "1000000")) send(bulkPath, v);
                else warn("Give a percent (or -1 for as written)");
            }).bounds(0, 0, 44, 16).build();
            r.main = box;
            r.reset = go;
            r.widgets.add(box);
            r.widgets.add(go);
            r.tip = "Sets every move " + (bulkPath.equals("moves.*") ? "there is" : "in this group") + " to this percent of the wearer's real hit (-1: as written). Press Set all.";
            addRenderableWidget(box);
            addRenderableWidget(go);
            boxes.add(box);
        }
        return r;
    }

    /** A mob's name as this game shows it (the id if it is not registered). */
    private static String mobName(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        EntityType<?> t = rl == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(rl);
        return t == null || rl == null || !ForgeRegistries.ENTITY_TYPES.containsKey(rl) ? id : t.getDescription().getString();
    }

    /** Looks every living mob in the pack up by part of its name or id: the best {@link #CAP_LINES} are listed under the box. */
    @SuppressWarnings("unchecked")
    private void capSearch(String text) {
        capHits.clear();
        capMatches = 0;
        String q = text.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return;
        java.util.Set<String> capped = new java.util.HashSet<>();
        for (var e : entries) if (e.path().startsWith(ConfigSync.CAPS) && e.path().indexOf('.', ConfigSync.CAPS.length()) > 0)
            capped.add(e.path().substring(ConfigSync.CAPS.length(), e.path().lastIndexOf('.')));
        List<String[]> found = new ArrayList<>();
        for (var en : ForgeRegistries.ENTITY_TYPES.getEntries()) {
            EntityType<?> t = en.getValue();
            if (!DefaultAttributes.hasSupplier((EntityType<? extends LivingEntity>) t)) continue;
            String id = en.getKey().location().toString();
            String name = t.getDescription().getString();
            String idl = id.toLowerCase(Locale.ROOT), nl = name.toLowerCase(Locale.ROOT);
            if (!idl.contains(q) && !nl.contains(q)) continue;
            int rank = nl.startsWith(q) || idl.substring(idl.indexOf(':') + 1).startsWith(q) ? 0 : 1;
            found.add(new String[] {id, name, capped.contains(id) ? "1" : "0", String.valueOf(rank)});
        }
        found.sort(java.util.Comparator.<String[]>comparingInt(a -> Integer.parseInt(a[3])).thenComparing(a -> a[1]).thenComparing(a -> a[0]));
        capMatches = found.size();
        for (int i = 0; i < Math.min(CAP_LINES, found.size()); i++) capHits.add(found.get(i));
    }

    private boolean capListShown() {
        return capBox != null && capBox.visible && capBox.isFocused() && !capBox.getValue().trim().isEmpty();
    }

    private int capListX() {
        return capBox.getX() + capBox.getWidth() + 48 - CAP_LIST_W;
    }

    private int capListY() {
        return capBox.getY() + 19;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (capListShown() && !capHits.isEmpty() && mx >= capListX() && mx < capListX() + CAP_LIST_W && my >= capListY() && my < capListY() + capHits.size() * CAP_LINE) {
            String[] hit = capHits.get((int) ((my - capListY()) / CAP_LINE));
            if (hit[2].equals("0")) capBox.setValue(hit[0]);
            else warn(hit[1] + " is already capped; find it in the list below");
            return true;
        }
        if (mx >= viewLeft && mx < viewRight && my >= viewTop && my < viewBottom) {      // a group's header folds and opens it
            int y = viewTop - (int) scroll;
            for (Row r : rows) {
                int h = r.entry == null ? ROW + 2 : ROW;
                if (r.fold != null && my >= y && my < y + h && mx < (r.main != null ? r.main.getX() : r.reset != null ? r.reset.getX() : viewRight)) {
                    if (!opened.remove(r.fold)) opened.add(r.fold);
                    buildRows();
                    scroll = Math.max(0, Math.min(scroll, Math.max(0, contentHeight - (viewBottom - viewTop))));
                    layout();
                    return true;
                }
                y += h;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void drawCapList(GuiGraphics g, int mx, int my) {
        if (!capListShown()) return;
        int x = capListX(), y = capListY();
        int h = Math.max(1, capHits.size()) * CAP_LINE + (capMatches > capHits.size() ? CAP_LINE : 0) + 4;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(x - 2, y - 2, x + CAP_LIST_W + 2, y + h, 0xF0101018);
        if (capHits.isEmpty()) g.drawString(font, "No mob here matches", x + 2, y + 1, 0xFF6B6B);
        for (int i = 0; i < capHits.size(); i++) {
            String[] hit = capHits.get(i);
            int ly = y + i * CAP_LINE;
            boolean over = mx >= x && mx < x + CAP_LIST_W && my >= ly && my < ly + CAP_LINE;
            if (over) g.fill(x - 1, ly, x + CAP_LIST_W + 1, ly + CAP_LINE, 0x66FFFFFF);
            boolean done = hit[2].equals("1");
            String name = hit[1] + (done ? " (capped)" : "");
            g.drawString(font, font.plainSubstrByWidth(name, CAP_LIST_W - 4), x + 2, ly + 2, done ? 0x808080 : 0xE0E0E0);
            int nw = font.width(name) + 8;
            if (nw < CAP_LIST_W - 40) g.drawString(font, font.plainSubstrByWidth(hit[0], CAP_LIST_W - 4 - nw), x + 2 + nw, ly + 2, 0x707070);
        }
        if (capMatches > capHits.size()) g.drawString(font, (capMatches - capHits.size()) + " more: type more of the name", x + 2, y + capHits.size() * CAP_LINE + 2, 0x909090);
        g.pose().popPose();
    }

    /**
     * The damage caps' two controls: a box and "Add" (the entity id of a boss to cap, e.g. {@code mod:boss_name}), and on each capped boss's header
     * a "Remove" (that boss's caps are deleted; its entry can be added again later).
     */
    private Row capHeader(String label, String hint, String button, String removeId) {
        Row r = new Row();
        r.label = label;
        if (!canEdit) return r;
        if (removeId == null) {
            EditBox box = new EditBox(font, 0, 0, 130, 16, Component.literal(label));
            box.setHint(Component.literal(hint));
            box.setMaxLength(120);
            capBox = box;
            box.setResponder(v -> capSearch(v));
            Button go = Button.builder(Component.literal(button), b -> {
                String v = box.getValue().trim();
                if (v.isEmpty()) warn("Type the boss's entity id first (like mod:boss_name; F3+H in game shows it)");
                else send("caps.add", v);
            }).bounds(0, 0, 44, 16).build();
            r.main = box;
            r.reset = go;
            r.widgets.add(box);
            r.widgets.add(go);
            r.tip = "Caps a boss that is not listed yet. Type part of a mob's name or id and pick it from the list that opens under the box (every mob in the pack is searchable), then press Add. It starts at 1000 per hit and 1000 per second, and shows up below to change. No jar change is needed.";
            addRenderableWidget(box);
            addRenderableWidget(go);
            boxes.add(box);
        } else {
            Button go = Button.builder(Component.literal(button), b -> send("caps.remove", removeId)).bounds(0, 0, 54, 16).build();
            r.reset = go;
            r.widgets.add(go);
            r.tip = "Takes " + removeId + " out of the damage caps (it takes whatever it is dealt). Add it again with its id to bring it back.";
            addRenderableWidget(go);
        }
        return r;
    }

    private Row setting(ConfigSync.Entry e) {
        Row r = new Row();
        r.entry = e;
        r.label = pretty(e.name());
        StringBuilder tip = new StringBuilder(e.comment().isEmpty() ? pretty(e.name()) : e.comment());
        tip.append("\n\nDefault: ").append(e.def().isEmpty() ? "(empty)" : e.def());
        if (!e.min().isEmpty() && e.type() != ConfigSync.MOVE) tip.append("\nAllowed: ").append(e.min()).append(" to ").append(e.max());
        if (e.restart()) tip.append("\n\nTakes hold after a restart.");
        r.tip = tip.toString();
        if (canEdit) {
            if (e.type() == ConfigSync.BOOL) {
                Button b = Button.builder(Component.literal(""), x -> send(e.path(), String.valueOf(!Boolean.parseBoolean(values.get(e.path()))))).bounds(0, 0, 70, 16).build();
                r.main = b;
            } else {
                EditBox box = new EditBox(font, 0, 0, e.type() == ConfigSync.LIST || e.type() == ConfigSync.STRING ? 170 : 90, 16, Component.literal(r.label));
                box.setMaxLength(e.type() == ConfigSync.LIST ? 8000 : 400);
                box.setResponder(v -> {
                    box.setTextColor(valid(e.type(), v.trim(), e.min(), e.max()) ? 0xE0E0E0 : 0xFF6B6B);
                    if (e.path().startsWith(ConfigSync.CAPS) && box.isFocused()) typedAt.put(box, System.currentTimeMillis());
                });
                r.main = box;
                boxes.add(box);
            }
            Button reset = Button.builder(Component.literal("↺"), x -> send(e.path(), e.def())).bounds(0, 0, 18, 16).build();
            r.reset = reset;
            r.widgets.add(r.main);
            r.widgets.add(reset);
            addRenderableWidget(r.main);
            addRenderableWidget(reset);
            show(r);
        }
        return r;
    }

    /** Puts the current value in the row's widget. */
    private void show(Row r) {
        String v = values.getOrDefault(r.entry.path(), r.entry.value());
        if (r.main instanceof Button b) b.setMessage(Component.literal(Boolean.parseBoolean(v) ? "ON" : "OFF").withStyle(Boolean.parseBoolean(v) ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.RED));
        else if (r.main instanceof EditBox box && !box.isFocused()) {
            box.setValue(r.entry.type() == ConfigSync.MOVE && v.equals("-1.0") ? "-1" : v);
            box.setCursorPosition(0);
            box.setHighlightPos(0);
        }
        if (r.reset != null) r.reset.active = !v.equals(r.entry.def()) && !(r.entry.type() == ConfigSync.MOVE && Float.parseFloat(v) == Float.parseFloat(r.entry.def()));
    }

    private void layout() {
        int y = viewTop - (int) scroll;
        int labelW = 150;
        for (Row r : rows) {
            boolean in = y >= viewTop - 1 && y + ROW <= viewBottom + 1;
            int x = viewRight - 6;
            if (r.reset != null) {
                x -= r.reset.getWidth();
                r.reset.setPosition(x, y + 3);
                x -= 4;
            }
            if (r.main != null) {
                x -= r.main.getWidth();
                r.main.setPosition(x, y + 3);
            }
            for (var w : r.widgets) w.visible = in;
            y += r.entry == null ? ROW + 2 : ROW;
        }
        contentHeight = y - (viewTop - (int) scroll);
    }

    private int contentHeight;

    // ------------------------------------------------------------------ sending

    private static boolean valid(int type, String v, String min, String max) {
        try {
            switch (type) {
                case ConfigSync.BOOL -> {
                    return v.equalsIgnoreCase("true") || v.equalsIgnoreCase("false");
                }
                case ConfigSync.INT -> {
                    long n = Long.parseLong(v);
                    return (min.isEmpty() || n >= Double.parseDouble(min)) && (max.isEmpty() || n <= Double.parseDouble(max));
                }
                case ConfigSync.DOUBLE, ConfigSync.MOVE -> {
                    double n = Double.parseDouble(v);
                    return !Double.isNaN(n) && (min.isEmpty() || n >= Double.parseDouble(min)) && (max.isEmpty() || n <= Double.parseDouble(max));
                }
                default -> {
                    return true;
                }
            }
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void warn(String s) {
        status = s;
        statusColor = 0xFFD166;
    }

    void send(String path, String value) {
        if (!canEdit) {
            warn("Only operators can change settings");
            return;
        }
        if (path.equals("moves.reload")) {
            if (net.minecraft.client.Minecraft.getInstance().player != null) net.minecraft.client.Minecraft.getInstance().player.connection.sendCommand("groid moves reload");
            warn("Asked the server to read the moves file again");
            return;
        }
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.ConfigSet(path, value));
    }

    private void commit(Row r) {
        if (!(r.main instanceof EditBox box) || r.entry == null) return;
        String v = box.getValue().trim();
        if (v.equals(values.get(r.entry.path()))) return;
        if (!valid(r.entry.type(), v, r.entry.min(), r.entry.max())) {
            warn("'" + v + "' is not allowed for " + r.label + (r.entry.min().isEmpty() ? "" : " (" + r.entry.min() + " to " + r.entry.max() + ")"));
            return;
        }
        send(r.entry.path(), v);
    }

    /**
     * Sends every box whose text differs from the setting, before the rows are rebuilt or the screen closes (switching tab, searching, Done, Esc):
     * a value typed without Enter is entered, not lost. One that is not allowed is left as it was, quietly.
     */
    private void flush() {
        for (Row r : rows) {
            if (!(r.main instanceof EditBox box) || r.entry == null) continue;
            String v = box.getValue().trim();
            if (!v.equals(values.get(r.entry.path())) && valid(r.entry.type(), v, r.entry.min(), r.entry.max())) send(r.entry.path(), v);
        }
        typedAt.clear();
    }

    /** Dev: a setting entered as if typed in its box. */
    public void enter(String path, String value) {
        send(path, value);
    }

    /** Dev: what the foot of the screen says. */
    public String status() {
        return status;
    }

    /** Dev: the sections. */
    public List<String> sections() {
        return tabs();
    }

    /** Dev: types into the damage caps' "Add a boss" box as if by hand (opens Boss fights first). */
    public void devLookup(String text) {
        open("Boss fights");
        if (capBox == null) return;
        setFocused(capBox);
        capBox.setFocused(true);
        capBox.setValue(text);
    }

    /** Dev: open a section. */
    public void open(String section) {
        tab = section;
        opened.clear();
        filter = "";
        if (search != null) search.setValue("");
        scroll = 0;
        buildRows();
        refreshTabs();
    }

    /** Dev: every group of the open section unfolded. */
    public void unfold() {
        for (var e : entries) opened.add(e.category());
        buildRows();
    }

    public void scrollTo(double pixels) {
        scroll = Math.max(0, pixels);
        layout();
    }

    // ------------------------------------------------------------------ input and drawing

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            for (Row r : rows) if (r.main instanceof EditBox b && b.isFocused()) {
                if (r.entry != null) commit(r);
                else if (r.reset instanceof Button go) go.onPress();
                return true;
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (mx < viewLeft - PAD) {
            tabScroll = Math.max(0, Math.min(tabScroll - delta * 18, Math.max(0, tabButtons.size() * 20 - (viewBottom - viewTop))));
            refreshTabs();
            return true;
        }
        scroll = Math.max(0, Math.min(scroll - delta * 24, Math.max(0, contentHeight - (viewBottom - viewTop))));
        layout();
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        // a box that lost the cursor is entered
        for (Row r : rows) {
            if (!(r.main instanceof EditBox b)) continue;
            boolean was = focusWas.getOrDefault(b, false);
            if (was && !b.isFocused() && r.entry != null) commit(r);
            focusWas.put(b, b.isFocused());
            // a damage cap applies as it is typed, once the typing stops (a half-typed number is not allowed to stand: only a whole, allowed one is sent)
            Long at = typedAt.get(b);
            if (at != null && System.currentTimeMillis() - at >= LIVE_MS && r.entry != null) {
                typedAt.remove(b);
                String v = b.getValue().trim();
                if (!v.equals(values.get(r.entry.path())) && valid(r.entry.type(), v, r.entry.min(), r.entry.max())) send(r.entry.path(), v);
            }
        }
        g.fill(PAD - 2, 42, PAD + TAB_W + 2, viewBottom + 2, 0x66000000);
        g.fill(viewLeft - 4, viewTop - 2, viewRight + 2, viewBottom + 2, 0x66000000);
        g.drawString(font, "Groid settings", PAD, 13, 0xFFFFFF);
        for (String[] t : ConfigSync.TABS) if (t[0].equals(tab) && filter.isEmpty()) g.drawString(font, font.plainSubstrByWidth(t[1], viewRight - viewLeft), viewLeft, 30, 0x909090);
        if (!filter.isEmpty()) g.drawString(font, "Search results from every section", viewLeft, 30, 0x909090);
        // the rows' labels, then the widgets over them
        int y = viewTop - (int) scroll;
        Row hover = null;
        for (Row r : rows) {
            int h = r.entry == null ? ROW + 2 : ROW;
            if (y >= viewTop - 1 && y + ROW <= viewBottom + 1) {
                if (r.entry == null) {
                    g.fill(viewLeft - 2, y + 2, viewRight, y + h - 1, 0x55303050);
                    g.drawString(font, font.plainSubstrByWidth(r.label, r.main != null ? Math.max(20, r.main.getX() - viewLeft - 10) : r.reset != null ? r.reset.getX() - viewLeft - 10 : viewRight - viewLeft - 8), viewLeft + 2, y + 7, 0xFFD166);
                } else {
                    g.drawString(font, font.plainSubstrByWidth(r.label, r.main != null ? r.main.getX() - viewLeft - 8 : viewRight - viewLeft - 8), viewLeft + 2, y + 7, r.entry.restart() ? 0xFFD166 : 0xE0E0E0);
                    if (!canEdit) g.drawString(font, values.getOrDefault(r.entry.path(), ""), viewRight - 120, y + 7, 0xA0A0A0);
                }
                if (mx >= viewLeft && mx < (r.main != null ? r.main.getX() : viewRight) && my >= y && my < y + h) hover = r;
            }
            y += h;
        }
        super.render(g, mx, my, pt);
        drawCapList(g, mx, my);
        // the scroll bar
        int view = viewBottom - viewTop;
        if (contentHeight > view) {
            int barH = Math.max(14, view * view / contentHeight);
            int barY = viewTop + (int) ((view - barH) * (scroll / (contentHeight - view)));
            g.fill(viewRight + 3, viewTop, viewRight + 5, viewBottom, 0x44FFFFFF);
            g.fill(viewRight + 3, barY, viewRight + 5, barY + barH, 0xCCFFFFFF);
        }
        // the foot
        if (restart) g.drawString(font, font.plainSubstrByWidth("Some changes take hold after a restart", width - 190), PAD, height - 38, 0xFFD166);
        if (!status.isEmpty()) g.drawString(font, font.plainSubstrByWidth(status, width - 190), PAD, height - 20, statusColor);
        else if (!canEdit) g.drawString(font, "You can look but not change: operators only", PAD, height - 20, 0xFF6B6B);
        else g.drawString(font, font.plainSubstrByWidth("Enter, clicking away or closing applies a change at once (damage caps as you type); the server saves it", width - 190), PAD, height - 20, 0x808080);
        if (hover != null && hover.tip != null && !capListShown()) g.renderTooltip(font, font.split(Component.literal(hover.tip), 260), mx, my);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        super.onClose();
    }

    /** Closed any way (Done, Esc, another screen): what was typed and not yet entered is sent first. */
    @Override
    public void removed() {
        flush();
        super.removed();
    }
}
