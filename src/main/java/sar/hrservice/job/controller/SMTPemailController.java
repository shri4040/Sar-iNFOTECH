package sar.hrservice.job.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sar.hrservice.job.model.EmailRequest;
import sar.hrservice.job.service.EmailService;
import sar.hrservice.job.service.RecaptchaValidator;


@RestController
@RequestMapping("/api/enquiry")
public class SMTPemailController {

	

		private final EmailService emailService;
	    private final RecaptchaValidator recaptchaValidator;


		public SMTPemailController(EmailService emailService,RecaptchaValidator recaptchaValidator) {
			this.emailService = emailService;
			this.recaptchaValidator=recaptchaValidator;
		}

		@PostMapping("/send")
		public ResponseEntity<String> sendTestEmail(@RequestBody EmailRequest request) {
			 boolean isHuman = recaptchaValidator.validate(request.getRecaptchaResponse());

			    if (!isHuman) {
			        return ResponseEntity.badRequest().body("⚠️ reCAPTCHA verification failed.");
			    }
			
			try {
		        emailService.sendInquiryEmail(request.getName(), request.getEmail(), 
		                                      request.getPhone(), request.getSubject(), 
		                                      request.getDescription());
		        return ResponseEntity.ok("✅ We have received your enquiry!");
		    } catch (Exception e) {
		        return ResponseEntity.status(500).body("❌ Failed to send inquiry email: " + e.getMessage());
		    }
		}

}
