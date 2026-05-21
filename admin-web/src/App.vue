<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark">装</span>
        <div>
          <strong>装修预约后台</strong>
          <small>Admin Web Console</small>
        </div>
      </div>
      <nav v-if="isLogin">
        <button v-for="item in menus" :key="item.key" :class="['nav-item', { active: current === item.key }]" @click="current = item.key">
          <span>{{ item.icon }}</span>{{ item.label }}
        </button>
      </nav>
      <div class="sidebar-foot" v-if="isLogin">
        <span>{{ session.adminUser?.nickname || '管理员' }}</span>
        <button @click="logout">退出登录</button>
      </div>
    </aside>

    <main class="main">
      <section v-if="!isLogin" class="login-card">
        <p class="eyebrow">Administrator</p>
        <h1>管理员 Web 端</h1>
        <p class="muted">独立 Vite + Vue 前端，通过 Spring Boot REST API 完成前后端分离。</p>
        <form @submit.prevent="handleLogin">
          <label>管理员手机号</label>
          <input v-model="loginForm.phone" placeholder="请输入管理员手机号，例如 11111" />
          <label>登录密码</label>
          <input v-model="loginForm.password" type="password" placeholder="请输入密码，例如 123456" />
          <button class="primary" :disabled="loading">{{ loading ? '登录中...' : '进入后台' }}</button>
        </form>
        <div v-if="message" :class="['notice', message.type]">{{ message.text }}</div>
      </section>

      <template v-else>
        <header class="topbar">
          <div>
            <p class="eyebrow">{{ activeMenu.label }}</p>
            <h1>{{ activeMenu.title }}</h1>
          </div>
          <button class="ghost" @click="refresh">刷新数据</button>
        </header>

        <div v-if="message" :class="['notice', message.type]">{{ message.text }}</div>

        <section v-if="current === 'dashboard'" class="panel-grid">
          <article v-for="card in statCards" :key="card.label" class="stat-card">
            <span>{{ card.label }}</span>
            <strong>{{ card.value }}</strong>
          </article>
          <article class="panel chart-panel">
            <h2>订单状态饼图</h2>
            <div ref="orderPieRef" class="chart"></div>
          </article>
          <article class="panel chart-panel">
            <h2>分类占比饼图</h2>
            <div ref="categoryPieRef" class="chart"></div>
          </article>
          <article class="panel wide">
            <h2>订单趋势柱状展示</h2>
            <div class="bars">
              <div v-for="item in overview.orderTrend || []" :key="item.name" class="bar-row">
                <span>{{ item.name }}</span>
                <div><i :style="{ width: barWidth(item.value) }"></i></div>
                <b>{{ item.value }}</b>
              </div>
            </div>
          </article>
          <article class="panel wide">
            <h2>分类占比</h2>
            <div class="chips">
              <span v-for="item in overview.categoryStats || []" :key="item.name">{{ item.name }} {{ item.value }}</span>
            </div>
          </article>
        </section>

        <section v-if="current === 'users'" class="panel">
          <div class="tools">
            <button class="primary small" @click="openUserForm()">新增用户</button>
            <select v-model="filters.userRole" @change="loadUsers">
              <option value="">全部角色</option>
              <option value="1">用户</option>
              <option value="2">商家</option>
              <option value="3">管理员</option>
            </select>
            <input v-model="filters.userKeyword" placeholder="搜索昵称/手机号" @keyup.enter="loadUsers" />
            <button @click="loadUsers">搜索</button>
          </div>
          <table>
            <thead><tr><th>ID</th><th>昵称</th><th>手机</th><th>角色</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="user in users.records" :key="user.id">
                <td>{{ user.id }}</td><td>{{ user.nickname || '-' }}</td><td>{{ user.phone || '-' }}</td>
                <td><span class="tag">{{ roleName(user.role) }}</span></td><td>{{ user.statusName || '-' }}</td>
                <td><button @click="openUserForm(user)">编辑</button><button class="danger" @click="deleteUser(user.id)">删除</button></td>
              </tr>
            </tbody>
          </table>
        </section>

        <section v-if="current === 'merchants'" class="panel">
          <div class="tools">
            <button class="primary small" @click="openMerchantForm()">新增商家</button>
            <select v-model="filters.merchantStatus" @change="loadMerchants"><option value="">全部状态</option><option value="0">待审核</option><option value="1">已通过</option><option value="2">已拒绝</option></select>
            <input v-model="filters.keyword" placeholder="搜索商家名称" @keyup.enter="loadMerchants" />
            <button @click="loadMerchants">搜索</button>
          </div>
          <table>
            <thead><tr><th>ID</th><th>商家</th><th>联系人</th><th>服务区域</th><th>评分</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="merchant in merchants.records" :key="merchant.id">
                <td>{{ merchant.id }}</td><td>{{ merchant.merchantName }}</td><td>{{ merchant.userName || merchant.nickname || '-' }}</td><td>{{ merchant.serviceArea || '-' }}</td><td>{{ merchant.rating || 0 }}</td><td><span class="tag">{{ merchant.statusName || merchantStatusName(merchant.status) }}</span></td>
                <td><button @click="openMerchantForm(merchant)">编辑</button><button @click="auditMerchant(merchant.id, 1)">通过</button><button @click="rejectMerchant(merchant.id)">拒绝</button><button class="danger" @click="removeMerchant(merchant.id)">删除</button></td>
              </tr>
            </tbody>
          </table>
        </section>

        <section v-if="current === 'categories'" class="panel">
          <div class="tools"><button class="primary small" @click="openCategoryForm">新增品类</button><select v-model="filters.categoryType" @change="loadCategories"><option value="1">装修分类</option><option value="2">服务分类</option></select><input v-model="filters.categoryKeyword" placeholder="搜索分类名称" @keyup.enter="loadCategories" /><button @click="loadCategories">搜索</button></div>
          <table>
            <thead><tr><th>ID</th><th>分类名称</th><th>类型</th><th>排序</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="category in categories" :key="category.id"><td>{{ category.id }}</td><td>{{ category.categoryName }}</td><td>{{ category.categoryTypeName }}</td><td>{{ category.sortOrder }}</td><td>{{ category.statusName }}</td><td><button @click="toggleCategory(category)">{{ category.status === 1 ? '下架' : '上架' }}</button></td></tr>
            </tbody>
          </table>
        </section>

        <section v-if="current === 'orders'" class="panel">
          <div class="tools"><select v-model="filters.orderStatus" @change="loadOrders"><option value="">全部订单</option><option value="0">待接单</option><option value="1">已接单</option><option value="2">施工中</option><option value="3">已完成</option><option value="4">已取消</option></select><input v-model="filters.orderKeyword" placeholder="搜索订单号/地址/电话" @keyup.enter="loadOrders" /><button @click="loadOrders">搜索</button></div>
          <table>
            <thead><tr><th>订单号</th><th>用户</th><th>商家</th><th>分类</th><th>预算</th><th>状态</th><th>创建时间</th><th>操作</th></tr></thead>
            <tbody><tr v-for="order in orders.records" :key="order.id"><td>{{ order.orderNo }}</td><td>{{ order.userName || '-' }}</td><td>{{ order.merchantName || '待分配' }}</td><td>{{ order.categoryName || '-' }}</td><td>{{ moneyRange(order) }}</td><td><span class="tag">{{ order.statusName }}</span></td><td>{{ formatTime(order.createTime) }}</td><td><button class="danger" :disabled="!canDeleteOrder(order)" @click="deleteOrder(order)">删除</button></td></tr></tbody>
          </table>
        </section>

        <section v-if="current === 'reviews'" class="panel">
          <div class="tools"><select v-model="filters.reviewStatus" @change="loadReviews"><option value="">全部评价</option><option value="0">待审核</option><option value="1">已通过</option><option value="2">已下架</option></select><input v-model="filters.reviewKeyword" placeholder="搜索评价内容" @keyup.enter="loadReviews" /><button @click="loadReviews">搜索</button></div>
          <table>
            <thead><tr><th>ID</th><th>商家</th><th>用户</th><th>评分</th><th>内容</th><th>状态</th><th>操作</th></tr></thead>
            <tbody><tr v-for="review in reviews.records" :key="review.id"><td>{{ review.id }}</td><td>{{ review.merchantName }}</td><td>{{ review.userName }}</td><td>{{ review.rating }}</td><td class="content-cell">{{ review.content }}</td><td><span class="tag">{{ review.statusName }}</span></td><td><button @click="auditReview(review.id, 1)">通过</button><button class="danger" @click="auditReview(review.id, 2)">下架</button></td></tr></tbody>
          </table>
        </section>

        <div v-if="userFormVisible" class="modal-mask">
          <form class="modal" @submit.prevent="saveUser">
            <h2>{{ userForm.id ? '编辑用户' : '新增用户' }}</h2>
            <label>昵称</label><input v-model="userForm.nickname" required />
            <label>手机号</label><input v-model="userForm.phone" />
            <label>密码</label><input v-model="userForm.password" placeholder="不填则保持不变/默认123456" />
            <label>角色</label><select v-model="userForm.role"><option value="1">用户</option><option value="2">商家</option><option value="3">管理员</option></select>
            <label>状态</label><select v-model="userForm.status"><option value="1">正常</option><option value="0">禁用</option></select>
            <div class="modal-actions"><button type="button" @click="userFormVisible = false">取消</button><button class="primary small">保存</button></div>
          </form>
        </div>

        <div v-if="merchantFormVisible" class="modal-mask">
          <form class="modal" @submit.prevent="saveMerchant">
            <h2>{{ merchantForm.id ? '编辑商家' : '新增商家' }}</h2>
            <label>所属用户ID</label><input v-model="merchantForm.userId" :disabled="!!merchantForm.id" required />
            <label>商家名称</label><input v-model="merchantForm.merchantName" required />
            <label>联系电话</label><input v-model="merchantForm.phone" />
            <label>服务区域</label><input v-model="merchantForm.serviceArea" />
            <label>经营范围</label><input v-model="merchantForm.businessScope" />
            <label>从业年限</label><input v-model="merchantForm.years" type="number" />
            <label>状态</label><select v-model="merchantForm.status"><option value="0">待审核</option><option value="1">已通过</option><option value="2">已拒绝</option></select>
            <label>简介</label><textarea v-model="merchantForm.description"></textarea>
            <div class="modal-actions"><button type="button" @click="merchantFormVisible = false">取消</button><button class="primary small">保存</button></div>
          </form>
        </div>

        <div v-if="categoryFormVisible" class="modal-mask">
          <form class="modal" @submit.prevent="saveCategory">
            <h2>新增品类</h2>
            <label>分类名称</label><input v-model="categoryForm.categoryName" required />
            <label>类型</label><select v-model="categoryForm.categoryType"><option value="1">装修分类</option><option value="2">服务分类</option></select>
            <label>排序</label><input v-model="categoryForm.sortOrder" type="number" />
            <label>状态</label><select v-model="categoryForm.status"><option value="1">上架</option><option value="0">下架</option></select>
            <div class="modal-actions"><button type="button" @click="categoryFormVisible = false">取消</button><button class="primary small">保存</button></div>
          </form>
        </div>

        <div v-if="rejectFormVisible" class="modal-mask">
          <form class="modal" @submit.prevent="confirmRejectMerchant">
            <h2>填写拒绝原因</h2>
            <p class="modal-tip">拒绝原因会保存到商家资料中，商家可在小程序端查看。</p>
            <label>拒绝原因</label>
            <textarea v-model="rejectForm.reason" placeholder="请说明资料缺失、资质不符等具体原因" required></textarea>
            <div class="modal-actions"><button type="button" @click="closeRejectForm">取消</button><button class="danger">确认拒绝</button></div>
          </form>
        </div>
      </template>
    </main>
  </div>
