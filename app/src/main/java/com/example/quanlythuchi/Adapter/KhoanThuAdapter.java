package com.example.quanlythuchi.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.quanlythuchi.KhoanThu;
import com.example.quanlythuchi.R;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;

public class KhoanThuAdapter extends BaseAdapter {

    private Context context;
    private int layout;
    private List<KhoanThu> listKhoanThu;
    private HashMap<String, Long> categoryTotals;

    public KhoanThuAdapter(Context context, int layout, List<KhoanThu> listKhoanThu, HashMap<String, Long> categoryTotals) {
        this.context = context;
        this.layout = layout;
        this.listKhoanThu = listKhoanThu;
        this.categoryTotals = categoryTotals;
    }

    @Override
    public int getCount() { return listKhoanThu.size(); }

    @Override
    public Object getItem(int position) { return listKhoanThu.get(position); }

    @Override
    public long getItemId(int position) { return position; }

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

        KhoanThu thu = listKhoanThu.get(position);
        DecimalFormat formatter = new DecimalFormat("#,###");

        // --- LOGIC PHÂN NHÓM KÈM TỔNG TIỀN ---
        boolean showHeader = false;
        if (position == 0) {
            showHeader = true;
        } else {
            KhoanThu prevThu = listKhoanThu.get(position - 1);
            if (!thu.getCategory().equals(prevThu.getCategory())) {
                showHeader = true;
            }
        }

        if (showHeader) {
            holder.tvGroupHeader.setVisibility(View.VISIBLE);
            long total = categoryTotals.get(thu.getCategory());
            holder.tvGroupHeader.setText(thu.getCategory() + " | Tổng: " + formatter.format(total) + " đ");
            holder.tvGroupHeader.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.tvGroupHeader.setVisibility(View.GONE);
        }

        // Hiển thị Danh mục
        holder.tvCategory.setText(thu.getCategory());

        // Hiển thị Ghi chú và Ngày
        holder.tvNoteAndDate.setText(thu.getTen() + " | " + thu.getNgay());

        // Định dạng tiền tệ
        try {
            long money = Long.parseLong(thu.getTien());
            holder.tvAmount.setText("+" + formatter.format(money) + " đ");
        } catch (Exception e) {
            holder.tvAmount.setText(thu.getTien());
        }

        // Set Icon dựa trên danh mục
        setCategoryIcon(thu.getCategory(), holder.imgIcon);

        return convertView;
    }

    private void setCategoryIcon(String category, ImageView img) {
        if (category == null) {
            img.setImageResource(android.R.drawable.ic_input_add);
            return;
        }

        switch (category) {
            case "Lương":
                img.setImageResource(android.R.drawable.ic_menu_my_calendar);
                break;
            case "Thưởng":
                img.setImageResource(android.R.drawable.btn_star_big_on);
                break;
            case "Đầu tư":
                img.setImageResource(android.R.drawable.ic_menu_share);
                break;
            case "Tiền lãi":
                img.setImageResource(android.R.drawable.ic_menu_send);
                break;
            default:
                img.setImageResource(android.R.drawable.ic_input_add);
                break;
        }
    }
}