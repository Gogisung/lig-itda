const API_BASE_URL = 'http://localhost:8080/api/v1'

function getEffectiveUserId(userId) {
  if (userId && userId !== 1) return userId
  const savedUser = localStorage.getItem('itda_user')
  if (savedUser) {
    try {
      const parsed = JSON.parse(savedUser)
      if (parsed?.id) return parsed.id
    } catch {
      // fallback
    }
  }
  return userId || 1
}

async function request(endpoint, options = {}, userId) {
  const effectiveUserId = getEffectiveUserId(userId)
  const url = `${API_BASE_URL}${endpoint}`
  const headers = {
    'Content-Type': 'application/json',
    'X-User-Id': String(effectiveUserId),
    ...(options.headers || {}),
  }

  const response = await fetch(url, { ...options, headers })
  if (!response.ok) {
    let errorMessage = `API Request failed with status ${response.status}`
    try {
      const errorJson = await response.json()
      if (errorJson.message) errorMessage = errorJson.message
    } catch {
      const errorText = await response.text()
      if (errorText) errorMessage = errorText
    }
    throw new Error(errorMessage)
  }
  if (response.status === 204) return null
  return response.json()
}

export const sharingApi = {
  // --- 인증 API ---
  signup: (registerData) =>
    request('/auth/signup', { method: 'POST', body: JSON.stringify(registerData) }),

  login: (email, password) =>
    request('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),

  getAuthMe: () => request('/auth/me'),

  // --- 물품 API ---
  getShareItems: (params = {}) => {
    const query = new URLSearchParams()
    if (params.category) query.append('category', params.category)
    if (params.status) query.append('status', params.status)
    if (params.keyword) query.append('keyword', params.keyword)
    const queryString = query.toString() ? `?${query.toString()}` : ''
    return request(`/share-items${queryString}`)
  },

  getShareItemDetail: (id) => request(`/share-items/${id}`),

  getMyShareItems: (userId) => request('/share-items/my', {}, userId),

  createShareItem: (itemData, userId) =>
    request('/share-items', { method: 'POST', body: JSON.stringify(itemData) }, userId),

  updateShareItem: (id, itemData, userId) =>
    request(`/share-items/${id}`, { method: 'PUT', body: JSON.stringify(itemData) }, userId),

  deleteShareItem: (id, userId) => request(`/share-items/${id}`, { method: 'DELETE' }, userId),

  // --- 대여 신청 API ---
  createRentalRequest: (data, userId) =>
    request('/rentals', { method: 'POST', body: JSON.stringify(data) }, userId),

  getMyRequests: (userId) => request('/rentals/my-requests', {}, userId),

  getMyReceivedRequests: (userId) => request('/rentals/my-items', {}, userId),

  getRentalDetail: (id) => request(`/rentals/${id}`),

  approveRentalRequest: (id, userId) =>
    request(`/rentals/${id}/approve`, { method: 'POST' }, userId),

  rejectRentalRequest: (id, rejectReason, userId) =>
    request(
      `/rentals/${id}/reject`,
      { method: 'POST', body: JSON.stringify({ rejectReason }) },
      userId,
    ),

  confirmHandover: (id, userId) =>
    request(`/rentals/${id}/confirm-handover`, { method: 'POST' }, userId),

  requestReturn: (id, userId) =>
    request(`/rentals/${id}/request-return`, { method: 'POST' }, userId),

  confirmReturn: (id, userId) =>
    request(`/rentals/${id}/confirm-return`, { method: 'POST' }, userId),

  cancelRentalRequest: (id, userId) =>
    request(`/rentals/${id}/cancel`, { method: 'POST' }, userId),

  // --- 사용자 API ---
  getMembers: () => request('/members'),
  getCurrentMember: (userId) => request('/members/me', {}, userId),
}