</template>

<script setup>
import * as echarts from 'echarts';
import { computed, nextTick, reactive, ref, watch } from 'vue';
import { api, clearSession, getSession, login } from './api';

const menus = [
  { key: 'dashboard', label: '数据总览', title: '经营数据总览', icon: '◎' },
  { key: 'users', label: '用户管理', title: '用户与角色管理', icon: '人' },
  { key: 'merchants', label: '商家审核', title: '商家入驻审核', icon: '店' },
  { key: 'categories', label: '分类管理', title: '装修分类上下架', icon: '类' },
  { key: 'orders', label: '订单管理', title: '预约订单查询', icon: '单' },
  { key: 'reviews', label: '评价审核', title: '用户评价审核', icon: '评' }
];

const session = reactive(getSession());
const isLogin = computed(() => Boolean(session.token));
const current = ref('dashboard');
const loading = ref(false);
const message = ref(null);
const loginForm = reactive({ phone: '11111', password: '123456' });
const filters = reactive({ userRole: '', userKeyword: '', merchantStatus: '0', keyword: '', categoryType: '1', categoryKeyword: '', orderStatus: '', orderKeyword: '', reviewStatus: '', reviewKeyword: '' });
const overview = ref({});
const users = ref({ records: [] });
const merchants = ref({ records: [] });
const categories = ref([]);
const orders = ref({ records: [] });
const reviews = ref({ records: [] });
const orderPieRef = ref(null);
const categoryPieRef = ref(null);
const userFormVisible = ref(false);
const merchantFormVisible = ref(false);
const rejectFormVisible = ref(false);
const categoryFormVisible = ref(false);
const userForm = reactive({ id: null, nickname: '', phone: '', password: '', role: 1, status: 1 });
const merchantForm = reactive({ id: null, userId: '', merchantName: '', phone: '', serviceArea: '', businessScope: '', years: '', status: 1, description: '' });
const rejectForm = reactive({ id: null, reason: '' });
const categoryForm = reactive({ categoryName: '', categoryType: '1', sortOrder: 0, status: '1' });
const activeMenu = computed(() => menus.find((item) => item.key === current.value) || menus[0]);
const statCards = computed(() => [
  { label: '用户总数', value: overview.value.totalUsers || 0 },
  { label: '商家总数', value: overview.value.totalMerchants || 0 },
  { label: '订单总数', value: overview.value.totalOrders || 0 },
  { label: '待处理订单', value: overview.value.pendingOrders || 0 },
  { label: '已完成订单', value: overview.value.completedOrders || 0 },
  { label: '平均评分', value: overview.value.avgRating || 0 }
]);

