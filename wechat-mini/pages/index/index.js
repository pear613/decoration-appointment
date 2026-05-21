var API = require('../../utils/api.js');

Page({
  data: {
    categories: [],
    merchants: [],
    budgetMin: '',
    budgetMax: '',
    selectedCategoryId: null,
    recommendedMerchants: [],
    aiAnalysis: '',
    showRecommend: false,
    isRecommending: false
  },
  onLoad: function() {
    var _this = this;
    this.loadCategories();
    API.merchantAPI.getMerchantList({ current: 1, size: 10, status: 1 }).then(function(res) {
      _this.setData({ merchants: res.data.records });
    });
  },
  onShow: function() {
    var _this = this;
    this.loadCategories();
    API.merchantAPI.getMerchantList({ current: 1, size: 10, status: 1 }).then(function(res) {
      _this.setData({ merchants: res.data.records });
    });
  },
  loadCategories: function() {
    var _this = this;
    API.categoryAPI.getCategoryList().then(function(res) {
      var categories = res.data || [];
      var selectedCategoryId = _this.data.selectedCategoryId;
      var selectedExists = categories.some(function(item) {
        return String(item.id) === String(selectedCategoryId);
      });
      _this.setData({
        categories: categories,
        selectedCategoryId: selectedExists ? selectedCategoryId : null
      });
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
    var categoryId = this.data.selectedCategoryId;
    
    if (!budgetMin || !budgetMax || budgetMin <= 0 || budgetMax <= 0) {
      wx.showToast({ title: '请输入有效预算', icon: 'none' });
      return;
    }
    
    if (budgetMin > budgetMax) {
      wx.showToast({ title: '最小预算不能大于最大预算', icon: 'none' });
      return;
    }
    
    _this.setData({ isRecommending: true });
    
    var params = { budgetMin: budgetMin, budgetMax: budgetMax };
    if (categoryId) {
      params.categoryId = categoryId;
    }
    
    API.recommendAPI.getAIMerchantRecommendations(params).then(function(res) {
      if (res.code === 200) {
        var data = res.data;
        var recommended = data.recommended || [];
        var alternative = data.alternative || [];
        var allRecommend = recommended.concat(alternative);
        
        _this.setData({ 
          recommendedMerchants: allRecommend,
          aiAnalysis: data.analysis || '',
          showRecommend: true,
          isRecommending: false
        });
      } else {
        _this.setData({ isRecommending: false });
        wx.showToast({ title: res.message || '推荐失败', icon: 'none' });
      }
    }).catch(function(err) {
      _this.setData({ isRecommending: false });
      wx.showToast({ title: '网络错误', icon: 'none' });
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
    var categoryName = e.currentTarget.dataset.categoryName;
    var categoryType = e.currentTarget.dataset.categoryType;
    wx.navigateTo({
      url: '/pages/category/detail?id=' + categoryId + '&name=' + encodeURIComponent(categoryName || '') + '&type=' + categoryType
    });
  },
  goToCreateOrder: function() {
    wx.navigateTo({ url: '/pages/order/create' });
  }
});
