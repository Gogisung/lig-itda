import { ref, computed } from 'vue'
import { sharingApi } from 'src/api/sharingApi'

const user = ref(JSON.parse(localStorage.getItem('itda_user') || 'null'))
const token = ref(localStorage.getItem('itda_token') || null)

export function useAuthStore() {
  const isLoggedIn = computed(() => !!user.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const currentUser = computed(() => user.value)

  async function login(email, password) {
    const data = await sharingApi.login(email, password)
    const userData = {
      id: data.id,
      email: data.email,
      name: data.name,
      department: data.department,
      phone: data.phone,
      role: data.role,
    }
    user.value = userData
    token.value = data.token
    localStorage.setItem('itda_user', JSON.stringify(userData))
    localStorage.setItem('itda_token', data.token)
    return userData
  }

  function logout() {
    user.value = null
    token.value = null
    localStorage.removeItem('itda_user')
    localStorage.removeItem('itda_token')
  }

  return {
    user,
    token,
    isLoggedIn,
    isAdmin,
    currentUser,
    login,
    logout,
  }
}
