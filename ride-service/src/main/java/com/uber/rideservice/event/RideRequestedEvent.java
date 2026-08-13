package com.uber.rideservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Evnet published to kafka when ride is requested
 *Matching service will consume this event
 * TOPIC : ride.requested
 */
@Data
@AllArgsConstructor
public class RideRequestedEvent {
    private  String rideId;
    private  String riderId;

    //PICKUP
    private  double pickupLatitude;
    private  double pickupLongitude;
    private  String pickupAddress;

    //DROP
    private  double dropLatitude;
    private  double dropLongitude;
    private String dropAddress;
}
