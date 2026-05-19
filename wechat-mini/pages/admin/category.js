const API = require('../../utils/api.js');

Page({
  data: {
    currentTab: 1,
    categories: []
  },
  onLoad() {
    this.loadCategories();
  },
  switchTab(e) {
    this.setData({ currentTab: parseInt(e.currentTarget.dataset.type, 10) });
    this.loadCategories();
  },
  loadCategories() {
    API.categoryAPI.getAdminCategoryList(this.data.currentTab).then(res => {
      this.setData({ categories: res.data || [] });
    });
  },
  toggleStatus(e) {
    const id = e.currentTarget.dataset.id;
    const status = parseInt(e.currentTarget.dataset.status, 10) === 1 ? 0 : 1;
    API.categoryAPI.updateStatus(id, status).then(() => {
      wx.showToast({ title: status === 1 ? '已上架' : '已下架' });
      this.loadCategories();
    });
  }
});
