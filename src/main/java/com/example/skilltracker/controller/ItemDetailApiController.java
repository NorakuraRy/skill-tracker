package com.example.skilltracker.controller;

import com.example.skilltracker.dto.ItemCompleteOutDto;
import com.example.skilltracker.dto.ItemDetailOutDto;
import com.example.skilltracker.form.ItemCompleteForm;
import com.example.skilltracker.form.ItemCreateForm;
import com.example.skilltracker.form.ItemUpdateForm;
import com.example.skilltracker.security.CustomUserDetails;
import com.example.skilltracker.service.ItemEditService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 項目詳細モーダル・一覧画面用API（項目情報取得・新規登録・更新・タスク完了状態更新）。 */
@RestController
@RequestMapping("/api/v1/items")
public class ItemDetailApiController {

    private final ItemEditService service;

    public ItemDetailApiController(ItemEditService service) {
        this.service = service;
    }

    /** FN-03-02 項目情報取得 */
    @GetMapping("/{id}")
    public ItemDetailOutDto getItem(@AuthenticationPrincipal CustomUserDetails user,
                                    @PathVariable("id") int id) {
        return service.getItem(user.getUserId(), id);
    }

    /** FN-03-03 項目新規登録 */
    @PostMapping
    public ResponseEntity<Void> createItem(@AuthenticationPrincipal CustomUserDetails user,
                                           @Valid @RequestBody ItemCreateForm form) {
        service.createItem(user.getUserId(), form);
        return ResponseEntity.ok().build();
    }

    /** FN-03-04 項目更新 */
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateItem(@AuthenticationPrincipal CustomUserDetails user,
                                           @PathVariable("id") int id,
                                           @Valid @RequestBody ItemUpdateForm form) {
        service.updateItem(user.getUserId(), id, form);
        return ResponseEntity.ok().build();
    }

    /** FN-03-05 タスク完了状態更新 */
    @PatchMapping("/{id}/complete")
    public ItemCompleteOutDto updateCompleted(@AuthenticationPrincipal CustomUserDetails user,
                                              @PathVariable("id") int id,
                                              @Valid @RequestBody ItemCompleteForm form) {
        return service.updateCompleted(user.getUserId(), id, form.isCompleted());
    }
}
