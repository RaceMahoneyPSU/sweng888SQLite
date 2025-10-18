package com.example.emailproductapp.products;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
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

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ProductVH> {

    private final List<Product> items = new ArrayList<>();
    private final Set<Long> selectedIds = new HashSet<>();

    public ProductsAdapter(List<Product> initial) {
        if (initial != null) items.addAll(initial);
    }

    @Override public long getItemId(int position) {
        Product p = items.get(position);
        // fallback if id isn’t set yet
        return p.getId() != 0 ? p.getId() : (p.getName() + "|" + position).hashCode();
    }

    @NonNull
    @Override
    public ProductVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductVH h, int position) {
        Product p = items.get(position);
        h.txtName.setText(nullSafe(p.getName()));
        h.txtDesc.setText(nullSafe(p.getDescription()));
        h.txtPrice.setText(String.format("$%.2f", p.getPrice()));

        if (p.getImage() != null && !p.getImage().isEmpty()) {
            int resId = h.img.getResources()
                    .getIdentifier(p.getImage(), "drawable", h.img.getContext().getPackageName());
            if (resId != 0) h.img.setImageResource(resId);
            else h.img.setImageDrawable(null);
        } else {
            h.img.setImageDrawable(null);
        }

        h.chk.setOnCheckedChangeListener(null);

        boolean checked = selectedIds.contains(getItemId(position));
        h.chk.setChecked(checked);

        h.itemView.setOnClickListener(v -> h.chk.toggle());

        h.chk.setOnCheckedChangeListener((buttonView, isChecked) -> {
            long id = getItemId(h.getBindingAdapterPosition());
            if (isChecked) selectedIds.add(id); else selectedIds.remove(id);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<Product> newItems) {
        items.clear();
        selectedIds.retainAll(idsOf(items));
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    public ArrayList<Product> getSelectedProducts() {
        ArrayList<Product> out = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (selectedIds.contains(getItemId(i))) out.add(items.get(i));
        }
        return out;
    }

    private Set<Long> idsOf(List<Product> list) {
        Set<Long> s = new HashSet<>();
        for (int i = 0; i < list.size(); i++) s.add(getItemId(i));
        return s;
    }

    static class ProductVH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txtName, txtDesc, txtPrice;
        CheckBox chk;

        ProductVH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgProduct);
            txtName = itemView.findViewById(R.id.txtName);
            txtDesc = itemView.findViewById(R.id.txtDesc);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            chk = itemView.findViewById(R.id.chkSelect);
        }
    }

    private static String nullSafe(String s) { return s == null ? "" : s; }
}

