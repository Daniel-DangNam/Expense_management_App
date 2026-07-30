package com.example.quanlythuchi;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuchi.Adapter.ChatAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerViewChat;
    private EditText etMessage;
    private ImageButton btnSend;
    private ChatAdapter adapter;
    private List<ChatMessage> chatMessages;
    private GeminiHelper geminiHelper;

    private DatabaseHelper dbHelper;
    private String currentUsername = "";
    private SharedPreferences chatPrefs;
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        supportRequestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_chat);

        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        int width = (int) (metrics.widthPixels * 0.90);
        int height = (int) (metrics.heightPixels * 0.75);
        getWindow().setLayout(width, height);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));

        ImageButton btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> finish());

        // Bắt sự kiện nút Cài Đặt (Bánh răng)
        ImageButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> showApiKeyDialog());

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUsername = prefs.getString("USERNAME", "guest");
        dbHelper = new DatabaseHelper(this);

        gson = new Gson();
        chatPrefs = getSharedPreferences("ChatHistory_" + currentUsername, MODE_PRIVATE);

        String chatHistoryJson = chatPrefs.getString("history", null);
        if (chatHistoryJson != null) {
            Type type = new TypeToken<ArrayList<ChatMessage>>() {}.getType();
            chatMessages = gson.fromJson(chatHistoryJson, type);
        } else {
            chatMessages = new ArrayList<>();
            chatMessages.add(new ChatMessage("Xin chào! Để bắt đầu trò chuyện, vui lòng bấm vào nút Cài đặt (bánh răng) ở góc trái bên trên để thiết lập API Key nhé!", false));
        }

        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        adapter = new ChatAdapter(chatMessages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerViewChat.setLayoutManager(layoutManager);
        recyclerViewChat.setAdapter(adapter);

        btnSend.setOnClickListener(v -> {
            String message = etMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                sendMessage(message);
            }
        });
    }

    // --- HỘP THOẠI NHẬP API KEY ---
    private void showApiKeyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cài đặt Trợ lý AI");
        builder.setMessage("Vui lòng dán Google Gemini API Key của bạn vào đây. Key được lưu trữ an toàn ngay trên điện thoại của bạn.");

        final EditText input = new EditText(this);
        input.setHint("API Key của bạn........");

        // Tạo khoảng cách cho EditText nhìn đẹp hơn
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT);
        input.setLayoutParams(lp);

        // Đọc Key cũ nếu có
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        input.setText(prefs.getString("USER_GEMINI_KEY", ""));
        builder.setView(input);

        // Nút Lưu
        builder.setPositiveButton("LƯU", (dialog, which) -> {
            String newKey = input.getText().toString().trim();
            prefs.edit().putString("USER_GEMINI_KEY", newKey).apply();
            Toast.makeText(this, "Đã lưu API Key thành công!", Toast.LENGTH_SHORT).show();
        });

        // Nút Hướng dẫn lấy Key
        builder.setNeutralButton("LẤY KEY MIỄN PHÍ", (dialog, which) -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/app/apikey"));
            startActivity(browserIntent);
        });

        builder.setNegativeButton("HỦY", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void sendMessage(String text) {
        // KIỂM TRA XEM NGƯỜI DÙNG ĐÃ NHẬP KEY CHƯA TRƯỚC KHI GỬI
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedApiKey = prefs.getString("USER_GEMINI_KEY", "");

        if (savedApiKey.isEmpty()) {
            Toast.makeText(this, "Bạn cần cung cấp API Key để sử dụng tính năng này!", Toast.LENGTH_LONG).show();
            showApiKeyDialog();
            return; // Chặn không cho nhắn tiếp
        }

        // Nếu có Key rồi thì mới khởi tạo GeminiHelper
        geminiHelper = new GeminiHelper(savedApiKey);

        ChatMessage userMessage = new ChatMessage(text, true);
        chatMessages.add(userMessage);
        adapter.notifyItemInserted(chatMessages.size() - 1);
        recyclerViewChat.scrollToPosition(chatMessages.size() - 1);
        etMessage.setText("");

        saveChatHistory();
        btnSend.setEnabled(false);
        etMessage.setHint("AI đang đọc dữ liệu...");

        String duLieuTaiChinh = getDutLieuTaiChinh();
        String promptHoanChinh = "Bạn là trợ lý tài chính thông minh. " +
                "Đây là dữ liệu tài chính của người dùng: \n[" + duLieuTaiChinh + "]\n\n" +
                "QUY TẮC TRẢ LỜI:\n" +
                "1. Nếu người dùng hỏi về tình hình thu chi cá nhân, hãy dùng BẢNG DỮ LIỆU TRÊN để trả lời.\n" +
                "2. Nếu người dùng hỏi về giá cả thị trường, mẹo tiết kiệm, hoặc kiến thức tài chính chung, HÃY DÙNG KIẾN THỨC CỦA BẠN để tư vấn.\n" +
                "Hãy trả lời thật tự nhiên, ngắn gọn: " + text;

        geminiHelper.generateContent(promptHoanChinh, new GeminiHelper.GeminiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    btnSend.setEnabled(true);
                    etMessage.setHint("Hỏi AI trợ lý...");

                    ChatMessage aiMessage = new ChatMessage(response, false);
                    chatMessages.add(aiMessage);
                    adapter.notifyItemInserted(chatMessages.size() - 1);
                    recyclerViewChat.scrollToPosition(chatMessages.size() - 1);
                    saveChatHistory();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    btnSend.setEnabled(true);
                    etMessage.setHint("Hỏi AI trợ lý...");

                    // Nếu lỗi mã 400 có thể là do Key họ nhập bị sai
                    if(error.contains("400")) {
                        Toast.makeText(ChatActivity.this, "Lỗi API Key không hợp lệ. Vui lòng kiểm tra lại!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(ChatActivity.this, "Lỗi API: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void saveChatHistory() {
        String json = gson.toJson(chatMessages);
        chatPrefs.edit().putString("history", json).apply();
    }

    private String getDutLieuTaiChinh() {
        Calendar calendar = Calendar.getInstance();
        String month = String.valueOf(calendar.get(Calendar.MONTH) + 1);
        String year = String.valueOf(calendar.get(Calendar.YEAR));

        long tongThu = dbHelper.getTongThu(month, year, currentUsername);
        long tongChi = dbHelper.getTongChi(month, year, currentUsername);

        ArrayList<KhoanThu> listThu = dbHelper.getAllKhoanThu(currentUsername);
        ArrayList<KhoanChi> listChi = dbHelper.getAllKhoanChi(currentUsername);

        StringBuilder sb = new StringBuilder();
        sb.append("Tóm tắt tháng ").append(month).append("/").append(year).append(":\n");
        sb.append("- Tổng Thu: ").append(tongThu).append(" VNĐ\n");
        sb.append("- Tổng Chi: ").append(tongChi).append(" VNĐ\n\n");

        sb.append("Lịch sử THU gần đây:\n");
        for (int i = 0; i < Math.min(listThu.size(), 15); i++) {
            sb.append("+ ").append(listThu.get(i).getTen()).append(": ")
                    .append(listThu.get(i).getTien()).append("đ (Ngày ").append(listThu.get(i).getNgay()).append(")\n");
        }

        sb.append("\nLịch sử CHI gần đây:\n");
        for (int i = 0; i < Math.min(listChi.size(), 15); i++) {
            sb.append("- ").append(listChi.get(i).getTen()).append(": ")
                    .append(listChi.get(i).getTien()).append("đ (Ngày ").append(listChi.get(i).getNgay()).append(")\n");
        }
        return sb.toString();
    }
}