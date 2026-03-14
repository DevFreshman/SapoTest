import { useState } from "react";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "";
const DEFAULT_USER_ID = 1001;
const DEFAULT_BUY_QUANTITY = 1;

const INITIAL_PRODUCTS = [
  {
    productId: 1,
    productName: "iPhone 15 Flash Sale",
    originalPrice: 24990000,
    salePrice: 19990000,
    remainingQuantity: 500,
  },
  {
    productId: 2,
    productName: "AirPods Flash Sale",
    originalPrice: 5990000,
    salePrice: 3990000,
    remainingQuantity: 300,
  },
];

function formatCurrency(value) {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value);
}

export default function FlashSaleList() {
  const [products, setProducts] = useState(INITIAL_PRODUCTS);
  const [buyingProductId, setBuyingProductId] = useState(null);
  const [notice, setNotice] = useState(null);

  const handleBuyNow = async (productId) => {
    setBuyingProductId(productId);
    setNotice(null);

    try {
      const response = await fetch(`${API_BASE_URL}/api/flash-sale/order`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          productId,
          userId: DEFAULT_USER_ID,
          quantity: DEFAULT_BUY_QUANTITY,
        }),
      });

      const data = await response.json().catch(() => ({}));

      if (!response.ok || !data.success) {
        throw new Error(data.message || "Mua hàng thất bại");
      }

      setProducts((prevProducts) =>
        prevProducts.map((product) =>
          product.productId === productId
            ? {
                ...product,
                remainingQuantity:
                  data.remainingStock ?? Math.max(product.remainingQuantity - 1, 0),
              }
            : product
        )
      );

      setNotice({
        type: "success",
        message: data.message || "Mua hàng thành công",
      });
    } catch (error) {
      setNotice({
        type: "error",
        message: error.message || "Không thể kết nối API",
      });
    } finally {
      setBuyingProductId(null);
    }
  };

  return (
    <section className="flash-sale">
      <h2>Danh sách sản phẩm Flash Sale</h2>

      <ul className="flash-sale-list">
        {products.map((product) => (
          <li key={product.productId} className="flash-sale-item">
            <h3>{product.productName}</h3>
            <p>Giá gốc: {formatCurrency(product.originalPrice)}</p>
            <p>Giá sale: {formatCurrency(product.salePrice)}</p>
            <p>Số lượng còn: {product.remainingQuantity}</p>

            <button
              type="button"
              onClick={() => handleBuyNow(product.productId)}
              disabled={buyingProductId === product.productId}
            >
              {buyingProductId === product.productId ? "Đang xử lý..." : "Mua ngay"}
            </button>
          </li>
        ))}
      </ul>

      {notice && (
        <p className={notice.type === "success" ? "notice-success" : "notice-error"}>
          {notice.message}
        </p>
      )}
    </section>
  );
}
