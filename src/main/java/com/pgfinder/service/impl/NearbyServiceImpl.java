package com.pgfinder.service.impl;

import com.pgfinder.dto.PGPropertyDto;
import com.pgfinder.model.PGProperty;
import com.pgfinder.repository.PGPropertyRepository;
import com.pgfinder.service.NearbyService;
import com.pgfinder.util.DistanceUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class NearbyServiceImpl implements NearbyService {

    private final PGPropertyRepository pgPropertyRepository;

    public NearbyServiceImpl(PGPropertyRepository pgPropertyRepository) {
        this.pgPropertyRepository = pgPropertyRepository;
    }

    @Override
    public List<PGPropertyDto> findNearby(double lat, double lng, double radius) {
        // Get all PG properties from database
        List<PGProperty> allProperties = pgPropertyRepository.findAll();
        
        List<PGPropertyDto> results = new ArrayList<>();
        double radiusInKm = radius / 1000.0; // Convert meters to km
        
        // Filter by distance and convert to DTO
        for (PGProperty property : allProperties) {
            double distance = DistanceUtil.haversine(lat, lng, property.getLatitude(), property.getLongitude());
            
            // Only include if within radius
            if (distance <= radiusInKm) {
                PGPropertyDto dto = new PGPropertyDto();
                dto.setId(property.getId());
                dto.setName(property.getName());
                dto.setAddress(property.getAddress());
                dto.setLatitude(property.getLatitude());
                dto.setLongitude(property.getLongitude());
                dto.setContactNumber(property.getContactNumber());
                dto.setPhone(property.getPhone());
                dto.setEmail(property.getEmail());
                dto.setPrice(property.getPrice());
                dto.setOwnerId(property.getOwner() != null ? property.getOwner().getId() : null);
                results.add(dto);
            }
        }
        
        // Sort by distance
        results.sort(Comparator.comparingDouble(dto -> 
            DistanceUtil.haversine(lat, lng, dto.getLatitude(), dto.getLongitude())
        ));
        
        return results;
    }
}
