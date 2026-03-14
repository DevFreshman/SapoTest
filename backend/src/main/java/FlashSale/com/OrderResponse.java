package FlashSale.com;


public class OrderResponse {

    private boolean success;
    private String message;
    private Long productId;
    private Long userId;
    private Integer quantity;
    private Integer remainingStock;

    public OrderResponse() {
    }

    public OrderResponse(boolean success, String message, Long productId, Long userId, Integer quantity, Integer remainingStock) {
        this.success = success;
        this.message = message;
        this.productId = productId;
        this.userId = userId;
        this.quantity = quantity;
        this.remainingStock = remainingStock;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getUserId() {
        return userId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Integer getRemainingStock() {
        return remainingStock;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setRemainingStock(Integer remainingStock) {
        this.remainingStock = remainingStock;
    }
}