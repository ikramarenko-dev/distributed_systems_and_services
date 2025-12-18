package com.gd.microservices.utils;

import com.gd.microservices.model.Product;
import com.gd.microservices.repository.CatalogRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
@RequiredArgsConstructor
public class DataLoader {

    private final CatalogRepository repository;
    private final Logger log = Logger.getLogger(DataLoader.class.getName());
    private static final int MAX_PRODUCTS = 1000;

    @EventListener(ApplicationReadyEvent.class)
    public void load() {
        try {
            ClassPathResource r = new ClassPathResource("jcpenney_com-ecommerce_sample.csv");
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(r.getInputStream(), StandardCharsets.UTF_8))) {

                CSVParser parser = CSVFormat.DEFAULT
                        .withFirstRecordAsHeader()
                        .withTrim()
                        .parse(reader);

                List<Product> products = new ArrayList<>();
                int count = 0;

                for (CSVRecord rec : parser) {
                    if (count >= MAX_PRODUCTS) break; // ✅ stop after 1000

                    Product p = new Product();
                    p.setUniqId(rec.get("uniq_id"));
                    p.setSku(rec.get("sku"));
                    p.setNameTitle(rec.get("name_title"));
                    p.setDescription(rec.get("description"));

                    try {
                        String lp = rec.get("list_price");
                        p.setListPrice(lp == null || lp.isBlank() ? null : new BigDecimal(lp));
                    } catch (Exception ignored) {
                    }

                    try {
                        String sp = rec.get("sale_price");
                        p.setSalePrice(sp == null || sp.isBlank() ? null : new BigDecimal(sp));
                    } catch (Exception ignored) {
                    }

                    p.setCategory(rec.get("category"));
                    p.setCategoryTree(rec.get("category_tree"));
                    p.setAverageProductRating(rec.get("average_product_rating"));
                    p.setProductUrl(rec.get("product_url"));
                    p.setProductImageUrls(rec.get("product_image_urls"));
                    p.setBrand(rec.get("brand"));

                    try {
                        String tnr = rec.get("total_number_reviews");
                        p.setTotalNumberReviews(tnr == null || tnr.isBlank() ? null : Integer.valueOf(tnr));
                    } catch (Exception ignored) {
                    }

                    products.add(p);
                    count++;

                    if (count % 200 == 0) log.info("Loaded products: " + count);
                }

                repository.saveAll(products);
                log.info("✅ Finished loading " + count + " products into H2 database");
            }

        } catch (Exception ex) {
            log.log(Level.SEVERE, "❌ Failed to load product CSV", ex);
        }
    }
}

