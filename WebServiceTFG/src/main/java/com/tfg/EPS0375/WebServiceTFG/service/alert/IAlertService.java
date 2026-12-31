package com.tfg.EPS0375.WebServiceTFG.service.alert;

import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Detection;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Device;

public interface IAlertService {
    void createFireAlert(Detection detection);

    void createDeviceAlert(Device device);

    void createUnknownDeviceAlert(String nameId);
}
