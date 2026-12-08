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
	 * 既存のユーザ名か調査する.
	 *
	 * @param userName ユーザ名
	 * @return int 該当するユーザ情報の件数
	 */
	int count001(@Param("userName") String userName);
	
	/**
	 * ユーザ名に基づいてユーザ情報を取得する.
	 *
	 * @param userName ユーザ名
	 * @return List<UserEntity> ユーザ情報のリスト
	 */
	List<UserEntity> select001(@Param("userName") String userName);
	
	/**
	 * ユーザ情報を登録する.
	 *
	 * @param userEntity ユーザ情報
	 * @return long 登録件数
	 */
	long insert001(UserEntity userEntity);

}
