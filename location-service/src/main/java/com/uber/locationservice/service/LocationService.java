package com.uber.locationservice.service;

import com.uber.locationservice.dto.DriverLocationRequest;
import com.uber.locationservice.dto.NearByDriverResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocationService {
    private  final RedisTemplate<String,String> redisTemplate;

    //resdis key for all driver locations
    private  static  final String DRIVERS_GEO_KEY = "drivers:locations";
    /**
     * update driver location  in redis
     * called every 3 seconds by drivers phone
     * Maps to redis GEOADD commmand
     */
    public  void updateDriverLocation(DriverLocationRequest driverLocationRequest){
        log.info("updating location for driver:{}",driverLocationRequest.getDriverId());
        //IMPORTANT: longitude FRIST, lattitude SECOND -GEO Spatial standard

        Point driverPoint = new Point(
                driverLocationRequest.getLongitude(),
                driverLocationRequest.getLatitude()
        );

        redisTemplate.opsForGeo().add(
                DRIVERS_GEO_KEY,
                driverPoint,
                driverLocationRequest.getDriverId()
        );
        log.info("location updated for driver:{}",driverLocationRequest.getDriverId());

    }

    /**
     *Find nearbu drivers within given radius
     * called by matching service on ride request
     * map to resdis GEORADIUS command
     */
    public List<NearByDriverResponse> findNearbyDrivers(
            double latitude,
            double longitude,
            double radiusInKm
    ){
        log.info("finding driver nearby lat:{} long:{} within radius:{}", latitude,longitude,radiusInKm);

        Circle searchArea = new Circle(
                new Point(longitude,latitude),
                new Distance(radiusInKm, Metrics.KILOMETERS)
        );

        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
                redisTemplate.opsForGeo().radius(
                        DRIVERS_GEO_KEY,
                        searchArea,
                        RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                                .includeCoordinates()
                                .includeDistance()
                                .sortAscending()
                                .limit(10)
                );

        List<NearByDriverResponse> nearbyDrivers = new ArrayList<>();

        if(results != null){
            results.getContent().forEach( result ->{
                RedisGeoCommands.GeoLocation<String> location = result.getContent();
                nearbyDrivers.add(new NearByDriverResponse(
                      location.getName(),
                      location.getPoint().getX(),
                        location.getPoint().getY(),
                        result.getDistance().getValue()
                ));
            } );
        }

        log.info("found {} drivers nearby",nearbyDrivers.size());
        return nearbyDrivers;
    }

    /**
     * remove driver when they go offline
     * maps to Reis ZREM commmand
     */

    public  void removeDriver(String driverId){
        log.info("Removing driver:{}",driverId);
        redisTemplate.opsForGeo().remove(DRIVERS_GEO_KEY,driverId);
    }
}
