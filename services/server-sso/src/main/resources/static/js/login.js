// Floating label animation
function updateLabelState(input) {
  var wrapper = input.closest(".input-wrapper");
  if (input.value) {
    wrapper.classList.add("has-value");
    wrapper.classList.add("focused");
  } else {
    wrapper.classList.remove("has-value");
  }
}

document.querySelectorAll(".form-input").forEach(function (input) {
  input.addEventListener("focus", function () {
    this.closest(".input-wrapper").classList.add("focused");
  });
  input.addEventListener("blur", function () {
    this.closest(".input-wrapper").classList.remove("focused");
    updateLabelState(this);
  });
  input.addEventListener("input", function () {
    updateLabelState(this);
  });
  // Initial state
  updateLabelState(input);
});

// Password visibility toggle
function togglePwd(btn) {
  var input = btn
    .closest(".input-wrapper")
    .querySelector('input[type="password"],input[type="text"]');
  if (input.type === "password") {
    input.type = "text";
    btn.classList.add("visible");
  } else {
    input.type = "password";
    btn.classList.remove("visible");
  }
}

// Captcha refresh (client-side placeholder)
function refreshCaptcha(el) {
  var chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  var text = "";
  for (var i = 0; i < 4; i++) {
    text += chars[Math.floor(Math.random() * chars.length)];
  }
  var textEl = el.querySelector(".captcha-text");
  if (textEl) {
    textEl.textContent = text;
  }
}

// Initialize captcha on page load
(function () {
  var captchaBox = document.getElementById("captchaBox");
  if (captchaBox) {
    refreshCaptcha(captchaBox);
  }
})();

// Login handler: validate and submit
function handleLogin(e) {
  var err = document.getElementById("errorMsg");
  var errText = document.getElementById("errorText");
  var username = document.getElementById("username").value.trim();
  var passwordEl = document.getElementById("password");
  var password = passwordEl.value;
  var publicKeyEl = document.getElementById("publicKey");

  if (!username) {
    showError(err, errText, "请输入用户名");
    return false;
  }
  if (!password) {
    showError(err, errText, "请输入密码");
    return false;
  }

  // 如果开启了前端密码加密，使用 RSA 公钥加密后再提交
  if (publicKeyEl && publicKeyEl.value) {
    var encrypted = encryptPassword(password, publicKeyEl.value);
    if (encrypted) {
      passwordEl.value = encrypted;
    }
  }

  var btn = document.getElementById("loginBtn");
  btn.classList.add("loading");
  err.classList.remove("show");
  return true;
}

function showError(el, textEl, msg) {
  textEl.textContent = msg;
  el.classList.add("show");
}

/**
 *
 * @param value
 * @param publicKey
 * @returns {*|Promise<ArrayBuffer>}
 */
function encryptPassword(value, publicKey){
    if (value && publicKey && typeof JSEncrypt !== 'undefined') {
        var encrypt = new JSEncrypt();
        encrypt.setPublicKey(publicKey);
        return encrypt.encrypt(value);
    }
    return value;
}