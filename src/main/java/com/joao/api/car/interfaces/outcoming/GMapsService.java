package com.joao.api.car.interfaces.outcoming;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GMapsService {

    private final String apiKey;

    public GMapsService(@Value("${google.maps.api-key}") String apiKey) {
        this.apiKey = apiKey;
    }

    public Integer getDistanceBetweenAddresses(String addressOne, String addressTwo) {
        return 0;
    }

}
