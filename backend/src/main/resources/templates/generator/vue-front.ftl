<template>
  <div class="gen-page">
    <!-- 顶部横幅 -->
    <div class="hero-banner" :class="'hero-' + layoutMode">
      <div class="hero-content">
        <h1>${tableComment}</h1>
<#if layoutMode == "order">
        <p class="hero-sub">共 <strong>{{ total }}</strong> 笔记录</p>
<#else>
        <p class="hero-sub">精选好物 · 品质保障</p>
</#if>
      </div>
      <div class="hero-shape"></div>
    </div>

<#if layoutMode == "order">
    <!-- 订单卡片布局 -->
    <div class="order-list">
      <div v-for="item in list" :key="item.id" class="order-card">
        <div class="order-header">
          <div class="order-no">
            <span class="label">订单号</span>
            <span class="value">{{ item.${titleField} }}</span>
          </div>
<#if statusField??>
          <el-tag :type="statusTag(item.${statusField})" size="small" round>{{ statusText(item.${statusField}) }}</el-tag>
</#if>
        </div>
        <div class="order-body">
<#list metaFields as f>
          <div class="info-row">
            <span class="info-label">${f.comment}</span>
            <span class="info-value">{{ item.${f.property} }}</span>
          </div>
</#list>
<#if priceField??>
          <div class="info-row price-row">
            <span class="info-label">金额</span>
            <span class="info-value price">¥{{ item.${priceField} }}</span>
          </div>
</#if>
        </div>
        <div class="order-footer">
          <span class="order-time">{{ item.createTime }}</span>
          <div class="order-actions">
            <el-button size="small" round @click="viewDetail(item)">
              <el-icon style="margin-right:4px"><View /></el-icon>详情
            </el-button>
<#if priceField?? && statusField??>
            <el-button v-if="item.${statusField} == 0" size="small" type="primary" round @click="payOrder(item)">
              去支付
            </el-button>
</#if>
          </div>
        </div>
      </div>
    </div>
<#else>
    <!-- 商品网格布局 -->
    <div class="product-grid">
      <div v-for="item in list" :key="item.id" class="product-card" @click="viewDetail(item)">
        <div class="product-img">
          <div class="img-placeholder">
            <span class="img-icon">🛍️</span>
          </div>
          <div class="product-badge" v-if="item.${statusField!''} === 1">热销</div>
        </div>
        <div class="product-info">
          <h3 class="product-name">{{ item.${titleField} }}</h3>
<#if metaFields?? && (metaFields?size > 0)>
          <div class="product-meta">
<#list metaFields as f>
            <span class="meta-tag">${f.comment}：{{ item.${f.property} }}</span>
</#list>
          </div>
</#if>
<#if priceField??>
          <div class="product-bottom">
            <span class="product-price"><span class="rmb">¥</span>{{ item.${priceField} }}</span>
            <div class="product-btns">
              <el-button size="small" type="primary" round @click.stop="addToCart(item)">加购</el-button>
            </div>
          </div>
</#if>
        </div>
      </div>
    </div>
</#if>

    <div class="page-pagination">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
                     :total="total" layout="total, prev, pager, next" background @current-change="fetchList" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { View } from '@element-plus/icons-vue'

const list = ref([])
const total = ref(0)
const query = ref({ page: 1, size: 10 })

async function fetchList() {
  try {
    const res = await request.get('/gen/${businessName}/list', { params: query.value })
    list.value = res.data.list
    total.value = res.data.total
  } catch {
    list.value = []
    total.value = 0
  }
}

function viewDetail(item) { ElMessage.info('查看详情：' + item.id) }
function payOrder(item) { ElMessage.success('跳转支付：' + item.id) }
function addToCart(item) { ElMessage.success('已加入购物车：' + item.${titleField}) }
function buyNow(item) { ElMessage.info('跳转下单：' + item.${titleField}) }
<#if statusField??>
const STATUS_MAP = { 0: { text: '待支付', type: 'warning' }, 1: { text: '已完成', type: 'success' }, 2: { text: '进行中', type: 'primary' }, 3: { text: '已取消', type: 'info' } }
function statusText(s) { return STATUS_MAP[s]?.text || '-' }
function statusTag(s) { return STATUS_MAP[s]?.type || 'info' }
</#if>

