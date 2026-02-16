import { useState } from "react";
import {
  useContacts,
  useCreateContact,
  useDeleteContact,
  useUpdateContact,
} from "../api/hooks";
import { useCompanies } from "../api/hooks";
import type { Contact } from "../types";

const empty: Partial<Contact> = {
  name: "",
  email: "",
  phone: "",
  company_id: null,
  notes: "",
};

export default function Contacts() {
  const { data: contacts = [], isLoading } = useContacts();
  const { data: companies = [] } = useCompanies();
  const createMut = useCreateContact();
  const deleteMut = useDeleteContact();
  const [editing, setEditing] = useState<Partial<Contact> | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const updateMut = useUpdateContact(editingId ?? 0);

  const handleSave = () => {
    if (!editing) return;
    if (editingId) {
      updateMut.mutate(editing, { onSuccess: () => { setEditing(null); setEditingId(null); } });
    } else {
      createMut.mutate(editing, { onSuccess: () => setEditing(null) });
    }
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold">Contacts</h1>
        <button
          onClick={() => { setEditing({ ...empty }); setEditingId(null); }}
          className="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700"
        >
          + New Contact
        </button>
      </div>

      {editing && (
        <div className="bg-white shadow rounded-lg p-4 mb-6 space-y-3">
          <input
            className="border rounded px-3 py-2 w-full"
            placeholder="Name"
            value={editing.name ?? ""}
            onChange={(e) => setEditing({ ...editing, name: e.target.value })}
          />
          <div className="grid grid-cols-2 gap-3">
            <input
              className="border rounded px-3 py-2"
              placeholder="Email"
              value={editing.email ?? ""}
              onChange={(e) => setEditing({ ...editing, email: e.target.value })}
            />
            <input
              className="border rounded px-3 py-2"
              placeholder="Phone"
              value={editing.phone ?? ""}
              onChange={(e) => setEditing({ ...editing, phone: e.target.value })}
            />
          </div>
          <select
            className="border rounded px-3 py-2 w-full"
            value={editing.company_id ?? ""}
            onChange={(e) =>
              setEditing({
                ...editing,
                company_id: e.target.value ? Number(e.target.value) : null,
              })
            }
          >
            <option value="">No company</option>
            {companies.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
          <textarea
            className="border rounded px-3 py-2 w-full"
            placeholder="Notes"
            rows={2}
            value={editing.notes ?? ""}
            onChange={(e) => setEditing({ ...editing, notes: e.target.value })}
          />
          <div className="flex gap-2">
            <button
              onClick={handleSave}
              className="bg-green-600 text-white px-4 py-2 rounded text-sm hover:bg-green-700"
            >
              Save
            </button>
            <button
              onClick={() => { setEditing(null); setEditingId(null); }}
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
        <div className="bg-white shadow rounded-lg overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Name</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Email</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Phone</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Company</th>
                <th className="px-4 py-3"></th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {contacts.map((c) => (
                <tr key={c.id} className="hover:bg-gray-50">
                  <td className="px-4 py-3 text-sm font-medium">{c.name}</td>
                  <td className="px-4 py-3 text-sm text-gray-500">{c.email}</td>
                  <td className="px-4 py-3 text-sm text-gray-500">{c.phone}</td>
                  <td className="px-4 py-3 text-sm text-gray-500">
                    {c.company?.name ?? "—"}
                  </td>
                  <td className="px-4 py-3 text-sm text-right space-x-2">
                    <button
                      onClick={() => { setEditing(c); setEditingId(c.id); }}
                      className="text-blue-600 hover:underline"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => deleteMut.mutate(c.id)}
                      className="text-red-600 hover:underline"
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
              {contacts.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-4 py-8 text-center text-gray-400">
                    No contacts yet
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
