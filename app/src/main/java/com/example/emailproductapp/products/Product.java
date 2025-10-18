package com.example.emailproductapp.products;

import java.io.Serializable;

public class Product implements Serializable {
    private long id;
    private String name;
    private String description;
    private String seller;
    private double price;
    private String image;

    public Product(long id, String name, String description, String seller, double price, String image) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.seller = seller;
        this.price = price;
        this.image = image;
    }

    public Product() {
    }

    // --- Getters ---
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSeller() {
        return seller;
    }

    public double getPrice() {
        return price;
    }

    public String getImage() {
        return image;
    }

    // --- Setters ---
    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSeller(String seller) {
        this.seller = seller;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
