package vn.demo.bank;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

// Bộ lọc chỉ phục vụ DEMO: in ra Console của STS nguồn gốc và kết quả
// của các yêu cầu POST nhạy cảm, để quan sát trực quan cơ chế CSRF.
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10) // chạy sau bộ lọc mã hoá UTF-8, trước Spring Security
public class RequestLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLogFilter.class);
    private static final Set<String> WATCHED = Set.of("/transfer", "/change-email");

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        boolean watched = "POST".equals(req.getMethod()) && WATCHED.contains(req.getRequestURI());
        if (watched) {
            String from = req.getHeader("Origin") != null ? req.getHeader("Origin") : req.getHeader("Referer");
            log.info("[DEMO] POST {} | gửi từ: {} | cookie: {} | _csrf: {}",
                req.getRequestURI(),
                from,
                req.getHeader("Cookie") != null ? "CÓ" : "KHÔNG",
                req.getParameter("_csrf") != null ? "CÓ" : "KHÔNG");
        }
        chain.doFilter(req, res);
        if (watched) {
            log.info("[DEMO] -> kết quả: HTTP {} {}", res.getStatus(),
                res.getHeader("Location") != null ? "→ " + res.getHeader("Location") : "");
        }
    }
}
