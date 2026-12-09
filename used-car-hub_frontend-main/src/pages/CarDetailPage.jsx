import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { getCarById, submitEnquiry, bookTestDrive, buyCar, addFavorite, removeFavorite, getSellerReviews, getReviewSummary, addReview, submitReport } from '../api';
import { carImageUrl, uploadUrl } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import Spinner from '../components/Spinner';

const COMPARE_KEY = 'usedcar-compare';

export default function CarDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [car, setCar] = useState(null);
  const [images, setImages] = useState([]);
  const [activeImage, setActiveImage] = useState(null);
  const [loading, setLoading] = useState(true);
  const [notFound, setNotFound] = useState(false);
  const [isFav, setIsFav] = useState(false);

  const [enquiryMsg, setEnquiryMsg] = useState('');
  const [enquiryRemark, setEnquiryRemark] = useState('');
  const [testMsg, setTestMsg] = useState('');
  const [testDate, setTestDate] = useState('');
  const [testTime, setTestTime] = useState('');
  const [buyMsg, setBuyMsg] = useState('');
  const [buying, setBuying] = useState(false);

  const [reviews, setReviews] = useState([]);
  const [reviewSummary, setReviewSummary] = useState({ average: 0, count: 0 });
  const [reviewRating, setReviewRating] = useState(5);
  const [reviewComment, setReviewComment] = useState('');
  const [reviewMsg, setReviewMsg] = useState('');
  const [reportReason, setReportReason] = useState('');
  const [reportMsg, setReportMsg] = useState('');

  useEffect(() => {
    setLoading(true);
    getCarById(id)
      .then((res) => {
        setCar(res.data.car);
        setImages(res.data.images);
        setActiveImage(carImageUrl(res.data.car) || (res.data.images.length > 0 ? uploadUrl(res.data.images[0].imageUrl) : null));
        const sellerId = res.data.car.seller?.userId;
        if (sellerId) {
          getSellerReviews(sellerId).then((r) => setReviews(r.data));
          getReviewSummary(sellerId).then((r) => setReviewSummary(r.data));
        }
      })
      .catch(() => setNotFound(true))
      .finally(() => setLoading(false));

    const compare = JSON.parse(localStorage.getItem(COMPARE_KEY) || '[]');
    if (compare.includes(Number(id))) setInCompare(true);
  }, [id]);

  useEffect(() => {
    if (!car) return;
    document.title = `${car.brand} ${car.model} - ${car.price} | UsedCarHub`;
    let meta = document.querySelector('meta[name="description"]');
    if (!meta) {
      meta = document.createElement('meta');
      meta.setAttribute('name', 'description');
      document.head.appendChild(meta);
    }
    meta.setAttribute('content', `${car.brand} ${car.model} ${car.mfgYear}, ${car.kilometers} km, ${car.fuleType}, price Rs ${car.price} - ${car.description || 'Browse quality used cars on UsedCarHub'}`);
    return () => { document.title = 'UsedCarHub'; };
  }, [car]);

  const [inCompare, setInCompare] = useState(false);

  const toggleFavorite = async () => {
    if (!user) return navigate('/login');
    try {
      if (isFav) {
        await removeFavorite(car.carId);
        setIsFav(false);
      } else {
        await addFavorite(car.carId);
        setIsFav(true);
      }
    } catch (err) {
      if (err.response?.status === 401) navigate('/login');
    }
  };

  const toggleCompare = () => {
    const compare = JSON.parse(localStorage.getItem(COMPARE_KEY) || '[]');
    if (inCompare) {
      localStorage.setItem(COMPARE_KEY, JSON.stringify(compare.filter((c) => c !== car.carId)));
      setInCompare(false);
    } else {
      if (compare.length >= 4) {
        alert('You can compare up to 4 cars');
        return;
      }
      localStorage.setItem(COMPARE_KEY, JSON.stringify([...compare, car.carId]));
      setInCompare(true);
    }
  };

  const handleEnquiry = async (e) => {
    e.preventDefault();
    if (!user) return navigate('/login');
    try {
      await submitEnquiry({ carId: car.carId, customerName: user.name, mobile: user.phone, remark: enquiryRemark });
      setEnquiryMsg('Enquiry submitted! The seller will contact you soon.');
      setEnquiryRemark('');
    } catch (err) {
      setEnquiryMsg('');
      alert('Failed to submit enquiry.');
    }
  };

  const handleTestDrive = async (e) => {
    e.preventDefault();
    if (!user) return navigate('/login');
    try {
      await bookTestDrive({ carId: car.carId, preferredDate: testDate, preferredTime: testTime, location: car.location || '' });
      setTestMsg('Test-drive booked! The seller will confirm.');
      setTestDate('');
      setTestTime('');
    } catch {
      alert('Failed to book test drive.');
    }
  };

  const handleBuy = async () => {
    if (!user) return navigate('/login');
    if (!window.confirm(`Confirm purchase of ${car.brand} ${car.model} for Rs ${car.price}?`)) return;
    setBuying(true);
    try {
      await buyCar({ carId: car.carId, customerName: user.name, mobile: user.phone });
      setBuyMsg('Congratulations! Car purchased successfully.');
      setCar({ ...car, listingStatus: 'SOLD' });
    } catch (err) {
      alert(err.response?.data?.message || 'Purchase failed.');
    } finally {
      setBuying(false);
    }
  };

  const handleReview = async (e) => {
    e.preventDefault();
    if (!user) return navigate('/login');
    if (user.userId === car.seller?.userId) {
      setReviewMsg('You cannot review your own listing.');
      return;
    }
    try {
      await addReview({ sellerId: car.seller.userId, rating: reviewRating, comment: reviewComment });
      setReviewMsg('Review submitted!');
      setReviewComment('');
      const r = await getSellerReviews(car.seller.userId);
      setReviews(r.data);
      const s = await getReviewSummary(car.seller.userId);
      setReviewSummary(s.data);
    } catch (err) {
      setReviewMsg('');
      alert(err.response?.data?.message || 'Failed to submit review.');
    }
  };

  const handleReport = async (e) => {
    e.preventDefault();
    if (!user) return navigate('/login');
    try {
      await submitReport({ carId: car.carId, reason: reportReason });
      setReportMsg('Report submitted. Our team will review it.');
      setReportReason('');
    } catch {
      alert('Failed to submit report.');
    }
  };

  const stars = (n) => '&#9733;'.repeat(n) + '&#9734;'.repeat(5 - n);

  if (loading) return <Spinner />;

  if (notFound || !car) {
    return (
      <div className="container center" style={{ paddingTop: 60 }}>
        <h1 className="page-title">Car not found</h1>
        <Link to="/cars" className="btn btn-orange mt-16">Back to Browse</Link>
      </div>
    );
  }

  const sold = car.listingStatus === 'SOLD';
  const allImages = [carImageUrl(car), ...images.map((i) => uploadUrl(i.imageUrl))].filter(Boolean);

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <Link to="/cars" className="btn btn-gray mb-16">&larr; Back to Cars</Link>

      <div className="detail-grid">
        <div>
          <div className="card">
            {activeImage ? (
              <img className="detail-img" src={activeImage} alt={car.brand} />
            ) : (
              <div className="car-img-placeholder" style={{ height: 320 }}>&#128663;</div>
            )}
          </div>
          {allImages.length > 1 && (
            <div className="thumb-row">
              {allImages.map((img, idx) => (
                <img
                  key={idx}
                  src={img}
                  className={`thumb ${activeImage === img ? 'thumb-active' : ''}`}
                  onClick={() => setActiveImage(img)}
                  alt=""
                />
              ))}
            </div>
          )}
        </div>

        <div className="card" style={{ padding: 24 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 10 }}>
            <h1 className="page-title" style={{ fontSize: 24 }}>{car.brand} {car.model}</h1>
            <button className="btn btn-gray" onClick={toggleFavorite} title="Save to favorites">
              {isFav ? '&#10084; Saved' : '&#9825; Save'}
            </button>
          </div>
          <div className="car-price" style={{ fontSize: 26 }}>&#8377; {car.price}</div>
          {sold && <span className="status-chip status-sold">SOLD</span>}
          <div className="mb-16">
            <button className="btn btn-navy" onClick={toggleCompare}>
              {inCompare ? 'Remove from Compare' : 'Add to Compare'}
            </button>
          </div>

          <div className="detail-specs">
            <div className="spec-box"><div className="spec-label">Year</div><div className="spec-value">{car.mfgYear}</div></div>
            <div className="spec-box"><div className="spec-label">Kilometers</div><div className="spec-value">{car.kilometers} km</div></div>
            <div className="spec-box"><div className="spec-label">Fuel Type</div><div className="spec-value">{car.fuleType}</div></div>
            <div className="spec-box"><div className="spec-label">Transmission</div><div className="spec-value">{car.transmission || '-'}</div></div>
            <div className="spec-box"><div className="spec-label">Colour</div><div className="spec-value">{car.colour}</div></div>
            <div className="spec-box"><div className="spec-label">Condition</div><div className="spec-value">{car.condition || '-'}</div></div>
            <div className="spec-box"><div className="spec-label">Location</div><div className="spec-value">{car.location || '-'}</div></div>
            <div className="spec-box"><div className="spec-label">Views</div><div className="spec-value">{car.views}</div></div>
          </div>

          {car.description && (
            <div className="mb-16">
              <div className="spec-label">Description</div>
              <p style={{ color: 'var(--text)', lineHeight: 1.6 }}>{car.description}</p>
            </div>
          )}

          <div className="seller-card">
            <div>
              <strong>
                Seller: {car.seller?.name || car.ownerName}
                {car.seller?.verified && (
                  <span className="badge verified-badge" title="Verified seller">&#10003; Verified</span>
                )}
              </strong>
              <div style={{ color: 'var(--muted)', fontSize: 13 }}>
                {car.location || 'India'} &middot; {car.ownerName}
              </div>
              {car.seller && (
                <div style={{ color: 'var(--orange)', fontSize: 14, marginTop: 6 }}>
                  <span dangerouslySetInnerHTML={{ __html: stars(Math.round(reviewSummary.average)) }} />
                  <span> {reviewSummary.average.toFixed(1)} ({reviewSummary.count} reviews)</span>
                </div>
              )}
            </div>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              {user && car.seller && user.userId !== car.seller.userId && (
                <Link className="btn btn-navy" to={`/chat?user=${car.seller.userId}&carId=${car.carId}`}>&#128172; Chat</Link>
              )}
              <a className="btn btn-orange" href={`tel:${car.mobile}`}>&#128222; {car.mobile}</a>
            </div>
          </div>

          {!sold && (
            <button className="btn btn-orange btn-block mt-16" onClick={handleBuy} disabled={buying}>
              {buying ? 'Processing...' : 'Buy Now'}
            </button>
          )}
          {buyMsg && <div className="alert alert-success mt-16">{buyMsg}</div>}
        </div>
      </div>

      <div className="card form-card" style={{ marginTop: 28, maxWidth: '100%' }}>
        <h2 style={{ color: 'var(--navy)', marginBottom: 16 }}>Send an Enquiry</h2>
        {enquiryMsg && <div className="alert alert-success">{enquiryMsg}</div>}
        {!user && <div className="alert alert-error">Please <Link to="/login" style={{ fontWeight: 700 }}>login</Link> to send an enquiry.</div>}
        <form onSubmit={handleEnquiry}>
          <div className="form-group">
            <label className="label">Remark</label>
            <textarea className="textarea" rows="3" value={enquiryRemark} onChange={(e) => setEnquiryRemark(e.target.value)} placeholder="Anything you want to ask about this car" />
          </div>
          <button className="btn btn-navy" disabled={!user}>Submit Enquiry</button>
        </form>
      </div>

      <div className="card form-card" style={{ marginTop: 24, maxWidth: '100%' }}>
        <h2 style={{ color: 'var(--navy)', marginBottom: 16 }}>Book a Test Drive</h2>
        {testMsg && <div className="alert alert-success">{testMsg}</div>}
        {!user && <div className="alert alert-error">Please <Link to="/login" style={{ fontWeight: 700 }}>login</Link> to book a test drive.</div>}
        <form onSubmit={handleTestDrive} className="form-grid">
          <div>
            <label className="label">Preferred Date</label>
            <input className="input" type="date" value={testDate} onChange={(e) => setTestDate(e.target.value)} required />
          </div>
          <div>
            <label className="label">Preferred Time</label>
            <select className="select" value={testTime} onChange={(e) => setTestTime(e.target.value)} required>
              <option value="">Select time</option>
              <option>Morning (10-12)</option>
              <option>Afternoon (12-4)</option>
              <option>Evening (4-7)</option>
            </select>
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <button className="btn btn-navy" disabled={!user}>Book Test Drive</button>
          </div>
        </form>
      </div>

      <div className="card form-card" style={{ marginTop: 24, maxWidth: '100%' }}>
        <h2 style={{ color: 'var(--navy)', marginBottom: 16 }}>
          Seller Reviews
          <span style={{ color: 'var(--orange)', marginLeft: 10 }}>
            <span dangerouslySetInnerHTML={{ __html: stars(Math.round(reviewSummary.average)) }} /> {reviewSummary.average.toFixed(1)} ({reviewSummary.count})
          </span>
        </h2>
        {reviews.length === 0 && <p className="empty-state" style={{ padding: 12 }}>No reviews yet.</p>}
        {reviews.map((r) => (
          <div key={r.reviewId} className="review-item">
            <div className="review-head">
              <strong>{r.reviewerName}</strong>
              <span style={{ color: 'var(--orange)' }} dangerouslySetInnerHTML={{ __html: stars(r.rating) }} />
              <span style={{ color: 'var(--muted)', fontSize: 12 }}>{r.createdAt}</span>
            </div>
            <div style={{ color: 'var(--text)' }}>{r.comment}</div>
          </div>
        ))}
        {user && car.seller && (
          <form onSubmit={handleReview} style={{ marginTop: 16 }}>
            <div className="form-group">
              <label className="label">Your Rating</label>
              <select className="select" value={reviewRating} onChange={(e) => setReviewRating(Number(e.target.value))}>
                {[5, 4, 3, 2, 1].map((n) => (
                  <option key={n} value={n}>{'&#9733;'.repeat(n)}{'&#9734;'.repeat(5 - n)}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label className="label">Your Review</label>
              <textarea className="textarea" rows="2" value={reviewComment} onChange={(e) => setReviewComment(e.target.value)} placeholder="How was your experience with this seller?" required />
            </div>
            {reviewMsg && <div className="alert alert-success">{reviewMsg}</div>}
            <button className="btn btn-navy">Submit Review</button>
          </form>
        )}
      </div>

      <div className="card form-card" style={{ marginTop: 24, maxWidth: '100%' }}>
        <h2 style={{ color: 'var(--navy)', marginBottom: 16 }}>Report This Listing</h2>
        {reportMsg && <div className="alert alert-success">{reportMsg}</div>}
        <form onSubmit={handleReport}>
          <div className="form-group">
            <label className="label">Reason</label>
            <select className="select" value={reportReason} onChange={(e) => setReportReason(e.target.value)} required>
              <option value="">Select a reason</option>
              <option>Fraudulent listing</option>
              <option>Wrong details</option>
              <option>Spam</option>
              <option>Already sold</option>
              <option>Other</option>
            </select>
          </div>
          <button className="btn btn-danger" disabled={!user}>Submit Report</button>
        </form>
      </div>
    </div>
  );
}