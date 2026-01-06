package com.realestate.controller;

import com.realestate.model.Property;
import com.realestate.service.PropertyService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;

import javax.validation.Valid;
import java.util.List;

@Controller("/properties")
public class PropertyController {

    @Inject
    private PropertyService propertyService;

    @Get
    public List<Property> getAllProperties() {
        return propertyService.getAllProperties();
    }

    @Get("/{id}")
    public HttpResponse<Property> getProperty(@PathVariable String id) {
        return propertyService.getPropertyById(id)
                .map(HttpResponse::ok)
                .orElse(HttpResponse.notFound());
    }

    @Get("/city/{cityId}")
    public List<Property> getPropertiesByCity(@PathVariable String cityId) {
        return propertyService.getPropertiesByCity(cityId);
    }

    @Post
    public HttpResponse<Property> createProperty(@Body @Valid Property property) {
        Property created = propertyService.createProperty(property);
        return HttpResponse.created(created);
    }

    @Put("/{id}")
    public HttpResponse<Void> updateProperty(@PathVariable String id, @Body @Valid Property property) {
        if (propertyService.updateProperty(id, property)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }

    @Delete("/{id}")
    public HttpResponse<Void> deleteProperty(@PathVariable String id) {
        if (propertyService.deleteProperty(id)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }
}