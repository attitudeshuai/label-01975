import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const studentInfo = ref(null)

  const doLogin = async (username, password) => {
    const res = await request.post('/auth/login', { username, password })
    token.value = res.data.token
    userInfo.value = res.data.user
    localStorage.setItem('token', res.data.token)
    return res
  }

  const fetchUserInfo = async () => {
    const res = await request.get('/auth/info')
    userInfo.value = res.data
    return res
  }

  const fetchStudentInfo = async () => {
    const res = await request.get('/student/my-info')
    studentInfo.value = res.data
    return res
  }

  const doLogout = () => {
    token.value = ''
    userInfo.value = null
    studentInfo.value = null
    localStorage.removeItem('token')
    router.push('/login')
  }

  return {
    token,
    userInfo,
    studentInfo,
    doLogin,
    fetchUserInfo,
    fetchStudentInfo,
    doLogout
  }
})
