package com.example.emailproductapp.products;

import java.io.Serializable;

/**
 * A data model class (also known as a POJO - Plain Old Java Object) that represents a single product.
 * Implements Serializable to allow instances of this class to be passed between Android components,
 * such as activities, via Intents.
 */
public class Product implements Serializable {
    // --- Member Variables ---
    private long id;            // The unique database ID (primary key).
    private String name;        // The name of the product.
    private String description; // A detailed description of the product.
    private String seller;      // The name or contact information of the seller.
    private double price;       // The price of the product.
    private String image;       // A URI or path to an image representing the product.

    /**
     * Full constructor to create a new Product object with all its properties.
     *
     * @param id          The product's unique ID.
     * @param name        The product's name.
     * @param description The product's description.
     * @param seller      The product's seller.
     * @param price       The product's price.
     * @param image       The path or URI for the product's image.
     */
    public Product(long id, String name, String description, String seller, double price, String image) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.seller = seller;
        this.price = price;
        this.image = image;
    }

    /**
     * No-argument constructor.
     * Required for some frameworks (like database ORMs or serialization libraries) to instantiate the object.
     */
    public Product() {
    }

    // --- Getters ---
    // These methods provide read-only access to the private member variables.

    /** @return The unique database ID of the product. */
    public long getId() {
        return id;
    }

    /** @return The name of the product. */
    public String getName() {
        return name;
    }

    /** @return The description of the product. */
    public String getDescription() {
        return description;
    }

    /** @return The seller of the product. */
    public String getSeller() {
        return seller;
    }

    /** @return The price of the product. */
    public double getPrice() {
        return price;
    }

    /** @return The image path or URI for the product. */
    public String getImage() {
        return image;
    }

    // --- Setters ---
    // These methods allow the private member variables to be modified from outside the class.

    /** Sets the unique database ID for the product. */
    public void setId(long id) {
        this.id = id;
    }

    /** Sets the name for the product. */
    public void setName(String name) {
        this.name = name;
    }

    /** Sets the description for the product. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Sets the seller for the product. */
    public void setSeller(String seller) {
        this.seller = seller;
    }

    /** Sets the price for the product. */
    public void setPrice(double price) {
        this.price = price;
    }

    /** Sets the image path or URI for the product. */
    public void setImage(String image) {
        this.image = image;
    }
}
