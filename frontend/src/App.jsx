import { Client } from '@stomp/stompjs';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { fetchClusters, fetchLanguages, fetchPosts, ingestPosts, translatePost } from './api/client.js';
import ClusterView from './components/ClusterView.jsx';
import FilterPanel from './components/FilterPanel.jsx';
import PostCard from './components/PostCard.jsx';
import Toolbar from './components/Toolbar.jsx';

const emptyFilters = {
  platform: '',
  country: '',
  language: '',
  category: '',
  sentiment: '',
  minEngagement: ''
};

export default function App() {
  const [filters, setFilters] = useState(emptyFilters);
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState('time');
  const [view, setView] = useState('posts');
  const [posts, setPosts] = useState([]);
  const [clusters, setClusters] = useState([]);
  const [languages, setLanguages] = useState({});
  const [translations, setTranslations] = useState({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [lastUpdate, setLastUpdate] = useState(null);

  const requestFilters = useMemo(() => ({ ...filters, query, sort }), [filters, query, sort]);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [nextPosts, nextClusters] = await Promise.all([
        fetchPosts(requestFilters),
        fetchClusters(requestFilters)
      ]);
      setPosts(nextPosts);
      setClusters(nextClusters);
      setLastUpdate(new Date());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [requestFilters]);

  useEffect(() => {
    fetchLanguages().then(setLanguages).catch(() => {
      setLanguages({ hi: 'Hindi', es: 'Spanish', fr: 'French', de: 'German', ar: 'Arabic', zh: 'Chinese', ja: 'Japanese', pt: 'Portuguese', ru: 'Russian', bn: 'Bengali' });
    });
  }, []);

  useEffect(() => {
    loadData();
    const interval = window.setInterval(loadData, 60_000);
    return () => window.clearInterval(interval);
  }, [loadData]);

  useEffect(() => {
    const client = new Client({
      brokerURL: `${window.location.protocol === 'https:' ? 'wss' : 'ws'}://${window.location.host}/ws`,
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe('/topic/posts', loadData);
      }
    });
    client.activate();
    return () => client.deactivate();
  }, [loadData]);

  const refresh = async () => {
    setLoading(true);
    setError('');
    try {
      await ingestPosts();
      await loadData();
    } catch (err) {
      setError(err.message);
      setLoading(false);
    }
  };

  const translate = async (postId, targetLanguage) => {
    try {
      const translated = await translatePost(postId, targetLanguage);
      setTranslations((current) => ({ ...current, [postId]: translated }));
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="min-h-screen">
      <Toolbar
        filters={requestFilters}
        query={query}
        setQuery={setQuery}
        sort={sort}
        setSort={setSort}
        view={view}
        setView={setView}
        onRefresh={refresh}
        loading={loading}
        postCount={posts.length}
        clusterCount={clusters.length}
      />
      <div className="mx-auto max-w-[1500px] lg:flex">
        <FilterPanel filters={filters} onChange={setFilters} onReset={() => setFilters(emptyFilters)} />
        <main className="flex-1 p-4 lg:p-6">
          <div className="mb-5 flex flex-wrap items-center justify-between gap-2 text-sm text-slate-600">
            <span className="rounded-full bg-white px-3 py-1 font-medium shadow-sm">{view === 'posts' ? posts.length : clusters.length} results</span>
            {lastUpdate && <span>Updated {lastUpdate.toLocaleTimeString()}</span>}
          </div>
          {error && <div className="mb-4 rounded-md border border-rose-200 bg-rose-50 p-3 text-sm text-rose-800 shadow-sm">{error}</div>}
          {view === 'posts' ? (
            posts.length ? (
              <div className="grid gap-5 xl:grid-cols-2">
                {posts.map((post) => (
                  <PostCard key={post.id} post={post} languages={languages} translation={translations[post.id]} onTranslate={translate} />
                ))}
              </div>
            ) : (
              <div className="rounded-md border border-line bg-white p-10 text-center text-slate-600 shadow-sm">No posts match the current filters.</div>
            )
          ) : (
            <ClusterView clusters={clusters} languages={languages} translations={translations} onTranslate={translate} />
          )}
        </main>
      </div>
    </div>
  );
}
