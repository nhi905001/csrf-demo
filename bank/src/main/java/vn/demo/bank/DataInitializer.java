package vn.demo.bank;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
	@Bean
	CommandLineRunner seed(AccountRepository repo, PasswordEncoder encoder) {
		return args -> {
			repo.save(new Account("nan_nhan", encoder.encode("123456"), "Nguyễn Văn Nạn Nhân", "1001001001",
					10_000_000L, "nan_nhan@email.com"));
			repo.save(new Account("hacker", encoder.encode("hacker123"), "Tài khoản kẻ tấn công", "9999999999", 0L,
					"hacker@email.com"));
			repo.save(new Account("thaouyen_1201", encoder.encode("thaouyen"), "Lê Thị Thảo Uyên", "12012004", 0L,
					"uyenltt@email.com"));
		};
	}
}
