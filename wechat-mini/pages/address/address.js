const API = require('../../utils/api.js');

Page({
  data: {
    addresses: [],
    selectMode: false
  },
  onLoad(options) {
    if (options.select === 'true') {
      this.setData({ selectMode: true });
    }
    this.loadAddresses();
  },
  loadAddresses() {
    API.addressAPI.getAddressList().then(res => {
      this.setData({ addresses: res.data });
    });
  },
  onShow() {
    this.loadAddresses();
  },
  addAddress() {
    wx.navigateTo({ url: '/pages/address/edit' });
  },
  editAddress(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/address/edit?id=${id}` });
  },
  deleteAddress(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要删除此地址吗？',
      success: (res) => {
        if (res.confirm) {
          API.addressAPI.deleteAddress(id).then(() => {
            wx.showToast({ title: '删除成功' });
            this.loadAddresses();
          });
        }
      }
    });
  },
  setDefault(e) {
    const id = e.currentTarget.dataset.id;
    API.addressAPI.setDefault(id).then(() => {
      wx.showToast({ title: '设置成功' });
      this.loadAddresses();
    });
  },
  selectAddress(e) {
    if (this.data.selectMode) {
      const id = e.currentTarget.dataset.id;
      const address = this.data.addresses.find(a => a.id === id);
      const pages = getCurrentPages();
      const prevPage = pages[pages.length - 2];
      prevPage.setData({ 
        selectedAddress: address,
        'orderForm.addressId': id,
        'orderForm.houseAddress': address.fullAddress
      });
      wx.navigateBack();
    }
  }
});
