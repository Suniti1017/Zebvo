import PostCard from './PostCard.jsx';

export default function ClusterView({ clusters, languages, translations, onTranslate }) {
  if (!clusters.length) {
    return <EmptyState message="No clusters match the current filters." />;
  }

  return (
    <div className="space-y-5">
      {clusters.map((cluster) => (
        <section key={cluster.clusterId} className="rounded-md border border-line bg-white/70 p-4 shadow-sm">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="font-bold text-ink">{cluster.label}</h2>
              <p className="text-sm text-slate-600">{cluster.postCount} posts / {cluster.totalEngagement} total engagement</p>
            </div>
            <span className="rounded-full bg-teal/10 px-3 py-1 text-xs font-semibold text-teal">{cluster.clusterId}</span>
          </div>
          <div className="grid gap-5 xl:grid-cols-2">
            {cluster.posts.map((post) => (
              <PostCard key={post.id} post={post} languages={languages} translation={translations[post.id]} onTranslate={onTranslate} />
            ))}
          </div>
        </section>
      ))}
    </div>
  );
}

function EmptyState({ message }) {
  return <div className="rounded-md border border-line bg-white p-10 text-center text-slate-600 shadow-sm">{message}</div>;
}
