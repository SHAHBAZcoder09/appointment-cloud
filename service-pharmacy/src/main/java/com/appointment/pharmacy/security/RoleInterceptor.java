package com.appointment.pharmacy.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }
        String role = request.getHeader("X-User-Role");

        if (method.hasMethodAnnotation(AdminOnly.class) && !"ADMIN".equalsIgnoreCase(role)) {
            return deny(response, "Admin role required");
        }
        if (method.hasMethodAnnotation(DoctorOnly.class) && !"DOCTOR".equalsIgnoreCase(role)) {
            return deny(response, "Doctor role required");
        }
        if (method.hasMethodAnnotation(PharmacistOnly.class) && !"PHARMACIST".equalsIgnoreCase(role)) {
            return deny(response, "Pharmacist role required");
        }
        if (method.hasMethodAnnotation(PharmacyStaff.class)
                && !"ADMIN".equalsIgnoreCase(role) && !"PHARMACIST".equalsIgnoreCase(role)) {
            return deny(response, "Pharmacy staff role required");
        }
        return true;
    }

    private boolean deny(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"code\":403,\"message\":\"" + message + "\"}");
        return false;
    }
}
