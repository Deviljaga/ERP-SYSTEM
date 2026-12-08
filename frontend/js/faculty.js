const FacultyApp = (() => {
  function render() {
    UI.setPageMeta("Faculty Workspace", "Welcome to College ERP");
    UI.$("#view-root").innerHTML = `
      <section class="notice-card">
        <span class="badge pending">Faculty portal</span>
        <h2>Welcome, ${UI.escapeHtml(Auth.getUsername() || "Faculty")}</h2>
        <p>
          You are signed in with a faculty account. Faculty-specific APIs are not currently available
          on the College ERP backend, so this workspace does not load teaching assignments, attendance
          tools or other faculty records.
        </p>
        <p style="margin-top:12px">
          Academic data continues to be managed by the administration. When faculty endpoints are
          published, this dashboard can be connected without inventing placeholder APIs.
        </p>
      </section>`;
  }

  function init() {
    UI.bindSidebar();
    UI.setUserChip();
    UI.$("#logout-btn").addEventListener("click", Auth.logout);
    render();
  }

  return { init };
})();
