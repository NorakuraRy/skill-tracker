/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.skilltracker.dto.UserRegisterInDto;
import com.example.skilltracker.repository.UserRepository;

/**
 * ユーザ登録サービスの実装クラス.
 */
@Service
public class UserRegisterServiceImpl implements UserRegisterService {
	
	/** ユーザリポジトリ. */
	private final UserRepository userRepository;
	
	/** パスワードエンコーダ. */
	private final PasswordEncoder passwordEncoder;
	
	/**
	 * コンストラクタ定義.
	 */
	public UserRegisterServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * { @inheritDoc }.
	 */
	@Override
	public boolean registerUser(String userName, String password) {
		
		// ユーザの重複チェック
		if (userRepository.count001(userName) > 0) {
			// ユーザ名が重複している場合は登録失敗
			return false;
		}
		
		// パスワードハッシュ化
		UserRegisterInDto userRegisterInDto = new UserRegisterInDto();
		userRegisterInDto.setUserName(userName);
		userRegisterInDto.setPassword(passwordEncoder.encode(password));
		
		// ユーザ登録処理(登録成功の場合はtrue、失敗の場合はfalse)
		return userRepository.insert001(userRegisterInDto);
		
	}

}
