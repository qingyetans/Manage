package com.moonshot.lottery;

public class Award {
    private String name;
    private int winnersCount;

    public Award(String name, int winnersCount) {
        this.name = name;
        this.winnersCount = winnersCount;
    }

    public String getName() {
        return name;
    }

    public int getWinnersCount() {
        return winnersCount;
    }
}