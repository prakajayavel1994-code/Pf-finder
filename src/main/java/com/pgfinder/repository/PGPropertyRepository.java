package com.pgfinder.repository;

import com.pgfinder.model.PGProperty;
import com.pgfinder.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PGPropertyRepository extends JpaRepository<PGProperty, Long> {
    List<PGProperty> findByOwner(User owner);
}
