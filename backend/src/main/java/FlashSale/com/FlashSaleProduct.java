package FlashSale.com;


import java.util.concurrent.atomic.AtomicInteger;

public class FlashSaleProduct {

    private Long productId;
    private String productName;
    private AtomicInteger stock;
    private int maxPerUser;

    public FlashSaleProduct(Long productId, String productName, int stock, int maxPerUser) {
        this.productId = productId;
        this.productName = productName;
        this.stock = new AtomicInteger(stock);
        this.maxPerUser = maxPerUser;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public AtomicInteger getStock() {
        return stock;
    }

    public int getMaxPerUser() {
        return maxPerUser;
    }
}