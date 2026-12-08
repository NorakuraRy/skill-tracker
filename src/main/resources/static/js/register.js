(function(){
  var $ = function(id){ return document.getElementById(id); };
  var user = $("form_user_name"), pass = $("form_password");
  var errEmpty = $("error_input_empty");
  var errors = [
    $("error_register_unique"),
    errEmpty,
    $("error_input_user_name_size"),
    $("error_input_password_size")
  ];

  // エラー表示をすべてクリアする
  function clearErrors(){
    errors.forEach(function(e){ if(e) e.hidden = true; });
    user.removeAttribute("aria-invalid");
    pass.removeAttribute("aria-invalid");
  }

  // エラーを1件表示し、該当入力欄を強調する
  function show(errEl, target){
    clearErrors();
    errEl.hidden = false;
    if(target) target.setAttribute("aria-invalid","true");
  }

  // ERR_COM_001：(ユーザ名/パスワード)が入力されていません。
  function showEmpty(label, target){
    errEmpty.textContent = label + "が入力されていません。";
    show(errEmpty, target);
    target.focus();
  }

  // フォーム送信時のチェック。問題なければ preventDefault せず、そのまま POST /register へ送信される
  function onSubmit(e){
    // EVT_SCR-002_btn_register_03 / 04：必須チェック（ユーザ名を優先して表示）
    if(user.value === ""){ e.preventDefault(); showEmpty("ユーザ名", user); return; }
    if(pass.value === ""){ e.preventDefault(); showEmpty("パスワード", pass); return; }

    // EVT_SCR-002_btn_register_05：ユーザ名は50文字以下
    if(user.value.length > 50){
      e.preventDefault(); show($("error_input_user_name_size"), user); user.focus(); return;
    }
    // EVT_SCR-002_btn_register_06：パスワードは8文字以上、32文字以下
    if(pass.value.length < 8 || pass.value.length > 32){
      e.preventDefault(); show($("error_input_password_size"), pass); pass.focus(); return;
    }
    // EVT_SCR-002_btn_register_01：登録処理はサーバ側で実施
    //  成功 → SCR-003 ユーザ登録完了画面へ遷移 / 失敗（ユーザ名重複）→ /register?error へリダイレクト
  }
  $("register_form").addEventListener("submit", onSubmit);
  
  // URLクエリに error が含まれる場合、エラー表示を行う
  function handleErrorQuery() {
    var params = new URLSearchParams(location.search);
    var errorType = params.get("error");
    if (errorType === null) { return; }

	// 各errorTypeに応じてエラー表示を行う
    switch (errorType) {
      case "user_empty":
        showEmpty("ユーザ名", user);
		user.focus();
        break;
	  case "password_empty":
	 	showEmpty("パスワード", pass);
		pass.focus();
		break;
	  case "user_size":
		show($("error_input_user_name_size"), user);
		user.focus();
		break;
	  case "password_size":
		show($("error_input_password_size"), pass);
		pass.focus();
		break;
      case "user_duplicate":
      case "":
        show($("error_register_unique"), user);
        break;
      default:
        errEmpty.textContent = "入力内容に誤りがあります。";
        show(errEmpty, user);
        pass.value = "";
        break;
    }
  }
  handleErrorQuery();

  // 登録はボタン押下のみで実行（Enterキーでは実行しない）※ログイン画面と同じ挙動
  [user, pass].forEach(function(el){
    el.addEventListener("keydown", function(e){ if(e.key === "Enter"){ e.preventDefault(); } });
  });

  // EVT_SCR-002_btn_register_02：ユーザ名重複による登録失敗時（/register?error）
  //  ERR_USER_001 を表示し、パスワード欄をクリアする
  if(/[?&]error(=|&|$)/.test(location.search)){
    show($("error_register_unique"), user);
    pass.value = "";
  }
})();
