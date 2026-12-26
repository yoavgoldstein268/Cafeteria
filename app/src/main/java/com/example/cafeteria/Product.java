package com.example.cafeteria;

public class Product {
    private String id;
    private String Item;
    private String extra;
    private int minutes;
    private int cost;

    public Product(String Item, String extra, int minutes, int cost) {
        this.Item = Item;
        this.extra = extra;
        this.minutes = minutes;
        this.cost=cost;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getItem() {
        return Item;
    }

    public String getExtra() {
        return extra;
    }

    public int getMinutes() {
        return minutes;
    }
    public int getCost(){return cost;}
}
