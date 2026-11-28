/*
 * Copyright (c) 2026 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.skilltracker.entity.UserEntity;

/**
 * ユーザ情報Mapper.
 */
@Mapper
public interface UserMapper {
	
	/**
	 * ユーザ名に基づいてユーザ情報を取得する.
	 *
	 * @param userName ユーザ名
	 * @return List<UserEntity> ユーザ情報のリスト
	 */
	List<UserEntity> select001(@Param("userName") String userName);

}
