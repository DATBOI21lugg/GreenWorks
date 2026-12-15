package css490.model;

/** Edit machine costs, upgrade effects, products, production times and sale prices here. */
public enum BuildingType {
    // Machine          Build  Upgrade  Pollution   Product            Seconds per unit  Sale price per unit
    RECYCLER("Recycler", 150,   113,     0.50,       "Recycled metal",  3,                10),
    SMELTER("Ore Smelter",250,  188,     0.50,       "Steel ingots",    5,                20),
    PULPER("Pulper",     170,   128,     0.50,       "Pulp",            4,                12),
    MILL("Paper mill",   300,   225,     0.50,       "Paper",           6,                25),
    SCRUBBER("Air scrubber",240,180,     1.50,       "",                0,                 0);

    public final String label;
    public final int cost;
    public final int upgradeCost;
    // 0.50 means half the emissions. For scrubbers, 1.50 means 50% more cleanup.
    public final double upgradedPollutionMultiplier;
    public final String productName;
    // Each production cycle makes one unit. Zero means this building only cleans air.
    public final int productionSeconds;
    public final int sellPrice;

    BuildingType(String label, int cost, int upgradeCost, double upgradedPollutionMultiplier,
                 String productName, int productionSeconds, int sellPrice) {
        this.label = label;
        this.cost = cost;
        this.upgradeCost = upgradeCost;
        this.upgradedPollutionMultiplier = upgradedPollutionMultiplier;
        this.productName = productName;
        this.productionSeconds = productionSeconds;
        this.sellPrice = sellPrice;
    }
}
