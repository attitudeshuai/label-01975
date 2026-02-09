<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>课表管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增课程安排
          </el-button>
        </div>
      </template>

      <!-- 班级选择 -->
      <div class="search-form">
        <el-form inline>
          <el-form-item label="选择班级">
            <el-select v-model="selectedClassId" placeholder="请选择班级" @change="fetchSchedule">
              <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="学期">
            <el-input v-model="selectedSemester" placeholder="如：2025-2026-1" style="width: 150px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchSchedule">查询</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 课表展示 -->
      <div class="schedule-table" v-if="selectedClassId">
        <table class="timetable">
          <thead>
            <tr>
              <th width="80">节次</th>
              <th v-for="day in weekDays" :key="day.value">{{ day.label }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="section in 8" :key="section">
              <td class="section-cell">
                <div class="section-info">
                  <span class="section-no">第{{ section }}节</span>
                  <span class="section-time">{{ getSectionTime(section) }}</span>
                </div>
              </td>
              <td v-for="day in weekDays" :key="day.value" class="course-cell" @click="handleCellClick(day.value, section)">
                <div v-if="getScheduleItem(day.value, section)" class="course-item">
                  <div class="course-name">{{ getScheduleItem(day.value, section).courseName }}</div>
                  <div class="teacher-name">{{ getScheduleItem(day.value, section).teacherName }}</div>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <el-empty v-else description="请选择班级查看课表" />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班级">
          <el-select v-model="form.classId" disabled style="width: 100%">
            <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="星期">
          <el-select v-model="form.weekDay" disabled style="width: 100%">
            <el-option v-for="day in weekDays" :key="day.value" :label="day.label" :value="day.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="节次">
          <el-input-number v-model="form.section" disabled style="width: 100%" />
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option v-for="item in courseList" :key="item.id" :label="item.courseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择教师" style="width: 100%">
            <el-option v-for="item in teacherList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-input v-model="form.semester" placeholder="如：2025-2026-1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button v-if="form.id" type="danger" @click="handleDeleteSchedule">删除</el-button>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getScheduleByClass, createSchedule, updateSchedule, deleteSchedule } from '@/api/schedule'
import { getAllClasses } from '@/api/class'
import { getAllCourses } from '@/api/course'
import { getAllTeachers } from '@/api/teacher'
import { ElMessage, ElMessageBox } from 'element-plus'

const submitLoading = ref(false)
const classList = ref([])
const courseList = ref([])
const teacherList = ref([])
const scheduleList = ref([])
const selectedClassId = ref(null)
const selectedSemester = ref('2025-2026-1')
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const weekDays = [
  { value: 1, label: '星期一' },
  { value: 2, label: '星期二' },
  { value: 3, label: '星期三' },
  { value: 4, label: '星期四' },
  { value: 5, label: '星期五' }
]

const form = ref({})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  semester: [{ required: true, message: '请输入学期', trigger: 'blur' }]
}

const getSectionTime = (section) => {
  const times = ['08:00-08:40', '08:50-09:30', '09:50-10:30', '10:40-11:20', 
                 '14:00-14:40', '14:50-15:30', '15:50-16:30', '16:40-17:20']
  return times[section - 1] || ''
}

const getScheduleItem = (weekDay, section) => {
  return scheduleList.value.find(item => item.weekDay === weekDay && item.section === section)
}

const fetchSchedule = async () => {
  if (!selectedClassId.value) return
  const res = await getScheduleByClass(selectedClassId.value, selectedSemester.value)
  scheduleList.value = res.data
}

const fetchClasses = async () => {
  const res = await getAllClasses()
  classList.value = res.data
}

const fetchCourses = async () => {
  const res = await getAllCourses()
  courseList.value = res.data
}

const fetchTeachers = async () => {
  const res = await getAllTeachers()
  teacherList.value = res.data
}

const handleAdd = () => {
  if (!selectedClassId.value) {
    ElMessage.warning('请先选择班级')
    return
  }
  dialogTitle.value = '新增课程安排'
  form.value = {
    classId: selectedClassId.value,
    weekDay: 1,
    section: 1,
    semester: selectedSemester.value
  }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleCellClick = (weekDay, section) => {
  if (!selectedClassId.value) return
  
  const existing = getScheduleItem(weekDay, section)
  if (existing) {
    dialogTitle.value = '编辑课程安排'
    form.value = { ...existing }
  } else {
    dialogTitle.value = '新增课程安排'
    form.value = {
      classId: selectedClassId.value,
      weekDay,
      section,
      semester: selectedSemester.value
    }
  }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleDeleteSchedule = () => {
  ElMessageBox.confirm('确定要删除该课程安排吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteSchedule(form.value.id)
    ElMessage.success('删除成功')
    dialogVisible.value = false
    fetchSchedule()
  })
}

const submitForm = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.value.id) {
      await updateSchedule(form.value.id, form.value)
    } else {
      await createSchedule(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchSchedule()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchClasses()
  fetchCourses()
  fetchTeachers()
})
</script>

<style lang="scss" scoped>
.page-container {
  padding: 20px;
}

.timetable {
  width: 100%;
  border-collapse: collapse;
  
  th, td {
    border: 1px solid #ebeef5;
    padding: 12px;
    text-align: center;
  }
  
  th {
    background: #f5f7fa;
    font-weight: 500;
    color: #303133;
  }
  
  .section-cell {
    background: #fafafa;
    
    .section-info {
      display: flex;
      flex-direction: column;
      
      .section-no {
        font-weight: 500;
      }
      
      .section-time {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .course-cell {
    height: 80px;
    cursor: pointer;
    transition: background 0.3s;
    
    &:hover {
      background: #ecf5ff;
    }
    
    .course-item {
      .course-name {
        font-weight: 500;
        color: #409eff;
        margin-bottom: 4px;
      }
      
      .teacher-name {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}
</style>
