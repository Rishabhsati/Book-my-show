package com.rishabh.Bookmyshowbackend.Security;

import com.rishabh.Bookmyshowbackend.Exceptions.UnauthorizedActionException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new UnauthorizedActionException("No authenticated user found in security context");
        }
        return principal;
    }

    public static Integer getCurrentUserId() {
        return getCurrentUser().getUserId();
    }
}
