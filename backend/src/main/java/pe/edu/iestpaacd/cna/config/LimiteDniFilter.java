package pe.edu.iestpaacd.cna.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Limita las rutas publicas que consultan DNI, para que no se agote la cuota ni se recolecten nombres. */
@Component
public class LimiteDniFilter extends OncePerRequestFilter {

    private static final int POR_MINUTO = 30;
    private final Map<String, AtomicInteger> conteo = new ConcurrentHashMap<>();
    private volatile long minuto;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String ruta = req.getRequestURI();
        boolean limitada = ruta.startsWith("/api/public/dni/")
                || (ruta.equals("/api/public/inscripciones") && "POST".equals(req.getMethod()));
        if (limitada) {
            long actual = System.currentTimeMillis() / 60000;
            if (actual != minuto) {
                minuto = actual;
                conteo.clear();
            }
            if (conteo.computeIfAbsent(req.getRemoteAddr(), k -> new AtomicInteger()).incrementAndGet() > POR_MINUTO) {
                res.setStatus(429);
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write("{\"mensaje\":\"Demasiadas consultas. Espera un minuto.\"}");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
