import { useState } from "react";
import {
  useTasks,
  useCreateTask,
  useDeleteTask,
  useUpdateTask,
  useToggleTask,
  useContacts,
  useDeals,
} from "../api/hooks";
import type { Task } from "../types";

const empty: Partial<Task> = {
  title: "",
  description: "",
  due_date: null,
  completed: false,
  deal_id: null,
  contact_id: null,
};

export default function Tasks() {
  const { data: tasks = [], isLoading } = useTasks();
  const { data: contacts = [] } = useContacts();
  const { data: deals = [] } = useDeals();
  const createMut = useCreateTask();
  const deleteMut = useDeleteTask();
  const [editing, setEditing] = useState<Partial<Task> | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const updateMut = useUpdateTask(editingId ?? 0);
  const toggleMut = useToggleTask();

  const handleSave = () => {
    if (!editing) return;
    if (editingId) {
      updateMut.mutate(editing, {
        onSuccess: () => {
          setEditing(null);
          setEditingId(null);
        },
      });
    } else {
      createMut.mutate(editing, { onSuccess: () => setEditing(null) });
    }
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold">Tasks</h1>
        <button
          onClick={() => {
            setEditing({ ...empty });
            setEditingId(null);
          }}
          className="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700"
        >
          + New Task
        </button>
      </div>

      {editing && (
        <div className="bg-white shadow rounded-lg p-4 mb-6 space-y-3">
          <input
            className="border rounded px-3 py-2 w-full"
            placeholder="Title"
            value={editing.title ?? ""}
            onChange={(e) => setEditing({ ...editing, title: e.target.value })}
          />
          <textarea
            className="border rounded px-3 py-2 w-full"
            placeholder="Description"
            rows={2}
            value={editing.description ?? ""}
            onChange={(e) =>
              setEditing({ ...editing, description: e.target.value })
            }
          />
          <div className="grid grid-cols-3 gap-3">
            <input
              className="border rounded px-3 py-2"
              type="date"
              value={
                editing.due_date ? editing.due_date.slice(0, 10) : ""
              }
              onChange={(e) =>
                setEditing({
                  ...editing,
                  due_date: e.target.value || null,
                })
              }
            />
            <select
              className="border rounded px-3 py-2"
              value={editing.contact_id ?? ""}
              onChange={(e) =>
                setEditing({
                  ...editing,
                  contact_id: e.target.value ? Number(e.target.value) : null,
                })
              }
            >
              <option value="">No contact</option>
              {contacts.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
            <select
              className="border rounded px-3 py-2"
              value={editing.deal_id ?? ""}
              onChange={(e) =>
                setEditing({
                  ...editing,
                  deal_id: e.target.value ? Number(e.target.value) : null,
                })
              }
            >
              <option value="">No deal</option>
              {deals.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.title}
                </option>
              ))}
            </select>
          </div>
          <label className="flex items-center gap-2 text-sm">
            <input
              type="checkbox"
              checked={editing.completed ?? false}
              onChange={(e) =>
                setEditing({ ...editing, completed: e.target.checked })
              }
            />
            Completed
          </label>
          <div className="flex gap-2">
            <button
              onClick={handleSave}
              className="bg-green-600 text-white px-4 py-2 rounded text-sm hover:bg-green-700"
            >
              Save
            </button>
            <button
              onClick={() => {
                setEditing(null);
                setEditingId(null);
              }}
              className="bg-gray-200 px-4 py-2 rounded text-sm hover:bg-gray-300"
            >
              Cancel
            </button>
          </div>
        </div>
      )}

      {isLoading ? (
        <p className="text-gray-500">Loading...</p>
      ) : (
        <div className="space-y-2">
          {tasks.map((t) => (
            <div
              key={t.id}
              className={`bg-white shadow rounded-lg p-4 flex items-center justify-between ${
                t.completed ? "opacity-60" : ""
              }`}
            >
              <div className="flex items-center gap-3">
                <input
                  type="checkbox"
                  checked={t.completed}
                  onChange={() => toggleMut.mutate(t)}
                  className="w-4 h-4"
                />
                <div>
                  <div
                    className={`text-sm font-medium ${t.completed ? "line-through" : ""}`}
                  >
                    {t.title}
                  </div>
                  {t.description && (
                    <div className="text-xs text-gray-500">{t.description}</div>
                  )}
                  <div className="text-xs text-gray-400 mt-1 space-x-2">
                    {t.due_date && (
                      <span>Due: {new Date(t.due_date).toLocaleDateString()}</span>
                    )}
                    {t.contact?.name && <span>Contact: {t.contact.name}</span>}
                    {t.deal?.title && <span>Deal: {t.deal.title}</span>}
                  </div>
                </div>
              </div>
              <div className="flex gap-2 text-sm">
                <button
                  onClick={() => {
                    setEditing(t);
                    setEditingId(t.id);
                  }}
                  className="text-blue-600 hover:underline"
                >
                  Edit
                </button>
                <button
                  onClick={() => deleteMut.mutate(t.id)}
                  className="text-red-600 hover:underline"
                >
                  Delete
                </button>
              </div>
            </div>
          ))}
          {tasks.length === 0 && (
            <div className="text-center text-gray-400 py-8">No tasks yet</div>
          )}
        </div>
      )}
    </div>
  );
}
