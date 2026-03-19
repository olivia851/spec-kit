package citic.famc.evaluation.filter;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.UUID;

@Component
public class MdcFilter implements Filter {

    private static final String TRACE_ID_KEY = "traceId";
    private static final String REQUEST_ID_KEY = "requestId";
    private static final String USER_ID_KEY = "userId";
    private static final String TENANT_ID_KEY = "tenantId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            // 生成请求ID和追踪ID
            String requestId = UUID.randomUUID().toString().replace("-", "");
            String traceId = requestId.substring(0, 16);

            MDC.put(REQUEST_ID_KEY, requestId);
            MDC.put(TRACE_ID_KEY, traceId);
            MDC.put(TENANT_ID_KEY, "1");

            if (request instanceof HttpServletRequest) {
                HttpServletRequest httpRequest = (HttpServletRequest) request;
                String userId = httpRequest.getHeader("X-User-Id");
                if (userId != null) {
                    MDC.put(USER_ID_KEY, userId);
                }
            }

            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}