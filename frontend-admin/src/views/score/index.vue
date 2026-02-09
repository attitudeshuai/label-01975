<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>成绩管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 录入成绩
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="班级">
            <el-select v-model="selectedClassId" placeholder="请选择班级" clearable @change="handleClassChange">
              <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="学生">
            <el-select v-model="searchForm.studentId" placeholder="请先选择班级" clearable filterable :disabled="!selectedClassId">
              <el-option v-for="item in studentList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="课程">
            <el-select v-model="searchForm.courseId" placeholder="全部课程" clearable>
              <el-option v-for="item in courseList" :key="item.id" :label="item.courseName" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="studentName" label="学生姓名" min-width="100" />
        <el-table-column prop="courseName" label="课程" min-width="120" />
        <el-table-column prop="examType" label="考试类型" min-width="100" />
        <el-table-column prop="score" label="成绩" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getScoreType(row.score)">{{ row.score }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="semester" label="学期" min-width="120" />
        <el-table-column prop="createTime" label="录入时间" min-width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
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

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班级" prop="classId" v-if="!form.id">
          <el-select v-model="form.classId" placeholder="请先选择班级" style="width: 100%" @change="handleDialogClassChange">
            <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" placeholder="请先选择班级" :disabled="!!form.id || !form.classId" filterable style="width: 100%">
            <el-option v-for="item in dialogStudentList" :key="item.id" :label="`${item.name}(${item.studentNo})`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" :disabled="!!form.id" style="width: 100%">
            <el-option v-for="item in courseList" :key="item.id" :label="item.courseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试类型" prop="examType">
          <el-select v-model="form.examType" placeholder="请选择考试类型" style="width: 100%">
            <el-option label="期中考试" value="期中考试" />
            <el-option label="期末考试" value="期末考试" />
            <el-option label="单元测试" value="单元测试" />
          </el-select>
        </el-form-item>
        <el-form-item label="成绩" prop="score">
          <el-input-number v-model="form.score" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-input v-model="form.semester" placeholder="如：2025-2026-1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getScoreList, createScore, updateScore } from '@/api/score'
import { getAllClasses } from '@/api/class'
import { getAllCourses } from '@/api/course'
import { getStudentsByClass } from '@/api/student'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const classList = ref([])
const courseList = ref([])
const studentList = ref([])
const dialogStudentList = ref([])
const selectedClassId = ref(null)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const searchForm = ref({
  studentId: null,
  courseId: null,
  semester: ''
})

const pagination = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = ref({})

const rules = {
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  examType: [{ required: true, message: '请选择考试类型', trigger: 'change' }],
  score: [{ required: true, message: '请输入成绩', trigger: 'blur' }],
  semester: [{ required: true, message: '请输入学期', trigger: 'blur' }]
}

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 60) return 'primary'
  return 'danger'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getScoreList({
      pageNum: pagination.value.pageNum,
      pageSize: pagination.value.pageSize,
      ...searchForm.value
    })
    tableData.value = res.data.records
    pagination.value.total = res.data.total
  } finally {
    loading.value = false
  }
}

const fetchClasses = async () => {
  const res = await getAllClasses()
  classList.value = res.data
}

const fetchCourses = async () => {
  const res = await getAllCourses()
  courseList.value = res.data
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

const resetSearch = () => {
  searchForm.value = { studentId: null, courseId: null, semester: '' }
  selectedClassId.value = null
  studentList.value = []
  pagination.value.pageNum = 1
  fetchList()
}

// 对话框中班级变化时加载学生
const handleDialogClassChange = async (classId) => {
  if (classId) {
    const res = await getStudentsByClass(classId)
    dialogStudentList.value = res.data
  } else {
    dialogStudentList.value = []
  }
  form.value.studentId = null
}

const handleAdd = () => {
  dialogTitle.value = '录入成绩'
  form.value = { examType: '期末考试', semester: '2025-2026-1', classId: null }
  dialogStudentList.value = []
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑成绩'
  form.value = { ...row }
  dialogStudentList.value = []
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const submitForm = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.value.id) {
      await updateScore(form.value.id, form.value)
    } else {
      await createScore(form.value)
    }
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
  fetchCourses()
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
</style>
