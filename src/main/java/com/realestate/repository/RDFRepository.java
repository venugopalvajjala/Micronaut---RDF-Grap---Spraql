package com.realestate.repository;

import io.micronaut.context.annotation.Bean;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Singleton;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.tdb2.TDB2Factory;
import org.apache.jena.update.UpdateExecutionFactory;
import org.apache.jena.update.UpdateFactory;
import org.apache.jena.update.UpdateRequest;

@Singleton
public class RDFRepository {

    private Dataset dataset;

    @PostConstruct
    public void init() {
        // Use TDB2 for persistent storage
        dataset = TDB2Factory.connectDataset("realestate.tdb");
    }

    public Model getModel() {
        return dataset.getDefaultModel();
    }

    public void executeUpdate(String sparqlUpdate) {
        UpdateRequest update = UpdateFactory.create(sparqlUpdate);
        UpdateExecutionFactory.create(update, dataset).execute();
    }

    public ResultSet executeQuery(String sparqlQuery) {
        Query query = QueryFactory.create(sparqlQuery);
        try (QueryExecution qexec = QueryExecutionFactory.create(query, dataset)) {
            return ResultSetFactory.copyResults(qexec.execSelect());
        }
    }

    public void close() {
        if (dataset != null) {
            dataset.close();
        }
    }
}