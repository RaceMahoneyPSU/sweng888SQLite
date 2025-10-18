package com.example.emailproductapp.data;

import android.provider.BaseColumns;

/**
 * Defines the database schema constants, such as table and column names.
 * This class acts as a contract for the database structure, ensuring consistency
 * across the application and preventing typos.
 */
public final class ProductContract {

    // Private constructor to prevent accidental instantiation of the contract class.
    private ProductContract() {}

    // --- Database-level Constants ---

    /** The name of the database file. */
    public static final String DB_NAME = "products.db";

    /**
     * The version of the database.
     * This must be incremented when the database schema changes, which triggers the
     * onUpgrade() method in the DbHelper.
     */
    public static final int DB_VERSION = 4;


    /**
     * Defines the contents of the 'products' table.
     * Implements BaseColumns to include the standard _ID and _COUNT columns,
     * which are useful for working with Android's ContentResolver.
     */
    public static final class ProductEntry implements BaseColumns {

        // --- Table and Column Constants for the 'products' table ---

        /** The name of the table in the database. */
        public static final String TABLE_NAME = "products";

        /** The name of the product. (Type: TEXT, Not Null) */
        public static final String COLUMN_NAME = "name";

        /** A description of the product. (Type: TEXT) */
        public static final String COLUMN_DESCRIPTION = "description";

        /** The name or contact of the seller. (Type: TEXT) */
        public static final String COLUMN_SELLER = "seller";

        /** The price of the product. (Type: REAL, Not Null) */
        public static final String COLUMN_PRICE = "price";

        /** A URI or path to an image representing the product. (Type: TEXT) */
        public static final String COLUMN_IMAGE = "image";


        // --- SQL Statements ---

        /** SQL statement to create the 'products' table. */
        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_NAME + " TEXT NOT NULL, " +
                        COLUMN_DESCRIPTION + " TEXT, " +
                        COLUMN_SELLER + " TEXT, " +
                        COLUMN_PRICE + " REAL NOT NULL, " +
                        COLUMN_IMAGE + " TEXT" +
                        ");";

        /** SQL statement to delete the 'products' table if it exists. */
        public static final String SQL_DELETE =
                "DROP TABLE IF EXISTS " + TABLE_NAME;

    }
}
