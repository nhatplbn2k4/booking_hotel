package backend.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {"backend.backend", "backend.backend.mapper"})
public class QlksApplication {

	public static void main(String[] args) {
		SpringApplication.run(QlksApplication.class, args);
	}

}
