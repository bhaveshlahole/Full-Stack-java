package bhavesh.com.UsedCars.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuthUtil {

	public static int currentUserId() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getPrincipal() == null) {
			throw new RuntimeException("Not authenticated");
		}
		return Integer.parseInt(auth.getPrincipal().toString());
	}
}