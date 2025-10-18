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

public class SelectedAdapter extends RecyclerView.Adapter<SelectedAdapter.VH> {

    private final List<Product> items = new ArrayList<>();

    public SelectedAdapter(List<Product> initial) {
        if (initial != null) items.addAll(initial);
    }

    public void submitList(List<Product> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        // Hide the checkbox in this read-only list
        View chk = v.findViewById(R.id.chkSelect);
        if (chk != null) chk.setVisibility(View.GONE);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Product p = items.get(position);
        h.txtName.setText(p.getName() == null ? "" : p.getName());
        h.txtDesc.setText(p.getDescription() == null ? "" : p.getDescription());
        h.txtPrice.setText(String.format("$%.2f", p.getPrice()));

        if (p.getImage() != null && !p.getImage().isEmpty()) {
            int resId = h.img.getResources()
                    .getIdentifier(p.getImage(), "drawable", h.img.getContext().getPackageName());
            if (resId != 0) h.img.setImageResource(resId); else h.img.setImageDrawable(null);
        } else {
            h.img.setImageDrawable(null);
        }
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txtName, txtDesc, txtPrice;
        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.imgProduct);
            txtName = v.findViewById(R.id.txtName);
            txtDesc = v.findViewById(R.id.txtDesc);
            txtPrice = v.findViewById(R.id.txtPrice);
        }
    }
}
