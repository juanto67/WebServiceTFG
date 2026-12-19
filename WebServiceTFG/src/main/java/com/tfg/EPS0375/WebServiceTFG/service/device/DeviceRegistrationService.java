package com.tfg.EPS0375.WebServiceTFG.service.device;

import com.tfg.EPS0375.WebServiceTFG.repository.database.IDeviceRepository;
import com.tfg.EPS0375.WebServiceTFG.service.alert.IAlertService;
import com.tfg.EPS0375.WebServiceTFG.service.device.exception.DeviceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeviceRegistrationService {
    private final IDeviceRepository repository;
    private final IAlertService alertService;

    @Autowired
    public DeviceRegistrationService(IDeviceRepository repository, IAlertService alertService) {
        this.repository = repository;
        this.alertService = alertService;
    }

    public Integer getCaptureInterval(String nameId) {
        return repository.findCaptureIntervalByNameId(nameId)
                .orElseThrow(() -> {
                    alertService.createUnknownDeviceAlert(nameId);
                    return new DeviceNotFoundException(nameId);
                });
    }
}
