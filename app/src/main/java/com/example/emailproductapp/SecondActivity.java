package com.example.emailproductapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.emailproductapp.products.Product;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;


public class SecondActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED = "selected_products";
    private static final String STATE_AWAITING = "awaiting_email_confirmation";

    private RecyclerView recycler;
    private Button btnEmail;
    private SelectedAdapter adapter;
    private ArrayList<Product> selected;
    private boolean awaitingEmailConfirmation = false;


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_AWAITING, awaitingEmailConfirmation);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);
        EdgeToEdge.enable(this);
        View root2 = findViewById(R.id.second_root);
        ViewCompat.setOnApplyWindowInsetsListener(root2, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            awaitingEmailConfirmation = savedInstanceState.getBoolean(STATE_AWAITING, false);
        }

        recycler = findViewById(R.id.recyclerSelected);
        btnEmail = findViewById(R.id.btnEmail);

        selected = (ArrayList<Product>) getIntent().getSerializableExtra(EXTRA_SELECTED);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SelectedAdapter(selected);
        recycler.setAdapter(adapter);

        btnEmail.setOnClickListener(v -> {
            if (selected.isEmpty()) {
                Toast.makeText(this, "Please select at least one product", Toast.LENGTH_SHORT).show();
                return;
            }
            String subject = "Selected  (" + selected.size() + ")";
            String body = buildEmailBody(selected);

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("message/rfc822");
            intent.putExtra(Intent.EXTRA_EMAIL, new String[] { "sweng888mobileapps@gmail.com " });
            intent.putExtra(Intent.EXTRA_SUBJECT, subject);
            intent.putExtra(Intent.EXTRA_TEXT, body);

            if (intent.resolveActivity(getPackageManager()) != null) {
                awaitingEmailConfirmation = true;
                startActivity(Intent.createChooser(intent, "Send email"));
            } else {
                Toast.makeText(this, "No email apps available.", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (awaitingEmailConfirmation) {
            awaitingEmailConfirmation = false;
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Email sent?")
                    .setMessage("Did you complete sending the email?")
                    .setPositiveButton("Yes", (d, w) -> {
                        // Requirement: show Toast and clear ONLY the SecondActivity list
                        Toast.makeText(this, "Email sent. Clearing list.", Toast.LENGTH_SHORT).show();
                        selected.clear();
                        if (adapter != null) adapter.submitList(new ArrayList<>());
                        finish(); // go back to MainActivity
                    })
                    .setNegativeButton("Not yet", null)
                    .show();
        }
    }
    private String buildEmailBody(List<Product> products) {
        String lines = products.stream().map(p ->
                String.format(Locale.US,
                        "• %s\n  Seller: %s\n  Price: $%.2f\n  Description: %s\n",
                        safe(p.getName()), safe(p.getSeller()), p.getPrice(), safe(p.getDescription()))
        ).collect(Collectors.joining("\n"));
        return "Here are the selected products:\n\n" + lines + "\n\nSent from EmailProductApp";
    }

    private static String safe(String s) { return s == null ? "" : s; }

}
