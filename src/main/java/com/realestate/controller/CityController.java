package com.realestate.controller;

import com.realestate.model.City;
import com.realestate.service.CityService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;

import javax.validation.Valid;
import java.util.List;

@Controller("/cities")
public class CityController {

    @Inject
    private CityService cityService;

    @Get
    public List<City> getAllCities() {
        return cityService.getAllCities();
    }

    @Get("/{id}")
    public HttpResponse<City> getCity(@PathVariable String id) {
        return cityService.getCityById(id)
                .map(HttpResponse::ok)
                .orElse(HttpResponse.notFound());
    }

    @Post
    public HttpResponse<City> createCity(@Body @Valid City city) {
        City created = cityService.createCity(city);
        return HttpResponse.created(created);
    }

    @Put("/{id}")
    public HttpResponse<Void> updateCity(@PathVariable String id, @Body @Valid City city) {
        if (cityService.updateCity(id, city)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }

    @Delete("/{id}")
    public HttpResponse<Void> deleteCity(@PathVariable String id) {
        if (cityService.deleteCity(id)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }
}