/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.skilltracker.dto.ItemOutDto;
import com.example.skilltracker.security.CustomUserDetails;
import com.example.skilltracker.service.ItemListService;

/**
 * 項目情報APIコントローラ.
 */
@RestController
@RequestMapping("/api/v1/items")
public class ItemApiController {

	/** 項目情報サービス. */
	private final ItemListService itemListService;

	/** コンストラクタ定義. */
	public ItemApiController(ItemListService itemListService) {
		this.itemListService = itemListService;
	}

	/**
	 * ユーザ情報に基づいて項目情報を取得する.
	 *
	 * @param userDetails 認証済みユーザー情報
	 * @return 項目情報のリスト
	 */
	@GetMapping
	public List<ItemOutDto> list(@AuthenticationPrincipal CustomUserDetails user) {
		return itemListService.getItemList(user.getUserId());
	}
	
}
