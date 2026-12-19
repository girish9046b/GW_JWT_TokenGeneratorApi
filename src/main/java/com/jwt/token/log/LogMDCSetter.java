package com.jwt.token.log;

import java.util.Map;

import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

@Component
public class LogMDCSetter {

	public void setLogMDC(Map<String, String> headers) {
		headers.forEach((key, value) -> MDC.put(key, value));
	}
	
	public void setLogMDC(HttpHeaders headers) {
		headers.forEach((key, value) -> MDC.put(key, value.getFirst()));
	}

}
