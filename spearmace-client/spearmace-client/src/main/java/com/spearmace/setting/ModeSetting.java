package com.spearmace.setting;

import com.google.gson.*;
import java.util.Arrays;

public class ModeSetting extends Setting<String> {
    public final String[] modes;
    public ModeSetting(String name, String def, String... modes) { super(name, def); this.modes = modes; }
    public void cycle() {
        int i = Arrays.asList(modes).indexOf(value);
        value = modes[(i + 1) % modes.length];
    }
    public boolean is(String m) { return value.equals(m); }
    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) {
        String s = e.getAsString();
        if (Arrays.asList(modes).contains(s)) value = s;
    }
}
