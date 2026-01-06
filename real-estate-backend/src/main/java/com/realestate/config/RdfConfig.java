package com.realestate.config;

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Configuration;
import io.micronaut.context.annotation.Value;
import org.apache.jena.query.Dataset;
import org.apache.jena.tdb.TDBFactory;

@Configuration
public class RdfConfig {

    @Value("${rdf.location}")
    private String location;

    @Bean
    public Dataset dataset() {
        return TDBFactory.createDataset(location);
    }
}