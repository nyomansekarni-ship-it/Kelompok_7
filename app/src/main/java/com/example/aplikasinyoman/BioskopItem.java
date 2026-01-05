package com.example.aplikasinyoman;

public class BioskopItem {
    private String name;
    private String address;

    public BioskopItem(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }
}