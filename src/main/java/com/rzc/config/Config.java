package com.rzc.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.rzc.RandomizedZeroCycle;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Mod settings. The field names are the keys in config/randomized-zero-cycle.json. */
public class Config {
    /** The dragon normally gives up on nodes over 150 blocks away, so nothing further out is allowed. */
    public static final double MAX_DISTANCE = 150.0;
    public static final int MAX_HEIGHT = 255;
    public static final int MAX_Y_OFFSET = 128;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("randomized-zero-cycle.json");

    private static Config instance = new Config();

    public Mode mode = Mode.ExpandedZeroCycle;
    public double randomRingMin = 24.0;
    public double randomRingMax = 96.0;
    public double chooseX = 0.0;
    public double chooseZ = 0.0;
    public int spawnHeight = 128;
    public int yOffset = 0;
    public boolean spawnMsg = true;
    public boolean deathMsg = true;
    public boolean nodeMarker = true;
    public String nodeMarkerColor = MarkerColor.DEFAULT;
    public Tower[] towers = Tower.defaults();

    public static Config get() {
        return instance;
    }

    /** Reads the config file. If it can't be read, the settings in use stay as they are and this returns false. */
    public static boolean load() {
        if (Files.exists(FILE)) {
            try {
                String json = new String(Files.readAllBytes(FILE), StandardCharsets.UTF_8);
                Config loaded = GSON.fromJson(json, Config.class);
                if (loaded == null) {
                    throw new JsonParseException("The file is empty");
                }
                loaded.fixInvalidValues();
                instance = loaded;
            } catch (IOException | JsonParseException e) {
                RandomizedZeroCycle.LOGGER.error("Could not read {}", FILE, e);
                backUpInvalidFile();
                return false;
            }
        }
        // Also writes out any settings the file was missing, so they can be found and edited.
        instance.save();
        return true;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, GSON.toJson(this).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            RandomizedZeroCycle.LOGGER.error("Could not save {}", FILE, e);
        }
    }

    /** The next save overwrites the config file, so keep a copy of what the player wrote. */
    private static void backUpInvalidFile() {
        try {
            Files.copy(FILE, FILE.resolveSibling(FILE.getFileName() + ".invalid"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            RandomizedZeroCycle.LOGGER.error("Could not back up {}", FILE, e);
        }
    }

    private void fixInvalidValues() {
        if (mode == null) {
            mode = Mode.ExpandedZeroCycle;
        }
        randomRingMax = clamp(randomRingMax, 0.0, MAX_DISTANCE);
        randomRingMin = clamp(randomRingMin, 0.0, randomRingMax);
        chooseX = clamp(chooseX, -MAX_DISTANCE, MAX_DISTANCE);
        chooseZ = clamp(chooseZ, -MAX_DISTANCE, MAX_DISTANCE);
        spawnHeight = (int) clamp(spawnHeight, 0, MAX_HEIGHT);
        yOffset = (int) clamp(yOffset, -MAX_Y_OFFSET, MAX_Y_OFFSET);

        String color = MarkerColor.parse(nodeMarkerColor);
        nodeMarkerColor = color != null ? color : MarkerColor.DEFAULT;

        boolean towersValid = towers != null && towers.length > 0;
        for (int i = 0; towersValid && i < towers.length; i++) {
            towersValid = towers[i] != null && towers[i].isValid();
        }
        if (!towersValid) {
            RandomizedZeroCycle.LOGGER.warn("Invalid tower list in {}, using the default towers", FILE);
            backUpInvalidFile();
            towers = Tower.defaults();
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
