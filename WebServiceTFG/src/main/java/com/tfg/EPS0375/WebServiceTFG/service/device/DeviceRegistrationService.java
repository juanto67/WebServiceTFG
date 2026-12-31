package com.tfg.EPS0375.WebServiceTFG.service.device;

import com.tfg.EPS0375.WebServiceTFG.repository.database.IDeviceRepository;
import com.tfg.EPS0375.WebServiceTFG.service.alert.IAlertService;
import com.tfg.EPS0375.WebServiceTFG.service.device.exception.DeviceNotFoundException;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Device;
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
        return getDeviceByNameId(nameId).getCaptureIntervalS();
    }

    public Device getDeviceByNameId(String nameId) {
        return repository.findByNameId(nameId)
                .orElseThrow(() -> {
                    alertService.createUnknownDeviceAlert(nameId);
                    return new DeviceNotFoundException(nameId);
                });
    }
}
