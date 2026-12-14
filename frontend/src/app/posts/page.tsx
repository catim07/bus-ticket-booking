import type { Metadata } from 'next';
import '@/styles/post.css';
import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export const metadata: Metadata = {
  title: `${VI.nav.posts} | ${VI.brand.name}`,
  description: 'Tin tức và thông báo mới nhất từ VivuToday',
};

export default async function PostsPage() {
  const posts = await api.getPosts();

  return (
    <div className="container py-5 posts-page">
      <h1 className="fw-bold mb-4">{VI.nav.posts}</h1>
      {posts.length === 0 ? (
        <p className="text-muted">{VI.common.empty}</p>
      ) : (
        <div className="row g-3">
          {posts.map((p, idx) => (
            <div className="col-md-4" key={String(p.id ?? idx)}>
              <div className="card h-100 shadow-sm">
                <div className="card-body">
                  <h5 className="fw-bold">{p.title}</h5>
                  {p.createdAt && <p className="text-muted small mb-2">{p.createdAt}</p>}
                  <p className="text-muted small mb-0">{p.summary || p.content || ''}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

