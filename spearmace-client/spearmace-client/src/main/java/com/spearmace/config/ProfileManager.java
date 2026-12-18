package com.spearmace.config;

import com.google.gson.*;
import com.spearmace.module.Module;
import com.spearmace.module.ModuleManager;
import com.spearmace.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** JSON profiles stored in .minecraft/config/spearmace/profiles/<name>.json */
public class ProfileManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("spearmace/profiles");
    private final ModuleManager modules;
    private String current = "default";

    public ProfileManager(ModuleManager modules) {
        this.modules = modules;
        try { Files.createDirectories(dir); } catch (Exception ignored) {}
    }

    public String current() { return current; }

    public List<String> list() {
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(dir)) {
            s.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
             .forEach(n -> out.add(n.substring(0, n.length() - 5)));
        } catch (Exception ignored) {}
        if (!out.contains(current)) out.add(current);
        Collections.sort(out);
        return out;
    }

    public void save(String name) {
        JsonObject root = new JsonObject();
        for (Module m : modules.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.key());
            JsonObject s = new JsonObject();
            for (Setting<?> st : m.settings()) s.add(st.name, st.save());
            o.add("settings", s);
            root.add(m.name, o);
        }
        try { Files.writeString(dir.resolve(name + ".json"), GSON.toJson(root)); current = name; }
        catch (Exception ex) { ex.printStackTrace(); }
    }

    public void load(String name) {
        Path p = dir.resolve(name + ".json");
        current = name;
        if (!Files.exists(p)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Module m : modules.all()) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("key")) m.setKey(o.get("key").getAsInt());
                if (o.has("settings")) {
                    JsonObject s = o.getAsJsonObject("settings");
                    for (Setting<?> st : m.settings())
                        if (s.has(st.name)) try { st.load(s.get(st.name)); } catch (Exception ignored) {}
                }
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
