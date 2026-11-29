# Floating Swipe A04s V2 — bản sửa mã nguồn

## Bản sửa gồm những gì

- Giữ chức năng ban đầu: nút nổi dùng `AccessibilityService.dispatchGesture()` để yêu cầu Android mô phỏng một đường vuốt khi người dùng chạm nút.
- Không dùng Internet, không đọc nội dung cửa sổ, không nhận các sự kiện truy cập màn hình (bỏ eventTypes không cần thiết), không đọc danh bạ/tin nhắn.
- Thêm thông báo quyền nhạy cảm và giới hạn của Play Protect trong giao diện.
- Sửa tình trạng tắt nút nổi trong lúc đang gửi thao tác nhưng nút có thể tự hiện lại: trạng thái `wantedVisible` + token.
- Giới hạn vị trí kéo nút trong màn hình; giới hạn thông số trước khi gửi thao tác.
- Thêm hủy callback khi service bị hủy. Đổi nhãn nút từ "BẮN" thành "VUỐT" để mô tả đúng hành vi.

## Quan trọng — KHÔNG phải bản vượt chặn bảo mật

- **Không có cách hợp lệ để vẫn tự tạo vuốt cho ứng dụng khác mà bỏ quyền điều khiển đầu vào.** Bản V2 vẫn cần Trợ năng và vẫn có thể bị hạn chế nếu cài ngoài Google Play. Không tự động cấp quyền, không vượt Play Protect.
- Đừng tắt Play Protect để cài. Chỉ cấp quyền khi đã tự kiểm tra và tin tưởng mã nguồn. Để tránh rủi ro, hãy thử trên thiết bị/giả lập dành riêng cho kiểm thử.
- Dự án chưa được build thử trong môi trường tạo file do không có Android SDK/Gradle, và chưa kiểm tra trên Samsung A04s hay Free Fire. Trò chơi có thể chặn đầu vào giả lập; việc sử dụng có thể vi phạm điều khoản game.

## Build V2 qua GitHub Actions — cùng cấu trúc như ZIP

1. Giải nén, tải **cả thư mục** `FF_Floating_Swipe_A04s_V2` vào gốc repository, giữ cấu trúc file.
2. Tạo/thay file `.github/workflows/build-apk.yml` ở **gốc** repository bằng nội dung `.github/workflows/build-apk.yml` trong gói này.
3. GitHub → Actions → "Build Floating Swipe A04s V2 APK" → Run workflow.
4. Tải artifact `Floating-Swipe-A04s-V2-APK`, giải nén lấy `app-debug.apk`.
5. Bản V2 có `applicationId` riêng nên có thể cài song song bản cũ, không cần gỡ ứng dụng ban đầu. Không vô hiệu hóa Play Protect để ép cài.

## Kết quả kiểm tra

- Kiểm tra cấu trúc file và cân bằng dấu ngoặc/khai báo XML: có thể kiểm tra tĩnh.
- **Chưa biên dịch APK**, nên không cam kết build thành công hoặc tính tương thích.
