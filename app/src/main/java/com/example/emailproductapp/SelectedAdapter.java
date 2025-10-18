package com.example.emailproductapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emailproductapp.products.Product;
import com.example.emailproductapp.R;

import java.util.ArrayList;
import java.util.List;

/**
 * A RecyclerView adapter for displaying a read-only list of selected products.
 * This adapter uses the same layout as ProductsAdapter but hides the checkbox.
 */
public class SelectedAdapter extends RecyclerView.Adapter<SelectedAdapter.VH> {

    // The list of products to be displayed by this adapter.
    private final List<Product> items = new ArrayList<>();

    /**
     * Constructor for the adapter.
     * @param initial A list of products to populate the adapter with initially.
     */
    public SelectedAdapter(List<Product> initial) {
        if (initial != null) {
            items.addAll(initial);
        }
    }

    /**
     * Updates the adapter's data set with a new list of products.
     * @param newItems The new list of products to display.
     */
    public void submitList(List<Product> newItems) {
        // Clear the old list of items.
        items.clear();
        // Add the new items if the list is not null.
        if (newItems != null) {
            items.addAll(newItems);
        }
        // Notify the RecyclerView that the entire data set has changed.
        notifyDataSetChanged();
    }

    /**
     * Called by the RecyclerView when it needs a new ViewHolder to represent an item.
     * @param parent The ViewGroup into which the new View will be added.
     * @param viewType The view type of the new View.
     * @return A new VH that holds the view for each product item.
     */
    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for a single product item.
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);

        // This adapter is for display only, so find and hide the checkbox.
        View chk = v.findViewById(R.id.chkSelect);
        if (chk != null) {
            chk.setVisibility(View.GONE);
        }
        return new VH(v);
    }

    /**
     * Called by the RecyclerView to display the data at a specified position.
     * This method updates the contents of the ViewHolder to reflect the item.
     * @param h The ViewHolder which should be updated.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Product p = items.get(position);

        // --- Populate the views with product data ---
        h.txtName.setText(p.getName() == null ? "" : p.getName());
        h.txtDesc.setText(p.getDescription() == null ? "" : p.getDescription());
        h.txtPrice.setText(String.format("$%.2f", p.getPrice()));

        // --- Load the product image ---
        // Dynamically find the drawable resource ID from the image name string.
        if (p.getImage() != null && !p.getImage().isEmpty()) {
            int resId = h.img.getResources()
                    .getIdentifier(p.getImage(), "drawable", h.img.getContext().getPackageName());
            // If the resource was found, set it; otherwise, clear the image.
            if (resId != 0) {
                h.img.setImageResource(resId);
            } else {
                h.img.setImageDrawable(null);
            }
        } else {
            h.img.setImageDrawable(null);
        }
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     */
    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * ViewHolder class that holds and manages the views for a single product item.
     * This improves performance by avoiding repeated findViewById() calls.
     */
    static class VH extends RecyclerView.ViewHolder {
        // View references for the list item.
        ImageView img;
        TextView txtName, txtDesc, txtPrice;

        /**
         * ViewHolder constructor.
         * @param v The root view of the list item layout (item_product.xml).
         */
        VH(@NonNull View v) {
            super(v);
            // Find and cache the views by their ID.
            img = v.findViewById(R.id.imgProduct);
            txtName = v.findViewById(R.id.txtName);
            txtDesc = v.findViewById(R.id.txtDesc);
            txtPrice = v.findViewById(R.id.txtPrice);
        }
    }
}
