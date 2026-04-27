# BÁO CÁO PHÂN TÍCH VÀ THIẾT KẾ
## Đề tài: Tra cứu lịch sử đơn hàng

## 1. Phân tích Input/Output

### 1.1 Input (Query Parameters từ URL)
Controller nhận các tham số sau:

- `status` (String, optional): Trạng thái đơn hàng cần lọc. Hỗ trợ: `ALL`, `PENDING`, `SHIPPING`, `COMPLETED`, `CANCELED`.
- `page` (Integer, optional): Số trang hiện tại, bắt đầu từ `0`.
- `size` (Integer, optional): Số lượng đơn hàng trên 1 trang. Mặc định `10`.
- `sortBy` (String, optional): Cột sắp xếp. Cho phép: `createdAt`, `totalAmount`.
- `direction` (String, optional): Chiều sắp xếp: `asc` hoặc `desc`.
- `userId` (Long, optional): ID người dùng hiện tại (để demo; thực tế lấy từ session/security context).

### 1.2 Output (Dữ liệu đưa vào Model)
Controller đóng gói các dữ liệu sau để render View Thymeleaf:

- `orders`: Danh sách đơn hàng của trang hiện tại.
- `orderPage`: Đối tượng `Page<Order>` gồm tổng số trang, tổng bản ghi, hasNext/hasPrevious.
- `currentPage`: Trang hiện tại sau khi đã được chuẩn hóa.
- `selectedStatus`: Trạng thái lọc đang áp dụng (`ALL` nếu không lọc).
- `sortBy`: Cột sắp xếp đang áp dụng.
- `direction`: Chiều sắp xếp đang áp dụng.
- `statuses`: Danh sách enum trạng thái để đổ vào thẻ `<select>`.
- `userId`: User id đang truy vấn.

## 2. Đề xuất giải pháp Spring Data JPA

### 2.1 Thành phần sử dụng
- `Page<T>`: Đóng gói kết quả truy vấn có phân trang.
- `Pageable`: Mang thông tin page, size, sort.
- `PageRequest.of(page, size, sort)`: Tạo pageable cụ thể.
- `Sort.by(field).ascending()/descending()`: Sắp xếp theo cột và chiều.

### 2.2 Repository
Sử dụng `JpaRepository<Order, Long>` và method convention:

- `findByUserId(Long userId, Pageable pageable)`
- `findByUserIdAndStatus(Long userId, OrderStatus status, Pageable pageable)`

Không dùng native SQL; tận dụng cơ chế query method của Spring Data JPA.

## 3. Thiết kế luồng xử lý

### 3.1 Luồng tổng quát
1. Trình duyệt gửi request: `/orders?status=SHIPPING&page=0&size=10&sortBy=createdAt&direction=desc`
2. `OrderController` nhận tham số URL và userId.
3. `OrderService` chuẩn hóa tham số và chặn bẫy dữ liệu.
4. `OrderService` tạo `Pageable` hợp lệ, gọi `OrderRepository`.
5. `OrderRepository` truy vấn DB và trả về `Page<Order>`.
6. `OrderService` điều chỉnh lại page nếu vượt biên, truy vấn lại nếu cần.
7. `OrderController` gắn dữ liệu vào `Model`.
8. View Thymeleaf render bảng dữ liệu + bộ lọc + link phân trang/sắp xếp.

### 3.2 Xử lý bẫy dữ liệu

#### Bẫy 1 - Tràn viền phân trang
- Nếu `page < 0`: gán về `0`.
- Nếu `page` lớn hơn trang cuối:
  - Truy vấn lần 1 để lấy `totalPages`.
  - Nếu vượt biên và `totalPages > 0`: gán `page = totalPages - 1`.
  - Truy vấn lại bằng trang cuối.
=> Hệ thống không ném exception 500.

#### Bẫy 2 - Sai tham số sắp xếp
- Dùng allowlist cho `sortBy`: `{createdAt, totalAmount}`.
- Nếu giá trị không nằm trong allowlist (vd `cot_linh_tinh`) => fallback về `createdAt`.
- `direction` chỉ nhận `asc/desc`, sai thì fallback `desc`.
=> Hệ thống bỏ qua giá trị xấu và vẫn trả kết quả an toàn.

## 4. Kết luận
Giải pháp sử dụng đúng các thành phần của Spring Data JPA (`Page`, `Pageable`, `Sort`) để đáp ứng đầy đủ 3 yêu cầu Lọc - Phân trang - Sắp xếp, đồng thời bảo vệ hệ thống trước thao tác URL không hợp lệ mà không gây lỗi trang trắng (500).

