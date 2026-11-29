(function(){
  var $ = function(id){ return document.getElementById(id); };
  var user = $("form_user_name"), pass = $("form_password");
  var errors = [$("error_login"), $("error_input_user_name"), $("error_input_password")];

  // エラー表示をクリアする
  function clearErrors(){
	
	// フロント側のエラー表示を非表示にする
    errors.forEach(function(e){ if(e) e.hidden = true; });
	
	// サーバ側のエラー表示も非表示にする
    var serverErr = $("error_login_server");
    if(serverErr){ serverErr.hidden = true; }
	
	// aria-invalid 属性を削除する
    user.removeAttribute("aria-invalid");
    pass.removeAttribute("aria-invalid");
	
  }
  function show(errEl, target){
    clearErrors();
    errEl.hidden = false;
    if(target) target.setAttribute("aria-invalid","true");
  }

  // フォーム送信時のチェック。問題なければ preventDefault せず、そのまま POST /login へ送信される
  function onSubmit(e){
    // EVT_SCR-001_btn_login_02 / 03：必須チェック（ユーザ名を優先して表示）
    if(user.value === ""){ e.preventDefault(); show($("error_input_user_name"), user); user.focus(); return; }
    if(pass.value === ""){ e.preventDefault(); show($("error_input_password"), pass); pass.focus(); return; }

    // 型（文字種・文字数）に違反する入力は、サーバへ送らずログイン失敗として扱う（専用メッセージなし）
    var formatOk = /^[A-Za-z0-9]{1,50}$/.test(user.value) && /^[\x21-\x7E]{8,32}$/.test(pass.value);
    if(!formatOk){
      e.preventDefault();
      show($("error_login"), null);
      pass.value = ""; // 失敗時はパスワード欄をクリア
      return;
    }
    // EVT_SCR-001_btn_login_01：認証は SecurityConfig の formLogin が実施
    //  成功 → /list へ遷移 / 失敗 → /login?error へリダイレクト（下の showServerError で表示）
  }
  $("login_form").addEventListener("submit", onSubmit);

  // ログインはボタン押下のみで実行（Enterキーでは実行しない）
  [user, pass].forEach(function(el){
    el.addEventListener("keydown", function(e){ if(e.key === "Enter"){ e.preventDefault(); } });
  });

  // 認証失敗時（/login?error）にエラーメッセージを表示
  function showServerError(){
    if(/[?&]error(=|&|$)/.test(location.search)){ show($("error_login"), null); }
  }
  showServerError();

  // 画面切替（遷移確認用）。使用するのは #name 形式のみ
  function route(){
    var h = location.hash.replace("#","");
    var name = (h === "list" || h === "signup") ? h : "login";
    ["login","list","signup"].forEach(function(n){ $("view-"+n).hidden = (n !== name); });
    if(name === "login"){ pass.value = ""; }
  }
  window.addEventListener("hashchange", route);
  route();
})();
