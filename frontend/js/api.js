const API = (() => {
  const BASE_URL = "http://localhost:8080";

  class ApiError extends Error {
    constructor(status, message, body) {
      super(message);
      this.name = "ApiError";
      this.status = status;
      this.body = body;
    }
  }

  function extractMessage(status, body) {
    if (body == null || body === "") {
      if (status === 400) return "The request was invalid. Check the form and try again.";
      if (status === 401) return "Your session is invalid or has expired. Please sign in again.";
      if (status === 403) return "Access denied. You do not have permission for this action.";
      if (status === 404) return "The requested record was not found.";
      if (status === 500) return "The server encountered an error. Please try again later.";
      return `Request failed (${status}).`;
    }

    if (typeof body === "string") return body;

    if (body.message) return body.message;
    if (body.error && typeof body.error === "string") return body.error;
    if (body.detail) return body.detail;
    if (body.title) return body.title;

    if (Array.isArray(body.errors) && body.errors.length) {
      return body.errors
        .map((item) => item.defaultMessage || item.message || JSON.stringify(item))
        .join(" ");
    }

    if (body.fieldErrors && typeof body.fieldErrors === "object") {
      return Object.values(body.fieldErrors).flat().join(" ");
    }

    return `Request failed (${status}).`;
  }

  async function parseBody(response) {
    const text = await response.text();
    if (!text) return null;
    try {
      return JSON.parse(text);
    } catch {
      return text;
    }
  }

  async function request(path, options = {}) {
    const {
      method = "GET",
      body,
      auth = true,
      headers = {},
      signal
    } = options;

    const finalHeaders = {
      Accept: "application/json",
      ...headers
    };

    let payload = body;
    if (body && typeof body === "object" && !(body instanceof FormData)) {
      finalHeaders["Content-Type"] = "application/json";
      payload = JSON.stringify(body);
    }

    if (auth) {
      if (!Auth.isAuthenticated()) {
        Auth.clearSession();
        window.location.replace("index.html");
        throw new ApiError(401, "Your session is invalid or has expired. Please sign in again.");
      }
      finalHeaders.Authorization = `${Auth.getTokenType()} ${Auth.getToken()}`;
    }

    let response;
    try {
      response = await fetch(`${BASE_URL}${path}`, {
        method,
        headers: finalHeaders,
        body: payload,
        credentials: "include",
        signal
      });
    } catch {
      throw new ApiError(0, "Unable to reach the College ERP server at http://localhost:8080.");
    }

    if (response.status === 204) return null;

    const parsed = await parseBody(response);

    if (response.status === 401) {
      Auth.clearSession();
      window.location.replace("index.html");
      throw new ApiError(401, extractMessage(401, parsed), parsed);
    }

    if (!response.ok) {
      throw new ApiError(response.status, extractMessage(response.status, parsed), parsed);
    }

    return parsed;
  }

  const get = (path, options = {}) => request(path, { ...options, method: "GET" });
  const post = (path, body, options = {}) => request(path, { ...options, method: "POST", body });
  const put = (path, body, options = {}) => request(path, { ...options, method: "PUT", body });
  const del = (path, options = {}) => request(path, { ...options, method: "DELETE" });

  return {
    BASE_URL,
    ApiError,
    request,
    get,
    post,
    put,
    del
  };
})();
