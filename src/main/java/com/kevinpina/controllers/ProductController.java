package com.kevinpina.controllers;

import com.kevinpina.models.dao.ProductDao;
import com.kevinpina.models.documents.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Collation;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.thymeleaf.spring6.context.webflux.ReactiveDataDriverContextVariable;
import reactor.core.publisher.Flux;

import java.time.Duration;

@Controller
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductDao productDao;

    @Autowired
    private ReactiveMongoTemplate mongoTemplate;

    @GetMapping({"/list", "/"})
    private String listProduct(Model model) {
        Flux<Product> products = productDao.findAll();

        model.addAttribute("products", products);
        model.addAttribute("title", "List All Products");

        return "list";
    }

    @GetMapping("/list-datadriver1")
    private String listDataDriver1(Model model) {
        Collation collation = Collation.of("en");
        Query query = new Query().collation(collation);

        // Flux<Product> products = mongoTemplate.find(query, Product.class);

        Flux<Product> products = mongoTemplate.find(query, Product.class)
                .map(product -> {
                    product.setName(product.getName().toUpperCase());
                    return product;
                })
                .delayElements(Duration.ofSeconds(1)); // list.html is delayed 1 second per each product

        // products.subscribe(product -> log.info(product.getName()));

        model.addAttribute("products", products);
        model.addAttribute("title", "List All Products");

        return "list";
    }

    /**
     * This method is used to work with Backpressure with Flux and Thymeleaf.
     * In this case the Buffer is configured in amount of Elements (2 in this case) instead of number Bytes.
     */
    @GetMapping("/list-datadriver2")
    private String listDataDriver2(Model model) {
        Collation collation = Collation.of("en");
        Query query = new Query().collation(collation);

        Flux<Product> products = mongoTemplate.find(query, Product.class)
                .map(product -> {
                    product.setName(product.getName().toUpperCase());
                    return product;
                })
                .delayElements(Duration.ofSeconds(1)); // list.html is delayed 1 second per every 2 product, defined 2 elements below

        model.addAttribute("products", new ReactiveDataDriverContextVariable(products, 2)); // Buffer with amount of elements 2
        model.addAttribute("title", "List All Products");

        return "list";
    }

    /**
     * Chunked is ideal for a lot of data.
     */
    @GetMapping("/list-full")
    private String listFull(Model model) {
        Collation collation = Collation.of("en");
        Query query = new Query().collation(collation);

        Flux<Product> products = mongoTemplate.find(query, Product.class)
                .map(product -> {
                    product.setName(product.getName().toUpperCase());
                    return product;
                })
                .repeat(5000); // Repeating 5000 times the current Flux.


        model.addAttribute("products", products);
        model.addAttribute("title", "List All Products");

        return "list";
    }

    /**
     * Chunked is ideal for a lot of data.
     */
    @GetMapping("/list-chunked")
    private String listChunked(Model model) {
        Collation collation = Collation.of("en");
        Query query = new Query().collation(collation);

        Flux<Product> products = mongoTemplate.find(query, Product.class)
                .map(product -> {
                    product.setName(product.getName().toUpperCase());
                    return product;
                })
                .repeat(5000); // Repeating 5000 times the current Flux.


        model.addAttribute("products", products);
        model.addAttribute("title", "List All Products");

        return "list-chunked";
    }

}
