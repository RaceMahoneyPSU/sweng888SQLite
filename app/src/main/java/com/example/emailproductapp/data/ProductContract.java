package com.example.emailproductapp.data;

import android.provider.BaseColumns;

public final class ProductContract {

    private ProductContract() {}

    public static final String DB_NAME= "products.db";
    public static final int DB_VERSION = 4;


    public static final class ProductEntry implements BaseColumns {
        public static final String TABLE_NAME = "products";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_SELLER = "seller";
        public static final String COLUMN_PRICE = "price";
        public static final String COLUMN_IMAGE = "image";


        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_NAME + " TEXT NOT NULL, " +
                        COLUMN_DESCRIPTION + " TEXT, " +
                        COLUMN_SELLER + " TEXT, " +                 // ← include seller
                        COLUMN_PRICE + " REAL NOT NULL, " +
                        COLUMN_IMAGE + " TEXT" +
                        ");";

        public static final String SQL_DELETE =
                "DROP TABLE IF EXISTS " + TABLE_NAME;

    }
}
