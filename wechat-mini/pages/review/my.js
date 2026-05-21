var API = require('../../utils/api.js');

Page({
  data: {
    reviews: [],
    current: 1,
    size: 10,
    hasMore: true,
    loading: false
  },
  onLoad() {
    this.loadReviews();
  },
  onShow() {
    this.loadReviews(false);
  },
  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadReviews(true);
    }
  },
  onPullDownRefresh() {
    this.loadReviews(false).then(function() {
      wx.stopPullDownRefresh();
    }).catch(function() {
      wx.stopPullDownRefresh();
    });
  },
  loadReviews(loadMore = false) {
    var _this = this;
    var current = loadMore ? this.data.current : 1;
    this.setData({ loading: true });
    return API.reviewAPI.getMyReviews({ current: current, size: this.data.size }).then(function(res) {
      var records = (res.data.records || []).map(function(item) {
        item.createTimeText = item.createTime ? String(item.createTime).replace('T', ' ').slice(0, 16) : '';
        try {
          item.imageList = item.images ? JSON.parse(item.images) : [];
        } catch (e) {
          item.imageList = [];
        }
        return item;
      });
      _this.setData({
        reviews: loadMore ? _this.data.reviews.concat(records) : records,
        current: current + 1,
        hasMore: records.length >= _this.data.size,
        loading: false
      });
    }).catch(function() {
      _this.setData({ loading: false });
    });
  },
  goToOrder(e) {
    var id = e.currentTarget.dataset.id;
    if (id) wx.navigateTo({ url: '/pages/order/detail?id=' + id });
  },
  previewImage(e) {
    wx.previewImage({ current: e.currentTarget.dataset.src, urls: e.currentTarget.dataset.urls || [] });
  }
});
