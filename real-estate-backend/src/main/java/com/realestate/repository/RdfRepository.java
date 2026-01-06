package com.realestate.repository;

import com.realestate.model.*;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.*;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.system.Txn;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@jakarta.inject.Singleton
public class RdfRepository {

    private static final String NS = "http://realestate.org/";

    @Inject
    private Dataset dataset;

    // Property CRUD
    public void saveProperty(Property property) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource propRes = model.createResource(NS + "property/" + property.getId());
            propRes.addProperty(RDF.type, model.createResource(NS + "Property"));
            propRes.addProperty(model.createProperty(NS + "name"), property.getName());
            if (property.getDescription() != null) {
                propRes.addProperty(model.createProperty(NS + "description"), property.getDescription());
            }
            propRes.addProperty(model.createProperty(NS + "price"), model.createTypedLiteral(property.getPrice()));
            propRes.addProperty(model.createProperty(NS + "hasCity"), model.createResource(NS + "city/" + property.getCityId()));
            propRes.addProperty(model.createProperty(NS + "hasAgent"), model.createResource(NS + "agent/" + property.getAgentId()));
            if (property.getAmenityIds() != null) {
                for (String amenityId : property.getAmenityIds()) {
                    propRes.addProperty(model.createProperty(NS + "hasAmenity"), model.createResource(NS + "amenity/" + amenityId));
                }
            }
        });
    }

    public Optional<Property> findPropertyById(String id) {
        return Txn.calculateRead(dataset, () -> {
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?name ?desc ?price ?cityId ?agentId WHERE { <" + NS + "property/" + id + "> <" + NS + "name> ?name ; <" + NS + "price> ?price ; <" + NS + "hasCity> ?city ; <" + NS + "hasAgent> ?agent . OPTIONAL { <" + NS + "property/" + id + "> <" + NS + "description> ?desc } }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                if (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    Property prop = new Property();
                    prop.setId(id);
                    prop.setName(soln.getLiteral("name").getString());
                    if (soln.contains("desc")) {
                        prop.setDescription(soln.getLiteral("desc").getString());
                    }
                    prop.setPrice(soln.getLiteral("price").getDouble());
                    prop.setCityId(extractId(soln.getResource("city").getURI()));
                    prop.setAgentId(extractId(soln.getResource("agent").getURI()));
                    // Amenities would need another query
                    return Optional.of(prop);
                }
            }
            return Optional.empty();
        });
    }

    public List<Property> findAllProperties() {
        return Txn.calculateRead(dataset, () -> {
            List<Property> properties = new ArrayList<>();
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?id ?name ?desc ?price ?cityId ?agentId WHERE { ?prop <" + NS + "name> ?name ; <" + NS + "price> ?price ; <" + NS + "hasCity> ?city ; <" + NS + "hasAgent> ?agent . OPTIONAL { ?prop <" + NS + "description> ?desc } BIND(STRAFTER(STR(?prop), '" + NS + "property/') AS ?id) }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                while (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    Property prop = new Property();
                    prop.setId(soln.getLiteral("id").getString());
                    prop.setName(soln.getLiteral("name").getString());
                    if (soln.contains("desc")) {
                        prop.setDescription(soln.getLiteral("desc").getString());
                    }
                    prop.setPrice(soln.getLiteral("price").getDouble());
                    prop.setCityId(extractId(soln.getResource("city").getURI()));
                    prop.setAgentId(extractId(soln.getResource("agent").getURI()));
                    properties.add(prop);
                }
            }
            return properties;
        });
    }

    public void deleteProperty(String id) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource propRes = model.getResource(NS + "property/" + id);
            model.removeAll(propRes, null, null);
            model.removeAll(null, null, propRes);
        });
    }

    // Similar methods for City, Agent, Amenity

    public void saveCity(City city) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource cityRes = model.createResource(NS + "city/" + city.getId());
            cityRes.addProperty(RDF.type, model.createResource(NS + "City"));
            cityRes.addProperty(model.createProperty(NS + "name"), city.getName());
            cityRes.addProperty(model.createProperty(NS + "country"), city.getCountry());
        });
    }

    public Optional<City> findCityById(String id) {
        return Txn.calculateRead(dataset, () -> {
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?name ?country WHERE { <" + NS + "city/" + id + "> <" + NS + "name> ?name ; <" + NS + "country> ?country }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                if (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    City city = new City();
                    city.setId(id);
                    city.setName(soln.getLiteral("name").getString());
                    city.setCountry(soln.getLiteral("country").getString());
                    return Optional.of(city);
                }
            }
            return Optional.empty();
        });
    }

    public List<City> findAllCities() {
        return Txn.calculateRead(dataset, () -> {
            List<City> cities = new ArrayList<>();
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?id ?name ?country WHERE { ?city <" + NS + "name> ?name ; <" + NS + "country> ?country . BIND(STRAFTER(STR(?city), '" + NS + "city/') AS ?id) }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                while (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    City city = new City();
                    city.setId(soln.getLiteral("id").getString());
                    city.setName(soln.getLiteral("name").getString());
                    city.setCountry(soln.getLiteral("country").getString());
                    cities.add(city);
                }
            }
            return cities;
        });
    }

    public void deleteCity(String id) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource cityRes = model.getResource(NS + "city/" + id);
            model.removeAll(cityRes, null, null);
            model.removeAll(null, null, cityRes);
        });
    }

    // Agent
    public void saveAgent(Agent agent) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource agentRes = model.createResource(NS + "agent/" + agent.getId());
            agentRes.addProperty(RDF.type, model.createResource(NS + "Agent"));
            agentRes.addProperty(model.createProperty(NS + "name"), agent.getName());
            agentRes.addProperty(model.createProperty(NS + "email"), agent.getEmail());
            agentRes.addProperty(model.createProperty(NS + "phone"), agent.getPhone());
        });
    }

    public Optional<Agent> findAgentById(String id) {
        return Txn.calculateRead(dataset, () -> {
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?name ?email ?phone WHERE { <" + NS + "agent/" + id + "> <" + NS + "name> ?name ; <" + NS + "email> ?email ; <" + NS + "phone> ?phone }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                if (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    Agent agent = new Agent();
                    agent.setId(id);
                    agent.setName(soln.getLiteral("name").getString());
                    agent.setEmail(soln.getLiteral("email").getString());
                    agent.setPhone(soln.getLiteral("phone").getString());
                    return Optional.of(agent);
                }
            }
            return Optional.empty();
        });
    }

    public List<Agent> findAllAgents() {
        return Txn.calculateRead(dataset, () -> {
            List<Agent> agents = new ArrayList<>();
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?id ?name ?email ?phone WHERE { ?agent <" + NS + "name> ?name ; <" + NS + "email> ?email ; <" + NS + "phone> ?phone . BIND(STRAFTER(STR(?agent), '" + NS + "agent/') AS ?id) }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                while (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    Agent agent = new Agent();
                    agent.setId(soln.getLiteral("id").getString());
                    agent.setName(soln.getLiteral("name").getString());
                    agent.setEmail(soln.getLiteral("email").getString());
                    agent.setPhone(soln.getLiteral("phone").getString());
                    agents.add(agent);
                }
            }
            return agents;
        });
    }

    public void deleteAgent(String id) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource agentRes = model.getResource(NS + "agent/" + id);
            model.removeAll(agentRes, null, null);
            model.removeAll(null, null, agentRes);
        });
    }

    // Amenity
    public void saveAmenity(Amenity amenity) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource amenityRes = model.createResource(NS + "amenity/" + amenity.getId());
            amenityRes.addProperty(RDF.type, model.createResource(NS + "Amenity"));
            amenityRes.addProperty(model.createProperty(NS + "name"), amenity.getName());
            if (amenity.getDescription() != null) {
                amenityRes.addProperty(model.createProperty(NS + "description"), amenity.getDescription());
            }
        });
    }

    public Optional<Amenity> findAmenityById(String id) {
        return Txn.calculateRead(dataset, () -> {
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?name ?desc WHERE { <" + NS + "amenity/" + id + "> <" + NS + "name> ?name . OPTIONAL { <" + NS + "amenity/" + id + "> <" + NS + "description> ?desc } }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                if (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    Amenity amenity = new Amenity();
                    amenity.setId(id);
                    amenity.setName(soln.getLiteral("name").getString());
                    if (soln.contains("desc")) {
                        amenity.setDescription(soln.getLiteral("desc").getString());
                    }
                    return Optional.of(amenity);
                }
            }
            return Optional.empty();
        });
    }

    public List<Amenity> findAllAmenities() {
        return Txn.calculateRead(dataset, () -> {
            List<Amenity> amenities = new ArrayList<>();
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?id ?name ?desc WHERE { ?amenity <" + NS + "name> ?name . OPTIONAL { ?amenity <" + NS + "description> ?desc } . BIND(STRAFTER(STR(?amenity), '" + NS + "amenity/') AS ?id) }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                while (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    Amenity amenity = new Amenity();
                    amenity.setId(soln.getLiteral("id").getString());
                    amenity.setName(soln.getLiteral("name").getString());
                    if (soln.contains("desc")) {
                        amenity.setDescription(soln.getLiteral("desc").getString());
                    }
                    amenities.add(amenity);
                }
            }
            return amenities;
        });
    }

    public void deleteAmenity(String id) {
        Txn.executeWrite(dataset, () -> {
            Model model = dataset.getDefaultModel();
            Resource amenityRes = model.getResource(NS + "amenity/" + id);
            model.removeAll(amenityRes, null, null);
            model.removeAll(null, null, amenityRes);
        });
    }

    // Query properties by city
    public List<Property> findPropertiesByCity(String cityId) {
        return Txn.calculateRead(dataset, () -> {
            List<Property> properties = new ArrayList<>();
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    "SELECT ?id ?name ?desc ?price ?agentId WHERE { ?prop <" + NS + "name> ?name ; <" + NS + "price> ?price ; <" + NS + "hasCity> <" + NS + "city/" + cityId + "> ; <" + NS + "hasAgent> ?agent . OPTIONAL { ?prop <" + NS + "description> ?desc } BIND(STRAFTER(STR(?prop), '" + NS + "property/') AS ?id) }",
                    dataset)) {
                ResultSet results = qexec.execSelect();
                while (results.hasNext()) {
                    QuerySolution soln = results.nextSolution();
                    Property prop = new Property();
                    prop.setId(soln.getLiteral("id").getString());
                    prop.setName(soln.getLiteral("name").getString());
                    if (soln.contains("desc")) {
                        prop.setDescription(soln.getLiteral("desc").getString());
                    }
                    prop.setPrice(soln.getLiteral("price").getDouble());
                    prop.setCityId(cityId);
                    prop.setAgentId(extractId(soln.getResource("agent").getURI()));
                    properties.add(prop);
                }
            }
            return properties;
        });
    }

    private String extractId(String uri) {
        return uri.substring(uri.lastIndexOf('/') + 1);
    }
}