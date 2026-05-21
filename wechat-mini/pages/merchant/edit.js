const API = require('../../utils/api.js');

Page({
  data: {
    formData: {
      merchantName: '',
      phone: '',
      licenseNo: '',
      years: '',
      businessScope: '',
      serviceArea: '',
      description: ''
    },
    loading: true
  },
  onLoad() {
    this.loadMerchant();
  },
  loadMerchant() {
    API.merchantAPI.getMyMerchant().then(res => {
      const merchant = res.data || {};
      this.setData({
        formData: {
          merchantName: merchant.merchantName || '',
          phone: merchant.phone || '',
          licenseNo: merchant.licenseNo || '',
          years: merchant.years || '',
          businessScope: merchant.businessScope || '',
          serviceArea: merchant.serviceArea || '',
          description: merchant.description || ''
        },
        loading: false
      });
    }).catch(() => {
      this.setData({ loading: false });
    });
  },
  onInput(e) {
    const field = e.currentTarget.dataset.field;
    var key = 'formData.' + field;
    var data = {};
    data[key] = e.detail.value;
    this.setData(data);
  },
  submit() {
    const form = this.data.formData;
    if (!form.merchantName) {
      wx.showToast({ title: '请输入商家名称', icon: 'none' });
      return;
    }
    if (!form.phone) {
      wx.showToast({ title: '请输入联系电话', icon: 'none' });
      return;
    }
    API.merchantAPI.updateMyMerchant(form).then(() => {
      wx.showToast({ title: '保存成功' });
      setTimeout(() => wx.navigateBack(), 800);
    }).catch(err => {
      wx.showToast({ title: err.message || '保存失败', icon: 'none' });
    });
  }
});
