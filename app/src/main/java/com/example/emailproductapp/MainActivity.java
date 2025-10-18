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

import com.example.emailproductapp.data.ProductContract;
import com.example.emailproductapp.data.ProductDoa;
import com.example.emailproductapp.products.Product;
import com.example.emailproductapp.products.ProductsAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductsAdapter adapter;
    private ProductDoa productDoa;
    private Button btnGoToSelected;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EdgeToEdge.enable(this);

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Apply padding so content is not cut by status/cutout/gesture bar
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerProducts);
        btnGoToSelected = findViewById(R.id.btnGoToSelected);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductsAdapter(null);
        recyclerView.setAdapter(adapter);

        productDoa = new ProductDoa(this);
        ensureSeedData();
        loadProducts();

        btnGoToSelected.setOnClickListener(v -> {
            ArrayList<Product> selected = adapter.getSelectedProducts();
            if (selected.size() < 3) {
                Toast.makeText(this, "Please select at least 3 products", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, SecondActivity.class);
            intent.putExtra(SecondActivity.EXTRA_SELECTED, selected);
            startActivity(intent);
        });
    }

    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        adapter.submitList(productDoa.getAll());
    }

    private void ensureSeedData() {
        if (productDoa.count() > 0) return;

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
            setImage("prod_stove"); // res/drawable/prod_stove.png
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

        for (Product p : demo) productDoa.insert(p);
    }

}