package com.uber.rideservice.controller;

import com.uber.rideservice.dto.RideRequest;
import com.uber.rideservice.dto.RideResponse;
import com.uber.rideservice.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
@Slf4j
@RequiredArgsConstructor

public class RideController {
    private  final RideService rideService;

    // Rider Request a new ride
    @PostMapping("/request")
    public ResponseEntity<RideResponse> requestRide(
            @Valid @RequestBody RideRequest rideRequest){
         log.info("Ride request recived from rider:{}",rideRequest.getRiderId());
         return  ResponseEntity.status(HttpStatus.CREATED)
                 .body(rideService.requestRide(rideRequest));
    }

    @GetMapping("/{riderId}")
    public  ResponseEntity<RideResponse> getRideById(@PathVariable String riderId){
        return ResponseEntity.ok(rideService.getRideById(riderId));

    }
   @GetMapping("/rider/{riderId}")
    public  ResponseEntity<List<RideResponse>> getRidesByRider(
            @PathVariable String riderId ){
  return ResponseEntity.ok(rideService.getRidesByRider(riderId));
    }

    //Driver starts the ride
  @PutMapping("/{rideId}/start")
    public  ResponseEntity<RideResponse> startRide(
    @PathVariable String rideId){
    return ResponseEntity.ok(rideService.startRide(rideId));
    }

    @PutMapping("/{rideId}/complete")
    public  ResponseEntity<RideResponse> completeRide(
            @PathVariable String rideId){
    return  ResponseEntity.ok(rideService.completeRide(rideId));
    }

    @PutMapping("/{rideId}/cancel")
    public  ResponseEntity<RideResponse> cancelRide(
            @PathVariable String rideId){
        return  ResponseEntity.ok(rideService.cancelRide(rideId));
    }

}
