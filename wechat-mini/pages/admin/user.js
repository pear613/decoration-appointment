const API = require('../../utils/api.js');

Page({
  data: {
    users: [],
    current: 1,
    size: 10,
    hasMore: true,
    showPicker: false,
    selectedUserId: null
  },
  onLoad() {
    this.loadUsers();
  },
  loadUsers(loadMore = false) {
    if (!loadMore) {
      this.setData({ current: 1, users: [] });
    }
    
    API.userAPI.getUserList({ current: this.data.current, size: this.data.size }).then(res => {
      const list = res.data.records.map(item => {
        switch(item.role) {
          case 0: item.roleName = '普通用户'; break;
          case 1: item.roleName = '待审核商家'; break;
          case 2: item.roleName = '商家'; break;
          case 3: item.roleName = '管理员'; break;
          default: item.roleName = '未知';
        }
        return item;
      });
      const newList = loadMore ? [...this.data.users, ...list] : list;
      const uniqueList = newList.filter((item, index, self) => 
        self.findIndex(t => t.id === item.id) === index
      );
      this.setData({
        users: uniqueList,
        hasMore: res.data.records.length >= this.data.size,
        current: this.data.current + 1
      });
    });
  },
  onReachBottom() {
    if (this.data.hasMore) {
      this.loadUsers(true);
    }
  },
  showRolePicker(e) {
    const userId = e.currentTarget.dataset.id;
    this.setData({ showPicker: true, selectedUserId: userId });
  },
  closePicker() {
    this.setData({ showPicker: false, selectedUserId: null });
  },
  changeRole(e) {
    const role = parseInt(e.currentTarget.dataset.role);
    API.userAPI.updateUserRole(this.data.selectedUserId, role).then(() => {
      wx.showToast({ title: '修改成功' });
      this.setData({ showPicker: false, selectedUserId: null });
      this.loadUsers();
    }).catch(err => {
      wx.showToast({ title: err.message || '修改失败', icon: 'none' });
    });
  },
  goToMerchantAudit() {
    wx.navigateTo({ url: '/pages/admin/merchant' });
  }
});