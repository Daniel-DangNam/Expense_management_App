package com.example.quanlythuchi.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.quanlythuchi.KhoanChi;
import com.example.quanlythuchi.R;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;

public class KhoanChiAdapter extends BaseAdapter {

    private Context context;
    private int layout;
    private List<KhoanChi> listKhoanChi;
    private HashMap<String, Long> categoryTotals;

    public KhoanChiAdapter(Context context, int layout, List<KhoanChi> listKhoanChi, HashMap<String, Long> categoryTotals) {
        this.context = context;
        this.layout = layout;
        this.listKhoanChi = listKhoanChi;
        this.categoryTotals = categoryTotals;
    }

    @Override
    public int getCount() {
        return listKhoanChi.size();
    }

    @Override
    public Object getItem(int position) {
        return listKhoanChi.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    private class ViewHolder {
        TextView tvCategory, tvNoteAndDate, tvAmount, tvGroupHeader;
        ImageView imgIcon;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(layout, null);

            holder.tvCategory = convertView.findViewById(R.id.tvCategoryName);
            holder.tvNoteAndDate = convertView.findViewById(R.id.tvNoteAndDate);
            holder.tvAmount = convertView.findViewById(R.id.tvAmount);
            holder.imgIcon = convertView.findViewById(R.id.imgCategoryIcon);
            holder.tvGroupHeader = convertView.findViewById(R.id.tvGroupHeader);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        KhoanChi chi = listKhoanChi.get(position);
        DecimalFormat formatter = new DecimalFormat("#,###");

        // --- LOGIC PHÂN NHÓM KÈM TỔNG TIỀN ---
        boolean showHeader = false;
        if (position == 0) {
            showHeader = true;
        } else {
            KhoanChi prevChi = listKhoanChi.get(position - 1);
            if (!chi.getCategory().equals(prevChi.getCategory())) {
                showHeader = true;
            }
        }

        if (showHeader) {
            holder.tvGroupHeader.setVisibility(View.VISIBLE);
            long total = categoryTotals.get(chi.getCategory());
            holder.tvGroupHeader.setText(chi.getCategory() + " | Tổng: " + formatter.format(total) + " đ");
            holder.tvGroupHeader.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.tvGroupHeader.setVisibility(View.GONE);
        }

        holder.tvCategory.setText(chi.getCategory());
        holder.tvNoteAndDate.setText(chi.getTen() + " | " + chi.getNgay());

        // Định dạng tiền tệ
        try {
            long money = Long.parseLong(chi.getTien());
            holder.tvAmount.setText("-" + formatter.format(money) + " đ");
        } catch (Exception e) {
            holder.tvAmount.setText(chi.getTien());
        }

        setCategoryIcon(chi.getCategory(), holder.imgIcon);

        return convertView;
    }

    private void setCategoryIcon(String category, ImageView img) {
        if (category == null) {
            img.setImageResource(android.R.drawable.ic_delete);
            return;
        }

        switch (category) {
            case "Ăn uống":
                img.setImageResource(android.R.drawable.ic_menu_gallery);
                break;
            case "Mua sắm":
                img.setImageResource(android.R.drawable.ic_menu_view);
                break;
            case "Di chuyển":
                img.setImageResource(android.R.drawable.ic_menu_directions);
                break;
            case "Hóa đơn":
                img.setImageResource(android.R.drawable.ic_menu_agenda);
                break;
            case "Chi cố định":
                img.setImageResource(android.R.drawable.ic_lock_lock);
                break;
            case "Chi phát sinh (Quỹ...)":
                img.setImageResource(android.R.drawable.ic_menu_help);
                break;
            default:
                img.setImageResource(android.R.drawable.ic_delete);
                break;
        }
    }
}