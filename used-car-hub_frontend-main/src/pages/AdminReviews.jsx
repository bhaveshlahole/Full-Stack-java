import { useEffect, useState } from 'react';
import { getAdminReviews, deleteReview } from '../api';
import Spinner from '../components/Spinner';

export default function AdminReviews() {
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    getAdminReviews().then((res) => setReviews(res.data)).finally(() => setLoading(false));
  };

  useEffect(load, []);

  const stars = (n) => '&#9733;'.repeat(n) + '&#9734;'.repeat(5 - n);

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Reviews</h1>
      <p className="page-subtitle">Seller reviews submitted by customers</p>

      {loading ? (
        <Spinner />
      ) : reviews.length === 0 ? (
        <div className="empty-state">No reviews yet.</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Date</th><th>Reviewer</th><th>Seller ID</th><th>Rating</th><th>Comment</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {reviews.map((r) => (
                <tr key={r.reviewId}>
                  <td>{r.createdAt}</td>
                  <td>{r.reviewerName}</td>
                  <td>#{r.sellerId}</td>
                  <td style={{ color: 'var(--orange)' }} dangerouslySetInnerHTML={{ __html: stars(r.rating) }} />
                  <td>{r.comment}</td>
                  <td><button className="btn btn-danger" onClick={async () => { await deleteReview(r.reviewId); load(); }}>Delete</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}