package com.example.dailybuylist1.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dailybuylist1.models.Purchase;
import com.example.dailybuylist1.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PurchaseAdapter extends RecyclerView.Adapter<PurchaseAdapter.ViewHolder> {

    private List<Purchase> purchases = new ArrayList<>();

    public String formatPrice(double price) {
        java.text.DecimalFormat df = new java.text.DecimalFormat("0.##");
        return df.format(price) + " ل.س";
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_purchase, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Purchase purchase = purchases.get(position);
        // نعرض اسم المنتج فقط
        holder.tvName.setText(purchase.getItemName());

        // عند الضغط على أيقونة التفاصيل
        holder.ivDetails.setOnClickListener(v -> showPurchaseDetailsDialog(v.getContext(), purchase));
    }

    @Override
    public int getItemCount() {
        return purchases.size();
    }

    public void setPurchases(List<Purchase> newPurchases) {
        this.purchases.clear();
        this.purchases.addAll(newPurchases);
        notifyDataSetChanged();
    }

    /*
     عرض جميع التفاصيل في نافذة منبثقة (dialog_purchase_details.xml).
     * @param context سياق
     * @param purchase كائن المنتج المراد عرض تفاصيله
     */
    private void showPurchaseDetailsDialog(Context context, Purchase purchase) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_purchase_details, null);
        TextView tvMessage = dialogView.findViewById(R.id.dialog_message);
        Button btnOk = dialogView.findViewById(R.id.btn_ok);

        String dateStr = (purchase.getDate() > 0) ?
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(purchase.getDate())) :
                "غير محدد";

        String message = "📌 الاسم: " + purchase.getItemName() + "\n" +
                "💰 السعر: " + formatPrice(purchase.getPrice()) + "\n" +
                "🔢 الكمية: " + purchase.getQuantity() + "\n" +
                "🧾 الإجمالي: " + formatPrice(purchase.getTotalCost()) + "\n" +
                "📂 التصنيف: " + purchase.getCategory() + "\n" +
                "📅 التاريخ: " + dateStr;

        tvMessage.setText(message);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(dialogView)
                .create();

        btnOk.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialogView.setBackgroundResource(R.drawable.dialog_bg);
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().getDecorView().setElevation(12f);
            dialog.getWindow().getAttributes().windowAnimations = R.style.CustomDialogAnimation;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        ImageView ivDetails;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.C_title);
            ivDetails = itemView.findViewById(R.id.iv_details);
        }
    }
}