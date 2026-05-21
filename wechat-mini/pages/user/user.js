const API = require('../../utils/api.js');

Page({
  data: {
    userInfo: null,
    isMerchant: false,
    isAdmin: false,
    showRoleSelect: false,
    tempUserInfo: null,
    tempCode: null,
    showUserSelect: false,
    showRegister: false,
    loginForm: {
      phone: '',
      password: ''
    },
    loginPassword: '',
    registerForm: {
      nickname: '',
      phone: '',
      password: ''
    }
  },
  onShow() {
    this.checkLogin();
  },
  checkLogin() {
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      this.setData({ 
        userInfo: userInfo,
        isMerchant: userInfo.role === 2,
        isAdmin: userInfo.role === 3
      });
    }
  },
  login() {
    this.setData({ showUserSelect: true });
  },
  goToProfileEdit() {
    if (!this.data.userInfo) {
      this.login();
      return;
    }
    wx.navigateTo({ url: '/pages/user/profile' });
  },
  onLoginPhone(e) {
    this.setData({ 'loginForm.phone': e.detail.value });
  },
  onLoginPassword(e) {
    this.setData({ 'loginForm.password': e.detail.value });
  },
  submitLogin() {
    const form = this.data.loginForm;
    if (!form.phone) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }
    if (!form.password) {
      wx.showToast({ title: '请输入密码', icon: 'none' });
      return;
    }
    const data = {
      phone: form.phone,
      password: form.password
    };

    API.userAPI.login(data).then(loginRes => {
      this.applyLogin(loginRes.data);
      this.setData({ loginForm: { phone: '', password: '' } });
      wx.showToast({ title: '登录成功' });
    });
  },
  closeUserSelect() {
    this.setData({ showUserSelect: false });
  },
  showRegisterPanel() {
    this.setData({ showUserSelect: false, showRegister: true });
  },
  closeRegister() {
    this.setData({ showRegister: false });
  },
  onRegisterNickname(e) {
    this.setData({ 'registerForm.nickname': e.detail.value });
  },
  onRegisterPhone(e) {
    this.setData({ 'registerForm.phone': e.detail.value });
  },
  onRegisterPassword(e) {
    this.setData({ 'registerForm.password': e.detail.value });
  },
  submitRegister() {
    const form = this.data.registerForm;
    if (!form.nickname) {
      wx.showToast({ title: '请输入昵称', icon: 'none' });
      return;
    }
    if (!form.phone) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }
    if (!form.password) {
      wx.showToast({ title: '请输入密码', icon: 'none' });
      return;
    }
    API.userAPI.register({
      nickname: form.nickname,
      phone: form.phone,
      password: form.password
    }).then(res => {
      this.applyLogin(res.data);
      this.setData({ showRegister: false });
      wx.showToast({ title: '注册成功' });
    });
  },
  applyLogin(data) {
    wx.setStorageSync('token', data.token);
    wx.setStorageSync('userId', data.user.id);
    wx.setStorageSync('userInfo', data.user);
    const app = getApp();
    app.globalData.token = data.token;
    app.globalData.userInfo = data.user;
    this.setData({ 
      userInfo: data.user,
      isMerchant: data.user.role === 2,
      isAdmin: data.user.role === 3,
      showUserSelect: false
    });
  },
  logout() {
    wx.removeStorageSync('token');
    wx.removeStorageSync('userId');
    wx.removeStorageSync('userInfo');
    this.setData({ userInfo: null, isMerchant: false, isAdmin: false });
    wx.showToast({ title: '已退出' });
  },
  goToMerchantApply() {
    wx.navigateTo({ url: '/pages/merchant/apply' });
  },
  goToMyMerchant() {
    wx.navigateTo({ url: '/pages/merchant/info' });
  },
  goToMerchantOrders() {
    wx.navigateTo({ url: '/pages/merchant-order/merchant-order' });
  },
  goToMyOrders() {
    wx.switchTab({ url: '/pages/order/order' });
  },
  goToMyReviews() {
    wx.navigateTo({ url: '/pages/review/my' });
  },
  goToStats() {
    wx.navigateTo({ url: '/pages/stats/stats' });
  },
  goToAdminUser() {
    wx.navigateTo({ url: '/pages/admin/user' });
  },
  goToAdminMerchant() {
    wx.navigateTo({ url: '/pages/admin/merchant' });
  },
  goToAdminReview() {
    wx.navigateTo({ url: '/pages/admin/review' });
  },
  goToAdminCategory() {
    wx.navigateTo({ url: '/pages/admin/category' });
  },
  goToCreateOrder() {
    wx.navigateTo({ url: '/pages/order/create' });
  },
  goToAddress() {
    wx.navigateTo({ url: '/pages/address/address' });
  }
});
