package com.uber.matchingservice.service;

import com.uber.matchingservice.event.RideMatchedEvent;
import com.uber.matchingservice.event.RideRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RideEventConsumer {
    private final  MatchingService matchingService;

    /**
     * Listens to ride.requested kafka topic
     * Triggered every time Ride Service published a new ride request.
     *
     * Flow:
     * Ride service -> Kafka(ride.requested) -> This consumer -> Matching Service
     */
    @KafkaListener(
            topics = "ride.requested",
            groupId = "matching-service-group"
    )
    public  void consumeRideRequestedEvent(RideRequestedEvent event){
        try{
            matchingService.matchDriverForRide(event);
        }
        catch (Exception e){
            log.error("Error processing ride request: {} - {}",event.getRideID(),e.getMessage());

            //In production send to dead letter queue for retry.
        }
    }
}
