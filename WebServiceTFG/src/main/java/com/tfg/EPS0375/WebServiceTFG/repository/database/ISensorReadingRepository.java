package com.tfg.EPS0375.WebServiceTFG.repository.database;

import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ISensorReadingRepository extends JpaRepository<SensorReading, Long> {
}