function toast(text, type = 'success') {
  message.value = { text, type };
  setTimeout(() => (message.value = null), 2600);
}

async function handleLogin() {
  loading.value = true;
  try {
    const result = await login({ phone: loginForm.phone, password: loginForm.password });
    if (result.user.role !== 3) throw new Error('当前账号不是管理员');
    Object.assign(session, getSession());
    await refresh();
  } catch (error) {
    toast(error.message, 'error');
  } finally {
    loading.value = false;
  }
}

window.addEventListener('beforeunload', () => {
  clearSession();
});

function logout() {
  clearSession();
  Object.assign(session, getSession());
}

async function refresh() {
  if (current.value === 'dashboard') return loadOverview();
  if (current.value === 'users') return loadUsers();
  if (current.value === 'merchants') return loadMerchants();
  if (current.value === 'categories') return loadCategories();
  if (current.value === 'orders') return loadOrders();
  if (current.value === 'reviews') return loadReviews();
}

async function loadOverview() { overview.value = await api.overview(); await nextTick(); renderCharts(); }
async function loadUsers() { users.value = await api.users({ current: 1, size: 50, role: filters.userRole, keyword: filters.userKeyword }); }
async function loadMerchants() { merchants.value = await api.merchants({ current: 1, size: 50, status: filters.merchantStatus, keyword: filters.keyword }); }
async function loadCategories() { categories.value = await api.categories({ categoryType: filters.categoryType, keyword: filters.categoryKeyword }); }
async function loadOrders() { orders.value = await api.orders({ current: 1, size: 50, status: filters.orderStatus, keyword: filters.orderKeyword }); }
async function loadReviews() { reviews.value = await api.reviews({ current: 1, size: 50, status: filters.reviewStatus, keyword: filters.reviewKeyword }); }

