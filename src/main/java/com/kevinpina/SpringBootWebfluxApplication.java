package com.kevinpina;

import com.kevinpina.models.dao.ProductDao;
import com.kevinpina.models.documents.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import reactor.core.publisher.Flux;

import java.util.Date;

@SpringBootApplication
public class SpringBootWebfluxApplication implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(SpringBootWebfluxApplication.class);

	@Autowired
	private ProductDao productDao;

	@Autowired
	private ReactiveMongoTemplate reactiveMongoTemplate;

	public static void main(String[] args) {
		SpringApplication.run(SpringBootWebfluxApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {

		// Dropping collection
		reactiveMongoTemplate.dropCollection("product")
			.subscribe();

		// Inserting data
		Flux.just(new Product("Raspberry Pi 3", 84.99f),
				new Product("Asus Thinker", 129f),
				new Product("Orange Pi 4", 112.99f),
				new Product("Nipogi 16 Ram, Ryzen 7", 385.99f),
				new Product("HP Tower 64 GB, i7", 270.99f))
			// .flatMap(product -> productDao.save(product)) // .flatMap(productDao::save)
			.flatMap(product -> {
					product.setCreateAt(new Date());
					return productDao.save(product);
				})
			.subscribe(product ->  log.info("product saved: " + product));

	}
}
