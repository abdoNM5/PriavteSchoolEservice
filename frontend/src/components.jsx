import { useEffect, useState } from 'react';

export function useResource(api, path, revision = 0, interval = 0) {
  const [result, setResult] = useState({ data: null, error: '' });

  useEffect(() => {
    const controller = new AbortController();
    let timer;

    async function load() {
      try {
        const data = await api(path, { signal: controller.signal });
        if (!controller.signal.aborted) setResult({ data, error: '' });
      } catch (error) {
        if (!controller.signal.aborted) {
          setResult(previous => ({ ...previous, error: error.message }));
        }
      } finally {
        if (interval && !controller.signal.aborted) timer = setTimeout(load, interval);
      }
    }

    load();
    return () => {
      controller.abort();
      clearTimeout(timer);
    };
  }, [api, path, revision, interval]);

  return result;
}

export function Resource({ resource, children }) {
  return (
    <>
      {resource.error && <p role="alert" className="error">{resource.error}</p>}
      {resource.data !== null && children(resource.data)}
      {resource.data === null && !resource.error && <p role="status">Loading…</p>}
    </>
  );
}

export function Table({ rows, columns, empty = 'No records yet.' }) {
  if (!rows.length) return <p className="muted">{empty}</p>;
  return (
    <div className="table-scroll">
      <table>
        <thead><tr>{columns.map(([heading]) => <th key={heading} scope="col">{heading}</th>)}</tr></thead>
        <tbody>
          {rows.map(row => (
            <tr key={row.id}>
              {columns.map(([heading, value]) => (
                <td key={heading}>{(typeof value === 'function' ? value(row) : row[value]) ?? '—'}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export function ActionForm({ fields, submit, action, onSuccess }) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const inputs = new FormData(form);
    const values = {};
    for (const field of fields) {
      const value = inputs.get(field.name);
      if (value !== '') values[field.name] = field.numeric ? Number(value) : value;
    }

    setBusy(true);
    setMessage('');
    setError('');
    try {
      await submit(values);
      form.reset();
      setMessage('Saved.');
      onSuccess?.();
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="action-form" onSubmit={handleSubmit}>
      <fieldset disabled={busy}>
        {fields.map(({ name, label, options, optional, multiline, numeric, ...attributes }) => (
          <label key={name}>
            {label}{optional && ' (optional)'}
            {options ? (
              <select name={name} required={!optional} defaultValue="">
                <option value="">Choose…</option>
                {options.map(option => <option key={option.id} value={option.id}>{option.label}</option>)}
              </select>
            ) : multiline ? (
              <textarea name={name} required={!optional} rows="3" {...attributes} />
            ) : (
              <input name={name} required={!optional} {...attributes} />
            )}
          </label>
        ))}
        <button>{busy ? 'Saving…' : action}</button>
      </fieldset>
      {error && <p role="alert" className="error">{error}</p>}
      {message && <p role="status" className="success">{message}</p>}
    </form>
  );
}

export const fullName = user => `${user.firstName} ${user.lastName}`;

export function formatDate(value) {
  return value ? new Date(value).toLocaleString() : '—';
}
