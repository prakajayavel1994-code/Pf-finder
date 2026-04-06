package com.pgfinder.service;

import com.pgfinder.dto.PGPropertyDto;

import java.util.List;

public interface NearbyService {
    List<PGPropertyDto> findNearby(double lat, double lng, double radius);
}
