package com.uber.locationservice.controller;

import com.uber.locationservice.dto.DriverLocationRequest;
import com.uber.locationservice.dto.NearByDriverResponse;
import com.uber.locationservice.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/locations")
@Slf4j
@RequiredArgsConstructor
public class LocationController {
    private final LocationService locationService;

    // driver phone call this every 3 seconds
    @PostMapping("/drivers/update")
    public ResponseEntity<String>  updateDriverLocation(@RequestBody DriverLocationRequest driverLocationRequest ){
        locationService.updateDriverLocation(driverLocationRequest);
        return  ResponseEntity.ok("Driver Location updated");
    }

    // matching service call this when ride is requested
    @GetMapping("/drivers/nearby")
    public  ResponseEntity<List<NearByDriverResponse>>  getNearByDrivers(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam (defaultValue = "5.0") double radius){

        return  ResponseEntity.ok(locationService.findNearbyDrivers(latitude,longitude,radius));
    }
    //called when driver goes offline
    @DeleteMapping("/drivers/{driverId}")
    public  ResponseEntity<String> removeDriver(@PathVariable String driverId){
        locationService.removeDriver(driverId);
        return  ResponseEntity.ok("driver removed succsessfully");
    }
}
