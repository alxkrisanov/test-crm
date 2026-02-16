import { useState } from "react";
import {
  useDeals,
  useCreateDeal,
  useDeleteDeal,
  useUpdateDeal,
  useMoveDealStage,
  useContacts,
  useCompanies,
} from "../api/hooks";
import type { Deal, DealStage } from "../types";

const stages: DealStage[] = [
  "lead",
  "qualified",
  "proposal",
  "negotiation",
  "won",
  "lost",
];

const stageColors: Record<DealStage, string> = {
  lead: "bg-gray-100 text-gray-700",
  qualified: "bg-blue-100 text-blue-700",
  proposal: "bg-yellow-100 text-yellow-700",
  negotiation: "bg-orange-100 text-orange-700",
  won: "bg-green-100 text-green-700",
  lost: "bg-red-100 text-red-700",
};

const empty: Partial<Deal> = {
  title: "",
  value: 0,
  currency: "USD",
  stage: "lead",
  contact_id: null,
  company_id: null,
  expected_close_date: null,
};

export default function Deals() {
  const { data: deals = [], isLoading } = useDeals();
  const { data: contacts = [] } = useContacts();
  const { data: companies = [] } = useCompanies();
  const createMut = useCreateDeal();
  const deleteMut = useDeleteDeal();
  const [editing, setEditing] = useState<Partial<Deal> | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const updateMut = useUpdateDeal(editingId ?? 0);
  const moveStageMut = useMoveDealStage();
  const [view, setView] = useState<"table" | "pipeline">("pipeline");
  const [dragOverStage, setDragOverStage] = useState<DealStage | null>(null);

  const handleDragStart = (e: React.DragEvent, deal: Deal) => {
    e.dataTransfer.setData("text/plain", String(deal.id));
    e.dataTransfer.effectAllowed = "move";
  };

  const handleDragOver = (e: React.DragEvent, stage: DealStage) => {
    e.preventDefault();
    e.dataTransfer.dropEffect = "move";
    setDragOverStage(stage);
  };

  const handleDragLeave = () => {
    setDragOverStage(null);
  };

  const handleDrop = (e: React.DragEvent, stage: DealStage) => {
    e.preventDefault();
    setDragOverStage(null);
    const dealId = Number(e.dataTransfer.getData("text/plain"));
    const deal = deals.find((d) => d.id === dealId);
    if (!deal || deal.stage === stage) return;
    moveStageMut.mutate({ deal, stage });
  };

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

  const pipelineView = (
    <div className="flex gap-4 overflow-x-auto pb-4">
      {stages.map((stage) => {
        const stageDeals = deals.filter((d) => d.stage === stage);
        const isOver = dragOverStage === stage;
        return (
          <div
            key={stage}
            className={`min-w-[220px] flex-shrink-0 rounded-lg p-3 transition-colors ${
              isOver
                ? "bg-blue-100 ring-2 ring-blue-400"
                : "bg-gray-100"
            }`}
            onDragOver={(e) => handleDragOver(e, stage)}
            onDragLeave={handleDragLeave}
            onDrop={(e) => handleDrop(e, stage)}
          >
            <div className="flex items-center justify-between mb-3">
              <span className="text-sm font-semibold uppercase text-gray-600">
                {stage}
              </span>
              <span className="text-xs bg-gray-200 rounded-full px-2 py-0.5">
                {stageDeals.length}
              </span>
            </div>
            <div className="space-y-2">
              {stageDeals.map((d) => (
                <div
                  key={d.id}
                  draggable
                  onDragStart={(e) => handleDragStart(e, d)}
                  className="bg-white rounded shadow p-3 cursor-grab active:cursor-grabbing hover:shadow-md"
                  onClick={() => {
                    setEditing(d);
                    setEditingId(d.id);
                  }}
                >
                  <div className="text-sm font-medium">{d.title}</div>
                  <div className="text-xs text-gray-500 mt-1">
                    ${d.value.toLocaleString()} {d.currency}
                  </div>
                  {d.company?.name && (
                    <div className="text-xs text-gray-400 mt-1">
                      {d.company.name}
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
        );
      })}
    </div>
  );

  const tableView = (
    <div className="bg-white shadow rounded-lg overflow-hidden">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              Title
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              Value
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              Stage
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              Company
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              Contact
            </th>
            <th className="px-4 py-3"></th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-200">
          {deals.map((d) => (
            <tr key={d.id} className="hover:bg-gray-50">
              <td className="px-4 py-3 text-sm font-medium">{d.title}</td>
              <td className="px-4 py-3 text-sm text-gray-500">
                ${d.value.toLocaleString()} {d.currency}
              </td>
              <td className="px-4 py-3 text-sm">
                <span
                  className={`px-2 py-1 rounded text-xs font-medium ${stageColors[d.stage]}`}
                >
                  {d.stage}
                </span>
              </td>
              <td className="px-4 py-3 text-sm text-gray-500">
                {d.company?.name ?? "—"}
              </td>
              <td className="px-4 py-3 text-sm text-gray-500">
                {d.contact?.name ?? "—"}
              </td>
              <td className="px-4 py-3 text-sm text-right space-x-2">
                <button
                  onClick={() => {
                    setEditing(d);
                    setEditingId(d.id);
                  }}
                  className="text-blue-600 hover:underline"
                >
                  Edit
                </button>
                <button
                  onClick={() => deleteMut.mutate(d.id)}
                  className="text-red-600 hover:underline"
                >
                  Delete
                </button>
              </td>
            </tr>
          ))}
          {deals.length === 0 && (
            <tr>
              <td
                colSpan={6}
                className="px-4 py-8 text-center text-gray-400"
              >
                No deals yet
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold">Deals</h1>
        <div className="flex items-center gap-3">
          <div className="flex bg-gray-200 rounded text-sm">
            <button
              onClick={() => setView("pipeline")}
              className={`px-3 py-1.5 rounded ${view === "pipeline" ? "bg-white shadow" : ""}`}
            >
              Pipeline
            </button>
            <button
              onClick={() => setView("table")}
              className={`px-3 py-1.5 rounded ${view === "table" ? "bg-white shadow" : ""}`}
            >
              Table
            </button>
          </div>
          <button
            onClick={() => {
              setEditing({ ...empty });
              setEditingId(null);
            }}
            className="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700"
          >
            + New Deal
          </button>
        </div>
      </div>

      {editing && (
        <div className="bg-white shadow rounded-lg p-4 mb-6 space-y-3">
          <input
            className="border rounded px-3 py-2 w-full"
            placeholder="Title"
            value={editing.title ?? ""}
            onChange={(e) => setEditing({ ...editing, title: e.target.value })}
          />
          <div className="grid grid-cols-3 gap-3">
            <input
              className="border rounded px-3 py-2"
              placeholder="Value"
              type="number"
              value={editing.value ?? 0}
              onChange={(e) =>
                setEditing({ ...editing, value: Number(e.target.value) })
              }
            />
            <input
              className="border rounded px-3 py-2"
              placeholder="Currency"
              value={editing.currency ?? "USD"}
              onChange={(e) =>
                setEditing({ ...editing, currency: e.target.value })
              }
            />
            <select
              className="border rounded px-3 py-2"
              value={editing.stage ?? "lead"}
              onChange={(e) =>
                setEditing({ ...editing, stage: e.target.value as DealStage })
              }
            >
              {stages.map((s) => (
                <option key={s} value={s}>
                  {s}
                </option>
              ))}
            </select>
          </div>
          <div className="grid grid-cols-2 gap-3">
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
          </div>
          <input
            className="border rounded px-3 py-2 w-full"
            type="date"
            value={
              editing.expected_close_date
                ? editing.expected_close_date.slice(0, 10)
                : ""
            }
            onChange={(e) =>
              setEditing({
                ...editing,
                expected_close_date: e.target.value || null,
              })
            }
          />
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
      ) : view === "pipeline" ? (
        pipelineView
      ) : (
        tableView
      )}
    </div>
  );
}
