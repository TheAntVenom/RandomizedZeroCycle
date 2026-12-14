package com.rzc.dragon;

/** The game's own 1-in-8 roll, which decides which way the dragon leaves its starting tower. */
public enum Roll {
    SEVEN_EIGHTHS("7/8"),
    ONE_EIGHTH("1/8"),
    /** The mode in use doesn't have 7/8 and 1/8 nodes. */
    NONE("");

    public final String label;

    Roll(String label) {
        this.label = label;
    }
}
