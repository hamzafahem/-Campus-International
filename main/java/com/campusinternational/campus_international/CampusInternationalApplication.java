package com.campusinternational.campus_international;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CampusInternationalApplication {

	public static void main(String[] args) {
		SpringApplication.run(CampusInternationalApplication.class, args);

		System.out.println("""

				╔═══════════════════════════════════════════════╗
				║   CAMPUS INTERNATIONAL - SYSTEM STARTED      ║
				║   Port: 8080                                 ║
				║   URL: http://localhost:8080                 ║
				╚═══════════════════════════════════════════════╝

				""");
	}

}
