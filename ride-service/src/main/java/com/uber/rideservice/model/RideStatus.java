package com.uber.rideservice.model;
    /**
     * FLOW:
     * REQUESTED -> MATCHING -> DRIVER ARRIVING
     * -> RIDE_STARTED -> COMPLETED ->
     * CANCELLED (Can happen at multiple stages)
     */
    public enum RideStatus {
        REQUESTED,
        MATCHING,
        ACCEPTED,
        DRIVER_ARRIVING,
        RIDE_STARTED,
        COMPLETED,
        CANCELLED
}
