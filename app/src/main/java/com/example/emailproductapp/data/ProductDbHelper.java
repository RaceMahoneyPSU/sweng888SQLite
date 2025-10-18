package com.example.emailproductapp.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** * Manages database creation and version management for the application's SQLite database.
 * This class handles the low-level tasks of creating the database file and updating
 * its schema when the application is updated.
 */
public class ProductDbHelper extends SQLiteOpenHelper {

    /**
     * Constructor for the database helper.
     * @param context The application context, used to locate the path to the database.
     */
    public ProductDbHelper(Context context) {
        // Calls the superclass constructor, passing the database name and version from the contract class.
        // This is where the database file is actually named and versioned.
        super(context, ProductContract.DB_NAME, null, ProductContract.DB_VERSION);
    }

    /**
     * Called when the database is created for the very first time.
     * This is where the creation of tables and the initial population of data should happen.
     * @param db The database instance being created.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Executes the SQL statement from the ProductContract to create the 'products' table.
        db.execSQL(ProductContract.ProductEntry.SQL_CREATE);
    }

    /**
     * Called when the database needs to be upgraded.
     * This method is triggered when the DB_VERSION in the ProductContract is incremented.
     * It provides a way to migrate user data from an old schema to a new one.
     * @param db The database instance.
     * @param oldVersion The old database version number.
     * @param newVersion The new database version number.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // This is a simple, destructive upgrade policy: drop the existing table and recreate it.
        // WARNING: This strategy will delete all existing user data in the table.
        // For a production app, a more sophisticated data migration strategy would be needed.
        db.execSQL(ProductContract.ProductEntry.SQL_DELETE);
        onCreate(db);
    }
}
