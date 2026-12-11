package com.tfg.EPS0375.WebServiceTFG.service.device;

import com.tfg.EPS0375.WebServiceTFG.repository.IDeviceRepository;
import com.tfg.EPS0375.WebServiceTFG.repository.IDeviceActivationHistoryRepository;
import com.tfg.EPS0375.WebServiceTFG.repository.entity.Device;
import com.tfg.EPS0375.WebServiceTFG.repository.entity.DeviceActivationHistory;
import com.tfg.EPS0375.WebServiceTFG.service.alert.IAlertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
public class DeviceHealthScheduler {
    private final IDeviceRepository deviceRepository;
    private final IDeviceActivationHistoryRepository activationHistoryRepository;
    private final IAlertService alertService;

    public DeviceHealthScheduler(
            IDeviceRepository deviceRepository,
            IDeviceActivationHistoryRepository activationHistoryRepository,
            IAlertService alertService) {
        this.deviceRepository = deviceRepository;
        this.activationHistoryRepository = activationHistoryRepository;
        this.alertService = alertService;
    }

    @Scheduled(fixedDelayString = "${device.scheduler.interval-ms}")
    @Transactional
    public void deactivateInactiveDevices() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        List<Device> devices = deviceRepository.findAllByActiveTrueAndLastSeenAtIsNotNull();

        for (Device device : devices) {
            LocalDateTime inactiveSince = device.getLastSeenAt()
                    .plusSeconds(2L * device.getCaptureIntervalS());
            if (now.isAfter(inactiveSince)) {
                device.setActive(false);
                deviceRepository.save(device);
                activationHistoryRepository.save(new DeviceActivationHistory(
                        null,
                        device,
                        false,
                        now
                ));
                alertService.createDeviceAlert(device);
                log.info("Deactivated device {} inactive devices", device.getId());
            }
        }
    }
}
