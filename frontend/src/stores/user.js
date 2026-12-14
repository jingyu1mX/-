import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(localStorage.getItem('role') || '')
  const userId = ref(localStorage.getItem('userId') || '')
  const username = ref(localStorage.getItem('username') || '')
  const name = ref(localStorage.getItem('name') || '')

  function setLoginInfo(info) {
    token.value = info.token
    role.value = info.role
    userId.value = info.userId
    username.value = info.username
    name.value = info.name
    localStorage.setItem('token', info.token)
    localStorage.setItem('role', info.role)
    localStorage.setItem('userId', info.userId)
    localStorage.setItem('username', info.username)
    localStorage.setItem('name', info.name)
  }

  function logout() {
    token.value = ''
    role.value = ''
    userId.value = ''
    username.value = ''
    name.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('name')
  }

  return { token, role, userId, username, name, setLoginInfo, logout }
})
