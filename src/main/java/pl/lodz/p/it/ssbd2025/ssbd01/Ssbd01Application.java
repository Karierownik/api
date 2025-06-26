package pl.lodz.p.it.ssbd2025.ssbd01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.core.Ordered;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableScheduling
@ServletComponentScan(basePackages = "pl.lodz.p.it.ssbd2025.ssbd01.config")
@EnableTransactionManagement(order = Ordered.LOWEST_PRECEDENCE - 1)
@EnableRetry(order = Ordered.LOWEST_PRECEDENCE - 2)
public class Ssbd01Application {

	public static void main(String[] args) {
		SpringApplication.run(Ssbd01Application.class, args);
	}

}
