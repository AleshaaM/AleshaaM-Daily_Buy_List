package com.example.dailybuylist1.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dailybuylist1.models.Purchase;
import com.example.dailybuylist1.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class PurchaseManageAdapter extends RecyclerView.Adapter<PurchaseManageAdapter.ViewHolder> {

    private List<Purchase> purchases = new ArrayList<>();
    private OnPurchaseActionListener listener;

    public interface OnPurchaseActionListener {
        void onEditClick(Purchase purchase, int position);
        void onDeleteClick(Purchase purchase, int position);
    }

    public PurchaseManageAdapter(OnPurchaseActionListener listener) {
        this.listener = listener;
    }

    public void setPurchases(List<Purchase> newPurchases) {
        this.purchases.clear();
        this.purchases.addAll(newPurchases);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.edit_item_purchase, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Purchase purchase = purchases.get(position);
        holder.tvName.setText(purchase.getItemName());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                int pos = holder.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onEditClick(purchase, pos);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                int pos = holder.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onDeleteClick(purchase, pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return purchases.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        MaterialButton btnEdit, btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_purchase_name);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}