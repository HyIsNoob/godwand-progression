package net.godwand.progression;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/** Fabric has no global loot modifiers: the same rule files become an extra pool on each matching table. */
final class FabricShared {
    private FabricShared() {}

    /**
     * The bundled rule files, read once at startup. A file of the same name in config/godwand_progression/loot_modifiers/
     * replaces one; any other .json file there adds a rule. shortcut: datapacks cannot change chest rules on Fabric,
     * because loot tables are built before data reload listeners run; this config folder stands in for them.
     */
    static final List<CardRule> RULES = load(FabricLoader.getInstance().getConfigDir().resolve("godwand_progression/loot_modifiers"));

    private static List<CardRule> load(Path overrides) {
        Map<String, JsonObject> rules = new LinkedHashMap<>();
        try {
            JsonObject list = read("/data/neoforge/loot_modifiers/global_loot_modifiers.json");
            for (var entry : list.getAsJsonArray("entries")) {
                String path = entry.getAsString().substring(entry.getAsString().indexOf(':') + 1);
                rules.put(path, read("/data/godwand_progression/loot_modifiers/" + path + ".json"));
            }
        } catch (IOException | RuntimeException e) {
            Progression.LOG.error("Could not read the built-in chest card rules", e);
        }
        int custom = 0;
        if (Files.isDirectory(overrides)) try (var files = Files.list(overrides)) {
            for (Path f : files.filter(p -> p.getFileName().toString().endsWith(".json")).sorted().toList()) {
                String name = f.getFileName().toString();
                try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
                    rules.put(name.substring(0, name.length() - 5), JsonParser.parseReader(r).getAsJsonObject());
                    custom++;
                } catch (IOException | RuntimeException e) {
                    Progression.LOG.error("Could not read {}; it is ignored", f, e);
                }
            }
        } catch (IOException e) {
            Progression.LOG.error("Could not list {}", overrides, e);
        }
        List<CardRule> out = new ArrayList<>();
        rules.forEach((name, json) -> CardRule.FIELDS.codec().parse(JsonOps.INSTANCE, json).resultOrPartial(
                error -> Progression.LOG.error("Chest card rule {} is invalid and is skipped: {}", name, error)).ifPresent(out::add));
        Progression.LOG.info("Loaded {} chest card rules ({} files from {})", out.size(), custom, overrides);
        return List.copyOf(out);
    }

    private static JsonObject read(String path) throws IOException {
        try (InputStream in = FabricShared.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("missing " + path);
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) { return JsonParser.parseReader(r).getAsJsonObject(); }
        }
    }

    /** One roll (the pool default) at the rule's chance, one card picked evenly: the same odds as the loot modifier on NeoForge. */
    static LootPool.Builder pool(CardRule rule) {
        LootPool.Builder pool = LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(rule.chance()));
        for (String id : rule.cards()) {
            var card = Progression.CARDS.get(id);
            if (card != null) pool.add(LootItem.lootTableItem(card.get()));
        }
        return pool;
    }

    /** config/godwand_progression.properties; keys missing from an older file are written back with their defaults. */
    static Properties config(Path configDir) {
        Path file = configDir.resolve("godwand_progression.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
            int before = p.size();
            p.putIfAbsent("startingSkills", String.join(",", Skills.DEFAULT_START));
            p.putIfAbsent("scrollCasts", "false");
            if (p.size() != before) try (Writer w = Files.newBufferedWriter(file)) {
                p.store(w, "startingSkills: skills every player has without a card. Skill ids: " + Skills.ALL.stream().map(Skills.Skill::id).toList()
                        + "\nscrollCasts: true lets a player cast a skill they have not learned once per card in their inventory");
            }
        } catch (IOException e) {
            Progression.LOG.error("Could not read {}; using the defaults", file, e);
        }
        return p;
    }

    static List<String> startingSkills(Properties config) {
        String raw = config.getProperty("startingSkills", String.join(",", Skills.DEFAULT_START));
        return Arrays.stream(raw.split(",")).map(String::trim).filter(Skills::isId).toList();
    }

    static boolean scrollCasts(Properties config) { return Boolean.parseBoolean(config.getProperty("scrollCasts", "false").trim()); }

    static void putCard(String id, Item item) { Progression.CARDS.put(id, () -> item); }
}
