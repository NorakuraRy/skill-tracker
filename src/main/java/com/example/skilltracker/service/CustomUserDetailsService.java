/*
 * Copyright (c) 2026. SkillTracker All rights reserved.
 */

package com.example.skilltracker.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.skilltracker.dto.UserOutDto;
import com.example.skilltracker.repository.UserRepository;

/**
 * カスタムユーザ詳細サービス.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

	/** ユーザリポジトリ. */
	private final UserRepository userRepository;

	/** コンストラクタ定義. */
	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	/**
	 * ユーザ名に基づいてユーザ情報を取得する.
	 *
	 * @param username ユーザ名
	 * @return UserDetails ユーザ情報
	 */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		UserOutDto userOutDto = userRepository.select001(username);
		
        return User.builder()
                .username(userOutDto.getUserName())
                .password(userOutDto.getPassword())
                .roles("USER")
                .build();
        
	}

}
