package com.tfg.EPS0375.WebServiceTFG.service.detection;

import com.tfg.EPS0375.WebServiceTFG.repository.IImageRepository;
import com.tfg.EPS0375.WebServiceTFG.repository.entity.Detection;
import com.tfg.EPS0375.WebServiceTFG.repository.entity.Image;
import com.tfg.EPS0375.WebServiceTFG.service.detection.dto.AiInferenceRequestDto;
import com.tfg.EPS0375.WebServiceTFG.service.detection.dto.AiInferenceResponseDto;
import com.tfg.EPS0375.WebServiceTFG.service.detection.dto.AiInferenceMessageRequestDto;
import com.tfg.EPS0375.WebServiceTFG.service.image.storage.ImageStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

@Service
public class AiInferenceService {
    private static final String MODEL = "qwen2.5vl";
    private static final String PROMPT = "¿Ves un incendio? Contesta solo Sí o No.";

    private final RestClient restClient;
    private final String endpoint;
    private final IImageRepository imageRepository;
    private final ImageStorageService imageStorageService;

    @Autowired
    public AiInferenceService(
            @Value("${ai.server.endpoint}") String endpoint,
            @Value("${ai.server.timeout.connect-ms}") long connectTimeoutMs,
            @Value("${ai.server.timeout.read-ms}") long readTimeoutMs,
            IImageRepository imageRepository,
            ImageStorageService imageStorageService) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
        this.endpoint = endpoint;
        this.imageRepository = imageRepository;
        this.imageStorageService = imageStorageService;
    }

    public AiInferenceResponseDto analyze(Detection detection) {
        Image image = imageRepository.findByDetection_Id(detection.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "No image is associated with detection " + detection.getId()));

        String format = image.getDevice().getCameraModel().getTransmittedImageFormat();
        byte[] imageBytes;
        try {
            imageBytes = imageStorageService.getImageScaled(image.getId(), format);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read the image for detection " + detection.getId(), exception);
        }

        AiInferenceRequestDto request = AiInferenceRequestDto.builder()
                .model(MODEL)
                .stream(false)
                .messages(List.of(AiInferenceMessageRequestDto.builder()
                        .role("user")
                        .content(PROMPT)
                        .images(List.of(Base64.getEncoder().encodeToString(imageBytes)))
                        .build()))
                .build();

        try {
            AiInferenceResponseDto response = restClient.post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(AiInferenceResponseDto.class);
            if (response == null) {
                throw new IllegalStateException(
                        "AI server returned an empty response for detection " + detection.getId());
            }
            return response;
        } catch (RestClientException exception) {
            throw new IllegalStateException("HTTP request failed for detection " + detection.getId(), exception);
        }
    }
}
