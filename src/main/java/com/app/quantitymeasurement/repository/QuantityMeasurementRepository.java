package com.app.quantitymeasurement.repository;

import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuantityMeasurementRepository extends JpaRepository<QuantityMeasurementEntity, Long> {

    List<QuantityMeasurementEntity> findByOperation(String operation);

    List<QuantityMeasurementEntity> findByUsernameOrderByIdDesc(String username);

    @Query("SELECT e FROM QuantityMeasurementEntity e WHERE e.username = ?1 ORDER BY e.id DESC")
    List<QuantityMeasurementEntity> findRecentByUsername(String username, Pageable pageable);

    long countByUsername(String username);

    void deleteByUsername(String username);
}