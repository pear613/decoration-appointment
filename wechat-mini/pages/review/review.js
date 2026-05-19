const API = require('../../utils/api.js');

Page({
  data: {
    orderId: null,
    rating: 5,
    serviceScore: 5,
    qualityScore: 5,
    punctualScore: 5,
    content: '',
    images: []
  },
  onLoad(options) {
    this.setData({ orderId: options.orderId });
  },
  setRating(e) {
    this.setData({ rating: e.currentTarget.dataset.score });
  },
  setServiceScore(e) {
    this.setData({ serviceScore: e.currentTarget.dataset.score });
  },
  setQualityScore(e) {
    this.setData({ qualityScore: e.currentTarget.dataset.score });
  },
  setPunctualScore(e) {
    this.setData({ punctualScore: e.currentTarget.dataset.score });
  },
  onContentInput(e) {
    this.setData({ content: e.detail.value });
  },
  chooseImage() {
    wx.chooseImage({
      count: 6 - this.data.images.length,
      success: (res) => {
        this.setData({ images: this.data.images.concat(res.tempFilePaths) });
      }
    });
  },
  removeImage(e) {
    const images = this.data.images.slice();
    images.splice(e.currentTarget.dataset.index, 1);
    this.setData({ images });
  },
  submitReview() {
    const data = {
      orderId: this.data.orderId,
      rating: this.data.rating,
      serviceScore: this.data.serviceScore,
      qualityScore: this.data.qualityScore,
      punctualScore: this.data.punctualScore,
      content: this.data.content,
      images: JSON.stringify(this.data.images)
    };

    API.reviewAPI.addReview(data).then(() => {
      wx.showToast({ title: '评价成功' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    });
  }
});
