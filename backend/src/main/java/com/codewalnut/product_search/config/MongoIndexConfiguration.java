package com.codewalnut.product_search.config;

import com.codewalnut.product_search.model.Product;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class MongoIndexConfiguration {

    public MongoIndexConfiguration(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps(Product.class).ensureIndex(
                new Index()
                        .on("active", Sort.Direction.ASC)
                        .on("nameKey", Sort.Direction.ASC)
                        .on("_id", Sort.Direction.ASC)
                        .named("active_nameKey_id_idx")
        );

        mongoTemplate.indexOps(Product.class).ensureIndex(
                new Index()
                        .on("active", Sort.Direction.ASC)
                        .on("category", Sort.Direction.ASC)
                        .on("nameKey", Sort.Direction.ASC)
                        .on("_id", Sort.Direction.ASC)
                        .named("active_category_nameKey_id_idx")
        );
    }
}
