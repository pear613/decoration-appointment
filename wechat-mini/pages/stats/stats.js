const API = require('../../utils/api.js');

Page({
  data: {
    overview: {
      totalUsers: 0,
      totalMerchants: 0,
      totalOrders: 0,
      pendingOrders: 0,
      completedOrders: 0,
      avgRating: 0,
      orderTrend: [],
      categoryStats: []
    }
  },
  onLoad() {
    this.loadStats();
  },
  loadStats() {
    API.statsAPI.getOverview().then(res => {
      this.setData({ overview: res.data });
    });
  }
});
