package com.tfg.EPS0375.WebServiceTFG.service;

import com.tfg.EPS0375.WebServiceTFG.repository.IDetectionRepository;
import com.tfg.EPS0375.WebServiceTFG.repository.IDeviceRepository;
import com.tfg.EPS0375.WebServiceTFG.repository.entity.Detection;
import com.tfg.EPS0375.WebServiceTFG.service.dto.AiInferenceResponseDto;
import com.tfg.EPS0375.WebServiceTFG.service.enums.DetectionStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DetectionScheduler {

    private final IDetectionRepository detectionRepository;
    private final IDeviceRepository deviceRepository;
    private final AiInferenceService aiInferenceService;

    private final int batchSize;

    @Autowired
    public DetectionScheduler(
            IDetectionRepository detectionRepository,
            IDeviceRepository deviceRepository,
            AiInferenceService aiInferenceService,
            @Value("${detection.scheduler.batch-size}") int batchSize) {
        this.detectionRepository = detectionRepository;
        this.deviceRepository = deviceRepository;
        this.aiInferenceService = aiInferenceService;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${detection.scheduler.interval-ms}")
    private void fetchPendingDetections() {
        List<Detection> pendingDetections = detectionRepository
                .findByStatusOrderByReceivedAtAsc(DetectionStatus.PENDING.name(), PageRequest.of(0, batchSize));

        for (Detection detection : pendingDetections) {
            try {
                Long deviceId = detection.getDevice().getId();

                deviceRepository.deviceSeen(deviceId);
                detectionRepository.changeDetectionStatus(detection.getId(), DetectionStatus.PROCESSING.name());
                AiInferenceResponseDto response = aiInferenceService.analyze(detection);

                detection.setReason(response.getMessage().getContent());
                detection.setInferenceMs(Math.toIntExact(response.getTotalDuration() / 1_000_000));
                detection.setRawResponse(response.getMessage().getContent());
                detectionRepository.save(detection);
                detectionRepository.changeDetectionStatus(detection.getId(), DetectionStatus.DONE.name());
            } catch (RuntimeException exception) {
                detectionRepository.changeDetectionStatus(detection.getId(), DetectionStatus.ERROR.name());
                log.error("Failed to process detection {}", detection.getId(), exception);
            }
        }
    }
}
