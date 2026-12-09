package bhavesh.com.UsedCars.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import bhavesh.com.UsedCars.Entity.AccountStatus;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private UserRepository userRepository;

	@Override
	protected void doFilterInternal(HttpServletRequest request,
			HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String header = request.getHeader("Authorization");

		if (header != null && header.startsWith("Bearer ")
				&& SecurityContextHolder.getContext().getAuthentication() == null) {

			String token = header.substring(7);
			try {
				Claims claims = jwtUtil.parseToken(token);
				int userId = Integer.parseInt(claims.getSubject());
				String role = claims.get("role", String.class);

				User user = userRepository.findById(userId).orElse(null);
				if (user != null && user.getStatus() == AccountStatus.ACTIVE) {
					var auth = new UsernamePasswordAuthenticationToken(
							String.valueOf(userId), null,
							List.of(new SimpleGrantedAuthority("ROLE_" + role)));
					SecurityContextHolder.getContext().setAuthentication(auth);
				}
			} catch (Exception ignored) {
			}
		}

		filterChain.doFilter(request, response);
	}
}