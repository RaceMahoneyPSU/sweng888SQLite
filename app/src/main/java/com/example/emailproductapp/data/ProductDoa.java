package com.example.emailproductapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.emailproductapp.products.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductDoa {
    private final ProductDbHelper helper;

    public ProductDoa(Context context) {
        helper = new ProductDbHelper(context.getApplicationContext());
    }

    // -- INSERT --
    public long insert(Product p) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = toValues(p);
        // If you want DB to assign the ID, do NOT put _ID in values.
        long newId = db.insert(ProductContract.ProductEntry.TABLE_NAME, null, values);
        p.setId(newId);
        return newId;
    }

    public void upsertAll(List<Product> products) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Product product : products) {
                db.insertWithOnConflict(
                        ProductContract.ProductEntry.TABLE_NAME,
                        null,
                        toValues(product),
                        SQLiteDatabase.CONFLICT_REPLACE
                );
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // -- READ --
    public List<Product> getAll() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(
                ProductContract.ProductEntry.TABLE_NAME,
                null, null, null, null, null,
                ProductContract.ProductEntry._ID + " DESC"
        );
        List<Product> list = new ArrayList<>();
        try {
            while (c.moveToNext()) list.add(fromCursor(c));
        } finally {
            c.close();
        }
        return list;
    }

    public Product getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ProductContract.ProductEntry.TABLE_NAME,
                null,
                ProductContract.ProductEntry._ID + " = ?",
                new String[] {String.valueOf(id)},
                null,
                null,
                null))
        {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        }
        return null;
    }

    // -- DELETE --
    public int deleteById(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(
                ProductContract.ProductEntry.TABLE_NAME,
                ProductContract.ProductEntry._ID + " = ?",
                new String[] {String.valueOf(id)}
        );
    }

    public int deleteAll(){
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(
                ProductContract.ProductEntry.TABLE_NAME,
                null,
                null
        );
    }

    public int count() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + ProductContract.ProductEntry.TABLE_NAME, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }


    // -- Mapper Functions --
    private static ContentValues toValues(Product p) {
        ContentValues values = new ContentValues();
        values.put(ProductContract.ProductEntry.COLUMN_NAME,        p.getName());
        values.put(ProductContract.ProductEntry.COLUMN_DESCRIPTION, p.getDescription());
        values.put(ProductContract.ProductEntry.COLUMN_SELLER,      p.getSeller());
        values.put(ProductContract.ProductEntry.COLUMN_PRICE,       p.getPrice());
        values.put(ProductContract.ProductEntry.COLUMN_IMAGE,       p.getImage());
        return values;
    }

    private static Product fromCursor(Cursor cursor) {
        Product product = new Product();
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
