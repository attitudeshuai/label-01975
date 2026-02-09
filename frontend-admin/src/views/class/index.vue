<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>班级管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增班级
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="年级">
            <el-select v-model="searchForm.grade" placeholder="全部年级" clearable>
              <el-option v-for="i in 6" :key="i" :label="`${i}年级`" :value="i" />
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
        <el-table-column prop="grade" label="年级" min-width="100">
          <template #default="{ row }">{{ row.grade }}年级</template>
        </el-table-column>
        <el-table-column prop="classNo" label="班级序号" min-width="100" />
        <el-table-column prop="className" label="班级名称" min-width="150" />
        <el-table-column prop="teacherName" label="班主任" min-width="120" />
        <el-table-column prop="studentCount" label="学生人数" min-width="100">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.studentCount || 0 }}人</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewStudents(row)">查看学生</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
        <el-form-item label="年级" prop="grade">
          <el-select v-model="form.grade" placeholder="请选择年级" style="width: 100%" @change="handleGradeChange">
            <el-option v-for="i in 6" :key="i" :label="`${i}年级`" :value="i" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级序号">
          <el-input v-model="form.classNo" disabled placeholder="选择年级后自动生成" />
        </el-form-item>
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="选择年级后自动生成" />
        </el-form-item>
        <el-form-item label="班主任">
          <el-select v-model="form.teacherId" placeholder="请选择班主任" clearable style="width: 100%">
            <el-option v-for="item in teacherList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 学生列表对话框 -->
    <el-dialog v-model="studentDialogVisible" :title="`${currentClass?.className} - 学生列表`" width="700px">
      <el-table :data="studentList" stripe max-height="400">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : '女' }}</template>
        </el-table-column>
        <el-table-column prop="parentName" label="家长姓名" width="100" />
        <el-table-column prop="parentPhone" label="家长电话" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getClassList, createClass, updateClass, deleteClass } from '@/api/class'
import { getAllTeachers } from '@/api/teacher'
import { getStudentsByClass } from '@/api/student'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const teacherList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const studentDialogVisible = ref(false)
const studentList = ref([])
const currentClass = ref(null)

const searchForm = ref({
  grade: null,
  className: ''
})

const pagination = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = ref({})

const rules = {
  grade: [{ required: true, message: '请选择年级', trigger: 'change' }],
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getClassList({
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

const fetchTeachers = async () => {
  const res = await getAllTeachers()
  teacherList.value = res.data
}

const resetSearch = () => {
  searchForm.value = { grade: null, className: '' }
  pagination.value.pageNum = 1
  fetchList()
}

// 根据年级计算下一个班级序号
const getNextClassNo = (grade) => {
  const classesInGrade = tableData.value.filter(c => c.grade === grade)
  return classesInGrade.length + 1
}

// 年级变化时自动生成班级序号和名称
const handleGradeChange = (grade) => {
  if (grade && !form.value.id) {
    const nextNo = getNextClassNo(grade)
    form.value.classNo = nextNo
    const gradeNames = ['一', '二', '三', '四', '五', '六']
    const classNames = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']
    form.value.className = `${gradeNames[grade - 1]}年级${classNames[nextNo - 1]}班`
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增班级'
  form.value = {}
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑班级'
  form.value = { ...row }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除班级"${row.className}"吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteClass(row.id)
    ElMessage.success('删除成功')
    fetchList()
  })
}

const handleViewStudents = async (row) => {
  currentClass.value = row
  const res = await getStudentsByClass(row.id)
  studentList.value = res.data
  studentDialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.value.id) {
      await updateClass(form.value.id, form.value)
    } else {
      await createClass(form.value)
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
  fetchTeachers()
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
