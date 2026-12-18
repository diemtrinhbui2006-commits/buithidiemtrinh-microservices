package com.example.payment_service;

import java.math.BigDecimal;

import com.example.payment_service.entity.Customer;
import com.example.payment_service.entity.LoyaltyReward;
import com.example.payment_service.entity.Promotion;
import com.example.payment_service.repository.CustomerRepository;
import com.example.payment_service.repository.LoyaltyRewardRepository;
import com.example.payment_service.repository.PromotionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initPaymentDatabase(
		JdbcTemplate jdbcTemplate,
		PromotionRepository promotionRepository,
		CustomerRepository customerRepository,
		LoyaltyRewardRepository rewardRepository
	) {
		return args -> {
			try {
				jdbcTemplate.execute("ALTER TABLE payments ALTER COLUMN note NVARCHAR(255) NULL");
				jdbcTemplate.execute("ALTER TABLE promotions ALTER COLUMN name NVARCHAR(120) NOT NULL");
				jdbcTemplate.execute("ALTER TABLE customers ALTER COLUMN name NVARCHAR(100) NOT NULL");
				jdbcTemplate.execute("ALTER TABLE loyalty_rewards ALTER COLUMN name NVARCHAR(120) NOT NULL");
				jdbcTemplate.execute("ALTER TABLE loyalty_rewards ALTER COLUMN description NVARCHAR(255) NULL");
				jdbcTemplate.execute("ALTER TABLE loyalty_entries ALTER COLUMN customer_name NVARCHAR(100) NULL");
				jdbcTemplate.execute("ALTER TABLE loyalty_entries ALTER COLUMN description NVARCHAR(255) NULL");
			} catch (Exception e) {
				System.err.println("NVARCHAR column check skipped: " + e.getMessage());
			}

			try {
				if (promotionRepository.count() == 0) {
					promotionRepository.save(new Promotion(null, "CHINTYN10", "Giảm 10% toàn menu ChinTyn", "PERCENT", new BigDecimal("10"), new BigDecimal("50000"), 200, true));
					promotionRepository.save(new Promotion(null, "GIAM20K", "Giảm trực tiếp 20.000đ hóa đơn từ 100k", "AMOUNT", new BigDecimal("20000"), new BigDecimal("100000"), 100, true));
					promotionRepository.save(new Promotion(null, "CAFEVIP", "Ưu đãi khách VIP giảm 15%", "PERCENT", new BigDecimal("15"), new BigDecimal("80000"), 50, true));
				}

				if (customerRepository.count() == 0) {
					customerRepository.save(new Customer(null, "Nguyễn Minh Châu", "0901122334", "minhchau@gmail.com", 145, "GOLD"));
					customerRepository.save(new Customer(null, "Trần Hoàng Nam", "0909888777", "hoangnam@gmail.com", 320, "DIAMOND"));
					customerRepository.save(new Customer(null, "Phạm Thảo Vy", "0915666888", "thaovy@gmail.com", 65, "SILVER"));
				}

				if (rewardRepository.count() == 0) {
					rewardRepository.save(new LoyaltyReward(null, "RW-VOUCHER15K", "Voucher giảm 15.000đ", 30, new BigDecimal("15000"), "Áp dụng cho mọi đồ uống tại quán", true));
					rewardRepository.save(new LoyaltyReward(null, "RW-FREETOPPING", "Miễn phí 1 phần Topping", 20, new BigDecimal("10000"), "Trân châu đường đen hoặc kem cheese", true));
					rewardRepository.save(new LoyaltyReward(null, "RW-FREECUP", "Tặng 1 ly nước Size M bất kỳ", 80, new BigDecimal("45000"), "Đổi lấy 1 ly nước giá đến 45.000đ", true));
				}
			} catch (Exception e) {
				System.err.println("Payment ChinTyn data initialization skipped: " + e.getMessage());
			}
		};
	}
}
