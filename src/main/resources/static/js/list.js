(function(){
  var $ = function(id){ return document.getElementById(id); };

  /* ------------------------------------------------------------------
     設定
     USE_MOCK=true の間はAPI未実装でも画面確認ができる（ワイヤフレーム相当のデータ）。
     バックエンド（GET /api/v1/items 等）実装後は false にする。
     APIのJSON項目名は仮定：itemId / itemName / itemTypeId(1:分類,2:タスク) / parentItemId / isCompleted
     ------------------------------------------------------------------ */
  var USE_MOCK = false;
  var TYPE_CATEGORY = 1, TYPE_TASK = 2;
  var API = "/api/v1/items";

  var MOCK = [
    {itemId:1, itemName:"カテゴリ1", itemTypeId:1, parentItemId:null, isCompleted:false},
    {itemId:2, itemName:"カテゴリ2", itemTypeId:1, parentItemId:null, isCompleted:false},
    {itemId:3, itemName:"カテゴリ3", itemTypeId:1, parentItemId:2, isCompleted:false},
    {itemId:4, itemName:"タスク1", itemTypeId:2, parentItemId:2, isCompleted:true},
    {itemId:5, itemName:"タスク2", itemTypeId:2, parentItemId:2, isCompleted:false},
    {itemId:6, itemName:"カテゴリ4", itemTypeId:1, parentItemId:null, isCompleted:false},
    {itemId:7, itemName:"カテゴリ5", itemTypeId:1, parentItemId:6, isCompleted:false},
    {itemId:8, itemName:"タスク3", itemTypeId:2, parentItemId:7, isCompleted:false},
    {itemId:9, itemName:"タスク4", itemTypeId:2, parentItemId:3, isCompleted:true}
  ];

  var CHEVRON = '<svg viewBox="0 0 20 20" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M7.5 4.5L13 10l-5.5 5.5"/></svg>';
  var STATUS_LABEL = {completed:"完了", in_progress:"進行中", not_started:"未着手", no_task:"タスク未登録"};

  var items = [];          // APIから取得した項目（フラット）
  var filter = "all";      // 現在のステータスフィルタ
  var collapsed = {};      // 閉じている分類のitemId

  /* ------------------------------------------------------------------
     共通：トースト・API呼び出し
     ------------------------------------------------------------------ */
  var toastTimer;
  function toast(msg){
    var t = $("toast"); t.textContent = msg; t.hidden = false;
    clearTimeout(toastTimer); toastTimer = setTimeout(function(){ t.hidden = true; }, 4000);
  }

  function api(method, path, body){
    if(USE_MOCK){ return mockApi(method, path); }
    var headers = {"Accept":"application/json"};
    if(body){ headers["Content-Type"] = "application/json"; }
    var tk = document.querySelector('meta[name="_csrf"]'), hd = document.querySelector('meta[name="_csrf_header"]');
    if(tk && hd && tk.content){ headers[hd.content] = tk.content; }
    return fetch(path, {method:method, headers:headers, credentials:"same-origin",
        body: body ? JSON.stringify(body) : undefined}).then(function(res){
      if(res.status === 401){ // ERR_AUTH_002：トースト表示後にログイン画面へ遷移
        toast("再度ログインしてください。");
        setTimeout(function(){ location.href = "/login"; }, 1500);
        return new Promise(function(){}); // 後続のcatch（ERR_COM_004）を走らせない
      }
      if(!res.ok){ return Promise.reject(res); }
      return res.status === 204 ? null : res.json().catch(function(){ return null; });
    });
  }

  // モック：メモリ上の配列を操作するだけ
  function mockApi(method, path){
    var m = path.match(/\/items\/(\d+)\/complete$/);
    if(method === "PATCH" && m){
      items.forEach(function(i){ if(i.itemId === +m[1]){ i.isCompleted = !i.isCompleted; } });
      return Promise.resolve(null);
    }
    return Promise.resolve(items.length ? items : MOCK.map(function(i){ return Object.assign({}, i); }));
  }

  // モック：項目詳細モーダル用（GET/POST/PUT /items）。本物のAPIと同じ形式のエラーを返す
  function mockModalApi(method, path, body){
    var m = path.match(/\/items\/(\d+)$/), id = m ? +m[1] : null;
    function fail(status, code, message){ return Promise.reject({status:status, code:code, message:message}); }
    function find(x){ return items.filter(function(i){ return i.itemId === x; })[0]; }
    function dupCategory(name, selfId){
      return items.some(function(i){ return i.itemTypeId === TYPE_CATEGORY && i.itemName === name && i.itemId !== selfId; });
    }
    var DUP = "分類項目の場合、項目名は重複しないものを設定してください。";

    if(method === "GET"){
      var it = find(id);
      return it ? Promise.resolve(Object.assign({}, it)) : fail(404, "ERR_ITEM_004", "対象の項目が存在しません。");
    }
    if(method === "POST"){
      if(body.itemTypeId === TYPE_CATEGORY && dupCategory(body.itemName, null)){ return fail(400, "ERR_ITEM_003", DUP); }
      var maxId = items.reduce(function(a, i){ return Math.max(a, i.itemId); }, 0);
      items.push({itemId:maxId + 1, itemName:body.itemName, itemTypeId:body.itemTypeId,
                  parentItemId:body.parentItemId, isCompleted:false});
      return Promise.resolve(null);
    }
    if(method === "PUT"){
      var cur = find(id);
      if(!cur){ return fail(404, "ERR_ITEM_004", "対象の項目が存在しません。"); }
      var hasChild = items.some(function(i){ return i.parentItemId === id; });
      if(cur.itemTypeId === TYPE_CATEGORY && body.itemTypeId === TYPE_TASK && hasChild){
        return fail(400, "ERR_ITEM_001", "該当する分類を親に持つ項目が存在します。");
      }
      if(body.itemTypeId === TYPE_CATEGORY && dupCategory(body.itemName, id)){ return fail(400, "ERR_ITEM_003", DUP); }
      cur.itemName = body.itemName; cur.itemTypeId = body.itemTypeId;
      cur.parentItemId = body.parentItemId; cur.isCompleted = body.isCompleted;
      return Promise.resolve(null);
    }
    return Promise.resolve(null);
  }

  /* ------------------------------------------------------------------
     ツリー構築・進捗計算（進捗%はフロント側で算出：処理シーケンス FN-03-01）
     ------------------------------------------------------------------ */
  function buildTree(){
    var map = {}, roots = [];
    items.forEach(function(i){ map[i.itemId] = {item:i, children:[]}; });
    items.forEach(function(i){
      var node = map[i.itemId], p = i.parentItemId != null ? map[i.parentItemId] : null;
      (p ? p.children : roots).push(node);
    });
    roots.forEach(calc);
    return roots;
  }

  // 配下のタスク数・完了数を集計し、進捗%とステータスを決定する
  function calc(node){
    var i = node.item;
    if(i.itemTypeId === TYPE_TASK){
      node.status = i.isCompleted ? "completed" : "not_started";
      node.total = 1; node.done = i.isCompleted ? 1 : 0;
      return node;
    }
    node.total = 0; node.done = 0;
    node.children.forEach(function(c){ calc(c); node.total += c.total; node.done += c.done; });
    if(node.total === 0){ node.status = "no_task"; node.percent = 0; }
    else{
      node.percent = Math.round(node.done / node.total * 100);
      node.status = node.done === 0 ? "not_started" : node.done === node.total ? "completed" : "in_progress";
    }
    return node;
  }

  // フィルタ判定：各ノードに show を設定する
  //  ・未着手  ：未着手に加え「タスク未登録」の分類も対象
  //  ・進行中  ：進行中の分類は配下の項目をすべて表示（完了済みも含む）
  //  ・共通    ：該当項目の祖先は、ツリーを辿れるよう表示する
  function matches(node){
    return node.status === filter || (filter === "not_started" && node.status === "no_task");
  }
  function mark(node, forced){
    var isCat = node.item.itemTypeId === TYPE_CATEGORY;
    var f = forced || (filter === "in_progress" && isCat && node.status === "in_progress");
    var any = false;
    node.children.forEach(function(c){ if(mark(c, f)){ any = true; } });
    node.show = filter === "all" || f || matches(node) || any;
    return node.show;
  }

  /* ------------------------------------------------------------------
     描画
     ------------------------------------------------------------------ */
  function render(){
    var tree = $("item_tree"), roots = buildTree();
    tree.textContent = "";
    roots.forEach(function(n){ mark(n, false); });
    $("label_empty").hidden = roots.some(function(n){ return n.show; });
    roots.forEach(function(n){ if(n.show){ renderNode(tree, n, 0); } });
  }

  function el(tag, cls, text){
    var e = document.createElement(tag);
    if(cls){ e.className = cls; }
    if(text != null){ e.textContent = text; }
    return e;
  }

  function renderNode(parent, node, depth){
    var i = node.item, isCat = i.itemTypeId === TYPE_CATEGORY;
    var li = el("li", "row " + (isCat ? "category" : "task"));
    li.style.paddingLeft = (12 + depth * 24) + "px";

    if(isCat){
      // btn_category_toggle：シェブロンアイコン（開いている時は下向きに回転）
      var t = el("button", "toggle"); t.type = "button";
      t.innerHTML = CHEVRON;
      t.setAttribute("aria-label", "開閉"); t.setAttribute("aria-expanded", String(!collapsed[i.itemId]));
      t.addEventListener("click", function(){
        collapsed[i.itemId] = !collapsed[i.itemId];
        t.setAttribute("aria-expanded", String(!collapsed[i.itemId])); // 回転アニメーションを見せてから再描画
        setTimeout(render, 160);
      });
      li.appendChild(t);
      li.appendChild(el("span", "name", i.itemName));                                   // label_category_name
      li.appendChild(el("span", "status " + node.status, STATUS_LABEL[node.status]));  // label_category_status
      li.appendChild(el("span", "progress", node.percent + "%"));                       // label_category_progress
    }else{
      li.appendChild(el("span", "toggle-space"));
      li.appendChild(el("span", "name" + (i.isCompleted ? " done" : ""), i.itemName)); // label_task_name
      var c = el("input", "check"); c.type = "checkbox"; c.checked = !!i.isCompleted;   // chk_task_complete
      c.setAttribute("aria-label", i.itemName + "を完了にする");
      c.addEventListener("change", function(){ toggleComplete(i, c); });
      li.appendChild(c);
    }

    // btn_category_menu / btn_task_menu
    var k = el("button", "kebab", "\u22EE"); k.type = "button"; k.setAttribute("aria-label", "メニュー");
    k.addEventListener("click", function(e){ e.stopPropagation(); openMenu(k, i); });
    li.appendChild(k);

    parent.appendChild(li);
    if(isCat && !collapsed[i.itemId]){
      node.children.forEach(function(ch){ if(ch.show){ renderNode(parent, ch, depth + 1); } });
    }
  }

  /* ------------------------------------------------------------------
     データ取得・更新
     ------------------------------------------------------------------ */
  function load(){
    return api("GET", API).then(function(data){ items = data || []; render(); })
      .catch(function(){ toast("システムエラーが発生しました。時間をおいて再度お試しください。"); }); // ERR_COM_004
  }

  // EVT_SCR-101_chk_task_complete_01/02
  function toggleComplete(item, checkbox){
    // 切替後の状態（＝チェックボックスの現在値）を送り、サーバが返した値で画面を更新する
    api("PATCH", API + "/" + item.itemId + "/complete", {isCompleted: checkbox.checked}).then(function(res){
      if(!USE_MOCK){ item.isCompleted = res.isCompleted; }
      render();
    }).catch(function(res){
      checkbox.checked = !!item.isCompleted;
      if(res && res.status === 404){
        toast("対象の項目が存在しません。"); // ERR_ITEM_004：他画面で削除済み等のため一覧を再取得
        load();
        return;
      }
      toast("システムエラーが発生しました。時間をおいて再度お試しください。"); // ERR_COM_004
    });
  }

  /* ------------------------------------------------------------------
     フィルタ
     ------------------------------------------------------------------ */
  document.querySelectorAll(".filter").forEach(function(b){
    b.addEventListener("click", function(){
      filter = b.dataset.status;
      document.querySelectorAll(".filter").forEach(function(x){ x.classList.toggle("is-active", x === b); });
      render(); // 取得済みデータで再描画（必要なら load() に差し替え）
    });
  });

  /* ------------------------------------------------------------------
     ポップアップ（ケバブメニュー / ログアウト）
     ------------------------------------------------------------------ */
  var menu = $("item_menu");
  function closeMenus(){ menu.hidden = true; $("logout_menu").hidden = true; $("label_user_name").setAttribute("aria-expanded","false"); }

  function openMenu(anchor, item){
    var isCat = item.itemTypeId === TYPE_CATEGORY;
    var defs = (isCat ? [["add","追加"]] : []).concat([["edit","編集"],["delete","削除"]]);
    menu.textContent = "";
    defs.forEach(function(d){
      var b = el("button", "menu-item" + (d[0] === "delete" ? " danger" : ""), d[1]); b.type = "button";
      b.addEventListener("click", function(){ closeMenus(); onMenu(d[0], item, anchor); });
      menu.appendChild(b);
    });
    var r = anchor.getBoundingClientRect();
    menu.hidden = false;
    menu.style.top = (window.scrollY + r.bottom + 4) + "px";
    menu.style.left = (window.scrollX + r.right - menu.offsetWidth) + "px";
  }

  // SCR-101-M01（項目詳細）モーダルの初期化。M02（削除確認）は未実装
  ItemModal.init({
    getItems: function(){ return items; },   // 「所属する分類」の選択肢に使用
    onSaved: load,                           // 登録・更新成功時／404時に一覧を再取得
    showToast: toast,
    request: USE_MOCK ? mockModalApi : null  // モック中はメモリ上のデータを操作
  });

  function onMenu(action, item, anchor){
    if(action === "add"){ ItemModal.openCreate(item.itemId, anchor); }       // 分類を親にして新規作成
    else if(action === "edit"){ ItemModal.openEdit(item.itemId, anchor); }
    else if(action === "delete"){ console.log("TODO modal: delete", item); } // SCR-101-M02 を接続する
  }
  $("btn_add").addEventListener("click", function(){ ItemModal.openCreate(null, this); });

  $("label_user_name").addEventListener("click", function(e){
    e.stopPropagation();
    var m = $("logout_menu"), open = m.hidden;
    closeMenus(); m.hidden = !open; this.setAttribute("aria-expanded", String(open));
  });
  document.addEventListener("click", closeMenus);
  document.addEventListener("keydown", function(e){ if(e.key === "Escape"){ closeMenus(); } });

  load();
})();
