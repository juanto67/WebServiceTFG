package com.tfg.EPS0375.WebServiceTFG.service.detection;

import com.tfg.EPS0375.WebServiceTFG.repository.database.IDetectionRepository;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.Detection;
import com.tfg.EPS0375.WebServiceTFG.repository.database.entity.DetectionStatus;
import com.tfg.EPS0375.WebServiceTFG.service.alert.IAlertService;
import com.tfg.EPS0375.WebServiceTFG.service.detection.dto.AiInferenceResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DetectionScheduler {

    private final IDetectionRepository detectionRepository;
    private final AiInferenceService aiInferenceService;
    private final IAlertService alertService;

    private final int batchSize;

    @Autowired
    public DetectionScheduler(IDetectionRepository detectionRepository, AiInferenceService aiInferenceService,
            IAlertService alertService, @Value("${detection.scheduler.batch-size}") int batchSize) {
        this.detectionRepository = detectionRepository;
        this.aiInferenceService = aiInferenceService;
        this.alertService = alertService;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${detection.scheduler.interval-ms}")
    private void fetchPendingDetections() {
        List<Detection> pendingDetections = detectionRepository.claimPendingDetections(batchSize);

        for (Detection detection : pendingDetections) {
            try {
                AiInferenceResponseDto response = aiInferenceService.analyze(detection);

                detection.setReason(response.getMessage().getContent());
                detection.setInferenceMs(Math.toIntExact(response.getTotalDuration() / 1_000_000));
                detection.setRawResponse(response.toString());
                detection.setHasAlert(response.getMessage().getContent().contains("Sí"));
                detectionRepository.save(detection);

                if (Boolean.TRUE.equals(detection.getHasAlert())) {
                    alertService.createFireAlert(detection);
                }
                detectionRepository.changeDetectionStatus(detection.getId(), DetectionStatus.DONE.name());
            } catch (RuntimeException exception) {
                detectionRepository.changeDetectionStatus(detection.getId(), DetectionStatus.ERROR.name());
                log.error("Failed to process detection {}", detection.getId(), exception);
            }
        }
    }
}
