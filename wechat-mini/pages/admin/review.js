const API = require('../../utils/api.js');

Page({
  data: {
    currentTab: null,
    reviews: []
  },
  onLoad() {
    this.loadReviews();
  },
  switchTab(e) {
    const status = e.currentTarget.dataset.status;
    this.setData({ currentTab: status === 'all' ? null : parseInt(status, 10) });
    this.loadReviews();
  },
  loadReviews() {
    const params = { current: 1, size: 100 };
    if (this.data.currentTab !== null) params.status = this.data.currentTab;
    API.reviewAPI.getAdminReviews(params).then(res => {
      this.setData({ reviews: res.data.records || [] });
    });
  },
  passReview(e) {
    this.audit(e.currentTarget.dataset.id, 1, '');
  },
  downReview(e) {
    this.audit(e.currentTarget.dataset.id, 2, '内容不合规');
  },
  audit(id, status, reason) {
    API.reviewAPI.audit(id, status, reason).then(() => {
      wx.showToast({ title: status === 1 ? '已通过' : '已下架' });
      this.loadReviews();
    });
  }
});
