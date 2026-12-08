(() => {
  const page = document.body.dataset.page;
  const requiredRole = document.body.dataset.requiredRole;

  function bindLogin() {
    if (Auth.isAuthenticated()) {
      Auth.redirectToDashboard();
      return;
    }
    const form = document.getElementById("login-form");
    const alertBox = document.getElementById("login-alert");
    const submit = document.getElementById("login-submit");
    UI.togglePassword(form.elements.password, document.getElementById("toggle-password"));

    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      UI.showAlert(alertBox, "");
      if (!UI.required(form, ["username", "password"])) return;
      UI.setBusy(submit, true);
      try {
        const response = await API.post(
          "/api/auth/login",
          {
            username: form.elements.username.value.trim(),
            password: form.elements.password.value
          },
          { auth: false }
        );
        if (!response || !response.accessToken) {
          throw new Error("Login succeeded but no access token was returned.");
        }
        Auth.saveSession(response.accessToken, response.tokenType, response.expiresIn);
        Auth.redirectToDashboard();
      } catch (error) {
        UI.showAlert(alertBox, error.message || "Unable to sign in.");
      } finally {
        UI.setBusy(submit, false);
      }
    });
  }

  function bindRegister() {
    const form = document.getElementById("register-form");
    const alertBox = document.getElementById("register-alert");
    const submit = document.getElementById("register-submit");
    UI.togglePassword(form.elements.password, document.getElementById("toggle-password"));

    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      UI.showAlert(alertBox, "");
      if (!UI.required(form, ["regdno", "email", "username", "password", "confirmPassword"])) return;

      const email = form.elements.email.value.trim();
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        UI.setFieldError(form, "email", "Enter a valid email address.");
        return;
      }
      if (form.elements.password.value.length < 8) {
        UI.setFieldError(form, "password", "Password must contain at least 8 characters.");
        return;
      }
      if (form.elements.password.value !== form.elements.confirmPassword.value) {
        UI.setFieldError(form, "confirmPassword", "Passwords do not match.");
        return;
      }

      UI.setBusy(submit, true);
      try {
        const message = await API.post(
          "/api/auth/register",
          {
            regdno: form.elements.regdno.value.trim(),
            email,
            username: form.elements.username.value.trim(),
            password: form.elements.password.value
          },
          { auth: false }
        );
        UI.toast(typeof message === "string" ? message : "Student registered successfully");
        UI.showAlert(alertBox, "Account created. You can now sign in.", "success");
        setTimeout(() => {
          window.location.href = "index.html";
        }, 900);
      } catch (error) {
        UI.showAlert(alertBox, error.message || "Registration failed.");
      } finally {
        UI.setBusy(submit, false);
      }
    });
  }

  document.addEventListener("DOMContentLoaded", () => {
    if (page === "login") {
      bindLogin();
      return;
    }
    if (page === "register") {
      bindRegister();
      return;
    }
    if (!Auth.requireAuth(requiredRole)) return;
    UI.setUserChip();
    if (page === "admin") AdminApp.init();
    if (page === "student") StudentApp.init();
    if (page === "faculty") FacultyApp.init();
  });
})();
