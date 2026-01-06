package com.realestate.service;

import com.realestate.model.Property;
import com.realestate.repository.RdfRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Optional;

@Singleton
public class PropertyService {

    @Inject
    private RdfRepository rdfRepository;

    public Property createProperty(Property property) {
        rdfRepository.saveProperty(property);
        return property;
    }

    public Optional<Property> getPropertyById(String id) {
        return rdfRepository.findPropertyById(id);
    }

    public List<Property> getAllProperties() {
        return rdfRepository.findAllProperties();
    }

    public List<Property> getPropertiesByCity(String cityId) {
        return rdfRepository.findPropertiesByCity(cityId);
    }

    public void updateProperty(String id, Property property) {
        property.setId(id);
        rdfRepository.saveProperty(property);
    }

    public void deleteProperty(String id) {
        rdfRepository.deleteProperty(id);
    }
}