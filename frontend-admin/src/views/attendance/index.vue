<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>考勤管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 录入考勤
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="班级">
            <el-select v-model="searchForm.classId" placeholder="请选择班级" clearable @change="handleClassChange">
              <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="学生">
            <el-select v-model="searchForm.studentId" placeholder="请选择学生" clearable filterable>
              <el-option v-for="item in studentList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="日期范围">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              @change="handleDateChange"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 统计信息 -->
      <div class="statistics" v-if="statistics.total > 0">
        <el-row :gutter="16">
          <el-col :span="4">
            <div class="stat-item">
              <span class="label">总记录</span>
              <span class="value">{{ statistics.total }}</span>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item success">
              <span class="label">出勤</span>
              <span class="value">{{ statistics.present }}</span>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item warning">
              <span class="label">迟到</span>
              <span class="value">{{ statistics.late }}</span>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item info">
              <span class="label">请假</span>
              <span class="value">{{ statistics.leave }}</span>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item danger">
              <span class="label">旷课</span>
              <span class="value">{{ statistics.absent }}</span>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item primary">
              <span class="label">出勤率</span>
              <span class="value">{{ statistics.attendanceRate }}</span>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="studentName" label="学生姓名" min-width="100" />
        <el-table-column prop="className" label="班级" min-width="120" />
        <el-table-column prop="attendanceDate" label="考勤日期" min-width="120" />
        <el-table-column prop="status" label="考勤状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="录入时间" min-width="180" />
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </el-card>

    <!-- 录入对话框 -->
    <el-dialog v-model="dialogVisible" title="录入考勤" width="700px">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-form-item label="班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择班级" style="width: 200px" @change="handleFormClassChange">
            <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="考勤日期" prop="attendanceDate">
          <el-date-picker v-model="form.attendanceDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
      </el-form>
      
      <el-table :data="formStudentList" v-if="formStudentList.length > 0" max-height="400">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column label="考勤状态" width="200">
          <template #default="{ row }">
            <el-radio-group v-model="row.status">
              <el-radio :value="0">出勤</el-radio>
              <el-radio :value="1">迟到</el-radio>
              <el-radio :value="3">请假</el-radio>
              <el-radio :value="4">旷课</el-radio>
            </el-radio-group>
          </template>
        </el-table-column>
        <el-table-column label="备注">
          <template #default="{ row }">
            <el-input v-model="row.remark" placeholder="备注" size="small" />
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getAttendanceList, createAttendanceBatch, getAttendanceStatistics } from '@/api/attendance'
import { getAllClasses } from '@/api/class'
import { getStudentsByClass } from '@/api/student'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const classList = ref([])
const studentList = ref([])
const formStudentList = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const dateRange = ref([])

const searchForm = ref({
  classId: null,
  studentId: null,
  startDate: '',
  endDate: ''
})

const pagination = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = ref({
  classId: null,
  attendanceDate: dayjs().format('YYYY-MM-DD')
})

const statistics = ref({
  total: 0,
  present: 0,
  late: 0,
  early: 0,
  leave: 0,
  absent: 0,
  attendanceRate: '0%'
})

const getStatusType = (status) => {
  const types = ['success', 'warning', 'info', 'primary', 'danger']
  return types[status] || ''
}

const getStatusName = (status) => {
  const names = ['出勤', '迟到', '早退', '请假', '旷课']
  return names[status] || ''
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getAttendanceList({
      pageNum: pagination.value.pageNum,
      pageSize: pagination.value.pageSize,
      ...searchForm.value
    })
    tableData.value = res.data.records
    pagination.value.total = res.data.total
    
    // 获取统计
    if (searchForm.value.classId || searchForm.value.startDate) {
      const statsRes = await getAttendanceStatistics(searchForm.value)
      statistics.value = statsRes.data
    }
  } finally {
    loading.value = false
  }
}

const fetchClasses = async () => {
  const res = await getAllClasses()
  classList.value = res.data
}

const handleClassChange = async (classId) => {
  if (classId) {
    const res = await getStudentsByClass(classId)
    studentList.value = res.data
  } else {
    studentList.value = []
  }
  searchForm.value.studentId = null
}

const handleDateChange = (val) => {
  if (val) {
    searchForm.value.startDate = val[0]
    searchForm.value.endDate = val[1]
  } else {
    searchForm.value.startDate = ''
    searchForm.value.endDate = ''
  }
}

const resetSearch = () => {
  searchForm.value = { classId: null, studentId: null, startDate: '', endDate: '' }
  dateRange.value = []
  studentList.value = []
  pagination.value.pageNum = 1
  statistics.value = { total: 0, present: 0, late: 0, early: 0, leave: 0, absent: 0, attendanceRate: '0%' }
  fetchList()
}

const handleAdd = () => {
  form.value = { classId: null, attendanceDate: dayjs().format('YYYY-MM-DD') }
  formStudentList.value = []
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleFormClassChange = async (classId) => {
  if (classId) {
    const res = await getStudentsByClass(classId)
    formStudentList.value = res.data.map(s => ({
      ...s,
      status: 0,
      remark: ''
    }))
  } else {
    formStudentList.value = []
  }
}

const submitForm = async () => {
  if (!form.value.classId) {
    ElMessage.warning('请选择班级')
    return
  }
  if (!form.value.attendanceDate) {
    ElMessage.warning('请选择日期')
    return
  }
  
  submitLoading.value = true
  try {
    const attendances = formStudentList.value.map(s => ({
      studentId: s.id,
      classId: form.value.classId,
      attendanceDate: form.value.attendanceDate,
      status: s.status,
      remark: s.remark
    }))
    await createAttendanceBatch(attendances)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchList()
  fetchClasses()
})
</script>

<style lang="scss" scoped>
.page-container {
  padding: 16px;
  height: 100%;
  
  .page-card {
    height: 100%;
    
    :deep(.el-card__body) {
      display: flex;
      flex-direction: column;
    }
  }
  
  .el-table {
    flex: 1;
  }
}

.statistics {
  margin-bottom: 20px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  
  .stat-item {
    text-align: center;
    
    .label {
      display: block;
      font-size: 12px;
      color: #909399;
      margin-bottom: 4px;
    }
    
    .value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;
    }
    
    &.success .value { color: #67c23a; }
    &.warning .value { color: #e6a23c; }
    &.danger .value { color: #f56c6c; }
    &.info .value { color: #909399; }
    &.primary .value { color: #409eff; }
  }
}
</style>
