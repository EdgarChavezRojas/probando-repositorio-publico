package org.example.apprrhh.auth.adapters.out.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SimpleRateLimitingFilterTest {
    private SimpleRateLimitingFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        filter = new SimpleRateLimitingFilter(null); // test memoria local
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = mock(FilterChain.class);
        // Limpiar los mapas internos del filtro para evitar acumulación entre tests
        try {
            Field counters = SimpleRateLimitingFilter.class.getDeclaredField("inMemoryCounters");
            counters.setAccessible(true);
            ((ConcurrentHashMap<?,?>) counters.get(filter)).clear();
            Field timestamps = SimpleRateLimitingFilter.class.getDeclaredField("inMemoryTimestamps");
            timestamps.setAccessible(true);
            ((ConcurrentHashMap<?,?>) timestamps.get(filter)).clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Testea que el filtro de rate limiting para autenticación bloquea correctamente
     * después de alcanzar el número máximo de intentos permitidos (authMaxAttempts).
     * Si el test pasa: el filtro permite los primeros N intentos y bloquea el siguiente con 429.
     * Si el test falla: el filtro no respeta el límite, permitiendo más o menos intentos de los esperados.
     */
    @Test
    void testAuthRateLimitExceededInMemory() throws ServletException, IOException {
        int AUTH_MAX_ATTEMPTS = 5;
        int AUTH_WINDOW_MINUTES = 1;
        // Forzar los valores en el filtro
        try {
            Field authMaxAttemptsField = SimpleRateLimitingFilter.class.getDeclaredField("authMaxAttempts");
            authMaxAttemptsField.setAccessible(true);
            authMaxAttemptsField.setInt(filter, AUTH_MAX_ATTEMPTS);
            Field authWindowMinutesField = SimpleRateLimitingFilter.class.getDeclaredField("authWindowMinutes");
            authWindowMinutesField.setAccessible(true);
            authWindowMinutesField.setInt(filter, AUTH_WINDOW_MINUTES);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        request.setRequestURI("/api/auth/login");
        request.setRemoteAddr("1.2.3.4");
        // Exceder el límite de intentos
        for (int i = 0; i < AUTH_MAX_ATTEMPTS; i++) {
            response = new MockHttpServletResponse();
            filter.doFilterInternal(request, response, filterChain);
            assertEquals(200, response.getStatus());
        }
        // El siguiente debe ser bloqueado
        response = new MockHttpServletResponse();
        filter.doFilterInternal(request, response, filterChain);
        assertEquals(429, response.getStatus());
        assertTrue(response.getContentAsString().contains("Demasiados intentos"));
        assertEquals("auth", response.getHeader("X-RateLimit-Type"));
    }

    /**
     * Testea que el filtro de rate limiting para endpoints API bloquea correctamente
     * después de alcanzar el número máximo de solicitudes permitidas (apiMaxRequests).
     * Si el test pasa: el filtro permite las primeras N solicitudes y bloquea la siguiente con 429.
     * Si el test falla: el filtro no respeta el límite, permitiendo más o menos solicitudes de las esperadas.
     */
    @Test
    void testApiRateLimitExceededInMemory() throws ServletException, IOException {
        int API_MAX_REQUESTS = 100;
        int API_WINDOW_MINUTES = 1;
        // Forzar los valores en el filtro
        try {
            Field apiMaxRequestsField = SimpleRateLimitingFilter.class.getDeclaredField("apiMaxRequests");
            apiMaxRequestsField.setAccessible(true);
            apiMaxRequestsField.setInt(filter, API_MAX_REQUESTS);
            Field apiWindowMinutesField = SimpleRateLimitingFilter.class.getDeclaredField("apiWindowMinutes");
            apiWindowMinutesField.setAccessible(true);
            apiWindowMinutesField.setInt(filter, API_WINDOW_MINUTES);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        request.setRequestURI("/api/test");
        request.setRemoteAddr("5.6.7.8");
        for (int i = 0; i < API_MAX_REQUESTS; i++) {
            response = new MockHttpServletResponse();
            filter.doFilterInternal(request, response, filterChain);
            assertEquals(200, response.getStatus());
        }
        response = new MockHttpServletResponse();
        filter.doFilterInternal(request, response, filterChain);
        assertEquals(429, response.getStatus());
        assertTrue(response.getContentAsString().contains("Límite de solicitudes excedido"));
        assertEquals("api", response.getHeader("X-RateLimit-Type"));
    }

    /**
     * Verifica que el filtro no aplica rate limiting a endpoints excluidos como /actuator/health.
     * Si el test pasa: la petición a /actuator/health no es bloqueada y pasa libremente.
     * Si el test falla: el filtro está aplicando restricciones donde no debería.
     */
    @Test
    void testNoRateLimitOnHealthEndpoint() throws ServletException, IOException {
        request.setRequestURI("/actuator/health");
        filter.doFilterInternal(request, response, filterChain);
        assertEquals(200, response.getStatus());
        verify(filterChain, times(1)).doFilter(request, response);
    }


    /**
     * Verifica que el filtro utiliza correctamente el header X-Forwarded-For para identificar al cliente
     * y aplica el rate limiting sobre esa IP. Si el test pasa: los primeros N intentos con esa IP pasan y el siguiente es bloqueado.
     * Si el test falla: el filtro no respeta el límite o no usa correctamente el header para identificar al cliente.
     */
    @Test
    void testXForwardedForHeaderUsed() throws ServletException, IOException {
        int AUTH_MAX_ATTEMPTS = 5;
        int AUTH_WINDOW_MINUTES = 1;
        // Forzar los valores en el filtro
        try {
            Field authMaxAttemptsField = SimpleRateLimitingFilter.class.getDeclaredField("authMaxAttempts");
            authMaxAttemptsField.setAccessible(true);
            authMaxAttemptsField.setInt(filter, AUTH_MAX_ATTEMPTS);
            Field authWindowMinutesField = SimpleRateLimitingFilter.class.getDeclaredField("authWindowMinutes");
            authWindowMinutesField.setAccessible(true);
            authWindowMinutesField.setInt(filter, AUTH_WINDOW_MINUTES);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        request.setRequestURI("/api/auth/login");
        request.addHeader("X-Forwarded-For", "123.123.123.123");
        for (int i = 0; i < AUTH_MAX_ATTEMPTS; i++) {
            response = new MockHttpServletResponse();
            filter.doFilterInternal(request, response, filterChain);
            assertEquals(200, response.getStatus());
        }
        response = new MockHttpServletResponse();
        filter.doFilterInternal(request, response, filterChain);
        assertEquals(429, response.getStatus());
    }
}
