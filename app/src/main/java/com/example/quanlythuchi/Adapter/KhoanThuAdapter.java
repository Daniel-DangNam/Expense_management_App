package com.example.quanlythuchi.Adapter; // Sửa tên package

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.quanlythuchi.KhoanThu;
import com.example.quanlythuchi.R;

import java.text.DecimalFormat;
import java.util.List;

public class KhoanThuAdapter extends BaseAdapter {

    private Context context;
    private int layout;
    private List<KhoanThu> listKhoanThu;

    public KhoanThuAdapter(Context context, int layout, List<KhoanThu> listKhoanThu) {
        this.context = context;
        this.layout = layout;
        this.listKhoanThu = listKhoanThu;
    }

    @Override
    public int getCount() { return listKhoanThu.size(); }

    @Override
    public Object getItem(int position) { return listKhoanThu.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    private class ViewHolder { TextView tvTen, tvTien, tvNgay; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(layout, null);

            holder.tvTen = convertView.findViewById(R.id.tvTenKhoanThu);
            holder.tvTien = convertView.findViewById(R.id.tvSoTienThu);
            holder.tvNgay = convertView.findViewById(R.id.tvNgayThangThu);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        KhoanThu thu = listKhoanThu.get(position);
        holder.tvTen.setText(thu.getTen());
        holder.tvNgay.setText(thu.getNgay());

        DecimalFormat formatter = new DecimalFormat("#,###");
        try {
            long money = Long.parseLong(thu.getTien());
            holder.tvTien.setText("+" + formatter.format(money) + " đ");
        } catch (Exception e) {
            holder.tvTien.setText(thu.getTien());
        }
        return convertView;
    }
}