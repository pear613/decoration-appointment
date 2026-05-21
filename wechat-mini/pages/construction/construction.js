const API = require('../../utils/api.js');

Page({
  data: {
    orderId: null,
    nodes: [],
    currentNodeId: null,
    currentNodeStatus: 0,
    showUploadModal: false,
    showRejectModal: false,
    tempImages: [],
    remark: '',
    rejectReason: '',
    isMerchant: false
  },
  onLoad(options) {
    this.setData({ orderId: options.orderId });
    const userInfo = wx.getStorageSync('userInfo');
    this.setData({ isMerchant: userInfo && userInfo.role === 2 });
    this.loadNodes();
  },
  loadNodes() {
    API.nodeAPI.getNodesByOrderId(this.data.orderId).then(res => {
      const nodes = res.data.map(item => {
        const stageNames = ['', '拆除阶段', '水电阶段', '瓦工阶段', '木工阶段', '油漆阶段'];
        const statusNames = ['待施工', '待用户验收', '已完成', '已驳回'];
        item.nodeStageName = stageNames[item.nodeStage] || item.nodeName;
        item.statusName = statusNames[item.status] || '未知';
        return item;
      });
      
      let currentStage = 0;
      for (let i = 0; i < nodes.length; i++) {
        if (nodes[i].status === 2) {
          currentStage = i + 2;
        } else if (nodes[i].status === 1) {
          currentStage = i + 1;
          break;
        } else if (nodes[i].status === 3) {
          currentStage = i + 1;
          break;
        } else if (nodes[i].status === 0) {
          break;
        }
      }
      
      this.setData({ nodes: nodes, currentStage: currentStage });
    });
  },
  startNode(e) {
    if (!this.data.isMerchant) {
      wx.showToast({ title: '只有商家才能开始施工', icon: 'none' });
      return;
    }
    const id = e.currentTarget.dataset.id;
    this.setData({ currentNodeId: id, currentNodeStatus: 0, showUploadModal: true, tempImages: [], remark: '' });
  },
  chooseImage() {
    wx.chooseImage({
      count: 9 - this.data.tempImages.length,
      success: (res) => {
        this.setData({ tempImages: this.data.tempImages.concat(res.tempFilePaths) });
      }
    });
  },
  removeImage(e) {
    const index = e.currentTarget.dataset.index;
    const images = this.data.tempImages;
    images.splice(index, 1);
    this.setData({ tempImages: images });
  },
  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },
  onRejectReasonInput(e) {
    this.setData({ rejectReason: e.detail.value });
  },
  confirmStart() {
    const imagesJson = JSON.stringify(this.data.tempImages);
    API.nodeAPI.updateNode(this.data.currentNodeId, { 
      status: 1, 
      imagesJson: imagesJson,
      remark: this.data.remark 
    }).then(() => {
      wx.showToast({ title: '已提交，等待用户验收' });
      this.setData({ showUploadModal: false });
      this.loadNodes();
    }).catch(err => {
      wx.showToast({ title: err.message || '操作失败', icon: 'none' });
    });
  },
  cancelUpload() {
    this.setData({ showUploadModal: false, currentNodeId: null });
  },
  completeNode(e) {
    if (!this.data.isMerchant) {
      wx.showToast({ title: '只有商家才能操作', icon: 'none' });
      return;
    }
    const id = e.currentTarget.dataset.id;
    this.setData({ currentNodeId: id, currentNodeStatus: 1, showUploadModal: true, tempImages: [], remark: '' });
  },
  confirmComplete() {
    const imagesJson = JSON.stringify(this.data.tempImages);
    API.nodeAPI.completeNode(this.data.currentNodeId, { 
      imagesJson: imagesJson,
      remark: this.data.remark 
    }).then(() => {
      wx.showToast({ title: '已提交，等待用户验收' });
      this.setData({ showUploadModal: false });
      this.loadNodes();
    }).catch(err => {
      wx.showToast({ title: err.message || '操作失败', icon: 'none' });
    });
  },
  verifyNode(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认验收',
      content: '确认该节点施工已完成吗？',
      success: (res) => {
        if (res.confirm) {
          API.nodeAPI.verifyNode(id).then(() => {
            wx.showToast({ title: '验收通过' });
            this.loadNodes();
          }).catch(err => {
            wx.showToast({ title: err.message || '验收失败', icon: 'none' });
          });
        }
      }
    });
  },
  rejectNode(e) {
    const id = e.currentTarget.dataset.id;
    this.setData({ currentNodeId: id, showRejectModal: true, rejectReason: '' });
  },
  cancelReject() {
    this.setData({ showRejectModal: false, currentNodeId: null, rejectReason: '' });
  },
  confirmReject() {
    const reason = this.data.rejectReason.trim();
    if (!reason) {
      wx.showToast({ title: '请填写驳回原因', icon: 'none' });
      return;
    }
    API.nodeAPI.rejectNode(this.data.currentNodeId, reason).then(() => {
      wx.showToast({ title: '已驳回' });
      this.setData({ showRejectModal: false, currentNodeId: null, rejectReason: '' });
      this.loadNodes();
    }).catch(err => {
      wx.showToast({ title: err.message || '驳回失败', icon: 'none' });
    });
  }
});
