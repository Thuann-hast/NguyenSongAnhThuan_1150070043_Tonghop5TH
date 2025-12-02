# Ứng dụng ShoeStore - Kết nối SQL Server

## Tóm tắt nhanh

Ứng dụng Android đã được cấu hình để kết nối với database SQL Server ShoeStore.

### Các bước cần làm NGAY:

1. **Cập nhật thông tin kết nối trong `DatabaseHelper.java`:**
   ```java
   private static final String SERVER = "YOUR_SERVER_IP"; // Thay bằng IP máy SQL Server
   private static final String USERNAME = "YOUR_USERNAME"; // Thay bằng username SQL
   private static final String PASSWORD = "YOUR_PASSWORD"; // Thay bằng password SQL
   ```

2. **Tìm IP máy SQL Server:**
   - Mở Command Prompt/PowerShell
   - Chạy: `ipconfig`
   - Lấy IPv4 Address (ví dụ: 192.168.1.100)
   - Nếu test trên emulator cùng máy: dùng `10.0.2.2`

3. **Cấu hình SQL Server:**
   - Bật SQL Server Authentication
   - Enable TCP/IP protocol (port 1433)
   - Mở firewall cho port 1433
   - Tạo user và gán quyền

4. **Build và chạy:**
   - Sync Gradle
   - Build project
   - Chạy trên emulator/điện thoại

## Chi tiết đầy đủ

Xem file: **HUONG_DAN_KET_NOI_DATABASE.md**

## Cấu trúc Database

Database ShoeStore gồm các bảng:
- **Users** - Quản lý người dùng (đăng nhập/đăng ký)
- **Shoes** - Sản phẩm giày
- **Cart** - Giỏ hàng
- **Orders** - Đơn hàng
- **OrderDetails** - Chi tiết đơn hàng
- **Reviews** - Đánh giá sản phẩm
- **ShoeImages** - Hình ảnh sản phẩm

## Tính năng đã implement

✅ Đăng nhập với username/email và password
✅ Đăng ký tài khoản mới với validation
✅ Kết nối SQL Server qua JTDS driver
✅ AsyncTask để tránh block UI thread
✅ Kiểm tra username/email trùng lặp
✅ Validation form đầy đủ

## Lưu ý quan trọng

⚠️ Code hiện tại chỉ dùng cho **DEMO/TESTING**
⚠️ Trong production, cần tạo REST API làm trung gian
⚠️ Cần mã hóa password (bcrypt, SHA256, etc.)
⚠️ Cần implement JWT authentication cho bảo mật
