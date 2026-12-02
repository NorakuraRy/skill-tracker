/*
 * Copyright (c) 2026. SkillTracker All rights reserved.
 */

package com.example.skilltracker.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.skilltracker.entity.ItemEntity;

/**
 * 項目情報Mapper.
 */
@Mapper
public interface ItemMapper {

	/**
	 * ユーザIDに基づいて項目情報を取得する.
	 *
	 * @param userId ユーザID
	 * @return List<ItemEntity> 項目情報のリスト
	 */
	List<ItemEntity> select001(@Param("userId") Long userId);

}
