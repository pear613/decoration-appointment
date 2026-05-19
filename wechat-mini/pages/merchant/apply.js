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
    }
  },
  onInput(e) {
    const field = e.currentTarget.dataset.field;
    const value = e.detail.value;
    this.setData({
      [`formData.${field}`]: value
    });
  },
  submit() {
    const { merchantName, phone, years, businessScope, serviceArea, description } = this.data.formData;
    
    if (!merchantName) {
      wx.showToast({ title: '请输入商家名称', icon: 'none' });
      return;
    }
    if (!phone) {
      wx.showToast({ title: '请输入联系电话', icon: 'none' });
      return;
    }
    if (!years) {
      wx.showToast({ title: '请输入从业年限', icon: 'none' });
      return;
    }
    if (!businessScope) {
      wx.showToast({ title: '请输入擅长领域', icon: 'none' });
      return;
    }
    
    API.merchantAPI.apply(this.data.formData).then(res => {
      wx.showToast({ title: '提交成功，等待审核' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch(err => {
      wx.showToast({ title: err.message || '提交失败', icon: 'none' });
    });
  }
});