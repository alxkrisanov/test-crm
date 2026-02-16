import { useDashboardStats } from "../api/hooks";

export default function Dashboard() {
  const { data: stats, isLoading } = useDashboardStats();

  if (isLoading) return <p className="text-gray-500">Loading...</p>;
  if (!stats) return null;

  const cards = [
    { label: "Contacts", value: stats.total_contacts },
    { label: "Companies", value: stats.total_companies },
    { label: "Deals", value: stats.total_deals },
    { label: "Open Tasks", value: stats.open_tasks },
    {
      label: "Total Deal Value",
      value: `$${stats.total_deal_value.toLocaleString()}`,
    },
  ];

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Dashboard</h1>
      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4 mb-8">
        {cards.map((c) => (
          <div
            key={c.label}
            className="bg-white rounded-lg shadow p-4 text-center"
          >
            <div className="text-sm text-gray-500">{c.label}</div>
            <div className="text-2xl font-semibold mt-1">{c.value}</div>
          </div>
        ))}
      </div>

      {stats.deals_by_stage && stats.deals_by_stage.length > 0 && (
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-lg font-semibold mb-4">Deals by Stage</h2>
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-3">
            {stats.deals_by_stage.map((s) => (
              <div key={s.stage} className="border rounded p-3 text-center">
                <div className="text-xs text-gray-500 uppercase">{s.stage}</div>
                <div className="text-lg font-semibold">{s.count}</div>
                <div className="text-xs text-gray-400">
                  ${s.value.toLocaleString()}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
