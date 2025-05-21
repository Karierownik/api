package pl.lodz.p.it.ssbd2025.ssbd01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableScheduling
@EnableTransactionManagement(order = 500)
public class Ssbd01Application {

	public static void main(String[] args) {
		SpringApplication.run(Ssbd01Application.class, args);
	}

}
