var API_BASE_URL = 'http://127.0.0.1:8080/api';

App({
  globalData: {
    userInfo: null,
    token: null
  },
  onLaunch: function() {
    this.checkLogin();
  },
  checkLogin: function() {
    var token = wx.getStorageSync('token');
    var userInfo = wx.getStorageSync('userInfo');
    if (token && userInfo) {
      this.globalData.token = token;
      this.globalData.userInfo = userInfo;
    }
  },
  request: function(options) {
    var _this = this;
    return new Promise(function(resolve, reject) {
      wx.request({
        url: API_BASE_URL + options.url,
        method: options.method || 'GET',
        data: options.data || {},
        timeout: 30000,
        header: {
          'Content-Type': 'application/json',
          'X-User-Id': wx.getStorageSync('userId') || '',
          'Authorization': _this.globalData.token || ''
        },
        success: function(res) {
          if (res.data.code === 200) {
            resolve(res.data);
          } else {
            wx.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            });
            reject(res.data);
          }
        },
        fail: function(err) {
          wx.showToast({
            title: '网络请求失败',
            icon: 'none'
          });
          reject(err);
        }
      });
    });
  },
  uploadFile: function(filePath) {
    var _this = this;
    return new Promise(function(resolve, reject) {
      wx.uploadFile({
        url: API_BASE_URL + '/upload/image',
        filePath: filePath,
        name: 'file',
        header: {
          'X-User-Id': wx.getStorageSync('userId') || '',
          'Authorization': _this.globalData.token || ''
        },
        success: function(res) {
          var data = {};
          try {
            data = JSON.parse(res.data || '{}');
          } catch (e) {
            data = {};
          }
          if (data.code === 200) {
            resolve(data);
          } else {
            wx.showToast({
              title: data.message || '上传失败',
              icon: 'none'
            });
            reject(data);
          }
        },
        fail: function(err) {
          wx.showToast({
            title: '上传失败',
            icon: 'none'
          });
          reject(err);
        }
      });
    });
  }
});
