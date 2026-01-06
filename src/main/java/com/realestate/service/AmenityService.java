package com.realestate.service;

import com.realestate.model.Amenity;
import com.realestate.repository.RDFRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class AmenityService {

    @Inject
    private RDFRepository rdfRepository;

    private static final String BASE_URI = "http://realestate.org/";

    public List<Amenity> getAllAmenities() {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?id ?name ?description WHERE { " +
                       "?amenity a :Amenity ; " +
                       ":id ?id ; " +
                       ":name ?name ; " +
                       "OPTIONAL { ?amenity :description ?description } " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        List<Amenity> amenities = new ArrayList<>();
        while (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            Amenity amenity = new Amenity();
            amenity.setId(soln.getLiteral("id").getString());
            amenity.setName(soln.getLiteral("name").getString());
            if (soln.contains("description")) {
                amenity.setDescription(soln.getLiteral("description").getString());
            }
            amenities.add(amenity);
        }
        return amenities;
    }

    public Optional<Amenity> getAmenityById(String id) {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?name ?description WHERE { " +
                       "<" + BASE_URI + "amenity/" + id + "> a :Amenity ; " +
                       ":name ?name ; " +
                       "OPTIONAL { <" + BASE_URI + "amenity/" + id + "> :description ?description } " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        if (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            Amenity amenity = new Amenity();
            amenity.setId(id);
            amenity.setName(soln.getLiteral("name").getString());
            if (soln.contains("description")) {
                amenity.setDescription(soln.getLiteral("description").getString());
            }
            return Optional.of(amenity);
        }
        return Optional.empty();
    }

    public Amenity createAmenity(Amenity amenity) {
        String insert = "PREFIX : <" + BASE_URI + "> " +
                        "INSERT DATA { " +
                        "<" + BASE_URI + "amenity/" + amenity.getId() + "> a :Amenity ; " +
                        ":id \"" + amenity.getId() + "\" ; " +
                        ":name \"" + amenity.getName() + "\" ; " +
                        (amenity.getDescription() != null ? ":description \"" + amenity.getDescription() + "\" ; " : "") +
                        "}";

        rdfRepository.executeUpdate(insert);
        return amenity;
    }

    public boolean updateAmenity(String id, Amenity amenity) {
        // First delete existing
        deleteAmenity(id);
        // Then insert new
        createAmenity(amenity);
        return true;
    }

    public boolean deleteAmenity(String id) {
        String delete = "PREFIX : <" + BASE_URI + "> " +
                        "DELETE WHERE { " +
                        "<" + BASE_URI + "amenity/" + id + "> ?p ?o " +
                        "}";

        rdfRepository.executeUpdate(delete);
        return true;
    }
}