const API = require('../../utils/api.js');

Page({
  data: {
    currentTab: 0,
    tabs: ['需求大厅', '进行中', '已完成'],
    orders: [],
    current: 1,
    size: 10,
    hasMore: true,
    isMerchant: false,
    merchantId: null
  },
  onLoad(options) {
    this.setData({ currentTab: parseInt(options.tab) || 0 });
    this.checkMerchant();
  },
  onShow() {
    this.setData({ current: 1, orders: [] });
    this.loadOrders();
  },
  checkMerchant() {
    API.merchantAPI.getMyMerchant().then(res => {
      if (res.data && res.data.id) {
        this.setData({ isMerchant: true, merchantId: res.data.id });
      }
    }).catch(() => {
      this.setData({ isMerchant: false });
    });
  },
  switchTab(e) {
    const index = e.currentTarget.dataset.index;
    this.setData({ currentTab: index, current: 1, orders: [] });
    this.loadOrders();
  },
  loadOrders(loadMore = false) {
    if (!loadMore) {
      this.setData({ current: 1, orders: [] });
    }

    const statusMap = [0, null, 3];
    const status = statusMap[this.data.currentTab];
    
    const params = {
      current: this.data.current,
      size: this.data.size
    };
    
    if (this.data.currentTab !== 0 && status !== null) {
      params.status = status;
    }

    console.log('loadOrders currentTab:', this.data.currentTab, 'params:', params);

    if (this.data.currentTab === 0) {
      API.orderAPI.getDemands(params).then(res => {
        console.log('getPendingOrders result:', JSON.stringify(res.data));
        this.handleLoadResult(res, loadMore);
      }).catch(err => {
        console.error('getPendingOrders error:', err);
        wx.showToast({ title: '加载失败', icon: 'none' });
      });
    } else {
      console.log('getMerchantOrders params:', params);
      API.orderAPI.getMerchantOrders(params).then(res => {
        console.log('getMerchantOrders result:', JSON.stringify(res.data));
        if (this.data.currentTab === 1 && res.data && res.data.records) {
          res.data.records = res.data.records.filter(item => item.status === 1 || item.status === 2);
        }
        this.handleLoadResult(res, loadMore);
      }).catch(err => {
        console.error('getMerchantOrders error:', err);
        wx.showToast({ title: '加载失败', icon: 'none' });
      });
    }
  },
  handleLoadResult(res, loadMore) {
    const newList = loadMore ? [...this.data.orders, ...res.data.records] : res.data.records;
    this.setData({
      orders: newList,
      hasMore: res.data.records.length >= this.data.size,
      current: this.data.current + 1
    });
  },
  onReachBottom() {
    if (this.data.hasMore) {
      this.loadOrders(true);
    }
  },
  acceptOrder(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要接下此订单吗？',
      success: (res) => {
        if (res.confirm) {
          API.orderAPI.acceptOrder(id).then(() => {
            wx.showToast({ title: '接单成功' });
            this.setData({ current: 1, orders: [] });
            this.loadOrders();
          }).catch(err => {
            wx.showToast({ title: err.msg || '接单失败', icon: 'none' });
          });
        }
      }
    });
  },
  startWork(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确认开始施工吗？',
      success: (res) => {
        if (res.confirm) {
          API.orderAPI.updateOrderStatus(id, 2).then(() => {
            wx.showToast({ title: '已开始施工' });
            this.loadOrders();
          });
        }
      }
    });
  },
  completeWork(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确认完成施工吗？',
      success: (res) => {
        if (res.confirm) {
          API.orderAPI.updateOrderStatus(id, 3).then(() => {
            wx.showToast({ title: '已完成' });
            this.loadOrders();
          });
        }
      }
    });
  },
  goToDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/order/detail?id=${id}`
    });
  },
  goToNodes(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/construction/construction?orderId=${id}`
    });
  }
});
