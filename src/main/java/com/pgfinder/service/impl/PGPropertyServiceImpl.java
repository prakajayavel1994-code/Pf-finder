package com.pgfinder.service.impl;

import com.pgfinder.dto.PGPropertyDto;
import com.pgfinder.exception.BadRequestException;
import com.pgfinder.exception.ResourceNotFoundException;
import com.pgfinder.model.PGProperty;
import com.pgfinder.model.User;
import com.pgfinder.repository.PGPropertyRepository;
import com.pgfinder.service.PGPropertyService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PGPropertyServiceImpl implements PGPropertyService {

    private final PGPropertyRepository repository;

    public PGPropertyServiceImpl(PGPropertyRepository repository) {
        this.repository = repository;
    }

    @Override
    public PGProperty addProperty(PGPropertyDto dto, User owner) {
        PGProperty property = new PGProperty(dto.getName(), dto.getAddress(), dto.getLatitude(), dto.getLongitude(), dto.getContactNumber(), owner);
        return repository.save(property);
    }

    @Override
    public PGProperty updateProperty(Long id, PGPropertyDto dto, User owner) {
        PGProperty property = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Property not found"));
        if (!property.getOwner().getId().equals(owner.getId())) {
            throw new BadRequestException("Unauthorized");
        }
        property.setName(dto.getName());
        property.setAddress(dto.getAddress());
        property.setLatitude(dto.getLatitude());
        property.setLongitude(dto.getLongitude());
        property.setContactNumber(dto.getContactNumber());
        return repository.save(property);
    }

    @Override
    public void deleteProperty(Long id, User owner) {
        PGProperty property = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Property not found"));
        if (!property.getOwner().getId().equals(owner.getId())) {
            throw new BadRequestException("Unauthorized");
        }
        repository.delete(property);
    }

    @Override
    public List<PGProperty> getOwnerProperties(User owner) {
        return repository.findByOwner(owner);
    }

    @Override
    public PGProperty getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Property not found"));
    }
}
