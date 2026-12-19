package com.tfg.EPS0375.WebServiceTFG.service.alert;

import com.tfg.EPS0375.WebServiceTFG.repository.database.IAlertRepository;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Alert;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.AlertSeverity;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.AlertStatus;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.AlertType;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Detection;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Device;
import com.tfg.EPS0375.WebServiceTFG.service.alert.dto.AlertEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@Slf4j
public class AlertService implements IAlertService {
    private static final String FIRE_TITLE = "Ocurrió un incendio";
    private static final String DEVICE_OFFLINE_TITLE = "Dispositivo desconectado";
    private static final String UNKNOWN_DEVICE_TITLE = "Dispositivo no registrado";

    private final IAlertRepository alertRepository;
    private final AlertEventPublisher alertEventPublisher;

    public AlertService(IAlertRepository alertRepository, AlertEventPublisher alertEventPublisher) {
        this.alertRepository = alertRepository;
        this.alertEventPublisher = alertEventPublisher;
    }

    @Override
    public void createFireAlert(Detection detection) {
        try {
            Device device = detection.getDevice();
            AlertType alertType = AlertType.FIRE;
            AlertSeverity severity = AlertSeverity.MEDIUM;
            String description = createDescription(detection, device);

            alertEventPublisher.publish(AlertEventDto.builder()
                    .title(FIRE_TITLE)
                    .description(description)
                    .latitude(device.getLatitude())
                    .longitude(device.getLongitude())
                    .alertType(alertType)
                    .severity(severity)
                    .name(device.getName())
                    .build());

            Alert alert = new Alert();
            alert.setAlertType(alertType);
            alert.setSeverity(severity);
            alert.setTitle(FIRE_TITLE);
            alert.setDescription(description);
            alert.setDetection(detection);
            alert.setStatus(AlertStatus.OPEN);
            alert.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));
            alert.setResolved(false);
            alertRepository.save(alert);
        } catch (RuntimeException exception) {
            log.error("Failed to create fire alert for detection {}; detection processing will continue",
                    detection.getId(), exception);
        }
    }

    @Override
    public void createDeviceAlert(Device device) {
        try {
            AlertType alertType = AlertType.DEVICE_OFFLINE;
            AlertSeverity severity = AlertSeverity.MEDIUM;
            String description = """
                    El dispositivo no ha enviado imágenes dentro del intervalo esperado.
                    Dispositivo: id=%s, nombre=%s, MAC=%s.
                    Última señal: %s.
                    """.formatted(
                    device.getId(),
                    device.getName(),
                    device.getMacAddress(),
                    device.getLastSeenAt()
            );

            Alert alert = new Alert();
            alert.setAlertType(alertType);
            alert.setSeverity(severity);
            alert.setTitle(DEVICE_OFFLINE_TITLE);
            alert.setDescription(description);
            alert.setDevice(device);
            alert.setStatus(AlertStatus.OPEN);
            alert.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));
            alert.setResolved(false);
            alertRepository.save(alert);
        } catch (RuntimeException exception) {
            log.error("Failed to create device alert for device {}", device.getId(), exception);
        }
    }

    @Override
    public void createUnknownDeviceAlert(String nameId) {
        try {
            AlertType alertType = AlertType.DEVICE_NOT_REGISTERED;
            AlertSeverity severity = AlertSeverity.MEDIUM;
            String description = "El dispositivo con identificador %s está intentando identificarse, "
                    .formatted(nameId) + "pero no está registrado.";

            Alert alert = new Alert();
            alert.setAlertType(alertType);
            alert.setSeverity(severity);
            alert.setTitle(UNKNOWN_DEVICE_TITLE);
            alert.setDescription(description);
            alert.setStatus(AlertStatus.OPEN);
            alert.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));
            alert.setResolved(false);
            alertRepository.save(alert);

        } catch (RuntimeException exception) {
            log.error("Failed to create alert for unregistered device identifier {}", nameId, exception);
        }
    }

    private String createDescription(Detection detection, Device device) {
        return """
                Incendio detectado.
                Coordenadas: latitud=%s, longitud=%s.
                Dispositivo: id=%s, nombre=%s, MAC=%s, placa=%s, cámara=%s.
                Detección: id=%s, recibida=%s, probabilidad=%s, duración de inferencia=%s ms.
                Información de la detección: %s
                """.formatted(
                device.getLatitude(),
                device.getLongitude(),
                device.getId(),
                device.getName(),
                device.getMacAddress(),
                device.getBoard(),
                device.getCameraModel().getName(),
                detection.getId(),
                detection.getReceivedAt(),
                detection.getProbability(),
                detection.getInferenceMs(),
                detection.getReason()
        );
    }
}
