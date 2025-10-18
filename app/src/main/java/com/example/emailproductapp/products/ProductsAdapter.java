package com.example.emailproductapp.products;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emailproductapp.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A RecyclerView adapter for displaying a list of Product items.
 * This adapter manages its own data list and tracks which items are selected
 * via a checkbox.
 */
public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ProductVH> {

    // --- Member Variables ---
    // The list of products currently displayed by the adapter.
    private final List<Product> items = new ArrayList<>();
    // A set to keep track of the unique IDs of the products that are selected.
    private final Set<Long> selectedIds = new HashSet<>();

    /**
     * Constructor for the adapter.
     * @param initial A list of products to populate the adapter with initially.
     */
    public ProductsAdapter(List<Product> initial) {
        if (initial != null) {
            items.addAll(initial);
        }
        // Use stable IDs to help RecyclerView optimize animations and state preservation.
        setHasStableIds(true);
    }

    /**
     * Returns a unique and stable ID for the item at a given position.
     * @param position The position of the item in the data set.
     * @return A unique long identifier for the item.
     */
    @Override
    public long getItemId(int position) {
        Product p = items.get(position);
        // Use the product's database ID if it's available.
        // As a fallback, create a hashcode from the name and position to ensure uniqueness.
        return p.getId() != 0 ? p.getId() : (p.getName() + "|" + position).hashCode();
    }

    /**
     * Called by the RecyclerView when it needs a new ViewHolder to represent an item.
     * @param parent The ViewGroup into which the new View will be added.
     * @param viewType The view type of the new View.
     * @return A new ProductVH that holds the view for each product item.
     */
    @NonNull
    @Override
    public ProductVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for a single product item.
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductVH(v);
    }

    /**
     * Called by the RecyclerView to display the data at a specified position.
     * This method updates the contents of the ViewHolder to reflect the item.
     * @param h The ViewHolder which should be updated.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull ProductVH h, int position) {
        Product p = items.get(position);

        // --- Populate the views with product data ---
        h.txtName.setText(nullSafe(p.getName()));
        h.txtDesc.setText(nullSafe(p.getDescription()));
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

        // --- Handle CheckBox state ---
        // Detach the listener to prevent it from firing while we programmatically set the state.
        h.chk.setOnCheckedChangeListener(null);

        // Set the checkbox state based on whether the item's ID is in the selected set.
        boolean checked = selectedIds.contains(getItemId(position));
        h.chk.setChecked(checked);

        // Allow clicking anywhere on the item to toggle the checkbox.
        h.itemView.setOnClickListener(v -> h.chk.toggle());

        // Re-attach the listener to handle user interactions.
        h.chk.setOnCheckedChangeListener((buttonView, isChecked) -> {
            long id = getItemId(h.getBindingAdapterPosition());
            // Add or remove the item's ID from the selected set based on the new state.
            if (isChecked) {
                selectedIds.add(id);
            } else {
                selectedIds.remove(id);
            }
        });
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     */
    @Override
    public int getItemCount() {
        return items.size();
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
        // Remove any selected IDs that no longer exist in the new list.
        selectedIds.retainAll(idsOf(items));
        // Notify the RecyclerView that the entire data set has changed.
        notifyDataSetChanged();
    }

    /**
     * Retrieves a list of all products that are currently selected.
     * @return An ArrayList containing only the selected Product objects.
     */
    public ArrayList<Product> getSelectedProducts() {
        ArrayList<Product> out = new ArrayList<>();
        // Iterate through all items and add the ones whose IDs are in the selected set.
        for (int i = 0; i < items.size(); i++) {
            if (selectedIds.contains(getItemId(i))) {
                out.add(items.get(i));
            }
        }
        return out;
    }

    /**
     * Helper method to get a set of all unique IDs from a list of products.
     */
    private Set<Long> idsOf(List<Product> list) {
        Set<Long> s = new HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            s.add(getItemId(i));
        }
        return s;
    }

    /**
     * ViewHolder class that holds and manages the views for a single product item.
     * This improves performance by avoiding repeated findViewById() calls.
     */
    static class ProductVH extends RecyclerView.ViewHolder {
        // View references for the list item.
        ImageView img;
        TextView txtName, txtDesc, txtPrice;
        CheckBox chk;

        /**
         * ViewHolder constructor.
         * @param itemView The root view of the list item layout (item_product.xml).
         */
        ProductVH(@NonNull View itemView) {
            super(itemView);
            // Find and cache the views by their ID.
            img = itemView.findViewById(R.id.imgProduct);
            txtName = itemView.findViewById(R.id.txtName);
            txtDesc = itemView.findViewById(R.id.txtDesc);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            chk = itemView.findViewById(R.id.chkSelect);
        }
    }

    /**
     * A simple utility function to prevent NullPointerExceptions on strings.
     * @param s The string to check.
     * @return The original string, or an empty string if it was null.
     */
    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
