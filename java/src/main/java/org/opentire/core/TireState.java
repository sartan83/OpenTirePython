package org.opentire.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Container for the tire operating conditions and the solved forces and moments.
 *
 * <p>Mirrors the Python {@code TireState} dict subclass: the channels FX, FY, FZ, MX, MY, MZ,
 * SA, SR and IA are pre-seeded with 0.0, while additional channels (V, P, RL, RE,
 * SIGMA_ALPHA, SIGMA_KAPPA, ...) can be added at will.</p>
 */
public class TireState {

    private final Map<String, Double> channels = new LinkedHashMap<>();

    public TireState() {
        set("FX", 0.0);
        set("FY", 0.0);
        set("FZ", 0.0);
        set("MX", 0.0);
        set("MY", 0.0);
        set("MZ", 0.0);
        set("SA", 0.0);
        set("SR", 0.0);
        set("IA", 0.0);
    }

    /** Returns the value of a channel, or 0.0 when the channel has not been set. */
    public double get(String channel) {
        return channels.getOrDefault(channel, 0.0);
    }

    public void set(String channel, double value) {
        channels.put(channel, value);
    }

    public boolean has(String channel) {
        return channels.containsKey(channel);
    }

    public Set<String> channels() {
        return channels.keySet();
    }

    public Map<String, Double> asMap() {
        return new LinkedHashMap<>(channels);
    }

    @Override
    public String toString() {
        return channels.toString();
    }
}
