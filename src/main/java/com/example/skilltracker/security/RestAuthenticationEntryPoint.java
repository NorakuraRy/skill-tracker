/*
 * Copyright (c) 2026 SkillTracker Project
 */

package com.example.skilltracker.security;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * REST API向けの未認証時エントリポイント.
 * 未認証の場合、ログイン画面へリダイレクトせず401(共通エラーフォーマットのJSON)を返す.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

	/**
	 * { @inheritDoc }.
	 */
	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {

		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
		String path = request.getRequestURI().replace("\\", "\\\\").replace("\"", "\\\"");

		String body = "{"
				+ "\"timestamp\":\"" + timestamp + "\","
				+ "\"status\":401,"
				+ "\"error\":\"Unauthorized\","
				+ "\"code\":\"ERR_AUTH_002\","
				+ "\"message\":\"再度ログインしてください。\","
				+ "\"path\":\"" + path + "\","
				+ "\"errors\":[]"
				+ "}";

		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(body);
	}
}