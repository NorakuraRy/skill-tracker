/* ==========================================================================
   SCR-101-M01 項目詳細画面（モーダル）
   使い方（list.js から）:
     ItemModal.init({
       getItems: () => items,        // 一覧取得APIで得た項目配列（所属する分類の選択肢に使用）
       onSaved:  () => loadItems(),  // 登録・更新成功時／404時に一覧を再取得する
       showToast: (msg) => {...},    // 省略可。省略時は本ファイルのトーストを使用
       request: (method, url, body) => Promise // 省略可。モック時にAPI呼び出しを差し替える
     });
     ItemModal.openCreate();          // 追加ボタン（親なし）
     ItemModal.openCreate(parentId);  // 分類メニューの「追加」（親を初期選択）
     ItemModal.openEdit(itemId);      // 編集メニュー
   ========================================================================== */
(() => {
  'use strict';

  const API = '/api/v1/items';
  const CATEGORY = 1;
  const TASK = 2;
  const NAME_MAX = 50;

  // 画面メッセージ（エラーメッセージ一覧に準拠）
  const MSG = {
    nameEmpty: '項目名が入力されていません。',
    nameSize: `項目名は${NAME_MAX}文字以下で設定してください。`,
    system: 'システムエラーが発生しました。時間をおいて再度お試しください。',
    relogin: '再度ログインしてください。',
  };
  // モーダル内に赤文字で表示するエラー（API設計書「エラー時の画面挙動」）
  const INLINE_CODES = new Set(['ERR_COM_001', 'ERR_COM_002', 'ERR_ITEM_001', 'ERR_ITEM_003']);
  const NAME_CODES = new Set(['ERR_COM_001', 'ERR_COM_002', 'ERR_ITEM_003']);

  let cfg = { getItems: () => [], onSaved: () => {}, showToast: null, request: null };
  let els = null;
  const state = { mode: 'create', itemId: null, isCompleted: false, opener: null, busy: false };

  /* ---------- 共通ユーティリティ ---------- */
  function csrf() {
    const token = document.querySelector('meta[name="_csrf"]')?.content;
    const header = document.querySelector('meta[name="_csrf_header"]')?.content || 'X-CSRF-TOKEN';
    return { token, header };
  }

  async function request(method, url, body) {
    if (cfg.request) return cfg.request(method, url, body); // モック等への差し替え用
    const headers = { Accept: 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (method !== 'GET') {
      const { token, header } = csrf();
      if (token) headers[header] = token;
    }
    const res = await fetch(url, {
      method,
      headers,
      credentials: 'same-origin',
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
    if (res.ok) {
      const text = await res.text();
      return text ? JSON.parse(text) : null;
    }
    let err = {};
    try { err = await res.json(); } catch (_) { /* 本文なし */ }
    throw { status: res.status, code: err.code, message: err.message };
  }

  function toast(message) {
    if (cfg.showToast) { cfg.showToast(message); return; }
    const el = document.createElement('div');
    el.className = 'toast';
    el.setAttribute('role', 'alert');
    el.textContent = message;
    document.body.appendChild(el);
    setTimeout(() => el.remove(), 4000);
  }

  /* ---------- 表示制御 ---------- */
  function showError(message, { nameInvalid = false } = {}) {
    els.error.textContent = message;
    els.error.hidden = false;
    els.name.setAttribute('aria-invalid', nameInvalid ? 'true' : 'false');
  }

  function clearError() {
    els.error.hidden = true;
    els.error.textContent = '';
    els.name.setAttribute('aria-invalid', 'false');
  }

  function setBusy(busy) {
    state.busy = busy;
    els.submit.disabled = busy;
    els.cancel.disabled = busy;
  }

  /**
   * 所属する分類の選択肢を組み立てる（分類のみ・ツリー順・階層をインデントで表現）。
   * 編集時は自分自身と配下の分類を除外し、循環参照になる選択を防ぐ。
   */
  function renderParentOptions(selectedId, excludeId) {
    const children = new Map();
    for (const it of cfg.getItems()) {
      if (it.itemTypeId !== CATEGORY) continue;
      const key = it.parentItemId ?? 0;
      if (!children.has(key)) children.set(key, []);
      children.get(key).push(it);
    }

    const select = els.parent;
    select.length = 1; // 先頭の「所属する分類を選択」だけ残す

    const walk = (parentKey, depth) => {
      for (const it of children.get(parentKey) || []) {
        if (it.itemId === excludeId) continue; // 自分自身と、その配下は辿らない
        const opt = document.createElement('option');
        opt.value = String(it.itemId);
        opt.textContent = '\u3000'.repeat(depth) + it.itemName;
        select.appendChild(opt);
        walk(it.itemId, depth + 1);
      }
    };
    walk(0, 0);

    select.value = selectedId != null && [...select.options].some((o) => o.value === String(selectedId))
      ? String(selectedId)
      : '';
  }

  function open(opener) {
    state.opener = opener || document.activeElement;
    els.root.hidden = false;
    document.body.classList.add('modal-open');
    els.name.focus();
  }

  function close() {
    if (els.root.hidden) return;
    els.root.hidden = true;
    document.body.classList.remove('modal-open');
    if (state.opener && typeof state.opener.focus === 'function') state.opener.focus();
    state.opener = null;
  }

  function resetForm(mode, { name = '', typeId = TASK, parentId = null, excludeId = null } = {}) {
    state.mode = mode;
    clearError();
    els.name.value = name;
    els.form.elements.itemType.value = String(typeId);
    renderParentOptions(parentId, excludeId);
    els.submit.textContent = mode === 'edit' ? '更新' : '登録';
  }

  /* ---------- API エラーの画面反映 ---------- */
  function handleApiError(e) {
    if (e.status === 401) {
      toast(e.message || MSG.relogin);
      setTimeout(() => { window.location.href = '/login'; }, 1500);
      return;
    }
    if (e.status === 404) {
      toast(e.message || '対象の項目が存在しません。');
      close();
      cfg.onSaved(); // 一覧を再取得して最新化
      return;
    }
    if (e.status === 400 && INLINE_CODES.has(e.code)) {
      showError(e.message, { nameInvalid: NAME_CODES.has(e.code) });
      return;
    }
    toast(e.message || MSG.system);
  }

  /* ---------- 入力チェック（必須・文字数） ---------- */
  function validate() {
    const name = els.name.value;
    if (name.trim() === '') {
      showError(MSG.nameEmpty, { nameInvalid: true });
      els.name.focus();
      return false;
    }
    if (name.length > NAME_MAX) {
      showError(MSG.nameSize, { nameInvalid: true });
      els.name.focus();
      return false;
    }
    return true;
  }

  async function onSubmit(ev) {
    ev.preventDefault();
    if (state.busy) return;
    clearError();
    if (!validate()) return;

    const body = {
      itemName: els.name.value,
      itemTypeId: Number(els.form.elements.itemType.value),
      parentItemId: els.parent.value === '' ? null : Number(els.parent.value),
    };

    setBusy(true);
    try {
      if (state.mode === 'edit') {
        await request('PUT', `${API}/${state.itemId}`, { ...body, isCompleted: state.isCompleted });
      } else {
        await request('POST', API, body);
      }
      close();
      cfg.onSaved();
    } catch (e) {
      handleApiError(e);
    } finally {
      setBusy(false);
    }
  }

  /* ---------- キーボード操作（Esc で閉じる / Tab をモーダル内で循環） ---------- */
  function onKeydown(ev) {
    if (els.root.hidden) return;
    if (ev.key === 'Escape' && !state.busy) { close(); return; }
    if (ev.key !== 'Tab') return;

    const focusable = [...els.root.querySelectorAll('button:not([disabled]), input, select')]
      .filter((el) => el.type !== 'radio' || el.checked);
    if (focusable.length === 0) return;
    const first = focusable[0];
    const last = focusable[focusable.length - 1];
    if (ev.shiftKey && document.activeElement === first) { ev.preventDefault(); last.focus(); }
    else if (!ev.shiftKey && document.activeElement === last) { ev.preventDefault(); first.focus(); }
  }

  /* ---------- 公開API ---------- */
  function init(options = {}) {
    cfg = { ...cfg, ...options };
    const $ = (id) => document.getElementById(id);
    els = {
      root: $('itemModal'),
      form: $('itemForm'),
      name: $('itemName'),
      parent: $('parentItemId'),
      error: $('itemModalError'),
      submit: $('itemModalSubmit'),
      cancel: $('itemModalCancel'),
      closeBtn: $('itemModalClose'),
    };
    els.form.addEventListener('submit', onSubmit);
    els.cancel.addEventListener('click', close); // 入力内容は破棄
    els.closeBtn.addEventListener('click', close);
    document.addEventListener('keydown', onKeydown);
  }

  /** 新規登録。parentItemId を渡すと所属する分類を初期選択する（分類メニューの「追加」）。 */
  function openCreate(parentItemId = null, opener) {
    state.itemId = null;
    state.isCompleted = false;
    resetForm('create', { parentId: parentItemId });
    open(opener);
  }

  /** 編集。最新の項目情報をAPIから取得してから表示する。 */
  async function openEdit(itemId, opener) {
    const trigger = opener || document.activeElement;
    try {
      const item = await request('GET', `${API}/${itemId}`);
      state.itemId = item.itemId;
      state.isCompleted = !!item.isCompleted;
      resetForm('edit', {
        name: item.itemName,
        typeId: item.itemTypeId,
        parentId: item.parentItemId,
        excludeId: item.itemId,
      });
      open(trigger);
    } catch (e) {
      handleApiError(e);
    }
  }

  window.ItemModal = { init, openCreate, openEdit };
})();
