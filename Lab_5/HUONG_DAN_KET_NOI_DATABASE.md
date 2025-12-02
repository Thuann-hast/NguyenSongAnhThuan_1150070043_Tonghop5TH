# HƯỚNG DẪN KẾT NỐI DATABASE SQL SERVER

## Bước 1: Cấu hình SQL Server

### 1.1. Bật SQL Server Authentication
1. Mở **SQL Server Management Studio (SSMS)**
2. Kết nối với SQL Server instance của bạn
3. Right-click vào Server → **Properties**
4. Chọn **Security** → Chọn **SQL Server and Windows Authentication mode**
5. Click **OK** và restart SQL Server service

### 1.2. Tạo User cho kết nối
```sql
-- Tạo login mới
CREATE LOGIN shoestore_user WITH PASSWORD = 'YourStrongPassword123!';

-- Gán quyền cho database ShoeStore
USE ShoeStore;
CREATE USER shoestore_user FOR LOGIN shoestore_user;
ALTER ROLE db_datareader ADD MEMBER shoestore_user;
ALTER ROLE db_datawriter ADD MEMBER shoestore_user;
```

### 1.3. Cấu hình SQL Server để cho phép kết nối từ xa
1. Mở **SQL Server Configuration Manager**
2. Chọn **SQL Server Network Configuration** → **Protocols for [Your Instance]**
3. Enable **TCP/IP** protocol
4. Right-click TCP/IP → **Properties**
5. Trong tab **IP Addresses**, tìm **IPAll**
6. Đặt **TCP Port** = `1433`
7. Restart SQL Server service

### 1.4. Cấu hình Windows Firewall
```powershell
# Mở PowerShell với quyền Administrator
New-NetFirewallRule -DisplayName "SQL Server" -Direction Inbound -Protocol TCP -LocalPort 1433 -Action Allow
```

## Bước 2: Cấu hình trong Code Android

### 2.1. Cập nhật thông tin kết nối trong DatabaseHelper.java

Mở file `DatabaseHelper.java` và cập nhật các thông tin sau:

```java
// Thông tin kết nối database - THAY ĐỔI THEO THÔNG TIN CỦA BẠN
private static final String SERVER = "192.168.1.100"; // Địa chỉ IP của máy chạy SQL Server
private static final String PORT = "1433";             // Port mặc định
private static final String DATABASE = "ShoeStore";    // Tên database
private static final String USERNAME = "shoestore_user"; // Username vừa tạo
private static final String PASSWORD = "YourStrongPassword123!"; // Password vừa tạo
```

### 2.2. Tìm địa chỉ IP của máy SQL Server

**Trên Windows:**
```powershell
ipconfig
```
Tìm dòng **IPv4 Address** (ví dụ: 192.168.1.100)

**Lưu ý:**
- Nếu test trên emulator Android và SQL Server cùng máy, dùng IP: `10.0.2.2`
- Nếu test trên điện thoại thật, dùng IP local của máy (ví dụ: 192.168.1.100)
- Đảm bảo điện thoại và máy SQL Server cùng mạng WiFi

## Bước 3: Test Kết Nối

### 3.1. Chạy script tạo database
Chạy script SQL mà bạn đã cung cấp để tạo database ShoeStore với đầy đủ các bảng.

### 3.2. Thêm dữ liệu test
```sql
USE ShoeStore;

-- Thêm user test
INSERT INTO Users (Username, Password, FullName, Email, Phone, Role)
VALUES ('testuser', '123456', N'Nguyễn Văn A', 'test@example.com', '0123456789', 'user');

-- Kiểm tra
SELECT * FROM Users;
```

### 3.3. Build và chạy ứng dụng Android
1. Sync Gradle để tải thư viện JTDS
2. Build project
3. Chạy trên emulator hoặc điện thoại thật
4. Thử đăng nhập với:
   - Username: `testuser`
   - Password: `123456`

## Bước 4: Troubleshooting

### Lỗi: "Cannot connect to database"
- Kiểm tra SQL Server service đã chạy chưa
- Kiểm tra firewall đã mở port 1433 chưa
- Kiểm tra IP address có đúng không
- Ping từ điện thoại/emulator đến máy SQL Server

### Lỗi: "Login failed for user"
- Kiểm tra username/password trong DatabaseHelper.java
- Kiểm tra SQL Server Authentication đã bật chưa
- Kiểm tra user đã được tạo và có quyền truy cập database

### Lỗi: "Network error"
- Kiểm tra điện thoại và máy SQL Server cùng mạng WiFi
- Kiểm tra permission INTERNET đã được thêm vào AndroidManifest.xml
- Nếu dùng emulator, thử dùng IP `10.0.2.2` thay vì localhost

## Bước 5: Bảo mật (Production)

**LƯU Ý QUAN TRỌNG:**
- Code hiện tại chỉ phù hợp cho **DEMO/TESTING**
- Trong production, **KHÔNG BAO GIỜ** kết nối trực tiếp từ app đến database
- Nên tạo **REST API** (ASP.NET Web API, Node.js, etc.) làm trung gian
- Mã hóa password trước khi lưu vào database (bcrypt, SHA256, etc.)
- Sử dụng HTTPS cho API
- Implement JWT token authentication

## Các file đã tạo/cập nhật:

1. **User.java** - Model class cho bảng Users
2. **DatabaseHelper.java** - Class quản lý kết nối và thao tác database
3. **LoginActivity.java** - Xử lý đăng nhập với database
4. **RegisterActivity.java** - Xử lý đăng ký với database
5. **activity_register.xml** - Layout với các trường đầy đủ
6. **AndroidManifest.xml** - Đã thêm permissions
7. **build.gradle.kts** - Đã thêm thư viện JTDS

## Liên hệ hỗ trợ
Nếu gặp vấn đề, hãy kiểm tra LogCat trong Android Studio để xem log chi tiết.
