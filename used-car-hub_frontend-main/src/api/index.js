import api from './client';

export const register = (data) => api.post('/auth/register', data);
export const login = (email, password) => api.post('/auth/login', { email, password });
export const getMe = () => api.get('/auth/me');
export const updateProfile = (data) => api.put('/auth/profile', data);
export const changePassword = (data) => api.put('/auth/password', data);
export const uploadDocument = (formData) => api.post('/auth/document', formData, { headers: { 'Content-Type': 'multipart/form-data' } });

export const searchCars = (params) => api.get('/cars', { params });
export const getFeaturedCars = () => api.get('/cars/featured');
export const getLatestCars = () => api.get('/cars/latest');
export const getPopularBrands = () => api.get('/cars/popular-brands');
export const getCarById = (id) => api.get(`/cars/${id}`);
export const getMyCars = () => api.get('/cars/mine');
export const addCar = (formData) => api.post('/cars', formData, { headers: { 'Content-Type': 'multipart/form-data' } });
export const updateCar = (id, formData) => api.put(`/cars/${id}`, formData, { headers: { 'Content-Type': 'multipart/form-data' } });
export const deleteCar = (id) => api.delete(`/cars/${id}`);
export const pauseCar = (id) => api.patch(`/cars/${id}/pause`);
export const resumeCar = (id) => api.patch(`/cars/${id}/resume`);
export const repostCar = (id) => api.post(`/cars/${id}/repost`);
export const featureCar = (id) => api.post(`/cars/${id}/feature`);

export const getChatThreads = () => api.get('/chat/threads');
export const getConversation = (otherUserId, carId) => api.get(`/chat/${otherUserId}`, { params: { carId } });
export const sendChat = (data) => api.post('/chat', data);
export const markChatRead = (data) => api.post('/chat/read', data);
export const getChatUnread = () => api.get('/chat/unread-count');

export const getSellerReviews = (sellerId) => api.get(`/reviews/seller/${sellerId}`);
export const getReviewSummary = (sellerId) => api.get(`/reviews/seller/${sellerId}/summary`);
export const addReview = (data) => api.post('/reviews', data);

export const submitReport = (data) => api.post('/reports', data);

export const getCategories = () => api.get('/categories/brands');
export const getLocations = () => api.get('/categories/locations');

export const getActiveBanners = () => api.get('/banners');
export const getAllBanners = () => api.get('/banners/all');
export const addBanner = (data) => api.post('/banners', data);
export const setBannerActive = (id, active) => api.patch(`/banners/${id}/active`, { active });
export const deleteBanner = (id) => api.delete(`/banners/${id}`);

export const getAnnouncements = () => api.get('/announcements');

export const getSavedSearches = () => api.get('/saved-searches');
export const saveSearch = (data) => api.post('/saved-searches', data);
export const deleteSavedSearch = (id) => api.delete(`/saved-searches/${id}`);

export const getFavorites = () => api.get('/favorites');
export const addFavorite = (carId) => api.post(`/favorites/${carId}`);
export const removeFavorite = (carId) => api.delete(`/favorites/${carId}`);

export const submitEnquiry = (enquiry) => api.post('/enquiries', enquiry);
export const getMyEnquiries = () => api.get('/enquiries/mine');
export const deleteEnquiry = (id) => api.delete(`/enquiries/${id}`);

export const bookTestDrive = (data) => api.post('/testdrives', data);
export const getMyTestDrives = () => api.get('/testdrives/mine');
export const getMyPurchases = () => api.get('/purchases/mine');

export const getNotifications = () => api.get('/notifications');
export const getUnreadCount = () => api.get('/notifications/unread-count');
export const markAllRead = () => api.patch('/notifications/read-all');

export const buyCar = (purchase) => api.post('/purchases', purchase);

export const getAdminStats = () => api.get('/admin/stats');
export const getAdminCars = (status) => api.get('/admin/cars', { params: { status } });
export const approveCar = (id) => api.patch(`/admin/cars/${id}/approve`);
export const rejectCar = (id) => api.patch(`/admin/cars/${id}/reject`);
export const setFeatured = (id, featured) => api.patch(`/admin/cars/${id}/feature`, { featured });
export const adminDeleteCar = (id) => api.delete(`/admin/cars/${id}`);
export const getAdminUsers = () => api.get('/admin/users');
export const setUserStatus = (id, status) => api.patch(`/admin/users/${id}/status`, { status });
export const getAdminEnquiries = () => api.get('/admin/enquiries');
export const getAdminTestDrives = () => api.get('/admin/testdrives');
export const setTestDriveStatus = (id, status) => api.patch(`/admin/testdrives/${id}/status`, { status });
export const getAdminPurchases = () => api.get('/admin/purchases');
export const getAdminCategories = () => api.get('/admin/categories/brands');
export const addAdminBrand = (name) => api.post('/admin/categories/brands', { name });
export const updateAdminBrand = (id, name) => api.put(`/admin/categories/brands/${id}`, { name });
export const deleteAdminBrand = (id) => api.delete(`/admin/categories/brands/${id}`);
export const getAdminLocations = () => api.get('/admin/categories/locations');
export const addAdminLocation = (name) => api.post('/admin/categories/locations', { name });
export const updateAdminLocation = (id, name) => api.put(`/admin/categories/locations/${id}`, { name });
export const deleteAdminLocation = (id) => api.delete(`/admin/categories/locations/${id}`);
export const publishAnnouncement = (data) => api.post('/admin/announcements', data);
export const deleteAnnouncement = (id) => api.delete(`/admin/announcements/${id}`);
export const getAdminAnnouncements = () => api.get('/admin/announcements');
export const getAdminReports = (status) => api.get('/admin/reports', { params: { status } });
export const setReportStatus = (id, status) => api.patch(`/admin/reports/${id}/status`, { status });
export const getAdminReviews = () => api.get('/admin/reviews');
export const deleteReview = (id) => api.delete(`/admin/reviews/${id}`);
export const getPendingVerifications = () => api.get('/admin/verifications');
export const verifySeller = (id) => api.patch(`/admin/verifications/${id}/verify`);
export const getSettings = () => api.get('/admin/settings');
export const updateSettings = (data) => api.put('/admin/settings', data);