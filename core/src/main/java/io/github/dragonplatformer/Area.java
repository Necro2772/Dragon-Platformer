package io.github.dragonplatformer;

import java.util.ArrayList;

public class Area {
    public AreaID currentAreaID;
    public int currentFloor;
    public String[] floorList;

    public Area() {}

    public void loadLevel(AreaID id) {
        currentAreaID = id;
        currentFloor = 0;
        switch (id) {
            case HUB:
                floorList = new String[] {
                    getPath("hub")
                };
                break;
            case CAVE:
                floorList = new String[] {
                    getPath("cave-4"),
                    getPath("cave-3"),
                    getPath("cave-2"),
                    getPath("cave-1")
                };
                break;
            default:
                System.err.println("Cannot recognize current level");
        }
    }

    public String getLevel() {
        return floorList[currentFloor];
    }

    public String nextLevel() {
        if (isLastFloor()) {
            loadLevel(AreaID.HUB);
        } else {
            currentFloor++;
        }
        return getLevel();
    }

    public boolean isLastFloor() {
        return currentFloor == floorList.length - 1;
    }

    private static String getPath(String name) {
        return "tiledmaps/" + name + ".tmx";
    }
}
