import { Filter, RotateCcw } from 'lucide-react';
import { label } from '../utils/format.js';

const platforms = ['', 'TWITTER_X', 'REDDIT', 'YOUTUBE', 'NEWS'];
const categories = ['', 'APPLICATION', 'RENEWAL', 'APPOINTMENT', 'TATKAL', 'VISA', 'TRAVEL_ISSUES', 'GOVERNMENT_ANNOUNCEMENTS', 'SCAMS', 'NEWS', 'PERSONAL_EXPERIENCES'];
const sentiments = ['', 'POSITIVE', 'NEUTRAL', 'NEGATIVE'];
const languages = ['', 'en', 'es', 'hi', 'fr', 'de'];

export default function FilterPanel({ filters, onChange, onReset }) {
  const update = (key, value) => onChange({ ...filters, [key]: value });

  return (
    <aside className="border-b border-line bg-white/80 p-4 backdrop-blur lg:sticky lg:top-0 lg:min-h-[calc(100vh-120px)] lg:w-80 lg:border-b-0 lg:border-r lg:p-5">
      <div className="mb-5 flex items-center justify-between">
        <div className="flex items-center gap-2 text-sm font-bold uppercase tracking-wide text-slate-600">
          <Filter size={18} />
          Filters
        </div>
        <button className="rounded-md border border-line bg-white p-2 shadow-sm hover:border-coral hover:text-coral" onClick={onReset} title="Reset filters">
          <RotateCcw size={16} />
        </button>
      </div>

      <div className="space-y-4 rounded-md border border-line bg-white p-4 shadow-sm">
        <Select labelText="Platform" value={filters.platform} options={platforms} onChange={(value) => update('platform', value)} />
        <Select labelText="Language" value={filters.language} options={languages} onChange={(value) => update('language', value)} />
        <Select labelText="Category" value={filters.category} options={categories} onChange={(value) => update('category', value)} />
        <Select labelText="Sentiment" value={filters.sentiment} options={sentiments} onChange={(value) => update('sentiment', value)} />
        <label className="block">
          <span className="mb-1 block text-xs font-bold uppercase tracking-wide text-slate-500">Country</span>
          <input
            className="h-11 w-full rounded-md border border-line bg-mist/40 px-3 outline-none transition focus:border-teal focus:bg-white focus:ring-4 focus:ring-teal/10"
            value={filters.country}
            onChange={(event) => update('country', event.target.value)}
            placeholder="India"
          />
        </label>
        <label className="block">
          <span className="mb-1 block text-xs font-bold uppercase tracking-wide text-slate-500">Minimum engagement</span>
          <input
            className="h-11 w-full rounded-md border border-line bg-mist/40 px-3 outline-none transition focus:border-teal focus:bg-white focus:ring-4 focus:ring-teal/10"
            type="number"
            min="0"
            value={filters.minEngagement}
            onChange={(event) => update('minEngagement', event.target.value)}
            placeholder="100"
          />
        </label>
      </div>
    </aside>
  );
}

function Select({ labelText, value, options, onChange }) {
  return (
    <label className="block">
      <span className="mb-1 block text-xs font-bold uppercase tracking-wide text-slate-500">{labelText}</span>
      <select
        className="h-11 w-full rounded-md border border-line bg-mist/40 px-3 outline-none transition focus:border-teal focus:bg-white focus:ring-4 focus:ring-teal/10"
        value={value}
        onChange={(event) => onChange(event.target.value)}
      >
        {options.map((option) => (
          <option key={option || 'all'} value={option}>
            {option ? label(option) : 'All'}
          </option>
        ))}
      </select>
    </label>
  );
}
