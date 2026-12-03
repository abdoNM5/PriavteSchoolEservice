import { useState } from 'react';
import { Resource, Table, formatDate, fullName, useResource } from './components.jsx';

const grades = [['Subject', 'subject'], ['Score', 'score'], ['Remarks', 'remarks'], ['Posted', row => formatDate(row.createdAt)]];
const assignments = [['Assignment', 'title'], ['Description', 'description'], ['Due', row => formatDate(row.dueDate)]];
const courses = [
  ['Course', 'title'], ['Description', 'description'], ['Teacher', 'teacherName'],
  ['Resource', row => <ResourceLink value={row.fileUrl} />],
];
const announcements = [['Announcement', 'title'], ['Message', 'content'], ['By', 'authorName']];
const payments = [
  ['Student', 'studentName'], ['Month', 'month'],
  ['Amount', row => new Intl.NumberFormat('en-MA', { style: 'currency', currency: 'MAD' }).format(row.amount)],
  ['Status', row => row.paid ? 'Paid' : 'Unpaid'], ['Recorded', row => formatDate(row.paymentDate)],
];

function ResourceLink({ value }) {
  if (!value) return '—';
  try {
    const url = new URL(value);
    if (url.protocol === 'http:' || url.protocol === 'https:') {
      return <a href={url.href} target="_blank" rel="noreferrer">Open resource</a>;
    }
  } catch {
    return '—';
  }
  return '—';
}

function DataPanel({ api, path, title, columns, poll = 0 }) {
  const result = useResource(api, path, 0, poll);
  return (
    <section className="panel">
      <h2>{title}</h2>
      <Resource resource={result}>{rows => <Table rows={rows} columns={columns} />}</Resource>
    </section>
  );
}

export function StudentDashboard({ api }) {
  return (
    <div className="cards">
      <DataPanel api={api} path="/student/assignments" title="Assignments" columns={assignments} />
      <DataPanel api={api} path="/student/grades" title="Grades" columns={grades} />
      <DataPanel api={api} path="/student/courses" title="Courses" columns={courses} />
      <DataPanel api={api} path="/student/announcements" title="Announcements" columns={announcements} />
    </div>
  );
}

export function ParentDashboard({ api }) {
  const children = useResource(api, '/parent/children');
  const [selectedId, setSelectedId] = useState('');

  return (
    <div className="workspace-grid">
      <Resource resource={children}>{rows => {
        if (!rows.length) return <p className="muted">Ask the school to link your account to your child.</p>;
        const child = rows.find(row => String(row.id) === selectedId) ?? rows[0];
        const prefix = `/parent/children/${child.id}`;
        return (
          <>
            <section className="panel">
              <label>Child
                <select value={child.id} onChange={event => setSelectedId(event.target.value)}>
                  {rows.map(row => <option key={row.id} value={row.id}>{fullName(row)}</option>)}
                </select>
              </label>
            </section>
            <div className="cards" key={child.id}>
              <DataPanel api={api} path={`${prefix}/grades`} title="Grades" columns={grades} />
              <DataPanel api={api} path={`${prefix}/assignments`} title="Assignments" columns={assignments} />
            </div>
          </>
        );
      }}</Resource>
      <DataPanel api={api} path="/parent/notifications" title="Notifications" poll={5000}
        columns={[
          ['Child', row => children.data?.find(child => child.id === row.studentId)?.firstName],
          ['Update', row => row.kind === 'GRADE_POSTED' ? 'Grade posted' : 'Assignment posted'],
          ['Title', 'title'], ['Received', row => formatDate(row.deliveredAt)],
        ]} />
      <DataPanel api={api} path="/parent/payments" title="Tuition history" columns={payments} />
    </div>
  );
}
