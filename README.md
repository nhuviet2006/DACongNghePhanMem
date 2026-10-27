# eHealthCare - Hệ thống Quản lý Bệnh viện thông minh

# Công nghệ sử dụng
* **Language:** Java 25
* **Framework:** Spring Boot (v4.1.2)
* **Build Tool:** Maven
* **Database:**  PostgreSQ
* **Libraries:** Lombok, SpringDoc OpenAPI (Swagger v2.8.5)

# Cấu trúc thư mục dự án 
```text
src/main/java/com/ehealthcare/core/
│
├── auth/                    # Module Xác thực & Phân quyền
├── common/                  # Các tiện ích, DTO dùng chung (BaseResponse...)
├── config/                  # Cấu hình hệ thống (CORS, Swagger...)
├── danhmuc/                 # Module danh mục cốt lõi (Bệnh nhân, Thuốc, Bảo hiểm,...)
├── exception/               # Xử lý ngoại lệ toàn cục (GlobalExceptionHandler)
├── kiosk/                   # Module Kiosk lấy số thứ tự tự động
├── phongkham/               # Module Bác sĩ khám bệnh & Kê đơn
└── thungan/                 # Module Quầy thuốc & Thanh toán viện phí
```
## Hướng dẫn sử dụng
    1. Clone repository về máy
    git clone [https://github.com/nhuviet2006/DACongNghePhanMem.git]

    2. Di chuyển vào thư mục backend/core
    cd DACongNghePhanMem/backend/core

    3. Chuyển sang nhánh phát triển (dev)
    git checkout dev

## Chạy ứng dụng
    Mở file CoreApplication.java trong thư mục src/main/java/com/ehealthcare/core và bấm nút Run ở góc trên bên phải màn hình (nếu đã cài java) 
    hoặc gõ trên terminal: ./mvnw spring-boot:run

## Truy cập tài liệu API (Swagger UI)
    Sau khi ứng dụng khởi động thành công (thông báo Started CoreApplication), mở trình duyệt web và truy cập: 
            http://localhost:8080/swagger-ui/index.html ; Tại đây, toàn bộ API của các thành viên sẽ tự động hiển thị.

## Quy tắc làm việc nhóm:
    1. Tuyệt đối không ai được code hoặc push trực tiếp lên nhánh dev hay main. Mọi công việc đều phải thực hiện trên nhánh tính năng riêng của từng thành viên

    2.Cập nhật code: Trước khi bắt đầu làm việc hoặc trước khi viết tính năng mới, mỗi thành viên bắt buộc phải chuyển về nhánh dev và kéo code mới nhất về máy để tránh xung đột:
            git checkout dev
            git pull origin dev

    3.Khi bắt đầu làm module của mình, hãy tạo một nhánh riêng từ nhánh dev theo đúng cú pháp: feature/ten-module-cua-ban 
            Ví dụ: git checkout -b feature/phong-kham 
            hoặc git checkout -b feature/thu-ngan

    4. Commit và Push code: Trong quá trình làm, thường xuyên thực hiện commit các thay đổi với thông điệp rõ ràng, sau đó đẩy nhánh cá nhân lên remote repository: 
            git add .git commit -m ...
            git push origin feature/ten-module-cua-ban

    5. Review và Merge: Khi hoàn thành xong nhiệm vụ của module, thành viên tạo Pull Request từ nhánh cá nhân của mình vào nhánh dev và thông báo cho nhóm trưởng và team tiến hành review code trước khi thực hiện gộp vào hệ thống chung

