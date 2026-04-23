const API = require('../../utils/api.js');

Page({
  data: {
    id: null,
    name: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: 0,
    isEdit: false
  },
  onLoad(options) {
    if (options.id) {
      this.setData({ id: parseInt(options.id), isEdit: true });
      this.loadAddress();
    }
  },
  loadAddress() {
    API.addressAPI.getAddressList().then(res => {
      const address = res.data.find(a => a.id === this.data.id);
      if (address) {
        this.setData({
          name: address.name,
          phone: address.phone,
          province: address.province || '',
          city: address.city || '',
          district: address.district || '',
          detailAddress: address.detailAddress,
          isDefault: address.isDefault
        });
      }
    });
  },
  onNameInput(e) {
    this.setData({ name: e.detail.value });
  },
  onPhoneInput(e) {
    this.setData({ phone: e.detail.value });
  },
  onProvinceInput(e) {
    this.setData({ province: e.detail.value });
  },
  onCityInput(e) {
    this.setData({ city: e.detail.value });
  },
  onDistrictInput(e) {
    this.setData({ district: e.detail.value });
  },
  onDetailInput(e) {
    this.setData({ detailAddress: e.detail.value });
  },
  onDefaultChange(e) {
    this.setData({ isDefault: e.detail.value ? 1 : 0 });
  },
  save() {
    if (!this.data.name) {
      wx.showToast({ title: '请输入姓名', icon: 'none' });
      return;
    }
    if (!this.data.phone) {
      wx.showToast({ title: '请输入电话', icon: 'none' });
      return;
    }
    if (!this.data.detailAddress) {
      wx.showToast({ title: '请输入详细地址', icon: 'none' });
      return;
    }

    const data = {
      name: this.data.name,
      phone: this.data.phone,
      province: this.data.province,
      city: this.data.city,
      district: this.data.district,
      detailAddress: this.data.detailAddress,
      isDefault: this.data.isDefault
    };

    if (this.data.isEdit) {
      API.addressAPI.updateAddress(this.data.id, data).then(() => {
        wx.showToast({ title: '保存成功' });
        setTimeout(() => wx.navigateBack(), 1500);
      });
    } else {
      API.addressAPI.addAddress(data).then(() => {
        wx.showToast({ title: '保存成功' });
        setTimeout(() => wx.navigateBack(), 1500);
      });
    }
  }
});