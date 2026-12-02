/*
 * Copyright (c) 2026 SkillTracker Inc. All rights reserved.
 */

package com.example.skilltracker.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

/**
 * CustomUserDetailsクラスSpring SecurityのUserクラスを拡張し、ユーザIDを保持する
 */
public class CustomUserDetails extends User {

	/** ユーザID. */
	private final Long userId;

	/**
	 * コンストラクタ.
	 *
	 * @param userId      ユーザID
	 * @param username    ユーザ名
	 * @param password    パスワード
	 * @param authorities 権限情報のコレクション
	 */
	public CustomUserDetails(Long userId, String username, String password,
			Collection<? extends GrantedAuthority> authorities) {
		super(username, password, authorities);
		
		// ユーザIDを設定
		this.userId = userId;
	}

	/**
	 * ユーザIDを取得する.
	 *
	 * @return ユーザID
	 */
	public Long getUserId() {
		return userId;
	}
}

