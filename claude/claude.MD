# Claude Project Template

Bộ tài liệu và cấu trúc mẫu này giúp chuẩn hóa phát triển các dự án Java Spring Boot dạng multi-module.

## Cấu trúc thư mục

- `claude/`                : Thư mục chứa bộ hướng dẫn Claude
  - `claude.MD`            : Tài liệu tổng quan, quy tắc phát triển, hướng dẫn sử dụng
  - `skill/`               : Thư mục chứa các mô tả kỹ năng/module mẫu
    - `skill.md`           : Ví dụ mô tả một kỹ năng/module

## Hướng dẫn sử dụng
1. Đọc kỹ file `claude.MD` để nắm quy tắc phát triển, quy trình tích hợp.
2. Khi phát triển module mới, tạo file mô tả trong `skill/` theo mẫu `skill.md`.
3. Đảm bảo các module tuân thủ cấu trúc và quy tắc đặt tên.

## Quy tắc đặt tên
- Thư mục, file viết thường, phân cách bằng dấu gạch dưới hoặc gạch ngang nếu cần.
- Tên class, interface theo chuẩn Java CamelCase.

## Quy trình phát triển
1. Phân tích yêu cầu, xác định module/kỹ năng cần phát triển.
2. Tạo mô tả kỹ năng trong `skill/`.
3. Phát triển code theo mô tả, đảm bảo tuân thủ cấu trúc project.
4. Review, test, cập nhật tài liệu nếu có thay đổi.

## Liên hệ & đóng góp

---

## RULES phát triển dự án Gakki (admin & core)

### 1. Quy tắc module hóa
- Tách riêng các module nghiệp vụ lớn thành các Maven module độc lập (vd: core, admin).
- Module `core` chứa các thành phần dùng chung (model, constants, utils, base service, enum, ...).
- Module `admin` chỉ phụ thuộc vào `core`, không ngược lại.

### 2. Cấu trúc code
- Tên package theo chuẩn: `com.minh.<module>.<layer>` (vd: com.minh.admin.controller)
- Các layer chuẩn: controller, service, model, data/vo, enumeration, utils, configuration, quartzjob, ...
- Đặt tên class, method rõ nghĩa, tuân thủ CamelCase.
- Sử dụng annotation Spring Boot, Lombok, MapStruct để giảm boilerplate.

### 3. Database & Migration
- Sử dụng Flyway để quản lý migration, script đặt trong `src/main/resources/postgresql/migration/`.
- Tên file migration theo chuẩn: `Vyyyymmddhhmm__Description.sql`.
- Schema, bảng, cột đặt tên tiếng Anh, snake_case.
- Mỗi module chỉ thao tác trên schema/bảng của mình.

### 4. Config & Environment
- Config dùng YAML, tách biệt theo môi trường (dev, prod, ...).
- Biến môi trường truyền qua docker-compose hoặc file `.env`.
- Không hardcode thông tin nhạy cảm vào code.

### 5. Logging & Exception
- Dùng Log4j2, cấu hình tại `log4j2-spring.xml`.
- Log theo từng module, phân biệt rõ info, debug, error.
- Exception custom extends RuntimeException, trả về ApiResponse chuẩn.

### 6. API & Response
- API RESTful, endpoint đặt trong constants (EndPoint.java).
- Response chuẩn hóa qua ApiResponse<T> (status, message, data, ...).
- Sử dụng filter/paging chuẩn cho các API list.

### 7. Build, CI/CD, Docker
- Build qua Maven, Java 21, dùng maven-compiler-plugin.
- Docker hóa từng service, dùng multi-stage build.
- Quản lý service qua docker-compose.

### 8. Test & Document
- Test unit cho service, controller.
- Tài liệu hóa API qua Swagger (springdoc-openapi).

### 9. Quy tắc đóng góp
- Mọi thay đổi phải có review, tuân thủ chuẩn code và tài liệu.
- Đặt tên branch, commit rõ ràng, có issue liên quan nếu cần.

---