async function changeRole(userId, role) { await api.updateUserRole(userId, Number(role)); toast('角色已更新'); await loadUsers(); }
function openUserForm(user = null) {
  Object.assign(userForm, user ? { ...user, password: '' } : { id: null, nickname: '', phone: '', password: '', role: 1, status: 1 });
  userFormVisible.value = true;
}
async function saveUser() {
  try {
    const data = { ...userForm, role: Number(userForm.role), status: Number(userForm.status) };
    if (data.id) await api.updateUser(data.id, data); else await api.createUser(data);
    userFormVisible.value = false;
    toast('用户信息已保存');
    await loadUsers();
  } catch (error) {
    toast(error.message || '用户保存失败', 'error');
  }
}
async function deleteUser(id) { if (window.confirm('确认删除该用户？')) { try { await api.deleteUser(id); toast('用户已删除'); await loadUsers(); } catch (error) { toast(error.message || '删除失败', 'error'); } } }
async function auditMerchant(id, status, reason = '') { try { await api.auditMerchant(id, status, reason); toast(status === 1 ? '商家已通过' : '商家已拒绝'); await loadMerchants(); } catch (error) { toast(error.message || '审核失败', 'error'); } }
function openMerchantForm(merchant = null) {
  Object.assign(merchantForm, merchant ? { ...merchant } : { id: null, userId: '', merchantName: '', phone: '', serviceArea: '', businessScope: '', years: '', status: 1, description: '' });
  merchantFormVisible.value = true;
}
async function saveMerchant() {
  try {
    const data = { ...merchantForm, userId: Number(merchantForm.userId), years: merchantForm.years === '' ? null : Number(merchantForm.years), status: Number(merchantForm.status) };
    if (data.id) await api.updateMerchant(data.id, data); else await api.createMerchant(data);
    merchantFormVisible.value = false;
    toast('商家信息已保存');
    await loadMerchants();
  } catch (error) {
    toast(error.message || '商家保存失败', 'error');
  }
}
function rejectMerchant(id) {
  Object.assign(rejectForm, { id, reason: '' });
  rejectFormVisible.value = true;
}
function closeRejectForm() {
  rejectFormVisible.value = false;
  Object.assign(rejectForm, { id: null, reason: '' });
}
async function confirmRejectMerchant() {
  const reason = rejectForm.reason.trim();
  if (!reason) {
    toast('请填写拒绝原因', 'error');
    return;
  }
  await auditMerchant(rejectForm.id, 2, reason);
  closeRejectForm();
}
async function removeMerchant(id) { if (window.confirm('确认删除该商家？')) { try { await api.deleteMerchant(id); toast('商家已删除'); await loadMerchants(); } catch (error) { toast(error.message || '删除失败', 'error'); } } }
async function toggleCategory(category) { try { await api.updateCategoryStatus(category.id, category.status === 1 ? 0 : 1); toast('分类状态已更新'); await loadCategories(); } catch (error) { toast(error.message || '分类保存失败', 'error'); } }
function openCategoryForm() {
  Object.assign(categoryForm, { categoryName: '', categoryType: filters.categoryType || '1', sortOrder: 0, status: '1' });
  categoryFormVisible.value = true;
}
async function saveCategory() {
  try {
    const data = { parentId: 0, categoryName: categoryForm.categoryName, categoryType: Number(categoryForm.categoryType), sortOrder: Number(categoryForm.sortOrder) || 0, status: Number(categoryForm.status) };
    await api.createCategory(data);
    categoryFormVisible.value = false;
    filters.categoryType = String(data.categoryType);
    toast('品类已新增');
    await loadCategories();
  } catch (error) {
    toast(error.message || '品类保存失败', 'error');
  }
}
function canDeleteOrder(order) { return order.status === 3 || order.status === 4; }
async function deleteOrder(order) {
  if (!canDeleteOrder(order)) { toast('只能删除已完成或已取消的老订单', 'error'); return; }
  if (window.confirm(`确认删除订单 ${order.orderNo}？相关施工节点和评价也会一起删除。`)) {
    try { await api.deleteOrder(order.id); toast('订单已删除'); await loadOrders(); }
    catch (error) { toast(error.message || '订单删除失败', 'error'); }
  }
}
async function auditReview(id, status) { try { await api.auditReview(id, status, status === 2 ? '内容不合规' : ''); toast(status === 1 ? '评价已通过' : '评价已下架'); await loadReviews(); } catch (error) { toast(error.message || '评价审核失败', 'error'); } }

