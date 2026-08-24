<template>
  <div class="dict-container">
    <div class="page-header">
      <h2>字典管理</h2>
    </div>
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline size="small" label-width="80px">
        <el-form-item label="字典名称">
          <el-input v-model="queryParams.dictName" placeholder="字典名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="字典类型">
          <el-input v-model="queryParams.dictType" placeholder="字典类型" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <div class="table-toolbar">
        <div class="left">
          <el-button type="primary" @click="handleAdd">新增类型</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="dictName" label="字典名称" min-width="140" />
        <el-table-column prop="dictType" label="字典类型" min-width="160">
          <template #default="scope">
            <el-link type="primary" @click="openDataDialog(scope.row)">{{ scope.row.dictType }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="openDataDialog(scope.row)">数据</el-button>
            <el-button size="small" type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" confirm-button-text="确定" cancel-button-text="取消" @confirm="handleDelete(scope.row.id)">
              <el-button size="small" type="danger" link>删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close @closed="handleClose">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" label-position="right">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="form.dictName" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="form.dictType" placeholder="请输入字典类型" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status" style="width: 100%">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="dataDialogVisible" :title="`字典数据 - ${currentDict?.dictName || ''}`" width="750px" destroy-on-close>
      <div class="table-toolbar">
        <div class="left">
          <el-button type="primary" size="small" @click="handleAddData">新增数据</el-button>
        </div>
      </div>
      <el-table v-loading="dataLoading" :data="dataList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="dictLabel" label="标签" min-width="120" />
        <el-table-column prop="dictValue" label="键值" min-width="100" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="handleEditData(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" confirm-button-text="确定" cancel-button-text="取消" @confirm="handleDeleteData(scope.row.id)">
              <el-button size="small" type="danger" link>删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="dataFormVisible" :title="dataFormTitle" width="500px" destroy-on-close append-to-body>
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="80px" label-position="right">
        <el-form-item label="标签" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" placeholder="请输入标签" />
        </el-form-item>
        <el-form-item label="键值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" placeholder="请输入键值" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="dataForm.sort" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dataForm.status" style="width: 100%">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dataFormVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitData">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { DictTypeQuery, DictTypeForm, DictDataForm } from '@/api/system/dict'
import { listDictType, addDictType, updateDictType, deleteDictType, getDictDataByType, addDictData, updateDictData, deleteDictData } from '@/api/system/dict'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const queryParams = reactive<DictTypeQuery>({
  pageNum: 1,
  pageSize: 10,
  dictName: '',
  dictType: ''
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const submitLoading = ref(false)
const formRef = ref()
const form = reactive<DictTypeForm>({
  dictName: '',
  dictType: '',
  status: 1,
  remark: ''
})
const rules = reactive({
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
})

const dataDialogVisible = ref(false)
const dataLoading = ref(false)
const currentDict = ref<any>(null)
const dataList = ref<any[]>([])
const dataFormVisible = ref(false)
const dataFormTitle = ref('')
const dataFormRef = ref()
const dataForm = reactive<DictDataForm>({
  dictType: '',
  dictLabel: '',
  dictValue: '',
  sort: 0,
  status: 1
})
const dataRules = reactive({
  dictLabel: [{ required: true, message: '请输入标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入键值', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
})

async function getList() {
  loading.value = true
  try {
    const { data } = await listDictType(queryParams)
    tableData.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.dictName = ''
  queryParams.dictType = ''
  queryParams.pageNum = 1
  getList()
}

function handleAdd() {
  dialogTitle.value = '新增字典类型'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row: any) {
  dialogTitle.value = '编辑字典类型'
  resetForm()
  form.id = row.id
  form.dictName = row.dictName
  form.dictType = row.dictType
  form.status = row.status
  form.remark = row.remark
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (form.id) {
        await updateDictType(form)
        ElMessage.success('编辑成功')
      } else {
        await addDictType(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      getList()
    } finally {
      submitLoading.value = false
    }
  })
}

function handleDelete(id: number) {
  ElMessageBox.confirm('确定删除该字典类型吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteDictType(id)
    ElMessage.success('删除成功')
    getList()
  })
}

async function openDataDialog(row: any) {
  currentDict.value = row
  dataDialogVisible.value = true
  fetchDataList()
}

async function fetchDataList() {
  if (!currentDict.value) return
  dataLoading.value = true
  try {
    const { data } = await getDictDataByType(currentDict.value.dictType)
    dataList.value = Array.isArray(data) ? data : (data.list || [])
  } finally {
    dataLoading.value = false
  }
}

function handleAddData() {
  dataFormTitle.value = '新增字典数据'
  resetDataForm()
  dataFormVisible.value = true
}

function handleEditData(row: any) {
  dataFormTitle.value = '编辑字典数据'
  resetDataForm()
  dataForm.id = row.id
  dataForm.dictLabel = row.dictLabel
  dataForm.dictValue = row.dictValue
  dataForm.sort = row.sort
  dataForm.status = row.status
  dataFormVisible.value = true
}

async function handleSubmitData() {
  if (!dataFormRef.value) return
  await dataFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    dataForm.dictType = currentDict.value.dictType
    if (dataForm.id) {
      await updateDictData(dataForm)
      ElMessage.success('编辑成功')
    } else {
      await addDictData(dataForm)
      ElMessage.success('新增成功')
    }
    dataFormVisible.value = false
    fetchDataList()
  })
}

async function handleDeleteData(id: number) {
  await deleteDictData(id)
  ElMessage.success('删除成功')
  fetchDataList()
}

function resetForm() {
  form.id = undefined
  form.dictName = ''
  form.dictType = ''
  form.status = 1
  form.remark = ''
  nextTick(() => formRef.value?.clearValidate())
}

function resetDataForm() {
  dataForm.id = undefined
  dataForm.dictLabel = ''
  dataForm.dictValue = ''
  dataForm.sort = 0
  dataForm.status = 1
  nextTick(() => dataFormRef.value?.clearValidate())
}

function handleClose() {
  resetForm()
}

function handleSizeChange(size: number) {
  queryParams.pageSize = size
  getList()
}

function handleCurrentChange(page: number) {
  queryParams.pageNum = page
  getList()
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.page-header {
  margin-bottom: 20px;
  h2 { font-size: 20px; font-weight: 600; color: #303133; }
}

.search-card {
  margin-bottom: 20px;
  :deep(.el-form-item) { margin-bottom: 0; }
}

.table-toolbar {
  margin-bottom: 15px;
  .left { display: flex; gap: 10px; }
}

.pagination-container {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style>
