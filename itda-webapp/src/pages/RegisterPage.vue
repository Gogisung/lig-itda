<template>
  <q-layout view="lHh Lpr lFf">
    <q-page-container>
      <q-page class="flex flex-center login-bg q-pa-md">
        <q-card class="login-card shadow-10 rounded-borders overflow-hidden">
          <!-- Top Banner / Header -->
          <div class="bg-indigo-10 text-white q-pa-lg text-center relative-position">
            <div class="q-mb-xs flex flex-center">
              <q-avatar size="56px" color="indigo-9" class="q-mr-xs shadow-3">
                <q-icon name="person_add" size="32px" color="yellow-5" />
              </q-avatar>
            </div>
            <div class="text-h5 text-weight-bolder">회원가입</div>
            <div class="text-subtitle2 text-indigo-2 q-mt-xs font-normal">
              ITDA 사내 물품 공유 & 대여 계정 생성
            </div>
          </div>

          <!-- Registration Form Body -->
          <q-card-section class="q-pa-lg">
            <q-form @submit.prevent="handleRegister" class="q-gutter-y-sm">
              <!-- 이메일 (필수) -->
              <q-input
                v-model="form.email"
                type="email"
                label="사내 이메일 주소 (@ligaccuver.com) *"
                placeholder="example@ligaccuver.com"
                outlined
                dense
                required
                autocomplete="email"
                :rules="[val => !val || val.toLowerCase().endsWith('@ligaccuver.com') || '사내 이메일(@ligaccuver.com)만 등록 가능합니다.']"
              >
                <template v-slot:prepend>
                  <q-icon name="email" color="indigo-7" />
                </template>
              </q-input>

              <!-- 비밀번호 (필수) -->
              <q-input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                label="비밀번호 *"
                placeholder="비밀번호 입력"
                outlined
                dense
                required
                autocomplete="new-password"
              >
                <template v-slot:prepend>
                  <q-icon name="lock" color="indigo-7" />
                </template>
                <template v-slot:append>
                  <q-icon
                    :name="showPassword ? 'visibility_off' : 'visibility'"
                    class="cursor-pointer"
                    @click="showPassword = !showPassword"
                  />
                </template>
              </q-input>

              <!-- 비밀번호 확인 (필수) -->
              <q-input
                v-model="form.passwordConfirm"
                :type="showPassword ? 'text' : 'password'"
                label="비밀번호 확인 *"
                placeholder="비밀번호 다시 입력"
                outlined
                dense
                required
                autocomplete="new-password"
                :error="passwordMismatch"
                error-message="비밀번호가 일치하지 않습니다."
              >
                <template v-slot:prepend>
                  <q-icon name="lock_clock" color="indigo-7" />
                </template>
              </q-input>

              <!-- 성명 (필수) -->
              <q-input
                v-model="form.name"
                label="이름 (성명) *"
                placeholder="홍길동"
                outlined
                dense
                required
                autocomplete="name"
              >
                <template v-slot:prepend>
                  <q-icon name="badge" color="indigo-7" />
                </template>
              </q-input>

              <!-- 부서명 (필수) -->
              <q-input
                v-model="form.department"
                label="부서명 *"
                placeholder="예: 플랫폼개발팀"
                outlined
                dense
                required
              >
                <template v-slot:prepend>
                  <q-icon name="business" color="indigo-7" />
                </template>
              </q-input>

              <!-- 연락처 (필수) -->
              <q-input
                v-model="form.phone"
                label="연락처 *"
                placeholder="예: 010-1234-5678"
                outlined
                dense
                required
                :rules="[val => !val || /^01[016789]-\d{3,4}-\d{4}$/.test(val.trim()) || '연락처 형식(예: 010-1234-5678)이 올바르지 않습니다.']"
              >
                <template v-slot:prepend>
                  <q-icon name="phone" color="indigo-7" />
                </template>
              </q-input>

              <!-- Error Alert Banner -->
              <q-banner v-if="errorMessage" class="bg-red-1 text-negative rounded-borders q-mt-sm" dense>
                <template v-slot:avatar>
                  <q-icon name="error" color="negative" />
                </template>
                {{ errorMessage }}
              </q-banner>

              <q-btn
                type="submit"
                color="indigo-10"
                size="lg"
                class="full-width text-weight-bold shadow-2 q-mt-md"
                no-caps
                :loading="loading"
              >
                회원가입 완료
              </q-btn>

              <div class="row justify-center items-center q-mt-md">
                <span class="text-caption text-grey-7">이미 계정이 있으신가요?</span>
                <q-btn
                  flat
                  dense
                  no-caps
                  color="primary"
                  label="로그인하기"
                  class="text-weight-bold q-ml-xs"
                  to="/login"
                />
              </div>
            </q-form>
          </q-card-section>
        </q-card>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Notify } from 'quasar'
import { sharingApi } from 'src/api/sharingApi'

const router = useRouter()

const form = ref({
  email: '',
  password: '',
  passwordConfirm: '',
  name: '',
  department: '',
  phone: '',
})

const showPassword = ref(false)
const loading = ref(false)
const errorMessage = ref('')

const passwordMismatch = computed(() => {
  return (
    form.value.passwordConfirm.length > 0 &&
    form.value.password !== form.value.passwordConfirm
  )
})

async function handleRegister() {
  if (
    !form.value.email ||
    !form.value.password ||
    !form.value.name ||
    !form.value.department ||
    !form.value.phone
  ) {
    errorMessage.value = '필수 항목(* 필수 표시)을 모두 입력해 주세요.'
    return
  }

  if (!form.value.email.trim().toLowerCase().endsWith('@ligaccuver.com')) {
    errorMessage.value = '사내 이메일(@ligaccuver.com) 계정만 회원가입할 수 있습니다.'
    return
  }

  const phoneRegex = /^01[016789]-\d{3,4}-\d{4}$/
  if (!phoneRegex.test(form.value.phone.trim())) {
    errorMessage.value = '연락처 형식이 올바르지 않습니다. (예: 010-1234-5678)'
    return
  }

  if (passwordMismatch.value) {
    errorMessage.value = '비밀번호와 비밀번호 확인이 일치하지 않습니다.'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    await sharingApi.signup({
      email: form.value.email.trim(),
      password: form.value.password,
      name: form.value.name.trim(),
      department: form.value.department.trim(),
      phone: form.value.phone.trim(),
    })

    Notify.create({
      type: 'positive',
      message: '회원가입이 완료되었습니다! 로그인해 주세요.',
      icon: 'check_circle',
      position: 'top',
    })

    router.push('/login')
  } catch (err) {
    errorMessage.value = err.message || '회원가입 처리 중 오류가 발생했습니다.'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-bg {
  min-height: 100vh;
  background: linear-gradient(135deg, #1e1b4b 0%, #312e81 50%, #4338ca 100%);
}

.login-card {
  width: 100%;
  max-width: 440px;
  background: #ffffff;
  border-radius: 16px;
}
</style>