function roleName(role) { return ({ 1: '用户', 2: '商家', 3: '管理员' })[role] || '未知'; }
function merchantStatusName(status) { return ({ 0: '待审核', 1: '已通过', 2: '已拒绝' })[status] || '-'; }
function moneyRange(order) { return `${order.budgetMin || 0}-${order.budgetMax || 0}`; }
function formatTime(value) { return value ? String(value).replace('T', ' ').slice(0, 16) : '-'; }
function barWidth(value) { const max = Math.max(...(overview.value.orderTrend || []).map((item) => item.value || 0), 1); return `${Math.max(8, (value / max) * 100)}%`; }
function renderCharts() {
  if (!orderPieRef.value || !categoryPieRef.value) return;
  echarts.init(orderPieRef.value).setOption({ tooltip: { trigger: 'item' }, series: [{ type: 'pie', radius: ['42%', '72%'], data: [
    { name: '待处理', value: overview.value.pendingOrders || 0 },
    { name: '已完成', value: overview.value.completedOrders || 0 },
    { name: '其他订单', value: Math.max((overview.value.totalOrders || 0) - (overview.value.pendingOrders || 0) - (overview.value.completedOrders || 0), 0) }
  ] }] });
  echarts.init(categoryPieRef.value).setOption({ tooltip: { trigger: 'item' }, series: [{ type: 'pie', radius: '72%', data: (overview.value.categoryStats || []).map((item) => ({ name: item.name, value: item.value })) }] });
}

if (isLogin.value) refresh();

watch(current, () => refresh());
</script>
