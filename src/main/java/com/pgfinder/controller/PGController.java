package com.pgfinder.controller;

import com.pgfinder.dto.PGPropertyDto;
import com.pgfinder.model.PGProperty;
import com.pgfinder.model.User;
import com.pgfinder.repository.UserRepository;
import com.pgfinder.security.UserPrincipal;
import com.pgfinder.service.NearbyService;
import com.pgfinder.service.PGPropertyService;
import com.pgfinder.util.DistanceUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pg")
public class PGController {

    private final PGPropertyService propertyService;
    private final NearbyService nearbyService;
    private final UserRepository userRepository;

    public PGController(PGPropertyService propertyService, NearbyService nearbyService, UserRepository userRepository) {
        this.propertyService = propertyService;
        this.nearbyService = nearbyService;
        this.userRepository = userRepository;
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<PGPropertyDto>> searchableNearby(
            @RequestParam double lat, 
            @RequestParam double lng,
            @RequestParam(defaultValue = "5000") double radius) {
        List<PGPropertyDto> data = nearbyService.findNearby(lat, lng, radius);
        // optionally add distance in address string
        data.forEach(dto -> {
            double d = DistanceUtil.haversine(lat, lng, dto.getLatitude(), dto.getLongitude());
            dto.setAddress(dto.getAddress() + String.format(" (%.2f km away)", d));
        });
        return ResponseEntity.ok(data);
    }

    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @PostMapping
    public ResponseEntity<PGProperty> addProperty(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody PGPropertyDto dto) {
        User owner = userRepository.findByEmail(principal.getUsername()).orElseThrow();
        PGProperty property = propertyService.addProperty(dto, owner);
        return ResponseEntity.ok(property);
    }

    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @PutMapping("/{id}")
    public ResponseEntity<PGProperty> updateProperty(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id, @Valid @RequestBody PGPropertyDto dto) {
        User owner = userRepository.findByEmail(principal.getUsername()).orElseThrow();
        PGProperty property = propertyService.updateProperty(id, dto, owner);
        return ResponseEntity.ok(property);
    }

    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProperty(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        User owner = userRepository.findByEmail(principal.getUsername()).orElseThrow();
        propertyService.deleteProperty(id, owner);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    @GetMapping("/mine")
    public ResponseEntity<List<PGProperty>> getMyProperties(@AuthenticationPrincipal UserPrincipal principal) {
        User owner = userRepository.findByEmail(principal.getUsername()).orElseThrow();
        return ResponseEntity.ok(propertyService.getOwnerProperties(owner));
    }

    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    @GetMapping("/{id}")
    public ResponseEntity<PGProperty> viewProperty(@PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getById(id));
    }
}
