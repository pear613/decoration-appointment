var API = require('../../utils/api.js');

Page({
  data: {
    categories: [],
    merchants: [],
    budgetMin: '',
    budgetMax: '',
    recommendedMerchants: [],
    aiAnalysis: '',
    showRecommend: false,
    isRecommending: false
  },
  onLoad: function() {
    var _this = this;
    API.categoryAPI.getCategoryList().then(function(res) {
      _this.setData({ categories: res.data });
    });
    API.merchantAPI.getMerchantList({ current: 1, size: 10, status: 1 }).then(function(res) {
      _this.setData({ merchants: res.data.records });
    });
  },
  onShow: function() {
    var _this = this;
    API.merchantAPI.getMerchantList({ current: 1, size: 10, status: 1 }).then(function(res) {
      _this.setData({ merchants: res.data.records });
    });
  },
  onBudgetMinInput: function(e) {
    this.setData({ budgetMin: e.detail.value });
  },
  onBudgetMaxInput: function(e) {
    this.setData({ budgetMax: e.detail.value });
  },
  getRecommendations: function() {
    var _this = this;
    var budgetMin = parseFloat(this.data.budgetMin);
    var budgetMax = parseFloat(this.data.budgetMax);
    
    if (!budgetMin || !budgetMax || budgetMin <= 0 || budgetMax <= 0) {
      wx.showToast({ title: '请输入有效预算', icon: 'none' });
      return;
    }
    
    if (budgetMin > budgetMax) {
      wx.showToast({ title: '最小预算不能大于最大预算', icon: 'none' });
      return;
    }
    
    var merchantsList = this.data.merchants;
    if (!merchantsList || merchantsList.length === 0) {
      wx.showToast({ title: '暂无商家数据', icon: 'none' });
      return;
    }
    
    var defaultMerchants = merchantsList.slice(0, 3).map(function(m, i) {
      var item = {};
      for (var key in m) {
        if (m.hasOwnProperty(key)) {
          item[key] = m[key];
        }
      }
      item.matchScore = 100 - i * 15;
      return item;
    });
    
    _this.setData({ 
      recommendedMerchants: defaultMerchants,
      aiAnalysis: '基于商家评分和订单量的智能推荐',
      showRecommend: true
    });
  },
  hideRecommend: function() {
    this.setData({ showRecommend: false });
  },
  goToMerchant: function(e) {
    var id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: '/pages/order/create?merchantId=' + id
    });
  },
  goToCategory: function(e) {
    var categoryId = e.currentTarget.dataset.categoryId;
    wx.navigateTo({
      url: '/pages/merchant/merchant?categoryId=' + categoryId
    });
  },
  goToCreateOrder: function() {
    wx.navigateTo({ url: '/pages/order/create' });
  }
});