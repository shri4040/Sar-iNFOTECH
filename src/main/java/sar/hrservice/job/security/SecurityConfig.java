package sar.hrservice.job.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.annotation.security.PermitAll;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final JwtAuthFilter authFilter;
	private final CustomUserDetailsService userDetailsService;

	// ✅ Constructor-based Dependency Injection
	public SecurityConfig(JwtAuthFilter authFilter, CustomUserDetailsService userDetailsService) {
		this.authFilter = authFilter;
		this.userDetailsService = userDetailsService;
	}

	@Bean
	public AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder());
		return provider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
	
	@Configuration
	public class AppConfig {
	    @Bean
	    public RestTemplate restTemplate() {
	        return new RestTemplate();
	    }
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable()) // ✅ Fixed typo
				.cors(cors -> cors.configurationSource(corsConfigurationSource())) // ✅ Fixed CORS

				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/", "/index.html", "/dashboard.html", "/applied_job.html",
								"/company-list.html", "/create-job.html", "/jobdetails.html", "/admin_jobdetails.html",
								"/dashboard.js", "/user_dashboard.html", "/admin_dashboard.html",
								"/admin_dashboard.css", "/style.css", "/flex.css", "/dashboard.css",
								"/user_dashboard.css", "/css/**", "/js/**", "/images/**")
						.permitAll() // Allow public access to static files
						.requestMatchers("/user_profile.html").permitAll() // Requires authentication
						.requestMatchers("/view_profile.html").permitAll() // Requires authentication
						.requestMatchers(HttpMethod.GET, "/api/courses/**").permitAll() // Secure API endpoints
		                .requestMatchers("/uploads/**").permitAll()  // ✅ Allow image access

						.requestMatchers(HttpMethod.GET, "/company_jobs.html").permitAll() // Allow access to the HTML
																							// file
						.requestMatchers(HttpMethod.GET, "/css/**").permitAll() // Allow access to CSS files
						.requestMatchers("/api/auth/login", "/api/auth/generateToken").permitAll() // Public
						.requestMatchers("/api/auth/**").permitAll()
			            .requestMatchers("/api/resumes/upload", "/api/resumes/upload/**").permitAll()																					// Auth
																													// APIs
						.requestMatchers(HttpMethod.GET, "/api/jobs/**", "/api/companies/**").permitAll() // Public
																											// access to
						.requestMatchers(HttpMethod.GET, "/api/admin/job-applications").authenticated() // GET jobs
						.requestMatchers(HttpMethod.DELETE, "/api/companies/**").permitAll()
						.requestMatchers("/api/jobs/**").hasAnyRole("ADMIN", "EMPLOYER") // Allow both ADMIN and EMPLOYER
																			// ADMIN
						.requestMatchers(HttpMethod.PUT, "/api/companies/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/user/applied-jobs").authenticated() // 🔥 Ensure this
						.requestMatchers(HttpMethod.POST, "/api/job-apply/apply").authenticated()
						.requestMatchers(HttpMethod.GET, "/api/jobs/company/**").authenticated() // 🔥 Ensure this
						.requestMatchers(HttpMethod.PUT, "/api/admin/**").permitAll()
						.requestMatchers("/api/enquiry/send").permitAll() // Allow this endpoint for all users
						// API
						.requestMatchers("/job-apply/cancel/**").authenticated() // Secure cancel API
						.requestMatchers("/api/user/**").authenticated()
						.requestMatchers(HttpMethod.GET, "/api/user/profile").hasRole("Admin")						
						.requestMatchers("/api/resumes/download/**", "/api/resumes/**").authenticated()
						.requestMatchers("/api/user/applicant-profile").authenticated() // ✅ Allow

						.requestMatchers(HttpMethod.DELETE, "/api/resumes/delete/**").authenticated()

						.anyRequest().permitAll() // Allow all other requests

				).sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Stateless
																											// JWT
				.authenticationProvider(authenticationProvider())
				.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
	
	


	@Bean
	public PasswordEncoder passwordEncoder() {
	    return new BCryptPasswordEncoder();
	}


	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOriginPatterns(List.of("*")); // Allows any domain
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("*"));
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}
}
