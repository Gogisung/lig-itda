<template>
  <q-layout view="lHh Lpr lFf">
    <q-page-container>
      <q-page class="flex flex-center login-bg q-pa-md">
        <q-card class="login-card shadow-10 rounded-borders overflow-hidden">
          <!-- Top Banner / Header -->
          <div class="bg-indigo-10 text-white q-pa-lg text-center relative-position">
            <div class="q-mb-xs flex flex-center">
              <q-avatar size="56px" color="indigo-9" class="q-mr-xs shadow-3">
                <img :src="itdaSvg" style="width: 44px; height: 44px" alt="ITDA Logo" />
              </q-avatar>
            </div>
            <div class="text-h5 text-weight-bolder">LIG아큐버 잇다(ITDA) 공유 시스템</div>
            <div class="text-subtitle2 text-indigo-2 q-mt-xs font-normal">
              사내 물품 공유 & 대여 플랫폼
            </div>
          </div>

          <!-- Login Form Body -->
          <q-card-section class="q-pa-lg">
            <q-form @submit.prevent="handleLogin" class="q-gutter-y-md">
              <q-input
                v-model="email"
                type="email"
                label="사내 이메일 주소 (@ligaccuver.com)"
                placeholder="example@ligaccuver.com"
                outlined
                dense
                required
                autocomplete="email"
                :rules="[val => !val || val.toLowerCase().endsWith('@ligaccuver.com') || '사내 이메일(@ligaccuver.com)만 사용 가능합니다.']"
              >
                <template v-slot:prepend>
                  <q-icon name="email" color="indigo-7" />
                </template>
              </q-input>

              <q-input
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                label="비밀번호"
                outlined
                dense
                required
                autocomplete="current-password"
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

              <!-- Error Alert Banner -->
              <q-banner v-if="errorMessage" class="bg-red-1 text-negative rounded-borders" dense>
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
                로그인
              </q-btn>
            </q-form>

            <q-separator class="q-my-lg" />

            <!-- Signup Link -->
            <div class="row justify-center items-center">
              <span class="text-caption text-grey-7">아직 계정이 없으신가요?</span>
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                label="회원가입"
                class="text-weight-bold q-ml-xs"
                to="/register"
              />
            </div>
          </q-card-section>
        </q-card>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Notify } from 'quasar'
import { useAuthStore } from 'src/stores/auth'
import itdaSvg from 'src/assets/itda.svg'

const router = useRouter()
const authStore = useAuthStore()

const email = ref('')
const password = ref('')
const showPassword = ref(false)
const loading = ref(false)
const errorMessage = ref('')

async function handleLogin() {
  if (!email.value || !password.value) {
    errorMessage.value = '이메일과 비밀번호를 모두 입력해 주세요.'
    return
  }

  if (!email.value.trim().toLowerCase().endsWith('@ligaccuver.com')) {
    errorMessage.value = '사내 이메일(@ligaccuver.com) 계정만 사용할 수 있습니다.'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    const user = await authStore.login(email.value, password.value)
    Notify.create({
      type: 'positive',
      message: `'${user.name}'님 환영합니다! (${user.role === 'ADMIN' ? '관리자' : '일반 사용자'})`,
      icon: 'check_circle',
      position: 'top',
    })
    router.push('/sharing')
  } catch (err) {
    errorMessage.value = err.message || '로그인에 실패했습니다. 이메일과 비밀번호를 확인해 주세요.'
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
  max-width: 420px;
  background: #ffffff;
  border-radius: 16px;
}
</style>
