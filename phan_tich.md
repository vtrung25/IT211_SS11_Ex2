Dựa trên mã nguồn ProductService, có 2 lỗi logic chính trong phương thức updateStock:
Lỗi 1: Quên gọi productRepository.save(product)
product.setStockQuantity(newStock);
// Lỗi: Quên save
// productRepository.save(product);
product.setStockQuantity(newStock);
// Lỗi: Quên save
// productRepository.save(product);
Vấn đề: Chỉ cập nhật đối tượng Product trong bộ nhớ, nhưng không lưu vào cơ sở dữ liệu. Khi ứng dụng restart hoặc dữ liệu được truy vấn từ DB lần tới, mọi thay đổi sẽ mất. Đây là lý do chính khiến số lượng tồn kho bị sai lệch.


Lỗi 2: Exception type không phù hợp
if (newStock < 0) {
throw new IllegalStateException("Resulting stock would be negative");
}
Vấn đề: Nên ném IllegalArgumentException thay vì IllegalStateException vì đây là lỗi do input không hợp lệ (violate business rule), không phải lỗi trạng thái hệ thống.
 
