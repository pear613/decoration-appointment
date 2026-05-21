const API = require('../../utils/api.js');

Page({
  data: {
    formData: {
      nickname: '',
      phone: '',
      avatar: ''
    }
  },
  onLoad() {
    const userInfo = wx.getStorageSync('userInfo') || {};
    this.setData({
      formData: {
        nickname: userInfo.nickname || '',
        phone: userInfo.phone || '',
        avatar: userInfo.avatar || ''
      }
    });
  },
  onInput(e) {
    const field = e.currentTarget.dataset.field;
    var key = 'formData.' + field;
    var data = {};
    data[key] = e.detail.value;
    this.setData(data);
  },
  chooseAvatar(e) {
    const avatarUrl = e.detail.avatarUrl;
    if (avatarUrl) {
      this.setData({
        'formData.avatar': avatarUrl
      });
      this.uploadAvatar(avatarUrl);
    }
  },
  submit() {
    const form = this.data.formData;
    if (!form.nickname) {
      wx.showToast({ title: '请输入昵称', icon: 'none' });
      return;
    }
    if (!form.phone) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }
    this.saveProfile(form);
  },
  saveProfile(form) {
    API.userAPI.updateUserInfo(form).then(res => {
      const oldUser = wx.getStorageSync('userInfo') || {};
      const newUser = Object.assign({}, oldUser, res.data);
      wx.setStorageSync('userInfo', newUser);
      const app = getApp();
      app.globalData.userInfo = newUser;
      wx.showToast({ title: '保存成功' });
      setTimeout(() => wx.navigateBack(), 800);
    }).catch(err => {
      wx.showToast({ title: err.message || '保存失败', icon: 'none' });
    });
  },
  uploadAvatar(filePath) {
    wx.showLoading({ title: '头像上传中' });
    getApp().uploadFile(filePath).then(res => {
      wx.hideLoading();
      const avatar = res.data && res.data.url ? res.data.url : res.data;
      this.setData({
        'formData.avatar': avatar
      });
      this.saveProfile(this.data.formData);
    }).catch(() => {
      wx.hideLoading();
    });
  }
});
