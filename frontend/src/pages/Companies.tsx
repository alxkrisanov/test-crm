import { useState } from "react";
import {
  useCompanies,
  useCreateCompany,
  useDeleteCompany,
  useUpdateCompany,
} from "../api/hooks";
import type { Company } from "../types";

const empty: Partial<Company> = {
  name: "",
  domain: "",
  industry: "",
  address: "",
};

export default function Companies() {
  const { data: companies = [], isLoading } = useCompanies();
  const createMut = useCreateCompany();
  const deleteMut = useDeleteCompany();
  const [editing, setEditing] = useState<Partial<Company> | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const updateMut = useUpdateCompany(editingId ?? 0);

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
        <h1 className="text-2xl font-bold">Companies</h1>
        <button
          onClick={() => { setEditing({ ...empty }); setEditingId(null); }}
          className="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700"
        >
          + New Company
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
              placeholder="Domain (e.g. acme.com)"
              value={editing.domain ?? ""}
              onChange={(e) => setEditing({ ...editing, domain: e.target.value })}
            />
            <input
              className="border rounded px-3 py-2"
              placeholder="Industry"
              value={editing.industry ?? ""}
              onChange={(e) => setEditing({ ...editing, industry: e.target.value })}
            />
          </div>
          <input
            className="border rounded px-3 py-2 w-full"
            placeholder="Address"
            value={editing.address ?? ""}
            onChange={(e) => setEditing({ ...editing, address: e.target.value })}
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
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Domain</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Industry</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Address</th>
                <th className="px-4 py-3"></th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {companies.map((c) => (
                <tr key={c.id} className="hover:bg-gray-50">
                  <td className="px-4 py-3 text-sm font-medium">{c.name}</td>
                  <td className="px-4 py-3 text-sm text-gray-500">{c.domain}</td>
                  <td className="px-4 py-3 text-sm text-gray-500">{c.industry}</td>
                  <td className="px-4 py-3 text-sm text-gray-500">{c.address}</td>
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
              {companies.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-4 py-8 text-center text-gray-400">
                    No companies yet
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
