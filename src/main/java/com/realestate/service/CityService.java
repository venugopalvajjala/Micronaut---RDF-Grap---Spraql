package com.realestate.service;

import com.realestate.model.City;
import com.realestate.repository.RDFRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class CityService {

    @Inject
    private RDFRepository rdfRepository;

    private static final String BASE_URI = "http://realestate.org/";

    public List<City> getAllCities() {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?id ?name ?country WHERE { " +
                       "?city a :City ; " +
                       ":id ?id ; " +
                       ":name ?name ; " +
                       ":country ?country " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        List<City> cities = new ArrayList<>();
        while (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            City city = new City();
            city.setId(soln.getLiteral("id").getString());
            city.setName(soln.getLiteral("name").getString());
            city.setCountry(soln.getLiteral("country").getString());
            cities.add(city);
        }
        return cities;
    }

    public Optional<City> getCityById(String id) {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?name ?country WHERE { " +
                       "<" + BASE_URI + "city/" + id + "> a :City ; " +
                       ":name ?name ; " +
                       ":country ?country " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        if (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            City city = new City();
            city.setId(id);
            city.setName(soln.getLiteral("name").getString());
            city.setCountry(soln.getLiteral("country").getString());
            return Optional.of(city);
        }
        return Optional.empty();
    }

    public City createCity(City city) {
        String insert = "PREFIX : <" + BASE_URI + "> " +
                        "INSERT DATA { " +
                        "<" + BASE_URI + "city/" + city.getId() + "> a :City ; " +
                        ":id \"" + city.getId() + "\" ; " +
                        ":name \"" + city.getName() + "\" ; " +
                        ":country \"" + city.getCountry() + "\" " +
                        "}";

        rdfRepository.executeUpdate(insert);
        return city;
    }

    public boolean updateCity(String id, City city) {
        deleteCity(id);
        createCity(city);
        return true;
    }

    public boolean deleteCity(String id) {
        String delete = "PREFIX : <" + BASE_URI + "> " +
                        "DELETE WHERE { " +
                        "<" + BASE_URI + "city/" + id + "> ?p ?o " +
                        "}";

        rdfRepository.executeUpdate(delete);
        return true;
    }
}