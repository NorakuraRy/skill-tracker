/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.skilltracker.dto.UserOutDto;
import com.example.skilltracker.entity.UserEntity;
import com.example.skilltracker.mapper.UserMapper;

/**
 * ユーザ情報Repositoryの実装クラス.
 */
@Repository
public class UserRepositoryImpl implements UserRepository {
	
	/** 
	 * ユーザ情報Mapper.
	 */
	private final UserMapper userMapper;
	
	/**
	 * コンストラクタ定義.
	 */
	public UserRepositoryImpl(UserMapper userMapper) {
		this.userMapper = userMapper;
	}

	/**
	 * { @inheritDoc }.
	 */
	@Override
	public UserOutDto select001(String userName) {
		
		// ユーザ情報を取得する
		List<UserEntity> userEntityList = userMapper.select001(userName);
		
		// ユーザ情報が取得できなかった場合は例外をスローする
		if(userEntityList == null || userEntityList.isEmpty()) {
			throw new IllegalArgumentException("ユーザ情報が取得できませんでした。");
		}
		
		// 複数件のユーザ情報が取得された場合は例外をスローする
		if(userEntityList.size() > 1) {
			throw new IllegalStateException("複数件のユーザ情報が取得されました。");
		}
			
		UserEntity userEntity = userEntityList.get(0);
			
		// UserOutDtoに変換して返す
		UserOutDto userOutDto = new UserOutDto();
		userOutDto.setUserId(userEntity.getUserId());
		userOutDto.setUserName(userEntity.getUserName());
		userOutDto.setPassword(userEntity.getPassword());
			
		return userOutDto;
		
	}

}
