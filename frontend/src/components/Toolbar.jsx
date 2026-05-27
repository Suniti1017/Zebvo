import { Activity, Download, Layers3, RefreshCw, Search, Sparkles } from 'lucide-react';
import { exportUrl } from '../api/client.js';

export default function Toolbar({ filters, query, setQuery, sort, setSort, view, setView, onRefresh, loading, postCount, clusterCount }) {
  return (
    <div className="border-b border-line bg-white/90 px-4 py-4 shadow-sm backdrop-blur">
      <div className="mx-auto max-w-[1500px]">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div>
          <div className="mb-2 inline-flex items-center gap-2 rounded-full bg-teal/10 px-3 py-1 text-xs font-semibold text-teal">
            <Sparkles size={14} />
            Live passport signal desk
          </div>
          <h1 className="text-2xl font-bold tracking-tight text-ink">Passport Social Intelligence</h1>
          <p className="text-sm text-slate-600">Last 24 hours across X, Reddit, YouTube, and news-like sources</p>
        </div>
        <div className="grid grid-cols-2 gap-2 sm:flex sm:flex-wrap sm:items-center">
          <Metric icon={<Activity size={16} />} label="Posts" value={postCount} />
          <Metric icon={<Layers3 size={16} />} label="Clusters" value={clusterCount} />
          <a className="rounded-md border border-line bg-white p-2 shadow-sm hover:border-teal hover:text-teal" href={exportUrl(filters, 'csv')} title="Export CSV">
            <Download size={17} />
          </a>
          <a className="rounded-md border border-line bg-white px-3 py-2 text-sm font-semibold shadow-sm hover:border-coral hover:text-coral" href={exportUrl(filters, 'pdf')}>
            PDF
          </a>
          <button className="flex items-center justify-center gap-2 rounded-md bg-teal px-4 py-2 text-sm font-semibold text-white shadow-sm shadow-teal/20 hover:brightness-95" onClick={onRefresh}>
            <RefreshCw size={16} className={loading ? 'animate-spin' : ''} />
            Refresh
          </button>
        </div>
      </div>

      <div className="mt-5 grid gap-3 lg:grid-cols-[1fr_auto_auto]">
        <label className="relative block">
          <Search className="absolute left-3 top-3 text-slate-400" size={18} />
          <input
            className="h-12 w-full rounded-md border border-line bg-white pl-10 pr-3 shadow-sm outline-none transition focus:border-teal focus:ring-4 focus:ring-teal/10"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            placeholder="Search passport issues, slots, scams, visas"
          />
        </label>
        <select className="h-12 rounded-md border border-line bg-white px-3 shadow-sm outline-none focus:border-teal focus:ring-4 focus:ring-teal/10" value={sort} onChange={(event) => setSort(event.target.value)}>
          <option value="time">Sort by time</option>
          <option value="engagement">Sort by engagement</option>
          <option value="relevance">Sort by relevance</option>
        </select>
        <div className="grid h-12 grid-cols-2 rounded-md border border-line bg-mist p-1 shadow-inner">
          <button className={tabClass(view === 'posts')} onClick={() => setView('posts')}>Posts</button>
          <button className={tabClass(view === 'clusters')} onClick={() => setView('clusters')}>Clusters</button>
        </div>
      </div>
      </div>
    </div>
  );
}

function tabClass(active) {
  return `rounded px-3 text-sm font-semibold transition ${active ? 'bg-white text-ink shadow-sm' : 'text-slate-600 hover:text-ink'}`;
}

function Metric({ icon, label, value }) {
  return (
    <div className="flex min-w-24 items-center gap-2 rounded-md border border-line bg-white px-3 py-2 shadow-sm">
      <span className="text-teal">{icon}</span>
      <span>
        <span className="block text-xs text-slate-500">{label}</span>
        <span className="block text-sm font-bold text-ink">{value}</span>
      </span>
    </div>
  );
}
