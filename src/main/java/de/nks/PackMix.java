package de.nks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.*;
import net.minecraft.util.Identifier;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Baut aus den Texturen mehrerer Packs das Pack resourcepacks/NKS-Mix. */
public class PackMix {
    private static final String FOLDER = "NKS-Mix";
    private static final String ID = "file/" + FOLDER;
    static final String[] NAMES = {"Himmel", "Schwerter", "Äxte", "Spitzhacken", "Schaufeln", "Speere", "PvP-Items", "Rüstung", "Totem"};

    private static List<String> files(int cat) {
        List<String> out = new ArrayList<>();
        String[] tools = {null, "sword", "axe", "pickaxe", "shovel", "spear"};
        if (cat >= 1 && cat <= 5) {
            for (String m : new String[]{"wooden", "stone", "copper", "iron", "golden", "diamond", "netherite"}) {
                out.add("item/" + m + "_" + tools[cat]);
                if (cat == 5) out.add("item/" + m + "_spear_in_hand");
            }
        } else if (cat == 6) {
            for (String n : ("bow bow_pulling_0 bow_pulling_1 bow_pulling_2 crossbow_standby crossbow_pulling_0 "
                    + "crossbow_pulling_1 crossbow_pulling_2 crossbow_arrow crossbow_firework arrow spectral_arrow "
                    + "tipped_arrow_base tipped_arrow_head mace trident ender_pearl wind_charge golden_apple "
                    + "enchanted_golden_apple golden_carrot cooked_beef potion splash_potion lingering_potion potion_overlay "
                    + "experience_bottle end_crystal glowstone_dust fishing_rod fishing_rod_cast water_bucket lava_bucket "
                    + "flint_and_steel firework_rocket").split(" ")) out.add("item/" + n);
            for (String n : ("obsidian cobweb glowstone respawn_anchor_bottom respawn_anchor_top respawn_anchor_top_off "
                    + "respawn_anchor_side0 respawn_anchor_side1 respawn_anchor_side2 respawn_anchor_side3 respawn_anchor_side4")
                    .split(" ")) out.add("block/" + n);
            out.addAll(List.of("entity/shield_base", "entity/shield_base_nopattern", "entity/trident", "entity/end_crystal/end_crystal"));
        } else if (cat == 7) {
            for (String m : new String[]{"leather", "chainmail", "copper", "iron", "golden", "diamond", "netherite"}) {
                for (String p : new String[]{"helmet", "chestplate", "leggings", "boots"}) out.add("item/" + m + "_" + p);
                String e = m.equals("golden") ? "gold" : m;
                out.add("entity/equipment/humanoid/" + e);
                out.add("entity/equipment/humanoid_leggings/" + e);
            }
            out.add("item/elytra");
            out.add("entity/equipment/wings/elytra");
        } else if (cat == 8) {
            out.add("item/totem_of_undying");
        }
        return out;
    }

    /** Alle Dateien eines Packs, die zu einer Kategorie gehören. */
    private static Map<String, InputSupplier<InputStream>> collect(ResourcePack pack, int cat) {
        Map<String, InputSupplier<InputStream>> out = new HashMap<>();
        ResourceType type = ResourceType.CLIENT_RESOURCES;
        if (cat == 0) {
            pack.findResources(type, "minecraft", "optifine/sky", (id, in) -> out.put(id.getPath(), in));
            return out;
        }
        for (String f : files(cat)) {
            for (String path : new String[]{"textures/" + f + ".png", "textures/" + f + ".png.mcmeta"}) {
                InputSupplier<InputStream> in = pack.open(type, Identifier.of("minecraft", path));
                if (in != null) out.put(path, in);
            }
        }
        return out;
    }

    static List<String> sources(MinecraftClient client, int cat) {
        List<String> ids = new ArrayList<>(List.of(""));
        for (ResourcePackProfile p : client.getResourcePackManager().getProfiles()) {
            if (!p.getId().startsWith("file/") || p.getId().equals(ID)) continue;
            try (ResourcePack pack = p.createResourcePack()) {
                if (!collect(pack, cat).isEmpty()) ids.add(p.getId());
            }
        }
        return ids;
    }

    static String build(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        Path dir = client.getResourcePackDir().resolve(FOLDER);
        try {
            if (Files.exists(dir)) {
                try (Stream<Path> old = Files.walk(dir)) {
                    for (Path p : old.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
                }
            }
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("pack.mcmeta"),
                "{\"pack\":{\"description\":\"Mein NKS-Mix\",\"min_format\":75,\"max_format\":75}}");
            int count = 0;
            for (int cat = 0; cat < NAMES.length; cat++) {
                ResourcePackProfile profile = manager.getProfile(NKS.mix[cat]);
                if (profile == null) continue;
                try (ResourcePack pack = profile.createResourcePack()) {
                    for (var entry : collect(pack, cat).entrySet()) {
                        Path target = dir.resolve("assets/minecraft/" + entry.getKey());
                        Files.createDirectories(target.getParent());
                        try (InputStream in = entry.getValue().get()) {
                            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                        }
                        count++;
                    }
                }
            }
            manager.scanPacks();
            List<String> enabled = new ArrayList<>(manager.getEnabledIds());
            enabled.remove(ID);
            enabled.add(ID); // zuletzt = höchste Priorität
            manager.setEnabledProfiles(enabled);
            List<String> before = new ArrayList<>(client.options.resourcePacks);
            client.options.refreshResourcePacks(manager);
            if (before.equals(client.options.resourcePacks)) client.reloadResources();
            return "§a" + count + " Dateien übernommen";
        } catch (IOException e) {
            e.printStackTrace();
            return "§cFehler beim Erstellen (siehe Log)";
        }
    }
}
