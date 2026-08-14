import { ref, computed } from 'vue'
import { sharingApi } from 'src/api/sharingApi'

const UUID_REGEX = /^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/

function getSavedUser() {
  const raw = localStorage.getItem('itda_user')
  if (!raw) return null
  try {
    const parsed = JSON.parse(raw)
    if (parsed?.id && UUID_REGEX.test(String(parsed.id))) {
      return parsed
    } else {
      localStorage.removeItem('itda_user')
      localStorage.removeItem('itda_token')
      return null
    }
  } catch {
    localStorage.removeItem('itda_user')
    localStorage.removeItem('itda_token')
    return null
  }
}

const user = ref(getSavedUser())
const token = ref(user.value ? localStorage.getItem('itda_token') : null)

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
