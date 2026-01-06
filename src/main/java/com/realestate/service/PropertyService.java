package com.realestate.service;

import com.realestate.model.Property;
import com.realestate.repository.RDFRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class PropertyService {

    @Inject
    private RDFRepository rdfRepository;

    private static final String BASE_URI = "http://realestate.org/";

    public List<Property> getAllProperties() {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?id ?name ?description ?price ?cityId ?agentId WHERE { " +
                       "?property a :Property ; " +
                       ":id ?id ; " +
                       ":name ?name ; " +
                       "OPTIONAL { ?property :description ?description } ; " +
                       ":price ?price ; " +
                       ":hasCity ?city . " +
                       "?city :id ?cityId . " +
                       ":hasAgent ?agent . " +
                       "?agent :id ?agentId " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        List<Property> properties = new ArrayList<>();
        while (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            Property property = new Property();
            property.setId(soln.getLiteral("id").getString());
            property.setName(soln.getLiteral("name").getString());
            if (soln.contains("description")) {
                property.setDescription(soln.getLiteral("description").getString());
            }
            property.setPrice(soln.getLiteral("price").getDouble());
            property.setCityId(soln.getLiteral("cityId").getString());
            property.setAgentId(soln.getLiteral("agentId").getString());
            // For amenities, separate query or complex SPARQL
            property.setAmenityIds(getAmenityIdsForProperty(property.getId()));
            properties.add(property);
        }
        return properties;
    }

    private List<String> getAmenityIdsForProperty(String propertyId) {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?amenityId WHERE { " +
                       "<" + BASE_URI + "property/" + propertyId + "> :hasAmenity ?amenity . " +
                       "?amenity :id ?amenityId " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        List<String> amenityIds = new ArrayList<>();
        while (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            amenityIds.add(soln.getLiteral("amenityId").getString());
        }
        return amenityIds;
    }

    public Optional<Property> getPropertyById(String id) {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?name ?description ?price ?cityId ?agentId WHERE { " +
                       "<" + BASE_URI + "property/" + id + "> a :Property ; " +
                       ":name ?name ; " +
                       "OPTIONAL { <" + BASE_URI + "property/" + id + "> :description ?description } ; " +
                       ":price ?price ; " +
                       ":hasCity ?city . " +
                       "?city :id ?cityId . " +
                       ":hasAgent ?agent . " +
                       "?agent :id ?agentId " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        if (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            Property property = new Property();
            property.setId(id);
            property.setName(soln.getLiteral("name").getString());
            if (soln.contains("description")) {
                property.setDescription(soln.getLiteral("description").getString());
            }
            property.setPrice(soln.getLiteral("price").getDouble());
            property.setCityId(soln.getLiteral("cityId").getString());
            property.setAgentId(soln.getLiteral("agentId").getString());
            property.setAmenityIds(getAmenityIdsForProperty(id));
            return Optional.of(property);
        }
        return Optional.empty();
    }

    public Property createProperty(Property property) {
        String insert = "PREFIX : <" + BASE_URI + "> " +
                        "INSERT DATA { " +
                        "<" + BASE_URI + "property/" + property.getId() + "> a :Property ; " +
                        ":id \"" + property.getId() + "\" ; " +
                        ":name \"" + property.getName() + "\" ; " +
                        (property.getDescription() != null ? ":description \"" + property.getDescription() + "\" ; " : "") +
                        ":price \"" + property.getPrice() + "\"^^xsd:double ; " +
                        ":hasCity <" + BASE_URI + "city/" + property.getCityId() + "> ; " +
                        ":hasAgent <" + BASE_URI + "agent/" + property.getAgentId() + "> " +
                        "}";

        rdfRepository.executeUpdate(insert);

        // Add amenities
        if (property.getAmenityIds() != null) {
            for (String amenityId : property.getAmenityIds()) {
                String amenityInsert = "PREFIX : <" + BASE_URI + "> " +
                                       "INSERT DATA { " +
                                       "<" + BASE_URI + "property/" + property.getId() + "> :hasAmenity <" + BASE_URI + "amenity/" + amenityId + "> " +
                                       "}";
                rdfRepository.executeUpdate(amenityInsert);
            }
        }

        return property;
    }

    public boolean updateProperty(String id, Property property) {
        deleteProperty(id);
        createProperty(property);
        return true;
    }

    public boolean deleteProperty(String id) {
        String delete = "PREFIX : <" + BASE_URI + "> " +
                        "DELETE WHERE { " +
                        "<" + BASE_URI + "property/" + id + "> ?p ?o " +
                        "}";

        rdfRepository.executeUpdate(delete);
        return true;
    }

    // Example SPARQL query: properties by city
    public List<Property> getPropertiesByCity(String cityId) {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?id ?name ?description ?price ?agentId WHERE { " +
                       "?property a :Property ; " +
                       ":id ?id ; " +
                       ":name ?name ; " +
                       "OPTIONAL { ?property :description ?description } ; " +
                       ":price ?price ; " +
                       ":hasCity <" + BASE_URI + "city/" + cityId + "> ; " +
                       ":hasAgent ?agent . " +
                       "?agent :id ?agentId " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        List<Property> properties = new ArrayList<>();
        while (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            Property property = new Property();
            property.setId(soln.getLiteral("id").getString());
            property.setName(soln.getLiteral("name").getString());
            if (soln.contains("description")) {
                property.setDescription(soln.getLiteral("description").getString());
            }
            property.setPrice(soln.getLiteral("price").getDouble());
            property.setCityId(cityId);
            property.setAgentId(soln.getLiteral("agentId").getString());
            property.setAmenityIds(getAmenityIdsForProperty(property.getId()));
            properties.add(property);
        }
        return properties;
    }
}