package vn.fffloatingswipe;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(15, 23, 42);
    private final int PANEL = Color.rgb(30, 41, 59);
    private final int WHITE = Color.WHITE;
    private final int AQUA = Color.rgb(45, 212, 191);
    private final int MUTED = Color.rgb(190, 203, 219);

    private SharedPreferences pref;
    private TextView status, distanceValue, durationValue, sizeValue;
    private int distance, duration, size;

    private int dp(float n) {
        return Math.round(getResources().getDisplayMetrics().density * n);
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(12));
        return d;
    }

    private TextView text(String value, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(color);
        t.setTextSize(sp);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    private void addSpace(LinearLayout box, int height) {
        box.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height)));
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(Color.rgb(10, 24, 32));
        b.setBackground(rounded(AQUA));
        return b;
    }

    private void addButton(LinearLayout root, Button b) {
        root.addView(b, new LinearLayout.LayoutParams(-1, dp(52)));
        addSpace(root, 10);
    }

    private void addSlider(LinearLayout root, String label, int minimum,
                           int maximum, int current, java.util.function.IntConsumer changed) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.setBackground(rounded(PANEL));
        TextView title = text(label + ": " + current, 15, WHITE);
        box.addView(title);
        SeekBar slider = new SeekBar(this);
        slider.setMax(maximum - minimum);
        slider.setProgress(current - minimum);
        box.addView(slider);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int value = minimum + progress;
                title.setText(label + ": " + value);
                if (fromUser) changed.accept(value);
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        root.addView(box);
        addSpace(root, 9);
    }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pref = getSharedPreferences("swipe_settings", MODE_PRIVATE);
        distance = pref.getInt("distance", 130);
        duration = pref.getInt("duration", 140);
        size = pref.getInt("size", 62);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(20));
        root.setBackgroundColor(BG);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        TextView heading = text("FLOATING SWIPE • A04s", 23, AQUA);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(heading);
        root.addView(text("Bản V2: chỉ tạo vuốt khi người dùng chạm nút nổi. Không đọc màn hình, không truy cập mạng.", 14, MUTED));
        addSpace(root, 12);

        status = text("", 15, WHITE);
        status.setBackground(rounded(PANEL));
        status.setPadding(dp(13), dp(11), dp(13), dp(11));
        root.addView(status);
        addSpace(root, 12);

        root.addView(text("QUYỀN NHẠY CẢM: Android có thể hạn chế dịch vụ Trợ năng với APK tải ngoài Play Store. Không tắt Play Protect; chỉ sử dụng sau khi đã kiểm tra và tin tưởng ứng dụng.", 14, Color.rgb(255, 194, 107)));
        addSpace(root, 10);

        Button permission = button("1. Kiểm tra cài đặt Trợ năng");
        addButton(root, permission);
        permission.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button start = button("2. Bật nút nổi (khi đã có quyền)");
        addButton(root, start);
        start.setOnClickListener(v -> {
            SwipeAccessibilityService service = SwipeAccessibilityService.getInstance();
            if (service == null) {
                Toast.makeText(this,"Hãy bật dịch vụ Floating Swipe A04s trong Trợ năng trước.",Toast.LENGTH_LONG).show();
            } else {
                service.showFloatingButton();
                updateStatus();
                Toast.makeText(this,"Đã bật nút nổi. Có thể mở ứng dụng khác.",Toast.LENGTH_SHORT).show();
            }
        });

        Button stop = button("3. Tắt nút nổi ngay");
        addButton(root, stop);
        stop.setOnClickListener(v -> {
            SwipeAccessibilityService service = SwipeAccessibilityService.getInstance();
            if (service != null) service.hideFloatingButton();
            updateStatus();
        });
        addSpace(root, 8);

        addSlider(root, "Khoảng vuốt lên (pixel)", 20, 400, distance, value -> {
            distance = value;
            pref.edit().putInt("distance", value).apply();
        });
        addSlider(root, "Thời gian vuốt (ms)", 50, 450, duration, value -> {
            duration = value;
            pref.edit().putInt("duration", value).apply();
        });
        addSlider(root, "Kích thước nút (dp)", 40, 90, size, value -> {
            size = value;
            pref.edit().putInt("size", value).apply();
            SwipeAccessibilityService service = SwipeAccessibilityService.getInstance();
            if (service != null) service.refreshButtonSize();
        });

        root.addView(text("Cách thử: bật nút nổi, kéo đến vị trí thích hợp; nhấn và nhả để mô phỏng một vuốt. Kiểm tra với ứng dụng thử nghiệm trước. Một số trò chơi có thể không nhận thao tác giả lập.", 14, WHITE));
        addSpace(root, 12);
        root.addView(text("BẢO MẬT: Quyền Trợ năng có khả năng điều khiển thiết bị. Dự án không đọc nội dung cửa sổ, không có quyền Internet, không truy cập dữ liệu cá nhân. Mã nguồn chưa được kiểm định bảo mật độc lập. Không khẳng định ứng dụng an toàn tuyệt đối hoặc tránh được cảnh báo Play Protect.", 13, MUTED));
        updateStatus();
    }

    private void updateStatus() {
        if (status == null) return;
        SwipeAccessibilityService s = SwipeAccessibilityService.getInstance();
        if (s == null) status.setText("Trợ năng: CHƯA BẬT");
        else status.setText("Trợ năng: ĐÃ BẬT • Nút nổi: " + (s.isButtonVisible() ? "ĐANG HIỆN" : "ĐANG TẮT"));
    }

    @Override protected void onResume() {
        super.onResume();
        updateStatus();
    }
}
