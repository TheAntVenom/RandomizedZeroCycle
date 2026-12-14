package com.rzc.config;

/** How the dragon's first node is picked. Constant names are what players type and what the config file stores. */
public enum Mode {
    Vanilla("The game's own pick: 7/8 or 1/8 node"),
    FullyRandom("Random spot in a ring"),
    ExpandedZeroCycle("7/8 and 1/8 nodes for all 10 towers"),
    TwelveVanillaNodes("One of the 12 outer flight nodes (silly and dumb)"),
    ChooseXZ("Always the X/Z you pick");

    public final String description;

    Mode(String description) {
        this.description = description;
    }

    /** This mode's own options as currently configured, or an empty string if it has none. */
    public String details(Config config) {
        switch (this) {
            case FullyRandom:
                return number(config.randomRingMin) + " to " + number(config.randomRingMax) + " blocks out";
            case ChooseXZ:
                return number(config.chooseX) + "x, " + number(config.chooseZ) + "z";
            default:
                return "";
        }
    }

    /** Formats without a pointless ".0". */
    public static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
