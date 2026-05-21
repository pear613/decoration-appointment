const API = require('../../utils/api.js');

Page({
  data: {
    merchants: [],
    categories: [],
    selectedMerchant: null,
    selectedCategory: null,
    houseAddress: '',
    houseArea: '',
    budgetMin: '',
    budgetMax: '',
    appointmentTime: '',
    contactPhone: '',
    useRegisterPhone: true,
    remark: '',
    addresses: [],
    selectedAddress: null,
    showRecommend: false,
    recommendations: [],
    isRecommending: false
  },
  onLoad(options) {
    this.initContactPhone();
    this.loadMerchants();
    this.loadCategories();
    this.loadAddresses();
    
    if (options.merchantId) {
      this.setData({ merchantId: options.merchantId });
    }
    if (options.categoryId) {
      this.setData({ categoryId: options.categoryId });
    }
  },
  initContactPhone() {
    const userInfo = wx.getStorageSync('userInfo') || {};
    this.setData({ contactPhone: userInfo.phone || '', useRegisterPhone: true });
  },
  onShow() {
    this.loadCategories();
    this.loadAddresses();
  },
  loadMerchants() {
    API.merchantAPI.getMerchantList({ current: 1, size: 100, status: 1 })
      .then(res => {
        const merchants = res.data.records || [];
        const selectedMerchant = this.data.merchantId ? merchants.find(m => String(m.id) === String(this.data.merchantId)) : this.data.selectedMerchant;
        this.setData({ merchants, selectedMerchant: selectedMerchant || null });
      });
  },
  loadCategories() {
    API.categoryAPI.getCategoryList()
      .then(res => {
        const categories = res.data || [];
        const selectedCategory = this.data.categoryId ? categories.find(c => String(c.id) === String(this.data.categoryId)) : this.data.selectedCategory;
        this.setData({ categories, selectedCategory: selectedCategory || null });
      });
  },
  loadAddresses() {
    API.addressAPI.getAddressList().then(res => {
      const addresses = res.data || [];
      const selected = this.data.selectedAddress || addresses.find(a => a.isDefault === 1) || addresses[0] || null;
      const houseAddress = selected ? this.getFullAddress(selected) : this.data.houseAddress;
      this.setData({ addresses, selectedAddress: selected, houseAddress });
    }).catch(() => {});
  },
  onMerchantChange(e) {
    const merchant = this.data.merchants[e.detail.value];
    this.setData({ selectedMerchant: merchant });
  },
  onCategoryChange(e) {
    const category = this.data.categories[e.detail.value];
    this.setData({ selectedCategory: category });
  },
  onAddressChange(e) {
    const address = this.data.addresses[e.detail.value];
    this.setData({ selectedAddress: address, houseAddress: this.getFullAddress(address) });
  },
  goToAddAddress() {
    wx.navigateTo({ url: '/pages/address/edit' });
  },
  getFullAddress(address) {
    if (!address) return '';
    return address.fullAddress || `${address.province || ''}${address.city || ''}${address.district || ''}${address.detailAddress || ''}`;
  },
  onAddressInput(e) {
    this.setData({ houseAddress: e.detail.value });
  },
  onAreaInput(e) {
    this.setData({ houseArea: e.detail.value });
  },
  onBudgetMinInput(e) {
    this.setData({ budgetMin: e.detail.value });
  },
  onBudgetMaxInput(e) {
    this.setData({ budgetMax: e.detail.value });
  },
  onDateChange(e) {
    this.setData({ appointmentTime: e.detail.value });
  },
  onContactPhoneInput(e) {
    this.setData({ contactPhone: e.detail.value, useRegisterPhone: false });
  },
  useRegisteredPhone() {
    const userInfo = wx.getStorageSync('userInfo') || {};
    if (!userInfo.phone) {
      wx.showToast({ title: '注册手机号为空，请手动输入', icon: 'none' });
      return;
    }
    this.setData({ contactPhone: userInfo.phone, useRegisterPhone: true });
  },
  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },
  getSmartRecommendations() {
    const budgetMin = parseFloat(this.data.budgetMin);
    const budgetMax = parseFloat(this.data.budgetMax);
    
    if (!budgetMin || !budgetMax || budgetMin <= 0 || budgetMax <= 0) {
      wx.showToast({ title: '请先输入预算', icon: 'none' });
      return;
    }
    
    this.setData({ isRecommending: true });
    
    API.recommendAPI.getCombinations({ budgetMin, budgetMax }).then(res => {
      this.setData({ 
        recommendations: res.data || [],
        showRecommend: true,
        isRecommending: false
      });
    }).catch(() => {
      this.setData({ isRecommending: false });
      wx.showToast({ title: '推荐失败', icon: 'none' });
    });
  },
  hideRecommend() {
    this.setData({ showRecommend: false });
  },
  selectRecommendation(e) {
    const index = e.currentTarget.dataset.index;
    const combo = this.data.recommendations[index];
    
    const merchants = this.data.merchants;
    const merchantIndex = merchants.findIndex(m => m.id === combo.merchant.id);
    const categories = this.data.categories;
    const categoryIndex = categories.findIndex(c => c.id === (combo.category ? combo.category.id : null));
    
    this.setData({
      selectedMerchant: combo.merchant,
      selectedCategory: combo.category,
      showRecommend: false
    });
    
    if (merchantIndex >= 0) {
      this.setData({ merchantPicker: merchantIndex });
    }
    if (categoryIndex >= 0) {
      this.setData({ categoryPicker: categoryIndex });
    }
    
    wx.showToast({ title: '已选择推荐方案', icon: 'success' });
  },
  submitOrder() {
    if (!this.data.selectedCategory) {
      wx.showToast({ title: '请选择品类', icon: 'none' });
      return;
    }
    if (!this.data.houseAddress) {
      wx.showToast({ title: '请选择或新增地址', icon: 'none' });
      return;
    }
    if (!this.data.contactPhone) {
      wx.showToast({ title: '请输入联系电话', icon: 'none' });
      return;
    }

    const data = {
      merchantId: this.data.selectedMerchant ? this.data.selectedMerchant.id : null,
      categoryId: this.data.selectedCategory.id,
      houseAddress: this.data.houseAddress,
      houseArea: parseFloat(this.data.houseArea) || 0,
      budgetMin: parseFloat(this.data.budgetMin) || 0,
      budgetMax: parseFloat(this.data.budgetMax) || 0,
      appointmentTime: this.data.appointmentTime,
      contactPhone: this.data.contactPhone,
      remark: this.data.remark
    };

    wx.showToast({ title: '提交中...', icon: 'loading' });

    API.orderAPI.createOrder(data).then(() => {
      wx.showToast({ title: this.data.selectedMerchant ? '提交成功' : '需求已发布' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch(err => {
      wx.showToast({ title: err.msg || '提交失败', icon: 'none' });
    });
  }
});
