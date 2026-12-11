package com.tfg.EPS0375.WebServiceTFG.controller;

import com.tfg.EPS0375.WebServiceTFG.controller.dto.DeviceRequestDto;
import com.tfg.EPS0375.WebServiceTFG.service.device.DeviceRegistrationService;
import com.tfg.EPS0375.WebServiceTFG.service.image.ImageIngestionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/controllerESP")
public class ControllerESP {

    public final DeviceRegistrationService deviceRegistrationService;
    public final ImageIngestionService imageIngestionService;

    @Autowired
    public ControllerESP(
            DeviceRegistrationService deviceRegistrationService,
            ImageIngestionService imageIngestionService) {
        this.deviceRegistrationService = deviceRegistrationService;
        this.imageIngestionService = imageIngestionService;
    }

    @PostMapping("/newImage")
    public ResponseEntity<String> catchNewImage(
            @RequestBody byte[] base64Image,
            @RequestHeader("X-Width") int width,
            @RequestHeader("X-Height") int height,
            @RequestHeader("X-Format") String format,
            @RequestHeader("X-Device-Id") Long deviceId) {
        try {
            if (base64Image == null || base64Image.length == 0) {
                return ResponseEntity.badRequest().body("Imagen vacía");
            }
            String imageName = imageIngestionService.newImage(base64Image, format, deviceId, width, height);
            return ResponseEntity.ok("Imagen guardada correctamente: " + imageName);

        } catch (IOException exception) {
            return ResponseEntity.internalServerError().body("No se pudo guardar la imagen");
        }
    }

    @PostMapping("/newDevice")
    public ResponseEntity<Long> catchNewDevice(@Valid @RequestBody DeviceRequestDto deviceRequestDto) {
        Long id = deviceRegistrationService.getCameraId(deviceRequestDto);
        return ResponseEntity.ok(id);
    }
}
