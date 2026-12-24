package com.joao.api.car.interfaces.outcoming;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class GMapsService {

    private final String appKey;
    private final RestClient restClient;

    private static final String GMAPS_TEMPLATE =
            "https://maps.googleapis.com/maps/api/directions/json?origin={origin}&destination={destination}&key={key}";

    public GMapsService(@Value("${google.maps.api-key}") String apiKey, RestClient.Builder builder) {
        this.appKey = apiKey;
        this.restClient = builder.build();
    }

    public Integer getDistanceBetweenAddresses(String addressOne, String addressTwo) {

        String json = restClient.get()
                .uri(GMAPS_TEMPLATE, addressOne, addressTwo, appKey)
                .retrieve()
                .body(String.class);

        if (json == null) {
            throw new IllegalStateException("Google Maps request failed: empty response");
        }

        DocumentContext document = JsonPath.parse(json);

        String status = document.read("$.status");
        if (!"OK".equals(status)) {
            throw new IllegalStateException("Google Maps request failed: " + status);
        }

        List<Integer> distances = document.read("$.routes[*].legs[*].distance.value");
        return distances.stream().min(Integer::compareTo).orElse(Integer.MAX_VALUE);
    }

}
