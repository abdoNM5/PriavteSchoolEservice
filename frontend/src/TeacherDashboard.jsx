import { useState } from 'react';
import { ActionForm, Resource, fullName, useResource } from './components.jsx';

const title = { name: 'title', label: 'Title', maxLength: 150 };
const description = { name: 'description', label: 'Description', multiline: true, optional: true };
const tools = {
  grade: 'Post a grade',
  assignment: 'Publish an assignment',
  course: 'Share a course',
  announcement: 'Post an announcement',
};

export function TeacherDashboard({ api }) {
  const classrooms = useResource(api, '/teacher/classrooms');
  const [classroomId, setClassroomId] = useState('');

  return (
    <section className="panel">
      <h2>Class workspace</h2>
      <Resource resource={classrooms}>{rows => {
        if (!rows.length) return <p className="muted">An administrator can assign you to a classroom.</p>;
        const current = classroomId || rows[0].id;
        return (
          <>
            <label>Classroom
              <select value={current} onChange={event => setClassroomId(event.target.value)}>
                {rows.map(row => <option value={row.id} key={row.id}>{row.name}</option>)}
              </select>
            </label>
            <ClassTools key={current} api={api} classroomId={current} />
          </>
        );
      }}</Resource>
    </section>
  );
}

function ClassTools({ api, classroomId }) {
  const [active, setActive] = useState('grade');
  const roster = useResource(api, `/teacher/classrooms/${classroomId}/students`);

  return (
    <>
      <nav className="tabs" aria-label="Class actions">
        {Object.entries(tools).map(([id, label]) => (
          <button key={id} type="button" aria-pressed={active === id} onClick={() => setActive(id)}>
            {label}
          </button>
        ))}
      </nav>
      {active === 'grade' && (
        <Resource resource={roster}>{students => students.length ? (
          <ActionForm action="Post grade" fields={[
            { name: 'studentId', label: 'Student', options: students.map(student => ({
              id: student.id, label: `${fullName(student)} (${student.studentNumber})`,
            })) },
            { name: 'subject', label: 'Subject', maxLength: 100 },
            { name: 'score', label: 'Score', type: 'number', step: 'any', numeric: true },
            { name: 'remarks', label: 'Remarks', maxLength: 255, optional: true },
          ]} submit={({ studentId, ...body }) => api(`/teacher/students/${studentId}/grades`, { body })} />
        ) : <p className="muted">There are no students in this classroom yet.</p>}</Resource>
      )}
      {active === 'assignment' && (
        <ActionForm key={active} action="Publish assignment"
          fields={[title, description, { name: 'dueDate', label: 'Due date', type: 'datetime-local' }]}
          submit={body => api(`/teacher/classrooms/${classroomId}/assignments`, { body })} />
      )}
      {active === 'course' && (
        <ActionForm key={active} action="Share course"
          fields={[title, description, { name: 'fileUrl', label: 'Resource URL', type: 'url', maxLength: 255, optional: true }]}
          submit={body => api('/teacher/courses', { body: { ...body, classroomId } })} />
      )}
      {active === 'announcement' && (
        <ActionForm key={active} action="Post announcement"
          fields={[title, { name: 'content', label: 'Announcement', multiline: true }]}
          submit={body => api(`/teacher/classrooms/${classroomId}/announcements`, { body })} />
      )}
    </>
  );
}
