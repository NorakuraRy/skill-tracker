package com.example.skilltracker.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ログイン後のリスト画面のコントローラー.
 */
@Controller
public class ListController {
	
	/** ログイン後のリスト画面のURL. */
	private static final String LIST_URL = "/list";
	
	/** ログイン後のリスト画面のテンプレート名. */
	private static final String LIST_TEMPLATE = "item/list";

	/**
	 * ログイン後のリスト画面を表示する.
	 * 
	 * @param userDetails 認証済みユーザー情報
	 * @param model モデル
	 * @return ログイン後のリスト画面のテンプレート名
	 */
	@GetMapping(LIST_URL)
	public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
		
		if(userDetails != null) {
			model.addAttribute("username", userDetails.getUsername());
		}
		
		return LIST_TEMPLATE;
	}
}
