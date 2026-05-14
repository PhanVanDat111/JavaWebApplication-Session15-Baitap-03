# Bài 3 - Tra Cứu Lịch Sử Đơn Hàng

## Phần A - Phân tích và thiết kế

### Input từ URL

| Query param | Kiểu dữ liệu | Ý nghĩa | Giá trị mặc định |
|---|---|---|---|
| `page` | `int` | Trang hiện tại, bắt đầu từ `0` | `0` |
| `status` | `String` | Trạng thái đơn hàng cần lọc, ví dụ `SHIPPING`, `CANCELLED`, `ALL` | `ALL` |
| `sortBy` | `String` | Cột sắp xếp, chỉ chấp nhận `createdAt` hoặc `totalAmount` | `createdAt` |
| `direction` | `String` | Chiều sắp xếp `asc` hoặc `desc` | `desc` |

`userId` lấy từ người dùng đang đăng nhập. Trong code demo đang giả lập `currentUserId = 1L`.

### Output đưa xuống Model

| Model attribute | Ý nghĩa |
|---|---|
| `orderPage` | Đối tượng `Page<Order>` chứa dữ liệu và metadata phân trang |
| `orders` | Danh sách đơn hàng của trang hiện tại |
| `currentPage` | Số trang hiện tại sau khi đã xử lý bẫy |
| `totalPages` | Tổng số trang |
| `selectedStatus` | Trạng thái đang lọc |
| `sortBy`, `direction` | Tiêu chí sắp xếp đang dùng |
| `statuses` | Danh sách trạng thái để render thẻ select |

### Interface/class sử dụng

- `Page<T>`: chứa dữ liệu một trang, tổng số phần tử, tổng số trang.
- `Pageable`: mô tả page index, page size và sort.
- `PageRequest`: class tạo `Pageable`.
- `Sort`: mô tả cột và chiều sắp xếp.

### Luồng xử lý

1. Trình duyệt gửi `/orders?page=...&status=...&sortBy=...&direction=...`.
2. `OrderController` nhận query parameters.
3. Controller lấy `userId` đang đăng nhập và gọi `OrderService`.
4. `OrderService` xử lý bẫy:
   - `page < 0` thì gán về `0`.
   - `sortBy` không thuộc whitelist thì gán về `createdAt`.
   - `direction` không hợp lệ thì gán về `desc`.
   - `status = ALL` hoặc status sai thì bỏ lọc status.
5. Service tạo `Pageable` bằng `PageRequest`.
6. Repository truy vấn bằng derived query:
   - `findByUserId(...)`
   - hoặc `findByUserIdAndStatus(...)`
7. Nếu `page` vượt tổng số trang, Service truy vấn lại trang cuối.
8. Controller đưa dữ liệu vào `Model`.
9. View `orders/history` hiển thị danh sách, nút phân trang và link sort.

## Phần B - Source code chính

Repository:

```java
Page<Order> findByUserId(Long userId, Pageable pageable);
Page<Order> findByUserIdAndStatus(Long userId, OrderStatus status, Pageable pageable);
```

Service đã thể hiện rõ 2 bẫy:

```java
int safePage = Math.max(page, 0);
String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : DEFAULT_SORT_BY;
```

Và xử lý page vượt tổng số trang:

```java
if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
    pageable = PageRequest.of(result.getTotalPages() - 1, DEFAULT_PAGE_SIZE, Sort.by(safeDirection, safeSortBy));
    result = queryOrders(userId, status, pageable);
}
```
