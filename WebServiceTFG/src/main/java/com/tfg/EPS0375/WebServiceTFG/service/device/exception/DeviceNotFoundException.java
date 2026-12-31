package com.tfg.EPS0375.WebServiceTFG.service.device.exception;

public class DeviceNotFoundException extends RuntimeException {
    public DeviceNotFoundException(String nameId) {
        super("No se encontró ningún dispositivo con identificador " + nameId);
    }
}
