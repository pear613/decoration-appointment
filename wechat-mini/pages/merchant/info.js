const API = require('../../utils/api.js');

Page({
  data: {
    merchant: {},
    loading: true
  },
  onLoad() {
    this.loadMerchant();
  },
  loadMerchant() {
    this.setData({ loading: true });
    API.merchantAPI.getMyMerchant().then(res => {
      this.setData({ 
        merchant: res.data || {},
        loading: false 
      });
    }).catch(() => {
      this.setData({ loading: false });
    });
  },
  goToApply() {
    wx.navigateTo({ url: '/pages/merchant/apply' });
  },
  goToEdit() {
    wx.navigateTo({ url: '/pages/merchant/edit' });
  }
});
