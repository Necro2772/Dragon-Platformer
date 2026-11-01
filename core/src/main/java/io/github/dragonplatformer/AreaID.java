package io.github.dragonplatformer;

public enum AreaID {
    HUB,
    CAVE;

    public static AreaID getByName(String name) {
        switch (name) {
            case "cave":
                return CAVE;
            case "hub":
            default:
                return HUB;
        }
    }
}
