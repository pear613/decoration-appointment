const API = require('../../utils/api.js');

Page({
  data: {
    categories: [],
    currentTab: 1
  },
  onLoad() {
    this.loadCategories();
  },
  onShow() {
    this.loadCategories();
  },
  loadCategories() {
    API.categoryAPI.getCategoryList(this.data.currentTab).then(res => {
      this.setData({ categories: res.data });
    });
  },
  switchTab(e) {
    const type = parseInt(e.currentTarget.dataset.type);
    this.setData({ currentTab: type });
    this.loadCategories();
  }
});
