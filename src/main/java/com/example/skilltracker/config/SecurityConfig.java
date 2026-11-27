package com.example.skilltracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
		
		http.authorizeHttpRequests(
				auth -> auth
				// ログイン画面、ユーザ登録画面、css/jsは未ログインでアクセス可能
				.requestMatchers("/login", "/css/**", "/js/**").permitAll()
				// そのほかは認証必須
				.anyRequest().authenticated());
		
		http.formLogin(
				form -> form
				// 自作のログイン画面を使用するためのURL設定
				.loginPage("/login")
				// ログイン画面のフォームのポスト先
				.loginProcessingUrl("/login")
				// ログイン成功時の遷移先
				.defaultSuccessUrl("/list", true)
				// アクセス許可
				.permitAll());
		
		http.logout(
				logout -> logout
				// ログアウトした旨を表示するため ?logout を設定する
				.logoutSuccessUrl("/login?logout")
				// アクセス許可
				.permitAll());
		
		return http.build();
	}
	
	@Bean
	public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
		UserDetails user = User.builder()
				.username("testuser")
				.password(passwordEncoder.encode("password123"))
				.roles("USER")
				.build();
		
		// 仮でDBを使わずにメモリ上にユーザ情報を保持する仕組みにしている
		return new InMemoryUserDetailsManager(user);
		
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

}
