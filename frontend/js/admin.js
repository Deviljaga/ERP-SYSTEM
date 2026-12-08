const AdminApp = (() => {
  const state = {
    route: "dashboard",
    cache: {},
    tables: {}
  };

  const routes = {
    dashboard: { title: "Dashboard", subtitle: "Overview of academic operations" },
    programs: { title: "Programs", subtitle: "Create and manage academic programs" },
    departments: { title: "Departments", subtitle: "Departments mapped to programs" },
    semesters: { title: "Semesters", subtitle: "Semester records by program" },
    subjects: { title: "Subjects", subtitle: "Subject catalog by department and semester" },
    faculty: { title: "Faculty", subtitle: "Faculty directory and department assignment" },
    students: { title: "Students", subtitle: "Student records and generated registration numbers" },
    attendance: { title: "Attendance", subtitle: "Daily attendance by student and subject" },
    fees: { title: "Fees", subtitle: "Fee accounts, paid amount and due amount" },
    payments: { title: "Fee Payments", subtitle: "Record student fee payments" },
    "faculty-accounts": { title: "Faculty Accounts", subtitle: "Create login accounts for existing faculty" },
    profile: { title: "Profile", subtitle: "Signed-in administrator session" }
  };

  async function load(key, path) {
    const data = await API.get(path);
    state.cache[key] = Array.isArray(data) ? data : data;
    return state.cache[key];
  }

  function findBy(list, key, value) {
    return (list || []).find((item) => String(item[key]) === String(value));
  }

  function asList(value) {
    return Array.isArray(value) ? value : [];
  }

  function tableState(name) {
    if (!state.tables[name]) {
      state.tables[name] = { page: 1, query: "" };
    }
    return state.tables[name];
  }

  function actions(id) {
    return `
      <div class="row-actions">
        <button type="button" class="secondary-btn" data-edit="${id}">Edit</button>
        <button type="button" class="danger-btn" data-delete="${id}">Delete</button>
      </div>`;
  }

  function bindTableActions(container, { onEdit, onDelete }) {
    container.querySelectorAll("[data-edit]").forEach((btn) => {
      btn.addEventListener("click", () => onEdit(btn.getAttribute("data-edit")));
    });
    container.querySelectorAll("[data-delete]").forEach((btn) => {
      btn.addEventListener("click", () => onDelete(btn.getAttribute("data-delete")));
    });
  }

  function crudLayout(name, createLabel) {
    return `
      <section class="panel">
        <div class="panel-header">
          <h2>${UI.escapeHtml(routes[name].title)}</h2>
          <div class="toolbar">
            <input class="search-input" id="${name}-search" placeholder="Search records">
            ${createLabel ? `<button type="button" class="primary-btn" id="${name}-create" style="width:auto"><span class="btn-label">${UI.escapeHtml(createLabel)}</span></button>` : ""}
          </div>
        </div>
        <div id="${name}-table"></div>
      </section>`;
  }

  async function withLoading(fn) {
    UI.showLoading(true);
    try {
      await fn();
    } catch (error) {
      if (error.status === 403) {
        UI.toast(error.message, "error");
        UI.$("#view-root").innerHTML = `<div class="access-denied">${UI.escapeHtml(error.message)}</div>`;
      } else {
        UI.toast(error.message || "Request failed.", "error");
      }
    } finally {
      UI.showLoading(false);
    }
  }

  async function renderDashboard() {
    const [programs, departments, semesters, subjects, faculty, students, attendance, fees] =
      await Promise.all([
        load("programs", "/api/admin/program/getAll"),
        load("departments", "/api/admin/dept/getAll"),
        load("semesters", "/api/admin/semesters/getAll"),
        load("subjects", "/api/admin/subject/getAll"),
        load("faculty", "/api/admin/fac/getAll"),
        load("students", "/api/admin/student/getAll"),
        load("attendance", "/api/admin/attendance/getAll"),
        load("fees", "/api/fees")
      ]);

    const recentStudents = [...asList(students)].slice(-5).reverse();
    const recentAttendance = [...asList(attendance)].slice(-5).reverse();

    UI.$("#view-root").innerHTML = `
      <section class="stats-grid">
        <article class="stat-card"><span>Programs</span><strong>${programs.length}</strong></article>
        <article class="stat-card"><span>Departments</span><strong>${departments.length}</strong></article>
        <article class="stat-card"><span>Students</span><strong>${students.length}</strong></article>
        <article class="stat-card"><span>Faculty</span><strong>${faculty.length}</strong></article>
        <article class="stat-card"><span>Subjects</span><strong>${subjects.length}</strong></article>
        <article class="stat-card"><span>Semesters</span><strong>${semesters.length}</strong></article>
        <article class="stat-card"><span>Attendance records</span><strong>${attendance.length}</strong></article>
        <article class="stat-card"><span>Fee accounts</span><strong>${asList(fees).length}</strong></article>
      </section>
      <div class="cards-2">
        <section class="panel">
          <div class="panel-header"><h3>Recent students</h3></div>
          <div id="recent-students"></div>
        </section>
        <section class="panel">
          <div class="panel-header"><h3>Recent attendance</h3></div>
          <div id="recent-attendance"></div>
        </section>
      </div>`;

    UI.renderTable(UI.$("#recent-students"), {
      columns: [
        { label: "Reg. No.", key: "regdno" },
        { label: "Name", key: "name" },
        { label: "Department", key: "departmentName" }
      ],
      rows: recentStudents,
      pageSize: 5,
      emptyText: "No students have been created yet."
    });
    UI.renderTable(UI.$("#recent-attendance"), {
      columns: [
        { label: "Student", key: "studentName" },
        { label: "Subject", key: "subjectName" },
        { label: "Date", render: (row) => UI.formatDate(row.attendanceDate) },
        { label: "Status", render: (row) => UI.badge(row.status, row.status) }
      ],
      rows: recentAttendance,
      pageSize: 5,
      emptyText: "No attendance records yet."
    });
  }

  function bindCrudSearch(name, reload) {
    const input = UI.$(`#${name}-search`);
    const tbl = tableState(name);
    if (input) {
      input.value = tbl.query;
      input.addEventListener("input", () => {
        tbl.query = input.value;
        tbl.page = 1;
        reload();
      });
    }
  }

  async function renderPrograms() {
    const rows = await load("programs", "/api/admin/program/getAll");
    UI.$("#view-root").innerHTML = crudLayout("programs", "Add program");
    const tbl = tableState("programs");
    const filtered = UI.filterRows(rows, tbl.query, ["programName", "id"]);
    const mount = UI.$("#programs-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "ID", key: "id" },
          { label: "Program", key: "programName" },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openProgramForm(findBy(rows, "id", id)),
        onDelete: (id) => removeRecord("Delete program", "This program will be permanently removed.", `/api/admin/program/${id}`, renderPrograms)
      });
    };
    paint();
    bindCrudSearch("programs", renderPrograms);
    UI.$("#programs-create").addEventListener("click", () => openProgramForm());
  }

  function openProgramForm(record) {
    UI.openModal({
      title: record ? "Edit program" : "Create program",
      hint: "Program name is stored exactly as submitted to the backend.",
      values: record || {},
      fields: [{ name: "programName", label: "Program name", required: true }],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        if (record) {
          await API.put(`/api/admin/program/update/${record.id}`, payload);
          UI.toast("Program updated.");
        } else {
          await API.post("/api/admin/program/create", payload);
          UI.toast("Program created.");
        }
        await renderPrograms();
      }
    });
  }

  async function renderDepartments() {
    const [rows, programs] = await Promise.all([
      load("departments", "/api/admin/dept/getAll"),
      load("programs", "/api/admin/program/getAll")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("departments", "Add department");
    const tbl = tableState("departments");
    const filtered = UI.filterRows(rows, tbl.query, ["departmentName", "departmentCode", "programName"]);
    const mount = UI.$("#departments-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "ID", key: "id" },
          { label: "Code", key: "departmentCode" },
          { label: "Department", key: "departmentName" },
          { label: "Program", key: "programName" },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openDepartmentForm(findBy(rows, "id", id), programs),
        onDelete: (id) => removeRecord("Delete department", "This department will be permanently removed.", `/api/admin/dept/${id}`, renderDepartments)
      });
    };
    paint();
    bindCrudSearch("departments", renderDepartments);
    UI.$("#departments-create").addEventListener("click", () => openDepartmentForm(null, programs));
  }

  function openDepartmentForm(record, programs) {
    const programId = record
      ? (findBy(programs, "programName", record.programName) || {}).id
      : "";
    UI.openModal({
      title: record ? "Edit department" : "Create department",
      hint: "Departments must be linked to an existing program.",
      values: { departmentName: record?.departmentName || "", programId },
      fields: [
        { name: "departmentName", label: "Department name", required: true },
        {
          name: "programId",
          label: "Program",
          type: "select",
          required: true,
          cast: "number",
          optionsHtml: UI.optionList(programs, "id", "programName", programId)
        }
      ],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        const body = { departmentName: payload.departmentName, programId: Number(payload.programId) };
        if (record) {
          await API.put(`/api/admin/dept/update/${record.id}`, body);
          UI.toast("Department updated.");
        } else {
          await API.post("/api/admin/dept/create", body);
          UI.toast("Department created.");
        }
        await renderDepartments();
      }
    });
  }

  async function renderSemesters() {
    const [rows, programs] = await Promise.all([
      load("semesters", "/api/admin/semesters/getAll"),
      load("programs", "/api/admin/program/getAll")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("semesters", "Add semester");
    const tbl = tableState("semesters");
    const filtered = UI.filterRows(rows, tbl.query, ["semesterName", "semesterNum", "programName"]);
    const mount = UI.$("#semesters-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "ID", key: "id" },
          { label: "Semester", key: "semesterName" },
          { label: "Number", key: "semesterNum" },
          { label: "Program", key: "programName" },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openSemesterForm(findBy(rows, "id", id), programs),
        onDelete: (id) => removeRecord("Delete semester", "This semester will be permanently removed.", `/api/admin/semesters/delete/${id}`, renderSemesters)
      });
    };
    paint();
    bindCrudSearch("semesters", renderSemesters);
    UI.$("#semesters-create").addEventListener("click", () => openSemesterForm(null, programs));
  }

  function openSemesterForm(record, programs) {
    const programId = record
      ? (findBy(programs, "programName", record.programName) || {}).id
      : "";
    UI.openModal({
      title: record ? "Edit semester" : "Create semester",
      hint: "Semester number is sent as a string, matching the backend DTO.",
      values: {
        semesterName: record?.semesterName || "",
        semesterNum: record?.semesterNum ?? "",
        programId
      },
      fields: [
        { name: "semesterName", label: "Semester name", required: true },
        { name: "semesterNum", label: "Semester number", required: true },
        {
          name: "programId",
          label: "Program",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(programs, "id", "programName", programId)
        }
      ],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        const body = {
          semesterName: payload.semesterName,
          semesterNum: String(payload.semesterNum),
          programId: Number(payload.programId)
        };
        if (record) {
          await API.put(`/api/admin/semesters/update/${record.id}`, body);
          UI.toast("Semester updated.");
        } else {
          await API.post("/api/admin/semesters/create", body);
          UI.toast("Semester created.");
        }
        await renderSemesters();
      }
    });
  }

  async function renderSubjects() {
    const [rows, departments, semesters] = await Promise.all([
      load("subjects", "/api/admin/subject/getAll"),
      load("departments", "/api/admin/dept/getAll"),
      load("semesters", "/api/admin/semesters/getAll")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("subjects", "Add subject");
    const tbl = tableState("subjects");
    const filtered = UI.filterRows(rows, tbl.query, ["subjectCode", "subjectName", "departmentName", "semesterName"]);
    const mount = UI.$("#subjects-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "Code", key: "subjectCode" },
          { label: "Subject", key: "subjectName" },
          { label: "Department", key: "departmentName" },
          { label: "Semester", key: "semesterName" },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openSubjectForm(findBy(rows, "id", id), departments, semesters),
        onDelete: (id) => removeRecord("Delete subject", "This subject will be permanently removed.", `/api/admin/subject/${id}`, renderSubjects)
      });
    };
    paint();
    bindCrudSearch("subjects", renderSubjects);
    UI.$("#subjects-create").addEventListener("click", () => openSubjectForm(null, departments, semesters));
  }

  function openSubjectForm(record, departments, semesters) {
    const departmentId = record
      ? (findBy(departments, "departmentName", record.departmentName) || {}).id
      : "";
    const semesterId = record
      ? (findBy(semesters, "semesterName", record.semesterName) || {}).id
      : "";
    UI.openModal({
      title: record ? "Edit subject" : "Create subject",
      hint: "Subject code and name must be unique according to backend rules.",
      values: {
        subjectCode: record?.subjectCode || "",
        subjectName: record?.subjectName || "",
        departmentId,
        semesterId
      },
      fields: [
        { name: "subjectCode", label: "Subject code", required: true },
        { name: "subjectName", label: "Subject name", required: true },
        {
          name: "departmentId",
          label: "Department",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(departments, "id", "departmentName", departmentId)
        },
        {
          name: "semesterId",
          label: "Semester",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(semesters, "id", "semesterName", semesterId)
        }
      ],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        const body = {
          subjectCode: payload.subjectCode,
          subjectName: payload.subjectName,
          departmentId: Number(payload.departmentId),
          semesterId: Number(payload.semesterId)
        };
        if (record) {
          await API.put(`/api/admin/subject/update/${record.id}`, body);
          UI.toast("Subject updated.");
        } else {
          await API.post("/api/admin/subject/create", body);
          UI.toast("Subject created.");
        }
        await renderSubjects();
      }
    });
  }

  async function renderFaculty() {
    const [rows, departments] = await Promise.all([
      load("faculty", "/api/admin/fac/getAll"),
      load("departments", "/api/admin/dept/getAll")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("faculty", "Add faculty");
    const tbl = tableState("faculty");
    const filtered = UI.filterRows(rows, tbl.query, ["name", "email", "phone", "empCode", "departmentName"]);
    const mount = UI.$("#faculty-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "Emp. code", key: "empCode" },
          { label: "Name", key: "name" },
          { label: "Email", key: "email" },
          { label: "Phone", key: "phone" },
          { label: "Department", key: "departmentName" },
          { label: "Role", key: "role" },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openFacultyForm(findBy(rows, "id", id), departments),
        onDelete: (id) => removeRecord("Delete faculty", "This faculty record will be permanently removed.", `/api/admin/fac/${id}`, renderFaculty)
      });
    };
    paint();
    bindCrudSearch("faculty", renderFaculty);
    UI.$("#faculty-create").addEventListener("click", () => openFacultyForm(null, departments));
  }

  function openFacultyForm(record, departments) {
    const departmentId = record
      ? (findBy(departments, "departmentName", record.departmentName) || {}).id
      : "";
    UI.openModal({
      title: record ? "Edit faculty" : "Create faculty",
      hint: "Employee code is generated by the backend after create.",
      values: record || {},
      fields: [
        { name: "name", label: "Faculty name", required: true },
        { name: "phone", label: "Phone", required: true },
        { name: "email", label: "Email", type: "email", required: true },
        {
          name: "departmentId",
          label: "Department",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(departments, "id", "departmentName", departmentId)
        }
      ],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        if (!/^[0-9]{10,12}$/.test(payload.phone)) {
          throw new Error("Phone number must contain 10 to 12 digits.");
        }
        const body = {
          name: payload.name,
          phone: payload.phone,
          email: payload.email,
          departmentId: Number(payload.departmentId)
        };
        if (record) {
          await API.put(`/api/admin/fac/update/${record.id}`, body);
          UI.toast("Faculty updated.");
        } else {
          await API.post("/api/admin/fac/create", body);
          UI.toast("Faculty created.");
        }
        await renderFaculty();
      }
    });
  }

  async function renderStudents() {
    const [rows, departments, programs] = await Promise.all([
      load("students", "/api/admin/student/getAll"),
      load("departments", "/api/admin/dept/getAll"),
      load("programs", "/api/admin/program/getAll")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("students", "Add student");
    const tbl = tableState("students");
    const filtered = UI.filterRows(rows, tbl.query, ["regdno", "name", "email", "phone", "departmentName", "programName"]);
    const mount = UI.$("#students-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "Reg. No.", key: "regdno" },
          { label: "Name", key: "name" },
          { label: "Email", key: "email" },
          { label: "Phone", key: "phone" },
          { label: "Gender", key: "gender" },
          { label: "Department", key: "departmentName" },
          { label: "Program", key: "programName" },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openStudentForm(findBy(rows, "id", id), departments, programs),
        onDelete: (id) => removeRecord("Delete student", "This student record will be permanently removed.", `/api/admin/student/${id}`, renderStudents)
      });
    };
    paint();
    bindCrudSearch("students", renderStudents);
    UI.$("#students-create").addEventListener("click", () => openStudentForm(null, departments, programs));
  }

  function openStudentForm(record, departments, programs) {
    const departmentId = record
      ? (findBy(departments, "departmentName", record.departmentName) || {}).id
      : "";
    const programId = record
      ? (findBy(programs, "programName", record.programName) || {}).id
      : "";
    UI.openModal({
      title: record ? "Edit student" : "Create student",
      hint: "The backend generates and returns the registration number.",
      values: {
        name: record?.name || "",
        email: record?.email || "",
        phone: record?.phone || "",
        dob: record?.dob || "",
        address: record?.address || "",
        gender: record?.gender || "MALE",
        departmentId,
        programId
      },
      fields: [
        { name: "name", label: "Student name", required: true },
        { name: "email", label: "Email", type: "email", required: true },
        { name: "phone", label: "Phone", required: true },
        { name: "dob", label: "Date of birth", type: "date", required: true },
        { name: "address", label: "Address", required: true },
        {
          name: "gender",
          label: "Gender",
          type: "select",
          required: true,
          optionsHtml: ["MALE", "FEMALE", "OTHERS"]
            .map((g) => `<option value="${g}">${g}</option>`)
            .join("")
        },
        {
          name: "departmentId",
          label: "Department",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(departments, "id", "departmentName", departmentId)
        },
        {
          name: "programId",
          label: "Program",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(programs, "id", "programName", programId)
        }
      ],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        const body = {
          name: payload.name,
          email: payload.email,
          phone: payload.phone,
          dob: payload.dob,
          address: payload.address,
          gender: payload.gender,
          departmentId: Number(payload.departmentId),
          programId: Number(payload.programId)
        };
        if (record) {
          await API.put(`/api/admin/student/${record.id}`, body);
          UI.toast("Student updated.");
        } else {
          const created = await API.post("/api/admin/student/create", body);
          const regd = created && created.regdno ? ` Registration number: ${created.regdno}` : "";
          UI.toast(`Student created.${regd}`);
        }
        await renderStudents();
      }
    });
  }

  async function renderAttendance() {
    const [rows, students, subjects] = await Promise.all([
      load("attendance", "/api/admin/attendance/getAll"),
      load("students", "/api/admin/student/getAll"),
      load("subjects", "/api/admin/subject/getAll")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("attendance", "Add attendance");
    const tbl = tableState("attendance");
    const filtered = UI.filterRows(rows, tbl.query, ["studentName", "subjectName", "status", "attendanceDate"]);
    const mount = UI.$("#attendance-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "Student", key: "studentName" },
          { label: "Subject", key: "subjectName" },
          { label: "Date", render: (row) => UI.formatDate(row.attendanceDate) },
          { label: "Status", render: (row) => UI.badge(row.status, row.status) },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openAttendanceForm(findBy(rows, "id", id), students, subjects),
        onDelete: (id) => removeRecord("Delete attendance", "This attendance record will be permanently removed.", `/api/admin/attendance/delete/${id}`, renderAttendance)
      });
    };
    paint();
    bindCrudSearch("attendance", renderAttendance);
    UI.$("#attendance-create").addEventListener("click", () => openAttendanceForm(null, students, subjects));
  }

  function openAttendanceForm(record, students, subjects) {
    const studentId = record
      ? (findBy(students, "name", record.studentName) || {}).id
      : "";
    const subjectId = record
      ? (findBy(subjects, "subjectName", record.subjectName) || {}).id
      : "";
    UI.openModal({
      title: record ? "Edit attendance" : "Create attendance",
      hint: "Status must be PRESENT or ABSENT.",
      values: {
        studentId,
        subjectId,
        attendanceDate: record?.attendanceDate || "",
        status: record?.status || "PRESENT"
      },
      fields: [
        {
          name: "studentId",
          label: "Student",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(students, "id", (s) => `${s.name} (${s.regdno})`, studentId)
        },
        {
          name: "subjectId",
          label: "Subject",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(subjects, "id", (s) => `${s.subjectCode} — ${s.subjectName}`, subjectId)
        },
        { name: "attendanceDate", label: "Attendance date", type: "date", required: true },
        {
          name: "status",
          label: "Status",
          type: "select",
          required: true,
          optionsHtml: ["PRESENT", "ABSENT"]
            .map((s) => `<option value="${s}" ${record?.status === s ? "selected" : ""}>${s}</option>`)
            .join("")
        }
      ],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        const body = {
          studentId: Number(payload.studentId),
          subjectId: Number(payload.subjectId),
          attendanceDate: payload.attendanceDate,
          status: payload.status
        };
        if (record) {
          await API.put(`/api/admin/attendance/update/${record.id}`, body);
          UI.toast("Attendance updated.");
        } else {
          await API.post("/api/admin/attendance/create", body);
          UI.toast("Attendance created.");
        }
        await renderAttendance();
      }
    });
  }

  async function renderFees() {
    const [rows, students] = await Promise.all([
      load("fees", "/api/fees"),
      load("students", "/api/admin/student/getAll")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("fees", "Add fee account");
    const tbl = tableState("fees");
    const filtered = UI.filterRows(rows, tbl.query, ["studentName", "registrationNumber"]);
    const mount = UI.$("#fees-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "Student", key: "studentName" },
          { label: "Reg. No.", key: "registrationNumber" },
          { label: "Total", render: (row) => UI.formatMoney(row.totalAmount) },
          { label: "Paid", render: (row) => UI.formatMoney(row.paidAmount) },
          { label: "Due", render: (row) => UI.formatMoney(row.dueAmount) },
          { label: "Actions", render: (row) => actions(row.id) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
      bindTableActions(mount, {
        onEdit: (id) => openFeeForm(findBy(rows, "id", id), students),
        onDelete: (id) => removeRecord("Delete fee account", "This fee account will be permanently removed.", `/api/fees/${id}`, renderFees)
      });
    };
    paint();
    bindCrudSearch("fees", renderFees);
    UI.$("#fees-create").addEventListener("click", () => openFeeForm(null, students));
  }

  function openFeeForm(record, students) {
    const studentId = record
      ? (findBy(students, "regdno", record.registrationNumber) || findBy(students, "name", record.studentName) || {}).id
      : "";
    UI.openModal({
      title: record ? "Edit fee account" : "Create fee account",
      hint: "Only student and total amount are sent to the backend. Paid and due amounts are calculated by the server.",
      values: {
        studentId,
        totalAmount: record?.totalAmount ?? ""
      },
      fields: [
        {
          name: "studentId",
          label: "Student",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(students, "id", (s) => `${s.name} (${s.regdno})`, studentId)
        },
        { name: "totalAmount", label: "Total amount", type: "number", min: 0, step: "0.01", required: true }
      ],
      submitLabel: record ? "Update" : "Create",
      onSubmit: async (payload) => {
        const body = {
          studentId: Number(payload.studentId),
          totalAmount: Number(payload.totalAmount)
        };
        if (record) {
          await API.put(`/api/fees/${record.id}`, body);
          UI.toast("Fee account updated.");
        } else {
          await API.post("/api/fees", body);
          UI.toast("Fee account created.");
        }
        await renderFees();
      }
    });
  }

  async function renderPayments() {
    const [rows, fees] = await Promise.all([
      load("payments", "/api/fee-payments"),
      load("fees", "/api/fees")
    ]);
    UI.$("#view-root").innerHTML = crudLayout("payments", "Record payment");
    const tbl = tableState("payments");
    const filtered = UI.filterRows(rows, tbl.query, ["studentName", "registrationNumber", "status"]);
    const mount = UI.$("#payments-table");
    const paint = () => {
      UI.renderTable(mount, {
        columns: [
          { label: "ID", key: "id" },
          { label: "Student", key: "studentName" },
          { label: "Reg. No.", key: "registrationNumber" },
          { label: "Fee ID", key: "feeId" },
          { label: "Amount", render: (row) => UI.formatMoney(row.amount) },
          { label: "Date", render: (row) => UI.formatDate(row.paymentDate) },
          { label: "Status", render: (row) => UI.badge(row.status, row.status) }
        ],
        rows: filtered,
        page: tbl.page,
        onPageChange: (page) => {
          tbl.page = page;
          paint();
        }
      });
    };
    paint();
    bindCrudSearch("payments", renderPayments);
    UI.$("#payments-create").addEventListener("click", () => openPaymentForm(fees));
  }

  function openPaymentForm(fees) {
    UI.openModal({
      title: "Record fee payment",
      hint: "Payments cannot be updated or deleted. The backend only supports create and list.",
      fields: [
        {
          name: "feeId",
          label: "Fee account",
          type: "select",
          required: true,
          optionsHtml: UI.optionList(
            fees,
            "id",
            (f) => `${f.studentName} (${f.registrationNumber}) — due ${f.dueAmount}`
          )
        },
        { name: "amount", label: "Amount", type: "number", min: 0, step: "0.01", required: true },
        {
          name: "status",
          label: "Status",
          type: "select",
          required: true,
          optionsHtml: ["SUCCESS", "PENDING", "FAILED"]
            .map((s) => `<option value="${s}">${s}</option>`)
            .join("")
        }
      ],
      submitLabel: "Record payment",
      onSubmit: async (payload) => {
        await API.post("/api/fee-payments", {
          feeId: Number(payload.feeId),
          amount: Number(payload.amount),
          status: payload.status
        });
        UI.toast("Payment recorded.");
        await renderPayments();
      }
    });
  }

  async function renderFacultyAccounts() {
    const faculty = await load("faculty", "/api/admin/fac/getAll");
    UI.$("#view-root").innerHTML = `
      <section class="panel">
        <div class="panel-header">
          <h2>Faculty login accounts</h2>
        </div>
        <p class="hint" style="color:var(--muted);margin-bottom:16px">
          Employee code and email must match an existing faculty record. This does not create faculty profiles — it only creates a login for a record already added under Faculty.
        </p>
        <form id="faculty-account-form" novalidate>
          <div class="form-grid">
            <div class="form-field">
              <label for="empCode">Faculty (employee code)</label>
              <select id="empCode" name="empCode" required>
                ${UI.optionList(faculty, "empCode", (f) => `${f.empCode} — ${f.name}`)}
              </select>
              <span class="field-error" data-error-for="empCode"></span>
            </div>
            <div class="form-field">
              <label for="email">Faculty email</label>
              <input id="email" name="email" type="email" required>
              <span class="field-error" data-error-for="email"></span>
            </div>
            <div class="form-field">
              <label for="username">Username</label>
              <input id="username" name="username" type="text" required>
              <span class="field-error" data-error-for="username"></span>
            </div>
            <div class="form-field">
              <label for="password">Password</label>
              <input id="password" name="password" type="password" minlength="8" required>
              <span class="field-error" data-error-for="password"></span>
            </div>
          </div>
          <div id="faculty-account-alert" class="alert" hidden></div>
          <button type="submit" class="primary-btn" id="faculty-account-submit" style="width:auto;min-width:180px">
            <span class="btn-label">Create account</span>
            <span class="btn-spinner" hidden></span>
          </button>
        </form>
      </section>`;

    const form = UI.$("#faculty-account-form");
    const empSelect = form.elements.empCode;
    const emailInput = form.elements.email;
    empSelect.addEventListener("change", () => {
      const selected = findBy(faculty, "empCode", empSelect.value);
      emailInput.value = selected ? selected.email : "";
    });

    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      if (!UI.required(form, ["empCode", "email", "username", "password"])) return;
      if (form.elements.password.value.length < 8) {
        UI.setFieldError(form, "password", "Password must contain at least 8 characters.");
        return;
      }
      const btn = UI.$("#faculty-account-submit");
      UI.setBusy(btn, true);
      UI.showAlert(UI.$("#faculty-account-alert"), "");
      try {
        const message = await API.post("/api/admin/faculty-accounts", {
          empCode: form.elements.empCode.value.trim(),
          email: form.elements.email.value.trim(),
          username: form.elements.username.value.trim(),
          password: form.elements.password.value
        });
        UI.toast(typeof message === "string" ? message : "Faculty account created successfully");
        form.reset();
      } catch (error) {
        UI.showAlert(UI.$("#faculty-account-alert"), error.message);
      } finally {
        UI.setBusy(btn, false);
      }
    });
  }

  function renderProfile() {
    const claims = Auth.getClaims() || {};
    UI.$("#view-root").innerHTML = `
      <section class="info-card">
        <h2>Administrator profile</h2>
        <p style="color:var(--muted);margin-top:6px">Session details from the signed JWT. There is no separate admin profile API.</p>
        <dl class="info-list">
          <dt>Username</dt><dd>${UI.escapeHtml(Auth.getUsername())}</dd>
          <dt>Role</dt><dd>${UI.escapeHtml(Auth.getPrimaryRole())}</dd>
          <dt>Roles claim</dt><dd>${UI.escapeHtml(Auth.getRoles().join(", ") || "—")}</dd>
          <dt>Token issued</dt><dd>${UI.formatDate(claims.iat ? claims.iat * 1000 : "")}</dd>
          <dt>Token expires</dt><dd>${UI.formatDate(claims.exp ? claims.exp * 1000 : "")}</dd>
          <dt>Issuer</dt><dd>${UI.escapeHtml(claims.iss || "—")}</dd>
        </dl>
      </section>`;
  }

  function removeRecord(title, message, path, reload) {
    UI.confirmDialog({
      title,
      message,
      onConfirm: async () => {
        await API.del(path);
        UI.toast("Record deleted.");
        await reload();
      }
    });
  }

  async function render() {
    const hash = (window.location.hash || "#/dashboard").replace("#/", "");
    const route = routes[hash] ? hash : "dashboard";
    state.route = route;
    UI.setPageMeta(routes[route].title, routes[route].subtitle);
    UI.$all(".nav-link").forEach((link) => {
      link.classList.toggle("active", link.dataset.route === route);
    });
    UI.$("#sidebar")?.classList.remove("open");

    const map = {
      dashboard: renderDashboard,
      programs: renderPrograms,
      departments: renderDepartments,
      semesters: renderSemesters,
      subjects: renderSubjects,
      faculty: renderFaculty,
      students: renderStudents,
      attendance: renderAttendance,
      fees: renderFees,
      payments: renderPayments,
      "faculty-accounts": renderFacultyAccounts,
      profile: renderProfile
    };
    await withLoading(map[route]);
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
