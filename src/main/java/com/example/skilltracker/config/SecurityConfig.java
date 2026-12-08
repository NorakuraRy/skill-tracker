/*
 * Copyright (c) 2026 SkillTracker Project
 */

package com.example.skilltracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.skilltracker.security.RestAuthenticationEntryPoint;

/**
 * Spring Securityの設定クラス.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	/** 未ログインでアクセス可能なURLの配列. */
	private static final String[] PERMIT_URL_ARRAY = {
			"/login",
			"/register",
			"/css/**",
			"/js/**"
	};
	
	/** ログイン画面のURL. */
	private static final String LOGIN_URL = "/login";
	
	/** ログアウト後のURL. */
	private static final String LOGOUT_URL = LOGIN_URL + "?logout";
	
	/** ログイン成功後のURL. */
	private static final String LIST_URL = "/list";
	
	/**
	 * Spring Securityの設定.
	 * 
	 * @param http HttpSecurity
	 * @return SecurityFilterChain
	 * @throws Exception 例外
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			RestAuthenticationEntryPoint restAuthenticationEntryPoint) throws Exception{
		
		http.authorizeHttpRequests(
				auth -> auth
				// ログイン画面、ユーザ登録画面、css/jsは未ログインでアクセス可能
				.requestMatchers(PERMIT_URL_ARRAY).permitAll()
				// そのほかは認証必須
				.anyRequest().authenticated());
		
		http.formLogin(
				form -> form
				// 自作のログイン画面を使用するためのURL設定
				.loginPage(LOGIN_URL)
				// ログイン画面のフォームのポスト先
				.loginProcessingUrl(LOGIN_URL)
				// ログイン成功時の遷移先
				.defaultSuccessUrl(LIST_URL, true)
				// アクセス許可
				.permitAll());
		
		http.logout(
				logout -> logout
				// ログアウトした旨を表示するため ?logout を設定する
				.logoutSuccessUrl(LOGOUT_URL)
				// アクセス許可
				.permitAll());
		
		// /api/** の未認証は 401 を返す
		http.exceptionHandling(ex -> ex
				.defaultAuthenticationEntryPointFor(
						restAuthenticationEntryPoint,
						request -> request.getRequestURI().startsWith(request.getContextPath() + "/api/")));
		
		return http.build();
	}
	
	/**
	 * パスワードエンコーダーの設定.
	 * 
	 * @return PasswordEncoder
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

}
