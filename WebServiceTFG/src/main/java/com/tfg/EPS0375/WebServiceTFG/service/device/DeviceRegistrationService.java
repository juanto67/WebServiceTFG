package com.tfg.EPS0375.WebServiceTFG.service.device;

import com.tfg.EPS0375.WebServiceTFG.controller.dto.DeviceRequestDto;
import com.tfg.EPS0375.WebServiceTFG.repository.database.IDeviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeviceRegistrationService {
    private final IDeviceRepository repository;

    @Autowired
    public DeviceRegistrationService(IDeviceRepository repository) {
        this.repository = repository;
    }

    public Long getCameraId(DeviceRequestDto deviceRequestDto) {
        return repository.registerDevice(
                deviceRequestDto.getBoard(),
                deviceRequestDto.getCameraName(),
                deviceRequestDto.getTransmittedImageFormat().toUpperCase(),
                deviceRequestDto.getMacAddress(),
                (long) deviceRequestDto.getFrequencyImage(),
                deviceRequestDto.getDeviceName(),
                deviceRequestDto.getLatitude(),
                deviceRequestDto.getLongitude()
        );
    }
}
