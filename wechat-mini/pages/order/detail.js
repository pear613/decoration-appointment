const API = require('../../utils/api.js');

Page({
  data: {
    order: {},
    nodes: [],
    userInfo: null,
    isMerchant: false,
    isAdmin: false,
    orderId: null
  },
  onLoad(options) {
    const orderId = options.id;
    this.setData({ orderId: orderId });
    const userInfo = wx.getStorageSync('userInfo');
    this.setData({ 
      userInfo: userInfo,
      isMerchant: userInfo && userInfo.role === 2,
      isAdmin: userInfo && userInfo.role === 3
    });
    this.loadOrderDetail();
  },
  onShow() {
    if (this.data.orderId) {
      this.loadOrderDetail();
    }
  },
  loadOrderDetail() {
    API.orderAPI.getOrderById(this.data.orderId).then(res => {
      this.setData({ order: res.data });
      if (res.data.status >= 1) {
        this.loadNodes();
      }
    });
  },
  loadNodes() {
    API.nodeAPI.getNodesByOrderId(this.data.orderId).then(res => {
      this.setData({ nodes: res.data });
    });
  },
  cancelOrder() {
    if (this.data.isMerchant) {
      wx.showToast({ title: '商家无权取消订单', icon: 'none' });
      return;
    }
    wx.showModal({
      title: '提示',
      content: '确定要取消订单吗？',
      success: (res) => {
        if (res.confirm) {
          API.orderAPI.cancelOrder(this.data.orderId).then(() => {
            wx.showToast({ title: '取消成功' });
            this.loadOrderDetail();
          }).catch(err => {
            wx.showToast({ title: err.message || '取消失败', icon: 'none' });
          });
        }
      }
    });
  },
  startWork() {
    wx.showModal({
      title: '提示',
      content: '确认开始施工吗？',
      success: (res) => {
        if (res.confirm) {
          API.orderAPI.updateOrderStatus(this.data.orderId, 2).then(() => {
            wx.showToast({ title: '已开始施工' });
            this.loadOrderDetail();
          });
        }
      }
    });
  },
  completeWork() {
    wx.showModal({
      title: '提示',
      content: '确认完成施工吗？',
      success: (res) => {
        if (res.confirm) {
          API.orderAPI.updateOrderStatus(this.data.orderId, 3).then(() => {
            wx.showToast({ title: '已完成' });
            this.loadOrderDetail();
          });
        }
      }
    });
  },
  goToConstruction() {
    wx.navigateTo({
      url: `/pages/construction/construction?orderId=${this.data.orderId}`
    });
  },
  goToReview() {
    wx.navigateTo({
      url: `/pages/review/review?orderId=${this.data.orderId}`
    });
  }
});
