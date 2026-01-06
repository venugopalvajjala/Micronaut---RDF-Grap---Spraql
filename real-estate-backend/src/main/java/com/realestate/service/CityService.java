package com.realestate.service;

import com.realestate.model.City;
import com.realestate.repository.RdfRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Optional;

@Singleton
public class CityService {

    @Inject
    private RdfRepository rdfRepository;

    public City createCity(City city) {
        rdfRepository.saveCity(city);
        return city;
    }

    public Optional<City> getCityById(String id) {
        return rdfRepository.findCityById(id);
    }

    public List<City> getAllCities() {
        return rdfRepository.findAllCities();
    }

    public void updateCity(String id, City city) {
        city.setId(id);
        rdfRepository.saveCity(city);
    }

    public void deleteCity(String id) {
        rdfRepository.deleteCity(id);
    }
}