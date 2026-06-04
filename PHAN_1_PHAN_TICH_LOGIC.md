# Phần 1 - Phân tích logic TokenService

## Vấn đề

Người dùng phải đăng nhập lại liên tục vì Access Token bị cấu hình hết hạn quá nhanh.

Trong đoạn code ban đầu, thời gian sống của token được khai báo:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30); // 30 giây
```

`TimeUnit.SECONDS.toMillis(30)` chuyển 30 giây thành 30.000 mili giây. Khi tạo token, code tính thời điểm hết hạn bằng cách lấy thời điểm hiện tại cộng thêm giá trị này:

```java
Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);
```

Sau đó `expiryDate` được đưa vào claim `exp` của JWT:

```java
.setExpiration(expiryDate)
```

Vì vậy, Access Token chỉ hợp lệ trong 30 giây kể từ lúc được tạo.

## Nguyên nhân người dùng bị đăng xuất sau 30 giây

Phương thức `validateToken` dùng JWT parser để kiểm tra token:

```java
Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
```

Khi token đã quá thời điểm `exp`, thư viện JWT sẽ ném exception. Exception này bị bắt trong khối `catch`, làm hàm trả về `false`:

```java
catch (Exception e) {
    return false;
}
```

Hệ thống xem token không hợp lệ, nên người dùng phải đăng nhập lại.

## So sánh với yêu cầu nghiệp vụ

Yêu cầu nghiệp vụ ban đầu trong Lesson 01 là Access Token phải có thời hạn 15 phút.

15 phút = 15 * 60 giây = 900 giây = 900.000 mili giây.

Trong khi đó, code ban đầu chỉ cấu hình:

```java
TimeUnit.SECONDS.toMillis(30)
```

Giá trị này chỉ bằng 30.000 mili giây, ngắn hơn yêu cầu 30 lần.

## Kết luận

Nguyên nhân gốc rễ là hằng số `ACCESS_TOKEN_EXPIRATION_MS` đã được chuyển đổi sai đơn vị/thời lượng. Thay vì dùng 15 phút, code đang dùng 30 giây. Cần sửa thành:

```java
TimeUnit.MINUTES.toMillis(15)
```

Cách viết này rõ ràng, đúng yêu cầu nghiệp vụ và tránh nhầm lẫn khi chuyển đổi đơn vị thời gian.
