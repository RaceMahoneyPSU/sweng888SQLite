package com.example.emailproductapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emailproductapp.data.ProductDao;
import com.example.emailproductapp.products.Product;
import com.example.emailproductapp.products.ProductsAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * The main screen of the application. It displays a list of products
 * from a database and allows the user to select them.
 */
public class MainActivity extends AppCompatActivity {

    // --- UI Components & Data Access ---
    private RecyclerView recyclerView;
    private ProductsAdapter adapter;
    private ProductDao productDao;
    private Button btnGoToSelected;

    /**
     * Called when the activity is first created. This is where you should do all of
     * your normal static set up: create views, bind data to lists, etc.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains the data it most
     *                           recently supplied in onSaveInstanceState(Bundle). Otherwise it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the layout for this activity.
        setContentView(R.layout.activity_main);
        // Enable edge-to-edge display to draw behind system bars.
        EdgeToEdge.enable(this);

        // --- Window Insets Handling ---
        // Get the root view to apply insets for edge-to-edge display.
        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            // Get the insets for the system bars (status bar, navigation bar).
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Apply padding to the root view to avoid content being obscured by system bars.
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        // --- View Initialization ---
        recyclerView = findViewById(R.id.recyclerProducts);
        btnGoToSelected = findViewById(R.id.btnGoToSelected);

        // --- RecyclerView Setup ---
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductsAdapter(null); // Initialize adapter with no initial data.
        recyclerView.setAdapter(adapter);

        // --- Database and Data Loading ---
        productDao = new ProductDao(this); // Initialize the Data Access Object.
        ensureSeedData(); // Populate the database with initial data if it's empty.
        loadProducts();   // Load data from the database into the adapter.

        // --- Button Click Listener ---
        btnGoToSelected.setOnClickListener(v -> {
            // Get the list of products the user has checked.
            ArrayList<Product> selected = adapter.getSelectedProducts();
            // Enforce a minimum selection of 3 products.
            if (selected.size() < 3) {
                Toast.makeText(this, "Please select at least 3 products", Toast.LENGTH_SHORT).show();
                return;
            }
            // Create an intent to launch the SecondActivity.
            Intent intent = new Intent(this, SecondActivity.class);
            // Pass the list of selected products to the next activity.
            intent.putExtra(SecondActivity.EXTRA_SELECTED, selected);
            startActivity(intent);
        });
    }

    /**
     * Called when the activity will start interacting with the user.
     * This is a good place to refresh the data in case it has changed.
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Reload products from the database to reflect any changes.
        loadProducts();
    }

    /**
     * Fetches all products from the database and submits them to the RecyclerView adapter.
     */
    private void loadProducts() {
        adapter.submitList(productDao.getAll());
    }

    /**
     * Checks if the database is empty and, if so, populates it with a predefined
     * list of demo products. This ensures the app has content on its first run.
     */
    private void ensureSeedData() {
        // If the database already has products, do nothing.
        if (productDao.count() > 0) return;

        // Create a list of demo products.
        List<Product> demo = new ArrayList<>();
        demo.add(new Product() {{
            setName("AeroPress Go Brewer");
            setDescription("Compact coffee maker for travel with micro-filters.");
            setSeller("AeroPress");
            setPrice(39.95);
            setImage("prod_aeropress");
        }});

        demo.add(new Product() {{
            setName("Ultralight Backpacking Stove");
            setDescription("Titanium canister stove, fast boil time.");
            setSeller("TrailFire");
            setPrice(29.99);
            setImage("prod_stove");
        }});

        demo.add(new Product() {{
            setName("Sailing Gloves (Half-Finger)");
            setDescription("Amara palm, reinforced for sheets and halyards.");
            setSeller("SeaGrip");
            setPrice(24.50);
            setImage("prod_sailing_gloves");
        }});

        demo.add(new Product() {{
            setName("Dry Bag 10L");
            setDescription("Waterproof roll-top bag for kayaking and sailing.");
            setSeller("AquaLock");
            setPrice(18.99);
            setImage("prod_dry_bag");
        }});

        demo.add(new Product() {{
            setName("Headlamp 350 Lumen");
            setDescription("USB-rechargeable headlamp with tilt and lock.");
            setSeller("NightTrail");
            setPrice(27.95);
            setImage("prod_headlamp");
        }});

        demo.add(new Product() {{
            setName("Carbon Fiber Trekking Poles");
            setDescription("Foldable, cork grips, tungsten carbide tips.");
            setSeller("SummitStep");
            setPrice(59.00);
            setImage("prod_trekking_poles");
        }});
        demo.add(new Product() {{
            setName("Collapsible Camping Lantern");
            setDescription("Rechargeable LED lantern with solar panel and USB output.");
            setSeller("BrightPath");
            setPrice(22.49);
            setImage("prod_lantern");
        }});

        demo.add(new Product() {{
            setName("Portable Water Filter Straw");
            setDescription("Removes 99.9% of bacteria; ideal for hiking and emergency kits.");
            setSeller("PureTrail");
            setPrice(19.99);
            setImage("prod_filter_straw");
        }});

        demo.add(new Product() {{
            setName("Microfiber Travel Towel");
            setDescription("Quick-dry towel with mesh carry bag, lightweight and compact.");
            setSeller("NomadDry");
            setPrice(14.95);
            setImage("prod_towel");
        }});

        demo.add(new Product() {{
            setName("Insulated Stainless Bottle 24oz");
            setDescription("Double-wall vacuum bottle keeps drinks cold 24h or hot 12h.");
            setSeller("TrailFlow");
            setPrice(25.00);
            setImage("prod_bottle");
        }});

        demo.add(new Product() {{
            setName("Compact First Aid Kit");
            setDescription("Water-resistant case with 110 emergency pieces for travel.");
            setSeller("SafeTrip");
            setPrice(21.75);
            setImage("prod_firstaid");
        }});

        demo.add(new Product() {{
            setName("Ultralight Hammock");
            setDescription("Ripstop nylon hammock with carabiners and tree straps.");
            setSeller("SkyRest");
            setPrice(34.50);
            setImage("prod_hammock");
        }});

        demo.add(new Product() {{
            setName("Waterproof Phone Pouch");
            setDescription("Touch-friendly case rated IPX8; fits most smartphones.");
            setSeller("SealSafe");
            setPrice(12.99);
            setImage("prod_phone_pouch");
        }});

        demo.add(new Product() {{
            setName("Foldable Titanium Spork");
            setDescription("Durable ultralight utensil with locking hinge.");
            setSeller("TrailBite");
            setPrice(9.49);
            setImage("prod_spork");
        }});

        // Insert each demo product into the database.
        for (Product p : demo) productDao.insert(p);
    }
}
