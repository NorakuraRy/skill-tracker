/*
 * Copyright (c) 2026 SkillTracker Project
 */

package com.example.skilltracker.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.skilltracker.config.SecurityConfig;
import com.example.skilltracker.dto.ItemCompleteOutDto;
import com.example.skilltracker.exception.ItemBusinessException;
import com.example.skilltracker.exception.ItemErrorCode;
import com.example.skilltracker.security.CustomUserDetails;
import com.example.skilltracker.security.RestAuthenticationEntryPoint;
import com.example.skilltracker.service.ItemEditService;

/**
 * 項目詳細APIのコントローラテスト.
 */
@Import({ SecurityConfig.class, RestAuthenticationEntryPoint.class })
@WebMvcTest(ItemDetailApiController.class)
class ItemDetailApiControllerTest {

	/** タスク完了状態更新APIのURL. */
	private static final String COMPLETE_URL = "/api/v1/items/10/complete";

	/** ログインユーザ（ユーザID=1）. */
	private static final CustomUserDetails LOGIN_USER =
			new CustomUserDetails(1L, "testuser", "password", List.of());

	/** MockMvc. */
	@Autowired
	private MockMvc mockMvc;

	/** 項目編集サービス. */
	@MockitoBean
	private ItemEditService itemEditService;

	@Test
	@DisplayName("PATCH complete 成功：200と項目ID・更新後の完了状態を返す")
	void updateCompleted_Test001() throws Exception {

		// モック設定
		when(itemEditService.updateCompleted(1L, 10, true)).thenReturn(new ItemCompleteOutDto(10, true));

		// 実行・検証
		mockMvc.perform(patch(COMPLETE_URL)
				.with(user(LOGIN_USER))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"isCompleted\":true}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itemId").value(10))
				.andExpect(jsonPath("$.isCompleted").value(true));

		verify(itemEditService).updateCompleted(1L, 10, true);
	}

	@Test
	@DisplayName("PATCH complete 失敗：isCompleted未指定は400（ERR_COM_001）でサービスを呼ばない")
	void updateCompleted_Test002() throws Exception {

		// 実行・検証
		mockMvc.perform(patch(COMPLETE_URL)
				.with(user(LOGIN_USER))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("ERR_COM_001"))
				.andExpect(jsonPath("$.message").value("完了状態が入力されていません。"));

		verify(itemEditService, never()).updateCompleted(anyLong(), anyInt(), anyBoolean());
	}

	@Test
	@DisplayName("PATCH complete 失敗：対象のタスクがない場合は404（ERR_ITEM_004）")
	void updateCompleted_Test003() throws Exception {

		// モック設定
		when(itemEditService.updateCompleted(1L, 10, true))
				.thenThrow(new ItemBusinessException(ItemErrorCode.ERR_ITEM_004));

		// 実行・検証
		mockMvc.perform(patch(COMPLETE_URL)
				.with(user(LOGIN_USER))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"isCompleted\":true}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("ERR_ITEM_004"));
	}

	@Test
	@DisplayName("PATCH complete 失敗：未ログインの場合は401")
	void updateCompleted_Test004() throws Exception {

		// 実行・検証
		mockMvc.perform(patch(COMPLETE_URL)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"isCompleted\":true}"))
				.andExpect(status().isUnauthorized());

		verify(itemEditService, never()).updateCompleted(anyLong(), anyInt(), anyBoolean());
	}

	@Test
	@DisplayName("PATCH complete 失敗：CSRFトークンがない場合は403")
	void updateCompleted_Test005() throws Exception {

		// 実行・検証
		mockMvc.perform(patch(COMPLETE_URL)
				.with(user(LOGIN_USER))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"isCompleted\":true}"))
				.andExpect(status().isForbidden());

		verify(itemEditService, never()).updateCompleted(anyLong(), anyInt(), anyBoolean());
	}
}
