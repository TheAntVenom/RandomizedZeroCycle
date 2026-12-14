package com.rzc.config;

/** The two {x, z} nodes ExpandedZeroCycle can pick for one tower. */
public class Tower {
    /** Where the tower stands. Only a label, to make the config file readable. */
    public String tower;
    public double[] sevenEighths;
    public double[] oneEighth;

    public Tower(String tower, double[] sevenEighths, double[] oneEighth) {
        this.tower = tower;
        this.sevenEighths = sevenEighths;
        this.oneEighth = oneEighth;
    }

    boolean isValid() {
        return isNode(sevenEighths) && isNode(oneEighth);
    }

    private static boolean isNode(double[] node) {
        return node != null && node.length == 2
            && Math.abs(node[0]) <= Config.MAX_DISTANCE && Math.abs(node[1]) <= Config.MAX_DISTANCE;
    }

    /**
     * The 1/8 nodes of the back towers (negative x) are further out than those at the front. Reaching a back
     * tower takes longer, which leaves less time to build before the dragon arrives.
     */
    static Tower[] defaults() {
        return new Tower[] {
            tower("33, 24", 28, 20, 16, 12),
            tower("12, 39", 11, 33, 6, 19),
            tower("-13, 39", -11, 33, -7, 23),
            tower("-34, 24", -29, 28, -22, 16),
            tower("-42, -1", -35, 0, -28, 0),
            tower("-34, -25", -28, -20, -22, -16),
            tower("-13, -40", -11, -33, -7, -23),
            tower("12, -40", 11, -33, 6, -19),
            tower("33, -25", 28, -29, 16, -12),
            tower("42, 0", 35, 0, 20, 0)
        };
    }

    private static Tower tower(String name, double x7, double z7, double x1, double z1) {
        return new Tower(name, new double[] {x7, z7}, new double[] {x1, z1});
    }
}
