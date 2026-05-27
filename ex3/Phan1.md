# PHÂN TÍCH LOGIC - KIỂM THỬ CÁC KỊCH BẢN PHỨC TẠP CHO GIỎ HÀNG

# 1. Kịch bản thực tế

Người dùng A thêm sản phẩm X vào giỏ hàng với số lượng 5.

Thông tin ban đầu:

- Tồn kho sản phẩm X = 10
- Người dùng A thêm 5 sản phẩm vào giỏ → hợp lệ

Sau đó:

- Người dùng B mua 3 sản phẩm X
- Tồn kho thực tế giảm còn 7

Tiếp theo:

- Người dùng A cập nhật số lượng trong giỏ từ 5 → 7

Lúc này hệ thống phải kiểm tra lại tồn kho hiện tại.

---

# 2. Điểm tiềm ẩn gây lỗi

## 2.1 Không kiểm tra tồn kho mới nhất

Nếu ShoppingCartService chỉ kiểm tra dữ liệu cũ trong giỏ hàng mà không lấy tồn kho mới nhất từ ProductRepository:

```java
cartItem.setQuantity(7);
```

thì hệ thống có thể:

- Cho phép vượt tồn kho
- Gây overselling
- Tạo đơn hàng không thể thanh toán

---

## 2.2 Race Condition (truy cập đồng thời)

Nhiều người dùng cùng mua sản phẩm tại cùng thời điểm.

Ví dụ:

- Người dùng A đang cập nhật giỏ
- Người dùng B vừa checkout thành công

Nếu không đồng bộ dữ liệu:

- Tồn kho có thể bị âm
- Giỏ hàng hiển thị sai
- Thanh toán thất bại ở bước cuối

---

## 2.3 Sản phẩm đã bị xóa khỏi hệ thống

Nếu:

```java
productRepository.findById(productId)
```

trả về:

```java
Optional.empty()
```

nhưng sản phẩm vẫn còn trong giỏ hàng thì:

- updateProductQuantity() có thể crash
- removeProductFromCart() có thể lỗi NullPointerException
- Người dùng không thể thao tác với giỏ

---

## 2.4 Không kiểm tra số lượng dương

Nếu cho phép:

```java
quantity <= 0
```

có thể dẫn tới:

- Số lượng âm
- Logic tính tổng tiền sai
- Giỏ hàng không hợp lệ

---

## 2.5 Giá sản phẩm không cập nhật theo giá hiện hành

Nếu CartItem lưu giá cũ:

```java
cartItem.price
```

thay vì lấy từ Product hiện tại:

```java
product.getPrice()
```

thì:

- Tổng tiền sai
- Khách thanh toán sai giá
- Dễ phát sinh tranh chấp

---

# 3. Các ngoại lệ có thể xảy ra

## IllegalArgumentException

Khi:

- quantity <= 0
- quantity vượt tồn kho

---

## NoSuchElementException

Khi:

- sản phẩm không tồn tại
- cart không tồn tại
- cart item không tồn tại

---

## NullPointerException

Khi:

- product bị xóa khỏi hệ thống
- nhưng cart item vẫn còn tham chiếu

---

# 4. Hành vi không mong muốn

Nếu ShoppingCartService không được kiểm thử kỹ:

- Overselling
- Giỏ hàng không đồng bộ với kho
- Không thể checkout
- Tổng tiền sai
- Người dùng không thể xóa sản phẩm lỗi
- Crash hệ thống do dữ liệu không nhất quán

---

# 5. Kết luận

ShoppingCartService là thành phần rất nhạy cảm trong hệ thống thương mại điện tử.

Các vấn đề về:

- đồng bộ tồn kho
- validate dữ liệu
- xử lý concurrent update
- sản phẩm bị xóa

phải được kiểm thử đầy đủ bằng unit test để đảm bảo:

- tính toàn vẹn dữ liệu
- trải nghiệm người dùng
- tránh mất doanh thu
- tránh lỗi overselling