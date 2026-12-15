package com.tfg.EPS0375.WebServiceTFG.service.alert.dto;

import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.AlertSeverity;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.AlertType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class AlertEventDto{
        private String title;
        private String description;
        private Double latitude;
        private Double longitude;
        private AlertType alertType;
        private AlertSeverity severity;
        private String name;
}
