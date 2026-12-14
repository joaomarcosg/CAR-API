package com.joao.api.car.interfaces.output;

import com.joao.api.car.domain.Passenger;
import com.joao.api.car.domain.TravelRequestStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TravelRequestOutput {
    Long id;
    Passenger passenger;
    String origin;
    String destination;
    TravelRequestStatus status;
    LocalDateTime creationDate;
}
