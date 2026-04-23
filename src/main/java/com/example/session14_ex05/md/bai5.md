# 1. Xác định các model
- 1. User (Khách hàng)
- 2. Wallet (Ví điện tử)
- 3. Vendor (Nhà cung cấp)
- 4. Product (Sản phẩm)
- 5. Order (Đơn hàng tổng)
- 6. OrderDetail (Chi tiết đơn hàng theo Vendor)

# Mối quan hệ giữa các Entity
- User 1 - 1 Wallet
- User 1 - N Order
- Vendor 1 - N Product
- Order 1 - N OrderDetail
- OrderDetail N - 1 Product
- OrderDetail N - 1 Vendor

# Luồng dữ liệu
~~~
Console Menu
    ↓
Service Layer (Transaction Management)
    ↓
DAO Layer (Hibernate)
    ↓
Database
~~~
# Phân tích rủi ro (Edge Cases)
## 3 Kịch bản lỗi và cách xử lý
| Kịch bản                                      | Rủi ro                     | Cách xử lý                                  |
|-----------------------------------------------|----------------------------|---------------------------------------------|
| 1. Vendor A thành công, Vendor B hết hàng     | Khách vẫn bị trừ tiền      | Rollback toàn bộ, không trừ tiền            |
| 2. Mất kết nối DB khi đang thanh toán         | Dữ liệu không nhất quán    | Catch exception, rollback, báo lỗi          |
| 3. Sản phẩm bị xóa lúc nhấn mua               | NullPointerException       | Kiểm tra null trước khi xử lý               |

