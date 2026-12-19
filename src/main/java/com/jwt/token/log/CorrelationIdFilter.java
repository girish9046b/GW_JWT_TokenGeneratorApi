package com.jwt.token.log;

import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

@Component
@Order(1)
public class CorrelationIdFilter implements WebFilter {
	private static final String CORRELATION_ID_KEY = "X-Correlation-Id";
	private LogMDCSetter logMDCSetter;

	public CorrelationIdFilter(LogMDCSetter logMDCSetter) {
		super();
		this.logMDCSetter = logMDCSetter;
	}

	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		try {
			
			System.err.println(".........CorrelationIdFilter........");
			HttpHeaders headers = exchange.getRequest().getHeaders();
			System.err.println("......11...headers........"+headers);
			 String correlationId = headers.getFirst(CORRELATION_ID_KEY);
			    if (correlationId == null) {
			// Generate a unique ID (e.g., UUID)
			    	correlationId = UUID.randomUUID().toString();
			System.err.println(".........CorrelationIdFilter........"+correlationId);
			headers.add(CORRELATION_ID_KEY, correlationId);
			    }
			    System.err.println("......33...headers........"+headers);
			    logMDCSetter.setLogMDC(headers);
			 return chain.filter(exchange);
		} finally {
			// Important: Clear MDC to prevent memory leaks or ID bleeding into other
			// requests
			MDC.remove(CORRELATION_ID_KEY);
		}

		 
			}
}
