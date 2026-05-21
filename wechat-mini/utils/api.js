const app = getApp();

const userAPI = {
  login: (data) => app.request({ url: '/user/login', method: 'POST', data }),
  register: (data) => app.request({ url: '/user/register', method: 'POST', data }),
  getUserInfo: () => app.request({ url: '/user/info', method: 'GET' }),
  updateUserInfo: (data) => app.request({ url: '/user/info', method: 'PUT', data }),
  updateUserRole: (userId, role) => app.request({ url: '/user/role', method: 'PUT', data: { userId, role } }),
  getUserList: (params) => app.request({ url: '/user/list', method: 'GET', data: params }),
  getLoginOptions: (params) => app.request({ url: '/user/login-options', method: 'GET', data: params })
};

const merchantAPI = {
  apply: (data) => app.request({ url: '/merchant/apply', method: 'POST', data }),
  getMyMerchant: () => app.request({ url: '/merchant/my', method: 'GET' }),
  updateMyMerchant: (data) => app.request({ url: '/merchant/my', method: 'PUT', data }),
  getMerchantById: (id) => app.request({ url: `/merchant/${id}`, method: 'GET' }),
  getMerchantList: (params) => app.request({ url: '/merchant/list', method: 'GET', data: params }),
  deleteMerchant: (id) => app.request({ url: `/merchant/${id}`, method: 'DELETE' }),
  audit: (id, status, rejectReason) => app.request({ 
    url: '/merchant/audit', 
    method: 'PUT', 
    data: { id, status, rejectReason }
  })
};

const categoryAPI = {
  getCategoryList: (type) => app.request({ url: '/category/list', method: 'GET', data: { categoryType: type } }),
  getCategoryTree: (type) => app.request({ url: '/category/tree', method: 'GET', data: { categoryType: type } }),
  getAdminCategoryList: (type) => app.request({ url: '/category/admin/list', method: 'GET', data: { categoryType: type } }),
  updateStatus: (id, status) => app.request({ url: `/category/${id}/status`, method: 'PUT', data: { status } })
};

const orderAPI = {
  createOrder: (data) => app.request({ url: '/order/create', method: 'POST', data }),
  getOrderById: (id) => app.request({ url: `/order/${id}`, method: 'GET' }),
  getUserOrders: (params) => app.request({ url: '/order/list', method: 'GET', data: params }),
  getMerchantOrders: (params) => app.request({ url: '/order/merchant/list', method: 'GET', data: params }),
  getPendingOrders: (params) => app.request({ url: '/order/pending', method: 'GET', data: params }),
  getDemands: (params) => app.request({ url: '/order/demands', method: 'GET', data: params }),
  acceptOrder: (id) => app.request({ url: `/order/${id}/accept`, method: 'PUT' }),
  updateOrderStatus: (id, status) => app.request({ url: `/order/${id}/status`, method: 'PUT', data: { status } }),
  cancelOrder: (id) => app.request({ url: `/order/${id}/cancel`, method: 'PUT' })
};

const nodeAPI = {
  addNode: (data) => app.request({ url: '/node', method: 'POST', data }),
  updateNode: (id, data) => app.request({ url: `/node/${id}`, method: 'PUT', data }),
  completeNode: (id, data) => app.request({ url: `/node/${id}/complete`, method: 'PUT', data: data || {} }),
  verifyNode: (id) => app.request({ url: `/node/${id}/verify`, method: 'PUT' }),
  rejectNode: (id, rejectReason) => app.request({ url: `/node/${id}/reject`, method: 'PUT', data: { rejectReason } }),
  getNodesByOrderId: (orderId) => app.request({ url: `/node/list/${orderId}`, method: 'GET' })
};

const reviewAPI = {
  addReview: (data) => app.request({ url: '/review', method: 'POST', data }),
  reply: (id, reply) => app.request({ url: `/review/${id}/reply`, method: 'PUT', data: { reply } }),
  getMyReviews: (params) => app.request({ url: '/review/my/list', method: 'GET', data: params }),
  getMerchantReviews: (params) => app.request({ url: '/review/merchant/list', method: 'GET', data: params }),
  getAdminReviews: (params) => app.request({ url: '/review/admin/list', method: 'GET', data: params }),
  audit: (id, status, reason) => app.request({ url: `/review/${id}/audit`, method: 'PUT', data: { status, reason } })
};

const statsAPI = {
  getOverview: () => app.request({ url: '/stats/overview', method: 'GET' }),
  getOrderStats: (params) => app.request({ url: '/stats/order', method: 'GET', data: params }),
  getOrderStatsByMerchant: () => app.request({ url: '/stats/order/merchant', method: 'GET' }),
  getOrderStatsByCategory: () => app.request({ url: '/stats/order/category', method: 'GET' }),
  getUserStats: () => app.request({ url: '/stats/user', method: 'GET' }),
  getMerchantStats: () => app.request({ url: '/stats/merchant', method: 'GET' })
};

const addressAPI = {
  getAddressList: () => app.request({ url: '/address/list', method: 'GET' }),
  addAddress: (data) => app.request({ url: '/address', method: 'POST', data }),
  updateAddress: (id, data) => app.request({ url: `/address/${id}`, method: 'PUT', data }),
  deleteAddress: (id) => app.request({ url: `/address/${id}`, method: 'DELETE' }),
  setDefault: (id) => app.request({ url: `/address/${id}/default`, method: 'PUT' })
};

const recommendAPI = {
  getMerchantRecommendations: (params) => app.request({ url: '/recommend/merchants', method: 'GET', data: params }),
  getCategoryRecommendations: (params) => app.request({ url: '/recommend/categories', method: 'GET', data: params }),
  getCombinations: (params) => app.request({ url: '/recommend/combinations', method: 'GET', data: params }),
  getAIMerchantRecommendations: (params) => app.request({ url: '/ai-recommend/merchants', method: 'GET', data: params })
};

module.exports = {
  userAPI,
  merchantAPI,
  categoryAPI,
  orderAPI,
  nodeAPI,
  reviewAPI,
  statsAPI,
  addressAPI,
  recommendAPI
};
