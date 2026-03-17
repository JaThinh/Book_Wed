package canhan.plgthinhja;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PlgthinhApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlgthinhApplication.class, args);
	}

}