onMounted(fetchList)
</script>

<style scoped>
.gen-page { max-width: 1200px; margin: 0 auto; padding: 0 0 24px; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }

/* ========== Hero Banner ========== */
.hero-banner {
  position: relative; overflow: hidden; border-radius: 16px; padding: 40px 36px; margin-bottom: 28px;
  color: #fff;
}
.hero-product { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.hero-order { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.hero-content { position: relative; z-index: 2; }
.hero-banner h1 { margin: 0 0 8px; font-size: 28px; font-weight: 700; letter-spacing: -0.5px; }
.hero-sub { margin: 0; font-size: 15px; opacity: 0.9; }
.hero-sub strong { font-size: 20px; }
.hero-shape { position: absolute; right: -30px; top: -30px; width: 160px; height: 160px; border-radius: 50%; background: rgba(255,255,255,0.1); }

/* ========== Product Grid ========== */
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 20px; padding: 0 4px; }
.product-card {
  background: #fff; border-radius: 12px; overflow: hidden; cursor: pointer;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06); transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}
.product-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.product-img { position: relative; height: 180px; overflow: hidden; }
.img-placeholder {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ee 100%);
}
.img-icon { font-size: 48px; opacity: 0.6; }
.product-badge {
  position: absolute; top: 12px; left: 12px; padding: 3px 10px; border-radius: 20px;
  background: linear-gradient(135deg, #f56c6c, #e64d4d); color: #fff;
  font-size: 11px; font-weight: 600;
}
.product-info { padding: 16px; }
.product-name { margin: 0 0 8px; font-size: 15px; font-weight: 600; color: #1a1a1a; line-height: 1.4; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.product-meta { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px; }
.meta-tag { font-size: 12px; color: #8c8c8c; background: #f5f5f5; padding: 2px 8px; border-radius: 4px; }
.product-bottom { display: flex; align-items: center; justify-content: space-between; padding-top: 10px; border-top: 1px solid #f5f5f5; }
.product-price { color: #ff4d4f; font-size: 22px; font-weight: 700; }
.product-price .rmb { font-size: 13px; font-weight: 400; }

/* ========== Order List ========== */
.order-list { display: flex; flex-direction: column; gap: 16px; }
.order-card {
  background: #fff; border-radius: 12px; padding: 20px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04); border: 1px solid #f0f0f0;
  transition: box-shadow 0.3s;
}
.order-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.08); }
.order-header { display: flex; align-items: center; justify-content: space-between; padding-bottom: 14px; border-bottom: 1px solid #f5f5f5; }
.order-no { display: flex; align-items: center; gap: 8px; }
.order-no .label { font-size: 12px; color: #8c8c8c; }
.order-no .value { font-size: 14px; font-weight: 600; color: #1a1a1a; }
.order-body { padding: 14px 0; display: grid; grid-template-columns: 1fr 1fr; gap: 10px 24px; }
.info-row { display: flex; align-items: center; }
.info-label { font-size: 13px; color: #8c8c8c; min-width: 60px; }
.info-value { font-size: 13px; color: #333; }
.price-row .info-value.price { color: #ff4d4f; font-size: 18px; font-weight: 700; }
.order-footer { display: flex; align-items: center; justify-content: space-between; padding-top: 14px; border-top: 1px solid #f5f5f5; }
.order-time { font-size: 12px; color: #bfbfbf; }
.order-actions { display: flex; gap: 8px; }

/* ========== Pagination ========== */
.page-pagination { display: flex; justify-content: center; margin-top: 28px; }
</style>
