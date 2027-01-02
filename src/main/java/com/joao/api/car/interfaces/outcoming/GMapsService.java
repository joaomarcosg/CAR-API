package com.joao.api.car.interfaces.outcoming;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.joao.api.car.domain.InvalidAddressException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.OptionalInt;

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

    /**
     * Returns the travel time in seconds, or empty if the destination can't be found or reached.
     *
     * @throws InvalidAddressException if the origin can't be found
     */
    public OptionalInt getTravelTimeInSeconds(String origin, String destination) {

        if (origin == null || origin.isBlank()) {
            throw new InvalidAddressException(origin);
        }
        if (destination == null || destination.isBlank()) {
            return OptionalInt.empty();
        }

        String json = restClient.get()
                .uri(GMAPS_TEMPLATE, origin, destination, appKey)
                .retrieve()
                .body(String.class);

        if (json == null) {
            throw new IllegalStateException("Google Maps request failed: empty response");
        }

        DocumentContext document = JsonPath.parse(json);

        String status = document.read("$.status");
        if ("NOT_FOUND".equals(status)) {
            // Waypoints come in request order, so the first one is the origin
            List<String> originStatus = document.read("$.geocoded_waypoints[:1].geocoder_status");
            if (!originStatus.contains("OK")) {
                throw new InvalidAddressException(origin);
            }
            return OptionalInt.empty();
        }
        if ("ZERO_RESULTS".equals(status)) {
            return OptionalInt.empty();
        }
        if (!"OK".equals(status)) {
            throw new IllegalStateException("Google Maps request failed: " + status);
        }

        List<Integer> durations = document.read("$.routes[*].legs[*].duration.value");
        return durations.stream().mapToInt(Integer::intValue).min();
    }

}
