package com.pgfinder.service;

import com.pgfinder.dto.PGPropertyDto;
import com.pgfinder.model.PGProperty;
import com.pgfinder.model.User;

import java.util.List;

public interface PGPropertyService {
    PGProperty addProperty(PGPropertyDto dto, User owner);
    PGProperty updateProperty(Long id, PGPropertyDto dto, User owner);
    void deleteProperty(Long id, User owner);
    List<PGProperty> getOwnerProperties(User owner);
    PGProperty getById(Long id);
}
