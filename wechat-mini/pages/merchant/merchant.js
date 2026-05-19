const API = require('../../utils/api.js');

Page({
  data: {
    merchants: [],
    categoryId: null,
    current: 1,
    size: 10,
    hasMore: true,
    searchKeyword: ''
  },
  onLoad(options) {
    if (options.categoryId) {
      this.setData({ categoryId: options.categoryId });
    }
    this.loadMerchants();
  },
  loadMerchants(loadMore = false) {
    if (!loadMore) {
      this.setData({ current: 1, merchants: [] });
    }
    
    const params = { 
      current: this.data.current, 
      size: this.data.size,
      status: 1
    };
    if (this.data.searchKeyword) {
      params.keyword = this.data.searchKeyword;
    }
    
    API.merchantAPI.getMerchantList(params).then(res => {
      let list = res.data.records;
      list = list.sort((a, b) => {
        const ratingA = a.rating || 0;
        const ratingB = b.rating || 0;
        return ratingB - ratingA;
      });
      const newList = loadMore ? [...this.data.merchants, ...list] : list;
      this.setData({
        merchants: newList,
        hasMore: res.data.records.length >= this.data.size,
        current: this.data.current + 1
      });
    });
  },
  onReachBottom() {
    if (this.data.hasMore) {
      this.loadMerchants(true);
    }
  },
  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value });
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => this.loadMerchants(), 300);
  },
  goToDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/merchant/detail?id=${id}`
    });
  }
});
