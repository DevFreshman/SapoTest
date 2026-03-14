package FlashSale.com;


import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FlashSaleService {

    // Giả lập kho sản phẩm flash sale
    private final Map<Long, FlashSaleProduct> productStore = new ConcurrentHashMap<>();

    // Theo dõi số lượng user đã mua theo từng sản phẩm
    // key = productId:userId, value = total bought
    private final Map<String, Integer> userPurchaseStore = new ConcurrentHashMap<>();

    @PostConstruct
    public void initData() {
        productStore.put(1L, new FlashSaleProduct(1L, "iPhone 15 Flash Sale", 500, 2));
        productStore.put(2L, new FlashSaleProduct(2L, "AirPods Flash Sale", 300, 1));
    }

    public OrderResponse placeOrder(OrderRequest request) {
        FlashSaleProduct product = productStore.get(request.getProductId());

        if (product == null) {
            throw new BusinessException("Sản phẩm không tồn tại trong chương trình Flash Sale");
        }

        String purchaseKey = buildPurchaseKey(request.getProductId(), request.getUserId());

        synchronized (getLockObject(request.getProductId(), request.getUserId())) {
            int alreadyBought = userPurchaseStore.getOrDefault(purchaseKey, 0);

            if (alreadyBought + request.getQuantity() > product.getMaxPerUser()) {
                throw new BusinessException("Vượt quá giới hạn mua mỗi người. Tối đa: " + product.getMaxPerUser());
            }

            boolean deducted = decreaseStockAtomically(product, request.getQuantity());
            if (!deducted) {
                throw new BusinessException("Sản phẩm đã hết hàng hoặc không đủ tồn kho");
            }

            userPurchaseStore.put(purchaseKey, alreadyBought + request.getQuantity());

            return new OrderResponse(
                    true,
                    "Đặt hàng Flash Sale thành công",
                    request.getProductId(),
                    request.getUserId(),
                    request.getQuantity(),
                    product.getStock().get()
            );
        }
    }

    private boolean decreaseStockAtomically(FlashSaleProduct product, int quantity) {
        while (true) {
            int currentStock = product.getStock().get();

            if (currentStock < quantity) {
                return false;
            }

            int newStock = currentStock - quantity;
            if (product.getStock().compareAndSet(currentStock, newStock)) {
                return true;
            }
        }
    }

    private String buildPurchaseKey(Long productId, Long userId) {
        return productId + ":" + userId;
    }

    private Object getLockObject(Long productId, Long userId) {
        return (productId + "-" + userId).intern();
    }
}