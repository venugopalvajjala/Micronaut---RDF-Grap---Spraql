package com.realestate.controller;

import com.realestate.model.Amenity;
import com.realestate.service.AmenityService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;

import javax.validation.Valid;
import java.util.List;

@Controller("/amenities")
public class AmenityController {

    @Inject
    private AmenityService amenityService;

    @Get
    public List<Amenity> getAllAmenities() {
        return amenityService.getAllAmenities();
    }

    @Get("/{id}")
    public HttpResponse<Amenity> getAmenity(@PathVariable String id) {
        return amenityService.getAmenityById(id)
                .map(HttpResponse::ok)
                .orElse(HttpResponse.notFound());
    }

    @Post
    public HttpResponse<Amenity> createAmenity(@Body @Valid Amenity amenity) {
        Amenity created = amenityService.createAmenity(amenity);
        return HttpResponse.created(created);
    }

    @Put("/{id}")
    public HttpResponse<Void> updateAmenity(@PathVariable String id, @Body @Valid Amenity amenity) {
        if (amenityService.updateAmenity(id, amenity)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }

    @Delete("/{id}")
    public HttpResponse<Void> deleteAmenity(@PathVariable String id) {
        if (amenityService.deleteAmenity(id)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }
}