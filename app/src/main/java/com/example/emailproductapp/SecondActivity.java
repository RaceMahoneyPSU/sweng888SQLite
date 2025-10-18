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

import com.example.emailproductapp.products.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * An activity that displays a list of selected products and provides functionality
 * to send an email with the details of these products.
 */
public class SecondActivity extends AppCompatActivity {

    /** Key for passing the list of selected products via an Intent. */
    public static final String EXTRA_SELECTED = "selected_products";
    /** Key for saving the 'awaiting email' state during configuration changes. */
    private static final String STATE_AWAITING = "awaiting_email_confirmation";

    // --- UI and Data Components ---
    private RecyclerView recycler;
    private Button btnEmail;
    private SelectedAdapter adapter;
    private ArrayList<Product> selected;

    /**
     * A flag to track if the user has been sent to an email client.
     * This helps determine whether to show a confirmation dialog when the app is resumed.
     */
    private boolean awaitingEmailConfirmation = false;

    /**
     * Saves the instance state of the activity. This is used to preserve simple
     * state data, like the 'awaitingEmailConfirmation' flag, across configuration
     * changes (e.g., screen rotation).
     *
     * @param outState Bundle in which to place your saved state.
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save the current state of the confirmation flag.
        outState.putBoolean(STATE_AWAITING, awaitingEmailConfirmation);
    }

    /**
     * Called when the activity is first created. This is where you should do all of
     * your normal static set up: create views, bind data, etc.
     *
     * @param savedInstanceState If the activity is being re-initialized, this Bundle
     *                           contains the state saved in onSaveInstanceState().
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the layout and enable edge-to-edge display.
        setContentView(R.layout.activity_second);
        EdgeToEdge.enable(this);

        // --- Window Insets Handling for Edge-to-Edge ---
        View root2 = findViewById(R.id.second_root);
        ViewCompat.setOnApplyWindowInsetsListener(root2, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        // --- Restore State ---
        // If the activity is being recreated, restore the state of the confirmation flag.
        if (savedInstanceState != null) {
            awaitingEmailConfirmation = savedInstanceState.getBoolean(STATE_AWAITING, false);
        }

        // --- View Initialization ---
        recycler = findViewById(R.id.recyclerSelected);
        btnEmail = findViewById(R.id.btnEmail);

        // --- Data Retrieval ---
        // Get the list of selected products passed from MainActivity.
        selected = (ArrayList<Product>) getIntent().getSerializableExtra(EXTRA_SELECTED);
        if (selected == null) {
            selected = new ArrayList<>(); // Ensure the list is never null.
        }

        // --- RecyclerView Setup ---
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SelectedAdapter(selected);
        recycler.setAdapter(adapter);

        // --- Button Click Listener ---
        btnEmail.setOnClickListener(v -> {
            if (selected.isEmpty()) {
                Toast.makeText(this, "The product list is empty.", Toast.LENGTH_SHORT).show();
                return;
            }
            // Prepare the email subject and body.
            String subject = "Selected Product Inquiry (" + selected.size() + ")";
            String body = buildEmailBody(selected);

            // Create an implicit intent to send an email.
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("message/rfc822"); // Standard MIME type for emails.
            intent.putExtra(Intent.EXTRA_EMAIL, new String[] { "sweng888mobileapps@gmail.com" });
            intent.putExtra(Intent.EXTRA_SUBJECT, subject);
            intent.putExtra(Intent.EXTRA_TEXT, body);

            // Verify that an email app is available to handle the intent.
            if (intent.resolveActivity(getPackageManager()) != null) {
                // Set the flag before launching the email client.
                awaitingEmailConfirmation = true;
                // Show the user a chooser with available email clients.
                startActivity(Intent.createChooser(intent, "Send email using:"));
            } else {
                Toast.makeText(this, "No email apps installed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Called when the activity will start interacting with the user.
     * This is used to check if we are returning from the email app.
     */
    @Override
    protected void onResume() {
        super.onResume();
        // If the flag is set, it means we are likely returning from the email client.
        if (awaitingEmailConfirmation) {
            awaitingEmailConfirmation = false; // Reset the flag immediately.

            // Ask the user for confirmation that the email was sent.
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Email Sent?")
                    .setMessage("Did you complete sending the email?")
                    .setPositiveButton("Yes", (d, w) -> {
                        // If "Yes", show a toast, clear the local list, and return to MainActivity.
                        Toast.makeText(this, "Confirmation received. Clearing list.", Toast.LENGTH_SHORT).show();
                        selected.clear();
                        if (adapter != null) adapter.submitList(new ArrayList<>());
                        finish(); // Close this activity and go back to the previous one.
                    })
                    .setNegativeButton("Not yet", null) // If "No", do nothing.
                    .show();
        }
    }

    /**
     * Constructs a formatted string body for the email from a list of products.
     * @param products The list of products to include in the email.
     * @return A formatted string containing the details of all products.
     */
    private String buildEmailBody(List<Product> products) {
        // Use Java Streams to map each product to a formatted string.
        String lines = products.stream().map(p ->
                String.format(Locale.US,
                        "• %s\n  Seller: %s\n  Price: $%.2f\n  Description: %s\n",
                        safe(p.getName()), safe(p.getSeller()), p.getPrice(), safe(p.getDescription()))
        ).collect(Collectors.joining("\n")); // Join each product string with a newline.

        return "Here are the selected products:\n\n" + lines + "\n\nSent from EmailProductApp";
    }

    /**
     * A simple utility function to prevent NullPointerExceptions on strings.
     * @param s The string to check.
     * @return The original string, or an empty string if it was null.
     */
    private static String safe(String s) { return s == null ? "" : s; }
}

