const API = require('../../utils/api.js');

Page({
  data: {
    currentTab: 0,
    merchants: [],
    keyword: ''
  },
  onLoad() {
    try {
      this.loadMerchants();
    } catch (e) {
      console.error('onLoad error:', e);
    }
  },
  switchTab(e) {
    const tab = parseInt(e.currentTarget.dataset.tab);
    this.setData({ currentTab: tab });
    this.loadMerchants();
  },
  loadMerchants() {
    let params;
    
    if (this.data.currentTab === 0) {
      params = { current: 1, size: 100, status: 0 };
    } else if (this.data.currentTab === 1) {
      params = { current: 1, size: 100, status: 1 };
    } else if (this.data.currentTab === 2) {
      params = { current: 1, size: 100, status: 2 };
    }
    
    if (this.data.keyword) {
      params.keyword = this.data.keyword;
    }
    
    API.merchantAPI.getMerchantList(params).then(res => {
      const list = res.data.records || [];
      this.setData({ merchants: list });
    }).catch(err => {
      console.error('加载商家列表失败', err);
      wx.showToast({ title: '加载失败: ' + (err.message || ''), icon: 'none' });
    });
  },
  onSearchInput(e) {
    this.setData({ keyword: e.detail.value });
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => this.loadMerchants(), 300);
  },
  clearSearch() {
    this.setData({ keyword: '' });
    this.loadMerchants();
  },
  passAudit(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定通过该商家入驻申请？',
      success: (res) => {
        if (res.confirm) {
          API.merchantAPI.audit(id, 1, '').then(() => {
            wx.showToast({ title: '审核通过' });
            this.loadMerchants();
          }).catch(err => {
            wx.showToast({ title: err.message || '操作失败', icon: 'none' });
          });
        }
      }
    });
  },
  rejectAudit(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定拒绝该商家入驻申请？',
      success: (res) => {
        if (res.confirm) {
          API.merchantAPI.audit(id, 2, '不符合入驻条件').then(() => {
            wx.showToast({ title: '已拒绝' });
            this.loadMerchants();
          }).catch(err => {
            wx.showToast({ title: err.message || '操作失败', icon: 'none' });
          });
        }
      }
    });
  }
});
