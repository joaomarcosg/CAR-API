package com.joao.api.car.interfaces;

import com.joao.api.car.domain.TravelRequest;
import com.joao.api.car.domain.TravelService;
import com.joao.api.car.interfaces.input.TravelRequestInput;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Service
@RestController
@RequestMapping(path = "/travelRequests", produces = MediaType.APPLICATION_JSON_VALUE)
public class TravelRequestAPI {

    @Autowired
    TravelService travelService;

    @PostMapping
    public void makeTravelRequest(@RequestBody TravelRequestInput travelRequest){
        travelService.saveTravelRequest(travelRequest);
    }

}
