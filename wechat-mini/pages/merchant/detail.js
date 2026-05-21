const API = require('../../utils/api.js');

Page({
  data: {
    merchant: {},
    reviews: [],
    loading: true,
    id: null
  },
  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id });
      this.loadMerchant(options.id);
      this.loadReviews(options.id);
    }
  },
  onShow() {
    if (this.data.id) {
      this.loadMerchant(this.data.id);
      this.loadReviews(this.data.id);
    }
  },
  loadMerchant(id) {
    API.merchantAPI.getMerchantById(id).then(res => {
      this.setData({ merchant: res.data || {}, loading: false });
    }).catch(() => {
      this.setData({ loading: false });
    });
  },
  loadReviews(id) {
    API.reviewAPI.getMerchantReviews({ merchantId: id, current: 1, size: 20 }).then(res => {
      const reviews = (res.data.records || []).filter(item => item.status === 1).map(item => {
        try {
          item.imageList = item.images ? JSON.parse(item.images) : [];
        } catch (e) {
          item.imageList = [];
        }
        return item;
      });
      this.setData({ reviews });
    }).catch(() => {
      this.setData({ reviews: [] });
    });
  },
  callMerchant() {
    const phone = this.data.merchant.phone;
    if (!phone) {
      wx.showToast({ title: '暂无联系电话', icon: 'none' });
      return;
    }
    wx.makePhoneCall({ phoneNumber: phone });
  },
  createOrder() {
    wx.navigateTo({ url: `/pages/order/create?merchantId=${this.data.merchant.id}` });
  },
  previewReviewImage(e) {
    const current = e.currentTarget.dataset.src;
    const urls = e.currentTarget.dataset.urls || [];
    wx.previewImage({ current, urls });
  }
});
