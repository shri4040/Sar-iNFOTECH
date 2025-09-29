package sar.hrservice.job.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class RecaptchaValidator {

    private final RestTemplate restTemplate;

    @Value("${recaptcha.secret}")
    private String recaptchaSecret;

    public RecaptchaValidator(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public boolean validate(String token) {
        String verifyUrl = "https://www.google.com/recaptcha/api/siteverify"
                + "?secret=" + recaptchaSecret
                + "&response=" + token;

        Map<String, Object> response = restTemplate.postForObject(verifyUrl, null, Map.class);
        Object successObj = (response != null) ? response.get("success") : null;
        return Boolean.TRUE.equals(successObj);
    }
}
