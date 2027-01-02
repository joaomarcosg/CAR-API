package com.joao.api.car.interfaces.outcoming;

import com.joao.api.car.domain.InvalidAddressException;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GMapsServiceTests {

    @Test
    void returnsDurationInsteadOfDistance() {
        GMapsService service = serviceReturning("""
                {"status": "OK", "routes": [{"legs": [{"distance": {"value": 847}, "duration": {"value": 251}}]}]}""");

        assertEquals(OptionalInt.of(251), service.getTravelTimeInSeconds("a", "b"));
    }

    @Test
    void rejectsUnknownOrigin() {
        GMapsService service = serviceReturning("""
                {"status": "NOT_FOUND", "routes": [],
                 "geocoded_waypoints": [{"geocoder_status": "ZERO_RESULTS"}, {"geocoder_status": "OK"}]}""");

        assertThrows(InvalidAddressException.class, () -> service.getTravelTimeInSeconds("a", "b"));
    }

    @Test
    void returnsEmptyForUnknownDestination() {
        GMapsService service = serviceReturning("""
                {"status": "NOT_FOUND", "routes": [],
                 "geocoded_waypoints": [{"geocoder_status": "OK"}, {"geocoder_status": "ZERO_RESULTS"}]}""");

        assertEquals(OptionalInt.empty(), service.getTravelTimeInSeconds("a", "b"));
    }

    @Test
    void stillFailsOnOtherGoogleErrors() {
        GMapsService service = serviceReturning("""
                {"status": "REQUEST_DENIED", "routes": []}""");

        assertThrows(IllegalStateException.class, () -> service.getTravelTimeInSeconds("a", "b"));
    }

    private GMapsService serviceReturning(String json) {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer.bindTo(builder).build()
                .expect(anything())
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        return new GMapsService("test-key", builder);
    }
}
