import { useState } from 'react';
import { ActionForm, Resource, Table, fullName, useResource } from './components.jsx';

const accountFields = [
  { name: 'firstName', label: 'First name', maxLength: 50 },
  { name: 'lastName', label: 'Last name', maxLength: 50 },
  { name: 'email', label: 'Email', type: 'email', maxLength: 100 },
  { name: 'password', label: 'Initial password', type: 'password', autoComplete: 'new-password' },
];

const accountColumns = [['Name', fullName], ['Email', 'email']];

const registries = {
  classrooms: {
    title: 'Classrooms', singular: 'classroom',
    fields: [
      { name: 'name', label: 'Classroom name', maxLength: 100 },
      { name: 'gradeLevel', label: 'Grade level', maxLength: 50 },
      { name: 'capacity', label: 'Capacity', type: 'number', min: 1, optional: true },
    ],
    columns: [['Classroom', 'name'], ['Grade level', 'gradeLevel'], ['Capacity', 'capacity']],
  },
  teachers: {
    title: 'Teachers', singular: 'teacher',
    fields: [...accountFields, { name: 'subjectSpecialty', label: 'Specialty', maxLength: 100 }],
    columns: [...accountColumns, ['Specialty', 'subjectSpecialty']],
  },
  parents: {
    title: 'Parents', singular: 'parent',
    fields: [...accountFields, { name: 'phoneNumber', label: 'Phone number', type: 'tel', maxLength: 20 }],
    columns: [...accountColumns, ['Phone', 'phoneNumber']],
  },
  students: {
    title: 'Students', singular: 'student',
    fields: [...accountFields, { name: 'studentNumber', label: 'Student number', maxLength: 50 }],
    columns: [...accountColumns, ['Student number', 'studentNumber'], ['Classroom', 'classroomName']],
  },
};

const links = {
  ...Object.fromEntries(Object.entries(registries).map(([id, info]) => [id, info.title])),
  assignments: 'Class and family links',
  payments: 'Tuition records',
  admins: 'Admin accounts',
};

export function AdminDashboard({ api }) {
  const [active, setActive] = useState('classrooms');
  const [revision, setRevision] = useState(0);
  const stats = useResource(api, '/admin/stats', revision);
  const refresh = () => setRevision(value => value + 1);

  return (
    <>
      <Resource resource={stats}>
        {data => (
          <div className="stats">
            {[
              ['Classrooms', data.totalClassrooms],
              ['Teachers', data.totalTeachers],
              ['Students', data.totalStudents],
              ['Parents', data.totalParents],
            ].map(([label, value]) => (
              <div key={label} className="stat"><span>{label}</span><strong>{value}</strong></div>
            ))}
          </div>
        )}
      </Resource>
      <nav className="tabs" aria-label="Administration">
        {Object.entries(links).map(([id, title]) => (
          <button key={id} type="button" aria-pressed={active === id} onClick={() => setActive(id)}>
            {title}
          </button>
        ))}
      </nav>
      {registries[active] && <Registry key={active} {...{ api, active, revision, refresh }} />}
      {active === 'assignments' && <Links api={api} />}
      {active === 'payments' && <Payments api={api} />}
      {active === 'admins' && (
        <section className="panel">
          <h2>Create administrator</h2>
          <ActionForm fields={accountFields} action="Create administrator"
            submit={body => api('/admin/admins', { body })} />
        </section>
      )}
    </>
  );
}

function Registry({ api, active, revision, refresh }) {
  const path = `/admin/${active}`;
  const registry = registries[active];
  const list = useResource(api, path, revision);
  return (
    <div className="split">
      <section className="panel">
        <h2>{registry.title}</h2>
        <Resource resource={list}>{rows => <Table rows={rows} columns={registry.columns} />}</Resource>
      </section>
      <section className="panel">
        <h2>Add {registry.singular}</h2>
        <ActionForm fields={registry.fields} action={`Add ${registry.singular}`}
          submit={body => api(path, { body })} onSuccess={refresh} />
      </section>
    </div>
  );
}

const options = (rows, label = fullName) => rows.map(row => ({ id: row.id, label: label(row) }));
const choice = (name, label, options) => ({ name, label, options });

function Links({ api }) {
  const teachers = useResource(api, '/admin/teachers');
  const classrooms = useResource(api, '/admin/classrooms');
  const students = useResource(api, '/admin/students');
  const parents = useResource(api, '/admin/parents');
  const loading = [teachers, classrooms, students, parents];
  const error = loading.find(resource => resource.error)?.error;
  if (error) return <p role="alert" className="error">{error}</p>;
  if (loading.some(resource => resource.data === null)) return <p role="status">Loading…</p>;

  const classroom = choice('classroom', 'Classroom', options(classrooms.data, row => row.name));
  const student = choice('student', 'Student', options(students.data));
  const teacher = choice('teacher', 'Teacher', options(teachers.data));
  const parent = choice('parent', 'Parent', options(parents.data));

  return (
    <div className="cards">
      <section className="panel">
        <h2>Assign a teacher</h2>
        <ActionForm action="Assign teacher" fields={[classroom, teacher]} submit={values =>
          api(`/admin/classrooms/${values.classroom}/teachers/${values.teacher}`, { body: {} })} />
      </section>
      <section className="panel">
        <h2>Enroll a student</h2>
        <ActionForm action="Enroll student" fields={[student, classroom]} submit={values =>
          api(`/admin/students/${values.student}/classroom/${values.classroom}`, { body: {} })} />
      </section>
      <section className="panel">
        <h2>Link a parent</h2>
        <ActionForm action="Link parent" fields={[student, parent]} submit={values =>
          api(`/admin/students/${values.student}/parent/${values.parent}`, { body: {} })} />
      </section>
    </div>
  );
}

function Payments({ api }) {
  const students = useResource(api, '/admin/students');
  return (
    <section className="panel">
      <h2>Record a tuition payment</h2>
      <Resource resource={students}>{rows => (
        <ActionForm action="Record payment" submit={body => api('/admin/payments', { body })}
          fields={[
            choice('studentId', 'Student', options(rows)),
            { name: 'month', label: 'Billing month', type: 'month' },
            { name: 'amount', label: 'Amount (MAD)', type: 'number', step: '0.01', min: '0.01' },
          ]} />
      )}</Resource>
    </section>
  );
}
