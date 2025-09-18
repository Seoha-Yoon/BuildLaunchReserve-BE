package com.buildlaunchservice.BuildLaunchReserve.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.WebUtils;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.model.ResponseDto;
import com.buildlaunchservice.BuildLaunchReserve.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticateInterceptor implements HandlerInterceptor {

	private final JwtUtil jwtUtil;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws
		Exception {

		if (request.getMethod().equals("OPTIONS")) {
			return true;
		}

		String URI = request.getRequestURI();
		if (URI.equals("/auth/reissue")) {
			Cookie cookie = WebUtils.getCookie(request, "rtk");
			if(cookie == null) {
				ObjectMapper objectMapper = new ObjectMapper();
				String responseDto = objectMapper.writeValueAsString(ResponseDto.builder()
					.successOrNot(false)
					.statusCode(ErrorCode.COOKIE_REQUIRED.getStatusCode())
					.message(ErrorCode.COOKIE_REQUIRED.getMessage())
					.data(null)
					.build());
				response.setContentType("application/json");
				response.setCharacterEncoding("utf-8");
				response.setStatus(ErrorCode.COOKIE_REQUIRED.getHttpStatus().value());
				response.getWriter().write(responseDto);
				return false;
			}
			request.setAttribute("rtk", cookie.getValue());
			return true;
		}

		String accessToken = jwtUtil.getToken();
		Long memberId = jwtUtil.validateAccessToken(accessToken);

		request.setAttribute("memberId", memberId);

		return true;
	}
}
