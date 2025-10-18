package com.example.emailproductapp.data;

import android.content.ContentValues;import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.emailproductapp.products.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the Product class.
 * This class handles all database operations (Create, Read, Update, Delete - CRUD)
 * for the 'products' table, abstracting the database logic from the rest of the app.
 */
public class ProductDao {
    // A helper class to manage database creation and version management.
    private final ProductDbHelper helper;

    /**
     * Constructor for the ProductDao.
     * @param context The application context, used to initialize the database helper.
     */
    public ProductDao(Context context) {
        helper = new ProductDbHelper(context.getApplicationContext());
    }

    /**
     * Inserts a single new product into the database.
     * After insertion, it updates the passed Product object with the new ID from the database.
     * @param p The Product object to insert.
     * @return The row ID of the newly inserted row, or -1 if an error occurred.
     */
    public long insert(Product p) {
        // Get the database in write mode.
        SQLiteDatabase db = helper.getWritableDatabase();
        // Convert the Product object to a ContentValues object for insertion.
        ContentValues values = toValues(p);
        // The database automatically assigns the ID.
        long newId = db.insert(ProductContract.ProductEntry.TABLE_NAME, null, values);
        // Set the ID on the original object for reference.
        p.setId(newId);
        return newId;
    }

    /**
     * Inserts or updates a list of products in a single, efficient database transaction.
     * If a product with the same unique key already exists, it will be replaced.
     * @param products The list of Product objects to upsert.
     */
    public void upsertAll(List<Product> products) {
        SQLiteDatabase db = helper.getWritableDatabase();
        // Use a transaction to perform all operations atomically and for better performance.
        db.beginTransaction();
        try {
            for (Product product : products) {
                db.insertWithOnConflict(
                        ProductContract.ProductEntry.TABLE_NAME,
                        null,
                        toValues(product),
                        SQLiteDatabase.CONFLICT_REPLACE // Strategy to replace on conflict.
                );
            }
            // Mark the transaction as successful.
            db.setTransactionSuccessful();
        } finally {
            // End the transaction. If it wasn't marked successful, changes will be rolled back.
            db.endTransaction();
        }
    }

    /**
     * Retrieves all products from the database.
     * @return A list of all Product objects, ordered by ID in descending order (newest first).
     */
    public List<Product> getAll() {
        SQLiteDatabase db = helper.getReadableDatabase();
        // The try-with-resources statement ensures the Cursor is closed automatically.
        try (Cursor c = db.query(
                ProductContract.ProductEntry.TABLE_NAME,
                null, // null for all columns
                null, // null for no WHERE clause
                null, // null for no WHERE arguments
                null, // null for no grouping
                null, // null for no "having"
                ProductContract.ProductEntry._ID + " DESC" // Order by newest first
        )) {
            List<Product> list = new ArrayList<>();
            // Iterate through the cursor and create a Product object for each row.
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
            return list;
        }
    }

    /**
     * Retrieves a single product from the database by its unique ID.
     * @param id The ID of the product to retrieve.
     * @return The found Product object, or null if no product with that ID exists.
     */
    public Product getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ProductContract.ProductEntry.TABLE_NAME,
                null,
                ProductContract.ProductEntry._ID + " = ?", // WHERE clause
                new String[] {String.valueOf(id)}, // Arguments for the WHERE clause
                null,
                null,
                null))
        {
            // If the cursor successfully moved to the first (and only) row, parse it.
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        }
        // Return null if the product was not found.
        return null;
    }

    /**
     * Deletes a single product from the database by its unique ID.
     * @param id The ID of the product to delete.
     * @return The number of rows deleted (should be 1 if successful, 0 otherwise).
     */
    public int deleteById(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(
                ProductContract.ProductEntry.TABLE_NAME,
                ProductContract.ProductEntry._ID + " = ?",
                new String[] {String.valueOf(id)}
        );
    }

    /**
     * Deletes all products from the table.
     * @return The number of rows deleted.
     */
    public int deleteAll(){
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(
                ProductContract.ProductEntry.TABLE_NAME,
                null, // null WHERE clause deletes all rows
                null
        );
    }

    /**
     * Counts the total number of products in the database.
     * @return The total count of rows in the products table.
     */
    public int count() {
        SQLiteDatabase db = helper.getReadableDatabase();
        // Use a raw query for a simple count operation.
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + ProductContract.ProductEntry.TABLE_NAME, null)) {
            // If the cursor can move to the first row, return the integer in the first column.
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }


    // --- Mapper Functions ---

    /**
     * Maps a Product object to a ContentValues object for database insertion.
     * This is a helper function to convert a Java object to a database-friendly format.
     * @param p The Product object to convert.
     * @return A ContentValues object containing the product's data.
     */
    private static ContentValues toValues(Product p) {
        ContentValues values = new ContentValues();
        // The ID is not included here as it is handled by the database (autoincrement).
        values.put(ProductContract.ProductEntry.COLUMN_NAME,        p.getName());
        values.put(ProductContract.ProductEntry.COLUMN_DESCRIPTION, p.getDescription());
        values.put(ProductContract.ProductEntry.COLUMN_SELLER,      p.getSeller());
        values.put(ProductContract.ProductEntry.COLUMN_PRICE,       p.getPrice());
        values.put(ProductContract.ProductEntry.COLUMN_IMAGE,       p.getImage());
        return values;
    }

    /**
     * Maps a database Cursor row to a Product object.
     * This is a helper function to convert a row from the database into a Java object.
     * @param cursor The database Cursor, positioned at the desired row.
     * @return A new Product object populated with data from the cursor.
     */
    private static Product fromCursor(Cursor cursor) {
        Product product = new Product();
        // Read data from the cursor by column name and set it on the Product object.
        product.setId(cursor.getLong(
                cursor.getColumnIndexOrThrow(ProductContract.ProductEntry._ID)));
        product.setName(cursor.getString(
                cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_NAME)));
        product.setDescription(cursor.getString(
                cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_DESCRIPTION)));
        product.setSeller(cursor.getString(
                cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_SELLER)));
        product.setPrice(cursor.getDouble(
                cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_PRICE)));
        product.setImage(cursor.getString(
                cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_IMAGE)));
        return product;
    }
}
