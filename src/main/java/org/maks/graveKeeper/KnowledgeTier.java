package org.maks.graveKeeper;

public enum KnowledgeTier {
    NONE(0, 0, 0),
    TIER_1(1, 10000, 1),
    TIER_2(2, 25000, 2),
    TIER_3(3, 50000, 3),
    TIER_4(4, 200000, 5);

    private final int tier;
    private final long requiredKills;
    private final int bonusPercent;

    KnowledgeTier(int tier, long requiredKills, int bonusPercent) {
        this.tier = tier;
        this.requiredKills = requiredKills;
        this.bonusPercent = bonusPercent;
    }

    public int getTier() {
        return tier;
    }

    public long getRequiredKills() {
        return requiredKills;
    }

    public int getBonusPercent() {
        return bonusPercent;
    }

    public static KnowledgeTier getTierByKills(long kills) {
        if (kills >= TIER_4.requiredKills) return TIER_4;
        if (kills >= TIER_3.requiredKills) return TIER_3;
        if (kills >= TIER_2.requiredKills) return TIER_2;
        if (kills >= TIER_1.requiredKills) return TIER_1;
        return NONE;
    }
}
