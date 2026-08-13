package com.uber.matchingservice.service;

import com.uber.matchingservice.client.LocationServiceClient;
import com.uber.matchingservice.dto.NearByDriverResponse;
import com.uber.matchingservice.event.RideMatchedEvent;
import com.uber.matchingservice.event.RideRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class MatchingService {
    private  final LocationServiceClient locationServiceClient;
    private  final KafkaTemplate<String, RideMatchedEvent>  kafkaTemplate;

    private static  final  String RIDE_MATCHED_TOPIC = "ride.matched";
    private static  final  double DEFAULT_SEARCH_RADIUS_KM = 5.0;

    /**
     * Main matching algorithm
     * called when RideRequestedEvent is consumed form kafka
     * @param event
     *
     * Steps:
     * Step 1. Ask location service for nearby drivers
     * Step 2: score each driver and pick the best
     */
    public  void matchDriverForRide(RideRequestedEvent event){
        List<NearByDriverResponse> nearByDrivers = locationServiceClient.getNearByDrivers(
                event.getPickupLatitude(),
                event.getPickupLongitude(),
                DEFAULT_SEARCH_RADIUS_KM
        );
        if(nearByDrivers.isEmpty()){
            log.warn("No drivers found.");
            return;
        }

        // Step 2: score each driver and pick the best
        Optional<NearByDriverResponse> bestDriver = findBestDriver(nearByDrivers);
        if(bestDriver.isEmpty()){
            log.warn("Could not find suitable driver for ride.");
        }

        NearByDriverResponse assignedDriver = bestDriver.get();

        // Step 3: Publish RideMatchedEvent to kafka
        RideMatchedEvent matchedEvent = new RideMatchedEvent(
                event.getRideID(),
                event.getRiderId(),
                assignedDriver.getDriverId(),
                assignedDriver.getLatitude(),
                assignedDriver.getLongitude(),
                assignedDriver.getDistanceInKm()
        );

        kafkaTemplate.send(RIDE_MATCHED_TOPIC,event.getRideID(),matchedEvent);
        log.info("RideMatchedEvent published.");
    }

    /**
     * Driver Scoring Algorithm
     * Distance:70%
     * Rating:30%
     * Add 0.1 to avoid divide by zero error
     * Score =( (1/distance) * distanceWeight + 0.1)+ rating * ratingWeight
     * @param drivers
     * @return
     */
    private  Optional<NearByDriverResponse> findBestDriver(
            List<NearByDriverResponse> drivers){
   double distanceWeight = 0.7;
   double ratingWeight = 0.3;

   return  drivers.stream()
           .max(Comparator.comparingDouble(driver -> {
           //Distance score: closer = higher score
               // Add 0.1 to avoid  divide by zero
               double distanceScore = 1.0/(driver.getDistanceInKm()+0.1);

               // Simulated rating between 4.0 to 5.0
               // In production fetch from driver service

               double simulatedRating = 4.0+ Math.random();

               //final weighted score
               return (distanceScore * distanceWeight) + (simulatedRating * ratingWeight);
           }));
    }
}
