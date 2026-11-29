# Floating Swipe A04s – nút nổi mô phỏng vuốt Android

Đây là **bản mã nguồn thử nghiệm**, không phải APK đã được biên dịch hay ứng dụng đã kiểm tra hoạt động trên Free Fire. Viết bằng Java, Android min SDK 26, không dùng thư viện ngoài.

## Chức năng
- Nút tròn `BẮN ↑` nổi phía trên các ứng dụng khác thông qua `TYPE_ACCESSIBILITY_OVERLAY`.
- Có thể **kéo nút** tới vị trí mong muốn, vị trí được lưu lại.
- **Chạm rồi nhả nút** để tạo một lần vuốt màn hình từ tâm nút tới điểm cách phía trên một khoảng đã cài đặt, qua `AccessibilityService.dispatchGesture()`.
- Cấu hình khoảng vuốt (pixel), thời gian vuốt (ms), kích thước nút (dp).
- Nút **Bật/Tắt** rõ ràng; tắt quyền Trợ năng cũng dừng hoàn toàn dịch vụ.
- Không có tính năng chụp màn hình, truy cập nội dung game, đọc dữ liệu cá nhân hoặc liên lạc Internet.

## Cách tạo APK trong Android Studio
1. Giải nén, chọn **Open** trong Android Studio, mở thư mục dự án này.
2. Để Android Studio cài/tải Gradle 8.7, Android Gradle Plugin 8.6.1, Android SDK 35 và JDK 17 (cần Internet lần đầu).
3. Chọn **Build → Build Bundle(s)/APK(s) → Build APK(s)**.
4. APK đầu ra: `app/build/outputs/apk/debug/app-debug.apk`.
5. Chuyển APK sang Samsung A04s và cài bằng tính năng cài ứng dụng ngoài cửa hàng (nếu thiết bị cho phép).

## Bật chạy trên Samsung A04s
1. Mở ứng dụng **Floating Swipe A04s**.
2. Bấm **Mở cài đặt Trợ năng** → vào mục **Ứng dụng đã cài đặt** → bật **Floating Swipe A04s** và xác nhận quyền. Trên một số phiên bản Android, quyền Trợ năng của ứng dụng cài bằng APK có thể bị hạn chế và cần bạn tự xem xét trong cài đặt bảo mật.
3. Quay về ứng dụng, bấm **Bật nút nổi**.
4. Mở ứng dụng cần thử, kéo nút `BẮN ↑` đến đúng tọa độ cần mô phỏng vuốt.
5. **Chạm và nhả** nút: nút tạm ẩn, thực hiện một thao tác vuốt lên rồi hiện lại. Nếu muốn chỉnh vị trí nút, kéo nó thay vì chạm nhanh.
6. Quay về ứng dụng, bấm **Tắt nút nổi** hoặc tắt dịch vụ Trợ năng để ngừng hẳn.

## Lưu ý kỹ thuật
- Đây là **mô phỏng một lần vuốt**, không giữ nút bắn liên tục, không tự nhận diện đầu đối thủ, không tự bám mục tiêu và không bảo đảm phát bắn được trò chơi nhận.
- Một số trò chơi toàn màn hình có thể ẩn lớp phủ, từ chối thao tác mô phỏng, hoặc áp dụng biện pháp chống gian lận; việc sử dụng có thể vi phạm điều khoản dịch vụ của trò chơi.
- Nút tạm ẩn trước khi gọi `dispatchGesture()` để thao tác rơi vào cửa sổ bên dưới; tùy firmware mà hiệu ứng có thể khác nhau.
- Dịch vụ Trợ năng có quyền mạnh. Chỉ bật nếu bạn hiểu và tin tưởng mã nguồn.
- Dự án chưa biên dịch trong môi trường sinh tệp này vì không có Android SDK/Gradle; cần biên dịch và thử trên thiết bị thật.

## Tạo APK bằng GitHub Actions (tùy chọn)
Tải toàn bộ nội dung dự án vào repository GitHub của bạn. Mở **Actions → Build Android APK → Run workflow**. Tải artifact `Floating-Swipe-A04s-APK` sau khi workflow hoàn tất. Workflow có sẵn trong `.github/workflows/build-apk.yml`.
