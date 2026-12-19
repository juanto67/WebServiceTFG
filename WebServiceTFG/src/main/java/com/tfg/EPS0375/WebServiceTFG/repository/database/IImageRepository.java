package com.tfg.EPS0375.WebServiceTFG.repository.database;

import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface IImageRepository extends JpaRepository<Image, UUID> {
    Optional<Image> findByDetection_Id(Long detectionId);
}
