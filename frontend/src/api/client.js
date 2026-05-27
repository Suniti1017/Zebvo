const API_BASE = '/api';

export async function fetchPosts(filters) {
  return request(`/posts?${toQuery(filters)}`);
}

export async function fetchClusters(filters) {
  return request(`/posts/clusters?${toQuery(filters)}`);
}

export async function ingestPosts() {
  return request('/posts/ingest', { method: 'POST' });
}

export async function fetchLanguages() {
  return request('/translation/languages');
}

export async function translatePost(postId, targetLanguage) {
  return request('/translation', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ postId, targetLanguage })
  });
}

export function exportUrl(filters, format) {
  return `${API_BASE}/posts/export?${toQuery({ ...filters, format })}`;
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, options);
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: response.statusText }));
    throw new Error(error.message || 'Request failed');
  }
  return response.json();
}

function toQuery(filters) {
  const params = new URLSearchParams();
  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      params.set(key, value);
    }
  });
  return params.toString();
}
