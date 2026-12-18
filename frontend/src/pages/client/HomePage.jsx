import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { menuService } from "../../services/menuService";

export default function HomePage() {
  const [featured, setFeatured] = useState([]);

  useEffect(() => {
    menuService
      .getAll()
      .then((items) => setFeatured((items || []).filter((it) => it.isAvailable !== false).slice(0, 4)))
      .catch(() => setFeatured([]));
  }, []);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  return (
    <section className="home-page">
      <div className="hero-banner moclam-hero">
        <span className="hero-badge moclam-hero-badge">
          ☕ MỘC LAM COFFEE &amp; TEA · HƯƠNG VỊ THỦ CÔNG
        </span>
        <h1>Thưởng thức Cà phê &amp; Trà đậm vị mỗi ngày</h1>
        <p>
          Hạt cà phê rang mộc nguyên bản, trà Oolong ủ tươi kết hợp cùng topping
          nhà làm — chọn món nhanh, tùy chỉnh đường đá và thưởng thức ngay tại
          quán hoặc mang đi.
        </p>
        <div className="hero-actions">
          <Link to="/menu" className="btn-hero-primary moclam-btn-amber">
            ☕ Xem thực đơn &amp; Đặt món
          </Link>
          <Link to="/orders" className="btn-hero-secondary">
            🧾 Theo dõi đơn đã gọi
          </Link>
          <button
            type="button"
            className="btn-hero-secondary"
            style={{ cursor: "pointer" }}
            onClick={() => window.dispatchEvent(new Event("open-auth-modal"))}
          >
            👤 Tài khoản thành viên
          </button>
        </div>
      </div>

      {featured.length > 0 && (
        <div style={{ marginTop: "26px" }}>
          <div
            style={{
              display: "flex",
              justifyContent: "space-between",
              alignItems: "center",
              marginBottom: "14px",
              flexWrap: "wrap",
              gap: "8px",
            }}
          >
            <div>
              <h2 style={{ fontSize: "1.3rem", fontWeight: 800, color: "#0f172a" }}>
                ✨ Thức uống nổi bật hôm nay
              </h2>
              <p style={{ fontSize: "0.88rem", color: "#64748b" }}>
                Những lựa chọn được yêu thích nhất tại Mộc Lam Coffee &amp; Tea
              </p>
            </div>
            <Link to="/menu" className="detail-link">
              Xem toàn bộ thực đơn →
            </Link>
          </div>

          <div className="moclam-featured-grid">
            {featured.map((item) => {
              const hasRealImage =
                item.imageUrl && !item.imageUrl.includes("example.com");
              return (
                <Link
                  to={`/menu/${item.id}`}
                  key={item.id}
                  className="moclam-featured-card"
                >
                  <div className="moclam-featured-img-wrap">
                    {hasRealImage ? (
                      <img src={item.imageUrl} alt={item.name} />
                    ) : (
                      <span>☕</span>
                    )}
                  </div>
                  <div className="moclam-featured-body">
                    <span className="category-chip">
                      {item.categoryName || "Đồ uống"}
                    </span>
                    <h3>{item.name}</h3>
                    <p>{item.description || "Pha chế tươi mới mỗi ngày."}</p>
                    <strong className="moclam-featured-price">
                      {formatPrice(item.price)}
                    </strong>
                  </div>
                </Link>
              );
            })}
          </div>
        </div>
      )}

      <div className="arch-grid" style={{ marginTop: "26px" }}>
        <div className="arch-card">
          <h3>☕ Cà phê Rang Xay Nguyên Bản</h3>
          <p>
            Tuyển chọn hạt Arabica &amp; Robusta rang mộc chuẩn vị, nổi bật với
            Cà phê muối kem béo mịn và Bạc xỉu thơm ngậy.
          </p>
        </div>
        <div className="arch-card">
          <h3>🧋 Trà Sữa &amp; Trà Trái Cây Tươi</h3>
          <p>
            Lá trà Oolong ủ lạnh giữ trọn hương thơm tự nhiên, tùy chỉnh linh
            hoạt Size, Độ ngọt, Lượng đá và Topping theo sở thích.
          </p>
        </div>
        <div className="arch-card">
          <h3>🪑 Đặt Món Tại Bàn &amp; Mang Đi</h3>
          <p>
            Gọi món nhanh trực tiếp qua thực đơn hoặc mã QR tại bàn, theo dõi
            trạng thái pha chế rõ ràng theo thời gian thực.
          </p>
        </div>
        <div className="arch-card">
          <h3>🎁 Ưu Đãi &amp; Tích Điểm Thành Viên</h3>
          <p>
            Tích lũy điểm thưởng trên mỗi hóa đơn thanh toán để đổi voucher giảm
            giá và nhiều phần quà hấp dẫn tại quầy.
          </p>
        </div>
      </div>
    </section>
  );
}
