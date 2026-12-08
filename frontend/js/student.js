const StudentApp = (() => {
  const state = { profile: null, attendance: [], fee: null, payments: [] };

  const routes = {
    overview: { title: "Overview", subtitle: "Your academic and fee information" },
    profile: { title: "My Profile", subtitle: "Personal and academic details" },
    attendance: { title: "Attendance", subtitle: "Subject-wise attendance summary" },
    fees: { title: "Fees", subtitle: "Fee account, paid amount and due amount" },
    payments: { title: "Payment History", subtitle: "Payments recorded against your fees" }
  };

  async function loadData() {
    const results = await Promise.allSettled([
      API.get("/api/student/profile"),
      API.get("/api/student/attendance"),
      API.get("/api/student/fees"),
      API.get("/api/student/fees/payments")
    ]);

    state.profile = results[0].status === "fulfilled" ? results[0].value : null;
    state.attendance = results[1].status === "fulfilled" ? results[1].value || [] : [];
    state.fee = results[2].status === "fulfilled" ? results[2].value : null;
    state.payments = results[3].status === "fulfilled" ? results[3].value || [] : [];

    const failures = results.filter((item) => item.status === "rejected");
    failures.forEach((item) => {
      if (item.reason && item.reason.status === 401) throw item.reason;
      if (item.reason && item.reason.status !== 404) {
        UI.toast(item.reason.message, "error");
      }
    });
  }

  function attendanceTotals() {
    return (state.attendance || []).reduce(
      (acc, row) => {
        acc.total += Number(row.totalClasses || 0);
        acc.present += Number(row.present || 0);
        acc.absent += Number(row.absent || 0);
        return acc;
      },
      { total: 0, present: 0, absent: 0 }
    );
  }

  function profileCard() {
    const p = state.profile;
    if (!p) {
      return `<section class="info-card"><h2>Profile unavailable</h2><p>Your student profile could not be loaded. Confirm that this login is linked to a student record.</p></section>`;
    }
    return `
      <section class="info-card">
        <h2>${UI.escapeHtml(p.name || Auth.getUsername())}</h2>
        <p style="color:var(--muted);margin-top:4px">Registration number ${UI.escapeHtml(p.regdno || "—")}</p>
        <dl class="info-list">
          <dt>Email</dt><dd>${UI.escapeHtml(p.email)}</dd>
          <dt>Phone</dt><dd>${UI.escapeHtml(p.phone)}</dd>
          <dt>Date of birth</dt><dd>${UI.formatDate(p.dob)}</dd>
          <dt>Gender</dt><dd>${UI.escapeHtml(p.gender)}</dd>
          <dt>Address</dt><dd>${UI.escapeHtml(p.address)}</dd>
          <dt>Department</dt><dd>${UI.escapeHtml(p.departmentName)}</dd>
          <dt>Program</dt><dd>${UI.escapeHtml(p.programName)}</dd>
          <dt>Role</dt><dd>${UI.escapeHtml(p.role || "STUDENT")}</dd>
        </dl>
      </section>`;
  }

  function renderOverview() {
    const totals = attendanceTotals();
    const percent = totals.total ? ((totals.present / totals.total) * 100).toFixed(1) : "0.0";
    const fee = state.fee;
    UI.$("#view-root").innerHTML = `
      <section class="stats-grid">
        <article class="stat-card"><span>Registration no.</span><strong>${UI.escapeHtml(state.profile?.regdno || "—")}</strong></article>
        <article class="stat-card"><span>Attendance</span><strong>${percent}%</strong></article>
        <article class="stat-card"><span>Paid</span><strong>${UI.formatMoney(fee?.paidAmount)}</strong></article>
        <article class="stat-card"><span>Due</span><strong>${UI.formatMoney(fee?.dueAmount)}</strong></article>
      </section>
      <div class="cards-2">
        ${profileCard()}
        <section class="info-card">
          <h2>Fee snapshot</h2>
          ${
            fee
              ? `<dl class="info-list">
                  <dt>Total amount</dt><dd>${UI.formatMoney(fee.totalAmount)}</dd>
                  <dt>Paid amount</dt><dd>${UI.formatMoney(fee.paidAmount)}</dd>
                  <dt>Due amount</dt><dd>${UI.formatMoney(fee.dueAmount)}</dd>
                </dl>`
              : `<p style="color:var(--muted);margin-top:12px">No fee account is available for this student yet.</p>`
          }
        </section>
      </div>`;
  }

  function renderProfile() {
    UI.$("#view-root").innerHTML = profileCard();
  }

  function renderAttendance() {
    const totals = attendanceTotals();
    const percent = totals.total ? ((totals.present / totals.total) * 100).toFixed(1) : "0.0";
    UI.$("#view-root").innerHTML = `
      <section class="stats-grid">
        <article class="stat-card"><span>Total classes</span><strong>${totals.total}</strong></article>
        <article class="stat-card"><span>Present</span><strong>${totals.present}</strong></article>
        <article class="stat-card"><span>Absent</span><strong>${totals.absent}</strong></article>
        <article class="stat-card"><span>Overall</span><strong>${percent}%</strong></article>
      </section>
      <section class="panel">
        <div class="panel-header"><h2>Subject-wise attendance</h2></div>
        <div id="attendance-table"></div>
      </section>`;
    UI.renderTable(UI.$("#attendance-table"), {
      columns: [
        { label: "Subject", key: "subjectName" },
        { label: "Total", key: "totalClasses" },
        { label: "Present", key: "present" },
        { label: "Absent", key: "absent" },
        {
          label: "Percentage",
          render: (row) => {
            const value = Number(row.percentage || 0);
            return `${value.toFixed(1)}%<div class="progress-bar"><span style="width:${Math.min(100, value)}%"></span></div>`;
          }
        }
      ],
      rows: state.attendance,
      emptyText: "No attendance summary is available yet."
    });
  }

  function renderFees() {
    const fee = state.fee;
    UI.$("#view-root").innerHTML = fee
      ? `
        <section class="stats-grid">
          <article class="stat-card"><span>Total amount</span><strong>${UI.formatMoney(fee.totalAmount)}</strong></article>
          <article class="stat-card"><span>Paid amount</span><strong>${UI.formatMoney(fee.paidAmount)}</strong></article>
          <article class="stat-card"><span>Due amount</span><strong>${UI.formatMoney(fee.dueAmount)}</strong></article>
          <article class="stat-card"><span>Reg. No.</span><strong>${UI.escapeHtml(fee.registrationNumber || state.profile?.regdno || "—")}</strong></article>
        </section>
        <section class="info-card">
          <h2>Fee details</h2>
          <dl class="info-list">
            <dt>Student</dt><dd>${UI.escapeHtml(fee.studentName || state.profile?.name)}</dd>
            <dt>Registration number</dt><dd>${UI.escapeHtml(fee.registrationNumber)}</dd>
            <dt>Total</dt><dd>${UI.formatMoney(fee.totalAmount)}</dd>
            <dt>Paid</dt><dd>${UI.formatMoney(fee.paidAmount)}</dd>
            <dt>Due</dt><dd>${UI.formatMoney(fee.dueAmount)}</dd>
          </dl>
        </section>`
      : `<section class="info-card"><h2>No fee record</h2><p>The administration has not created a fee account for this student yet.</p></section>`;
  }

  function renderPayments() {
    UI.$("#view-root").innerHTML = `
      <section class="panel">
        <div class="panel-header"><h2>Payment history</h2></div>
        <div id="payments-table"></div>
      </section>`;
    UI.renderTable(UI.$("#payments-table"), {
      columns: [
        { label: "Date", render: (row) => UI.formatDate(row.paymentDate) },
        { label: "Amount", render: (row) => UI.formatMoney(row.amount) },
        { label: "Status", render: (row) => UI.badge(row.status, row.status) },
        { label: "Fee ID", key: "feeId" }
      ],
      rows: state.payments,
      emptyText: "No payments have been recorded yet."
    });
  }

  async function render() {
    const hash = (window.location.hash || "#/overview").replace("#/", "");
    const route = routes[hash] ? hash : "overview";
    UI.setPageMeta(routes[route].title, routes[route].subtitle);
    UI.$all(".nav-link").forEach((link) => {
      link.classList.toggle("active", link.dataset.route === route);
    });
    UI.$("#sidebar")?.classList.remove("open");
    UI.showLoading(true);
    try {
      await loadData();
      if (state.profile?.name) {
        UI.$("#user-name").textContent = state.profile.name;
        UI.$("#user-avatar").textContent = state.profile.name.charAt(0).toUpperCase();
      }
      const map = {
        overview: renderOverview,
        profile: renderProfile,
        attendance: renderAttendance,
        fees: renderFees,
        payments: renderPayments
      };
      map[route]();
    } catch (error) {
      UI.$("#view-root").innerHTML = `<div class="access-denied">${UI.escapeHtml(error.message)}</div>`;
    } finally {
      UI.showLoading(false);
    }
  }

  function init() {
    UI.bindSidebar();
    UI.setUserChip();
    UI.$("#logout-btn").addEventListener("click", Auth.logout);
    window.addEventListener("hashchange", render);
    render();
  }

  return { init };
})();
