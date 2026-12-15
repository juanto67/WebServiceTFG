package com.tfg.EPS0375.WebServiceTFG.repository.database;

import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.DeviceActivationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IDeviceActivationHistoryRepository extends JpaRepository<DeviceActivationHistory, Long> {
}
