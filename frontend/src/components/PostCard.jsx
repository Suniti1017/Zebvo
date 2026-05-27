import { ExternalLink, Languages, MessageCircle, TrendingUp, Wand2 } from 'lucide-react';
import { useState } from 'react';
import { label, relativeTime } from '../utils/format.js';

export default function PostCard({ post, languages, translation, onTranslate }) {
  const [targetLanguage, setTargetLanguage] = useState('hi');
  const translated = Boolean(translation);

  return (
    <article className="group overflow-hidden rounded-md border border-line bg-white shadow-sm transition hover:-translate-y-0.5 hover:border-teal/40 hover:shadow-lg">
      <div className="h-1 bg-gradient-to-r from-teal via-plum to-coral" />
      <div className="p-5">
        <div className="mb-4 flex flex-wrap items-center gap-2 text-xs font-semibold">
          <span className="rounded-full bg-ink px-2.5 py-1 text-white">{label(post.platform)}</span>
          <span className={sentimentClass(post.sentiment)}>{label(post.sentiment)}</span>
          <span className="rounded-full bg-plum/10 px-2.5 py-1 text-plum">{label(post.category)}</span>
          <span className="ml-auto text-slate-500">{relativeTime(post.createdAt)}</span>
        </div>

        <h2 className="text-lg font-bold leading-snug text-ink">{translation?.translatedTitle || post.title}</h2>
        <p className="mt-3 text-sm leading-6 text-slate-700">{translation?.translatedContent || post.summary}</p>
        {translated && (
          <div className="mt-3 inline-flex items-center gap-1 rounded-full bg-teal/10 px-2.5 py-1 text-xs font-semibold text-teal">
            <Wand2 size={13} />
            Translated to {targetLanguage.toUpperCase()}
          </div>
        )}

        <div className="mt-5 flex flex-wrap items-center gap-3 border-t border-line pt-4 text-sm text-slate-600">
          <span className="flex items-center gap-1"><MessageCircle size={15} /> {post.author}</span>
          <span className="flex items-center gap-1"><TrendingUp size={15} /> {post.engagementScore}</span>
          <span>{post.country} / {post.language}</span>
        </div>

        <div className="mt-4 flex flex-wrap items-center gap-2">
          <select
            className="h-10 rounded-md border border-line bg-mist/50 px-2 text-sm outline-none focus:border-teal focus:bg-white"
            value={targetLanguage}
            onChange={(event) => setTargetLanguage(event.target.value)}
          >
            {Object.entries(languages).map(([code, name]) => (
              <option key={code} value={code}>{name}</option>
            ))}
          </select>
          <button
            className="flex items-center gap-2 rounded-md border border-teal/30 bg-teal/10 px-3 py-2 text-sm font-bold text-teal hover:bg-teal hover:text-white"
            onClick={() => onTranslate(post.id, targetLanguage)}
          >
            <Languages size={15} />
            Translate
          </button>
          {post.sourceUrl && (
            <a className="ml-auto rounded-md border border-line bg-white p-2 shadow-sm hover:border-teal hover:text-teal" href={post.sourceUrl} target="_blank" rel="noreferrer" title="Open source">
              <ExternalLink size={16} />
            </a>
          )}
        </div>
      </div>
    </article>
  );
}

function sentimentClass(sentiment) {
  const base = 'rounded-full px-2.5 py-1';
  if (sentiment === 'POSITIVE') return `${base} bg-emerald-100 text-emerald-800`;
  if (sentiment === 'NEGATIVE') return `${base} bg-rose-100 text-rose-800`;
  return `${base} bg-amber/15 text-amber`;
}
