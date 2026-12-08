const UI = (() => {
  function $(selector, root = document) {
    return root.querySelector(selector);
  }

  function $all(selector, root = document) {
    return Array.from(root.querySelectorAll(selector));
  }

  function escapeHtml(value) {
    return String(value ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function toast(message, type = "success") {
    const root = $("#toast-root") || document.body;
    const el = document.createElement("div");
    el.className = `toast ${type}`;
    el.textContent = message;
    root.appendChild(el);
    setTimeout(() => el.remove(), 4200);
  }

  function showLoading(visible) {
    const overlay = $("#loading-overlay");
    if (overlay) overlay.hidden = !visible;
  }

  function setBusy(button, busy) {
    if (!button) return;
    button.disabled = busy;
    const spinner = button.querySelector(".btn-spinner");
    const label = button.querySelector(".btn-label");
    if (spinner) spinner.hidden = !busy;
    if (label && busy) label.dataset.original = label.textContent;
  }

  function clearFieldErrors(form) {
    $all(".field-error", form).forEach((el) => {
      el.textContent = "";
    });
    $all("input, select, textarea", form).forEach((el) => el.classList.remove("invalid"));
  }

  function setFieldError(form, name, message) {
    const input = form.elements[name];
    const error = form.querySelector(`[data-error-for="${name}"]`);
    if (input) input.classList.add("invalid");
    if (error) error.textContent = message || "";
  }

  function showAlert(el, message, type = "error") {
    if (!el) return;
    el.hidden = !message;
    el.className = `alert ${type}`;
    el.textContent = message || "";
  }

  function required(form, names) {
    clearFieldErrors(form);
    let valid = true;
    names.forEach((name) => {
      const field = form.elements[name];
      if (!field) return;
      const value = String(field.value || "").trim();
      if (!value) {
        setFieldError(form, name, "This field is required.");
        valid = false;
      }
    });
    return valid;
  }

  function formatMoney(value) {
    if (value == null || value === "") return "—";
    const num = Number(value);
    if (Number.isNaN(num)) return String(value);
    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2
    }).format(num);
  }

  function formatDate(value) {
    if (!value) return "—";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return String(value);
    return date.toLocaleDateString("en-IN", {
      year: "numeric",
      month: "short",
      day: "numeric"
    });
  }

  function badge(text, kind) {
    const cls = String(kind || text || "").toLowerCase();
    return `<span class="badge ${escapeHtml(cls)}">${escapeHtml(text)}</span>`;
  }

  function paginate(rows, page, pageSize) {
    const total = rows.length;
    const pages = Math.max(1, Math.ceil(total / pageSize));
    const current = Math.min(Math.max(1, page), pages);
    const start = (current - 1) * pageSize;
    return {
      rows: rows.slice(start, start + pageSize),
      total,
      pages,
      current,
      start: total ? start + 1 : 0,
      end: Math.min(start + pageSize, total)
    };
  }

  function renderTable(container, options) {
    const {
      columns,
      rows,
      page = 1,
      pageSize = 8,
      emptyText = "No records found.",
      onPageChange
    } = options;

    const pageData = paginate(rows, page, pageSize);
    if (!pageData.total) {
      container.innerHTML = `<div class="empty-state">${escapeHtml(emptyText)}</div>`;
      return;
    }

    const head = columns
      .map((col) => `<th>${escapeHtml(col.label)}</th>`)
      .join("");
    const body = pageData.rows
      .map((row) => {
        const cells = columns
          .map((col) => {
            const raw = typeof col.render === "function" ? col.render(row) : row[col.key];
            return `<td>${raw == null || raw === "" ? "—" : raw}</td>`;
          })
          .join("");
        return `<tr>${cells}</tr>`;
      })
      .join("");

    container.innerHTML = `
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr>${head}</tr></thead>
          <tbody>${body}</tbody>
        </table>
      </div>
      <div class="pagination">
        <span>Showing ${pageData.start}–${pageData.end} of ${pageData.total}</span>
        <div class="pagination-controls">
          <button type="button" class="secondary-btn" data-page="prev" ${pageData.current === 1 ? "disabled" : ""}>Previous</button>
          <button type="button" class="secondary-btn" data-page="next" ${pageData.current === pageData.pages ? "disabled" : ""}>Next</button>
        </div>
      </div>
    `;

    container.querySelector('[data-page="prev"]').addEventListener("click", () => {
      onPageChange(pageData.current - 1);
    });
    container.querySelector('[data-page="next"]').addEventListener("click", () => {
      onPageChange(pageData.current + 1);
    });
  }

  function optionList(items, valueKey, labelFn, selected) {
    const options = [`<option value="">Select</option>`].concat(
      items.map((item) => {
        const value = item[valueKey];
        const label = typeof labelFn === "function" ? labelFn(item) : item[labelFn];
        const isSelected = String(selected) === String(value) ? "selected" : "";
        return `<option value="${escapeHtml(value)}" ${isSelected}>${escapeHtml(label)}</option>`;
      })
    );
    return options.join("");
  }

  function fieldControl(field, values) {
    const value = values[field.name] ?? "";
    if (field.type === "select") {
      return `<select id="${field.name}" name="${field.name}" ${field.required ? "required" : ""}>${field.optionsHtml || ""}</select>`;
    }
    if (field.type === "textarea") {
      return `<textarea id="${field.name}" name="${field.name}" ${field.required ? "required" : ""}>${escapeHtml(value)}</textarea>`;
    }
    return `<input id="${field.name}" name="${field.name}" type="${field.type || "text"}" value="${escapeHtml(value)}" ${field.required ? "required" : ""} ${field.min != null ? `min="${field.min}"` : ""} ${field.step ? `step="${field.step}"` : ""}>`;
  }

  function openModal({ title, hint, fields, values = {}, submitLabel = "Save", onSubmit }) {
    const root = $("#modal-root");
    root.innerHTML = `
      <div class="modal-backdrop" role="dialog" aria-modal="true">
        <form class="modal" id="entity-form" novalidate>
          <h2>${escapeHtml(title)}</h2>
          <p class="hint">${escapeHtml(hint || "")}</p>
          ${fields
            .map(
              (field) => `
            <div class="form-field">
              <label for="${field.name}">${escapeHtml(field.label)}</label>
              ${fieldControl(field, values)}
              <span class="field-error" data-error-for="${field.name}"></span>
            </div>`
            )
            .join("")}
          <div id="modal-alert" class="alert" hidden></div>
          <div class="modal-actions">
            <button type="button" class="secondary-btn" data-close>Cancel</button>
            <button type="submit" class="primary-btn" id="modal-submit">
              <span class="btn-label">${escapeHtml(submitLabel)}</span>
              <span class="btn-spinner" hidden></span>
            </button>
          </div>
        </form>
      </div>
    `;

    const form = $("#entity-form", root);
    fields.forEach((field) => {
      if (values[field.name] != null && values[field.name] !== "") {
        form.elements[field.name].value = values[field.name];
      }
    });

    const close = () => {
      root.innerHTML = "";
    };

    root.querySelector("[data-close]").addEventListener("click", close);
    root.querySelector(".modal-backdrop").addEventListener("click", (event) => {
      if (event.target.classList.contains("modal-backdrop")) close();
    });

    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      const requiredNames = fields.filter((f) => f.required).map((f) => f.name);
      if (!required(form, requiredNames)) return;
      const payload = {};
      fields.forEach((field) => {
        let value = String(form.elements[field.name].value || "").trim();
        if (field.cast === "number") value = value === "" ? null : Number(value);
        payload[field.name] = value;
      });
      const submitBtn = $("#modal-submit", form);
      setBusy(submitBtn, true);
      try {
        await onSubmit(payload, form);
        close();
      } catch (error) {
        showAlert($("#modal-alert", form), error.message || "Unable to save.");
      } finally {
        setBusy(submitBtn, false);
      }
    });
  }

  function confirmDialog({ title, message, confirmLabel = "Delete", onConfirm }) {
    const root = $("#confirm-root");
    root.innerHTML = `
      <div class="confirm-backdrop">
        <div class="confirm-box">
          <h3>${escapeHtml(title || "Confirm")}</h3>
          <p>${escapeHtml(message)}</p>
          <div class="confirm-actions">
            <button type="button" class="secondary-btn" data-close>Cancel</button>
            <button type="button" class="danger-btn" id="confirm-yes">${escapeHtml(confirmLabel)}</button>
          </div>
        </div>
      </div>
    `;
    const close = () => {
      root.innerHTML = "";
    };
    root.querySelector("[data-close]").addEventListener("click", close);
    $("#confirm-yes", root).addEventListener("click", async () => {
      const btn = $("#confirm-yes", root);
      btn.disabled = true;
      try {
        await onConfirm();
        close();
      } catch (error) {
        toast(error.message || "Action failed.", "error");
        btn.disabled = false;
      }
    });
  }

  function bindSidebar() {
    const toggle = $("#sidebar-toggle");
    const sidebar = $("#sidebar");
    if (toggle && sidebar) {
      toggle.addEventListener("click", () => sidebar.classList.toggle("open"));
    }
  }

  function setUserChip() {
    const name = Auth.getUsername() || "User";
    const role = Auth.getPrimaryRole() || "";
    const nameEl = $("#user-name");
    const roleEl = $("#user-role");
    const avatar = $("#user-avatar");
    if (nameEl) nameEl.textContent = name;
    if (roleEl) roleEl.textContent = role;
    if (avatar) avatar.textContent = name.charAt(0).toUpperCase();
  }

  function setPageMeta(title, subtitle) {
    const titleEl = $("#page-title");
    const subEl = $("#page-subtitle");
    if (titleEl) titleEl.textContent = title;
    if (subEl) subEl.textContent = subtitle;
    document.title = `${title} | College ERP`;
  }

  function filterRows(rows, query, keys) {
    const q = String(query || "").trim().toLowerCase();
    if (!q) return rows;
    return rows.filter((row) =>
      keys.some((key) => String(row[key] ?? "").toLowerCase().includes(q))
    );
  }

  function togglePassword(input, button) {
    if (!input || !button) return;
    button.addEventListener("click", () => {
      const hidden = input.type === "password";
      input.type = hidden ? "text" : "password";
      button.textContent = hidden ? "Hide" : "Show";
      button.setAttribute("aria-label", hidden ? "Hide password" : "Show password");
    });
  }

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
      const modal = $("#modal-root");
      const confirm = $("#confirm-root");
      if (modal) modal.innerHTML = "";
      if (confirm) confirm.innerHTML = "";
    }
  });

  return {
    $,
    $all,
    escapeHtml,
    toast,
    showLoading,
    setBusy,
    clearFieldErrors,
    setFieldError,
    showAlert,
    required,
    formatMoney,
    formatDate,
    badge,
    renderTable,
    optionList,
    openModal,
    confirmDialog,
    bindSidebar,
    setUserChip,
    setPageMeta,
    filterRows,
    togglePassword
  };
})();
