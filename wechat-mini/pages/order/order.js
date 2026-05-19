const API = require('../../utils/api.js');

Page({
  data: {
    orders: [],
    currentTab: -1,
    current: 1,
    size: 10,
    hasMore: true
  },
  onShow() {
    this.loadOrders();
  },
  loadOrders(loadMore = false) {
    if (!loadMore) {
      this.setData({ current: 1, orders: [] });
    }
    
    const params = { 
      current: this.data.current, 
      size: this.data.size
    };
    
    if (this.data.currentTab !== -1) {
      params.status = this.data.currentTab;
    }
    
    API.orderAPI.getUserOrders(params).then(res => {
      const newList = loadMore ? [...this.data.orders, ...res.data.records] : res.data.records;
      this.setData({
        orders: newList,
        hasMore: res.data.records.length >= this.data.size,
        current: this.data.current + 1
      });
    });
  },
  switchTab(e) {
    const status = parseInt(e.currentTarget.dataset.status);
    this.setData({ currentTab: status });
    this.loadOrders();
  },
  onReachBottom() {
    if (this.data.hasMore) {
      this.loadOrders(true);
    }
  },
  goToDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/order/detail?id=${id}`
    });
  },
  goToCreate() {
    console.log('点击了加号, 准备跳转');
    wx.navigateTo({
      url: '/pages/order/create'
    });
  },
  onUnload() {
    console.log('订单页面卸载');
  }
});
