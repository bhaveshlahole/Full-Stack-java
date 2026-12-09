package bhavesh.com.UsedCars.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import bhavesh.com.UsedCars.security.JwtAuthFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private JwtAuthFilter jwtAuthFilter;

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(AbstractHttpConfigurer::disable)
				.cors(Customizer.withDefaults())
				.sessionManagement(session -> session
						.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/auth/login", "/api/auth/register", "/api/health").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/cars/mine").authenticated()
						.requestMatchers(HttpMethod.GET, "/api/cars/**").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/cars").hasAnyRole("SELLER", "ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/cars/**").hasAnyRole("SELLER", "ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/api/cars/**").hasAnyRole("SELLER", "ADMIN")
						.requestMatchers(HttpMethod.PATCH, "/api/cars/**").hasAnyRole("SELLER", "ADMIN")
						.requestMatchers(HttpMethod.GET, "/api/banners", "/api/banners/all").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/announcements").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/categories/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
						.requestMatchers("/api/admin/**").hasRole("ADMIN")
						.requestMatchers("/uploads/**").permitAll()
						.anyRequest().authenticated())
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}