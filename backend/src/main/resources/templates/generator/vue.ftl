<template>
  <div class="app-container">
    <el-card>
      <el-button type="primary" @click="openForm()">新增</el-button>
      <el-table :data="list" border stripe style="margin-top: 12px">
<#list meta.columns as col>
<#if !col.primaryKey && col.propertyName != 'createTime' && col.propertyName != 'updateTime' && col.propertyName != 'deleted'>
        <el-table-column prop="${col.propertyName}" label="${col.comment!col.propertyName}" />
</#if>
</#list>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openForm(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
                     :total="total" layout="total, prev, pager, next" @current-change="fetch" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const total = ref(0)
const query = ref({ page: 1, size: 10 })

async function fetch() {
  const res = await request.get('/gen/${businessName}/list', { params: query.value })
  list.value = res.data.list
  total.value = res.data.total
}

function openForm() {
  ElMessage.info('编辑表单可在此扩展')
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除该条记录？')
  await request.delete('/gen/${businessName}/' + row.id)
  ElMessage.success('删除成功')
  fetch()
}

onMounted(fetch)
</script>