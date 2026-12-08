const Auth = (() => {
  const TOKEN_KEY = "erp.accessToken";
  const TYPE_KEY = "erp.tokenType";
  const EXP_KEY = "erp.expiresAt";

  function parseJwt(token) {
    try {
      const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), "=");
      const json = decodeURIComponent(
        atob(padded)
          .split("")
          .map((c) => "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2))
          .join("")
      );
      return JSON.parse(json);
    } catch {
      return null;
    }
  }

  function saveSession(accessToken, tokenType, expiresIn) {
    const ttlMs = Number(expiresIn) > 0 ? Number(expiresIn) * 1000 : 0;
    const claims = parseJwt(accessToken);
    const expMs = claims && claims.exp ? claims.exp * 1000 : Date.now() + ttlMs;
    sessionStorage.setItem(TOKEN_KEY, accessToken);
    sessionStorage.setItem(TYPE_KEY, tokenType || "Bearer");
    sessionStorage.setItem(EXP_KEY, String(expMs));
  }

  function clearSession() {
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(TYPE_KEY);
    sessionStorage.removeItem(EXP_KEY);
  }

  function getToken() {
    return sessionStorage.getItem(TOKEN_KEY);
  }

  function getTokenType() {
    return sessionStorage.getItem(TYPE_KEY) || "Bearer";
  }

  function getClaims() {
    const token = getToken();
    return token ? parseJwt(token) : null;
  }

  function isExpired() {
    const exp = Number(sessionStorage.getItem(EXP_KEY) || 0);
    if (!exp) return !getToken();
    return Date.now() >= exp - 5000;
  }

  function isAuthenticated() {
    return Boolean(getToken()) && !isExpired();
  }

  function getUsername() {
    const claims = getClaims();
    return (claims && (claims.sub || claims.username)) || "";
  }

  function getRoles() {
    const claims = getClaims();
    if (!claims || claims.roles == null) return [];
    const raw = claims.roles;
    const list = Array.isArray(raw) ? raw : String(raw).split(/[\s,]+/);
    return list
      .map((role) => String(role).replace(/^ROLE_/, "").trim().toUpperCase())
      .filter(Boolean);
  }

  function getPrimaryRole() {
    const roles = getRoles();
    if (roles.includes("ADMIN")) return "ADMIN";
    if (roles.includes("FACULTY")) return "FACULTY";
    if (roles.includes("STUDENT")) return "STUDENT";
    return roles[0] || "";
  }

  function hasRole(role) {
    return getRoles().includes(String(role).toUpperCase());
  }

  function dashboardForRole(role) {
    if (role === "ADMIN") return "admin.html";
    if (role === "FACULTY") return "faculty.html";
    if (role === "STUDENT") return "student.html";
    return "index.html";
  }

  function redirectToDashboard() {
    window.location.href = dashboardForRole(getPrimaryRole());
  }

  function requireAuth(expectedRole) {
    if (!isAuthenticated()) {
      clearSession();
      window.location.replace("index.html");
      return false;
    }
    if (expectedRole && !hasRole(expectedRole)) {
      window.location.replace(dashboardForRole(getPrimaryRole()));
      return false;
    }
    return true;
  }

  function logout() {
    clearSession();
    window.location.replace("index.html");
  }

  return {
    parseJwt,
    saveSession,
    clearSession,
    getToken,
    getTokenType,
    getClaims,
    isExpired,
    isAuthenticated,
    getUsername,
    getRoles,
    getPrimaryRole,
    hasRole,
    dashboardForRole,
    redirectToDashboard,
    requireAuth,
    logout
  };
})();
