package com.spearmace.setting;

import com.google.gson.*;
import net.minecraft.util.math.MathHelper;

public class NumberSetting extends Setting<Double> {
    public final double min, max, step;
    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name, def); this.min = min; this.max = max; this.step = step;
    }
    public int asInt() { return (int) Math.round(value); }
    public float asFloat() { return value.floatValue(); }
    @Override public void set(Double v) {
        double snapped = Math.round(v / step) * step;
        value = MathHelper.clamp(snapped, min, max);
    }
    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) { set(e.getAsDouble()); }
}
