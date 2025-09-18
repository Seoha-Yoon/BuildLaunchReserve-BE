package com.buildlaunchservice.BuildLaunchReserve.aop;

import java.util.Arrays;
import java.util.Enumeration;
import java.util.Map;
import java.util.stream.Collectors;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class LogAspect {

	private static String LIST_OPEN = "[";
	private static String LIST_CLOSE = "] ";

	@Around("within(com.buildlaunchservice.BuildLaunchReserve.controller..*)")
	public Object requestLogging(ProceedingJoinPoint pjp) throws Throwable {

		HttpServletRequest request = ((ServletRequestAttributes)RequestContextHolder.currentRequestAttributes()).getRequest();
		StringBuilder sb = new StringBuilder();

		Object result = null;
		long startTime = System.currentTimeMillis();
		try{
			result = pjp.proceed(pjp.getArgs());
			return result;
		}finally {
			long endTime = System.currentTimeMillis();

			String requestLog = sb.append("RequestLog ")
				.append("method: ")
				.append(LIST_OPEN)
				.append(request.getMethod())
				.append(LIST_CLOSE)
				.append("uri: ")
				.append(LIST_OPEN)
				.append(request.getRequestURI())
				.append(LIST_CLOSE)
				.append("class: ")
				.append(LIST_OPEN)
				.append(pjp.getSignature().getDeclaringTypeName())
				.append(LIST_CLOSE)
				.append("method: ")
				.append(LIST_OPEN)
				.append(pjp.getSignature().getName())
				.append(LIST_CLOSE)
				.append("params: ")
				.append(LIST_OPEN)
				.append(paramMapToString(request.getParameterMap()))
				.append(LIST_CLOSE)
				.append("headers: ")
				.append(LIST_OPEN)
				.append(headerToString(request))
				.append(LIST_CLOSE)
				.append("responseData: ")
				.append(LIST_OPEN)
				.append(result)
				.append(LIST_CLOSE)
				.append("time: ")
				.append(LIST_OPEN)
				.append(endTime - startTime)
				.append(LIST_CLOSE)
				.toString();

			if("POST".equalsIgnoreCase(request.getMethod()) || "PUT".equalsIgnoreCase(request.getMethod())) {
				log.info(requestLog);
			}else {
				log.info(requestLog);
			}
		}

	}

	private String paramMapToString(Map<String, String[]> paramMap) {

		return paramMap.entrySet().stream()
			.map(entry -> String.format("%s=%s", entry.getKey(), Arrays.toString(entry.getValue()
			))).collect(Collectors.joining(","));

	}

	private String headerToString(HttpServletRequest request) {

		Enumeration<String> headerNames = request.getHeaderNames();
		StringBuilder sb = new StringBuilder();
		while(headerNames.hasMoreElements()) {
			String key = headerNames.nextElement();
			sb.append("{").append(key).append(":").append(request.getHeader(key)).append("},");
		}

		return sb.toString();
	}
}
