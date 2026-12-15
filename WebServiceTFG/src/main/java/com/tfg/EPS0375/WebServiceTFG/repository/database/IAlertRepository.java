package com.tfg.EPS0375.WebServiceTFG.repository.database;

import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IAlertRepository extends JpaRepository<Alert, Long> {
}
