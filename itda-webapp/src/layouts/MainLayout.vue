<template>
  <q-layout view="lHh Lpr lFf">
    <!-- Header -->
    <q-header elevated class="bg-indigo-10 text-white">
      <q-toolbar>
        <q-btn flat dense round icon="menu" aria-label="Menu" @click="toggleLeftDrawer" />

        <q-toolbar-title
          class="flex items-center text-weight-bolder cursor-pointer"
          @click="$router.push('/sharing')"
        >
          <img :src="itdaSvg" style="width: 28px; height: 28px" class="q-mr-sm" alt="ITDA Logo" />
          LIG아큐버 잇다(ITDA) 공유 시스템
          <span class="text-caption text-indigo-2 q-ml-sm font-normal hide-mobile">
            사내 물품 공유 & 대여
          </span>
        </q-toolbar-title>

        <q-space />

        <!-- Logged-in User Profile Dropdown -->
        <q-btn-dropdown
          v-if="currentUser"
          flat
          dense
          no-caps
          color="white"
          class="q-px-sm bg-indigo-9 rounded-borders text-weight-bold"
        >
          <template v-slot:label>
            <div class="row items-center no-wrap">
              <q-avatar
                size="26px"
                :color="isAdmin ? 'yellow-6' : 'indigo-2'"
                :text-color="isAdmin ? 'indigo-10' : 'indigo-10'"
                class="q-mr-xs text-weight-bolder"
              >
                {{ currentUser.name ? currentUser.name.charAt(0) : 'U' }}
              </q-avatar>
              <span>{{ currentUser.name }} ({{ currentUser.department }})</span>
              <q-badge
                :color="isAdmin ? 'deep-orange-8' : 'indigo-5'"
                class="q-ml-xs text-bold"
                dense
              >
                {{ isAdmin ? 'ADMIN' : 'USER' }}
              </q-badge>
            </div>
          </template>

          <q-list class="q-py-xs" style="min-width: 180px">
            <q-item-label header class="text-weight-bold">내 로그인 정보</q-item-label>
            <q-item clickable v-close-popup class="q-py-sm">
              <q-item-section avatar>
                <q-icon name="account_circle" color="primary" />
              </q-item-section>
              <q-item-section>
                <q-item-label class="text-weight-bold">{{ currentUser.name }}</q-item-label>
                <q-item-label caption>{{ currentUser.email }}</q-item-label>
                <q-item-label caption class="text-indigo-8 text-bold">
                  권한: {{ isAdmin ? '관리자 (ADMIN)' : '일반 사용자 (USER)' }}
                </q-item-label>
              </q-item-section>
            </q-item>

            <q-separator class="q-my-xs" />

            <q-item clickable v-close-popup @click="handleLogout" class="text-negative">
              <q-item-section avatar>
                <q-icon name="logout" color="negative" />
              </q-item-section>
              <q-item-section class="text-weight-bold">로그아웃</q-item-section>
            </q-item>
          </q-list>
        </q-btn-dropdown>
      </q-toolbar>
    </q-header>

    <!-- Navigation Drawer -->
    <q-drawer v-model="leftDrawerOpen" show-if-above bordered class="bg-grey-1">
      <q-list class="q-pt-sm">
        <q-item-label header class="text-weight-bold text-indigo-9"> 사내 공유 메뉴 </q-item-label>

        <q-item
          clickable
          v-ripple
          to="/sharing"
          active-class="bg-blue-1 text-primary text-weight-bold"
        >
          <q-item-section avatar>
            <q-icon name="inventory_2" color="primary" />
          </q-item-section>
          <q-item-section>
            <q-item-label>공유 물품 게시판</q-item-label>
            <q-item-label caption>사내 공유 물품 검색 & 대여</q-item-label>
          </q-item-section>
        </q-item>

        <q-item
          clickable
          v-ripple
          to="/sharing/new"
          active-class="bg-blue-1 text-primary text-weight-bold"
        >
          <q-item-section avatar>
            <q-icon name="add_circle" color="positive" />
          </q-item-section>
          <q-item-section>
            <q-item-label>신규 물품 등록</q-item-label>
            <q-item-label caption>내 물품 사내에 등록하기</q-item-label>
          </q-item-section>
        </q-item>

        <q-item
          clickable
          v-ripple
          to="/sharing/my"
          active-class="bg-blue-1 text-primary text-weight-bold"
        >
          <q-item-section avatar>
            <q-icon name="dashboard" color="secondary" />
          </q-item-section>
          <q-item-section>
            <q-item-label>마이 공유 대시보드</q-item-label>
            <q-item-label caption>대여 현황 & 6단계 프로세스 관리</q-item-label>
          </q-item-section>
        </q-item>
      </q-list>
    </q-drawer>

    <!-- Page Container -->
    <q-page-container>
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup>
import { ref, computed, provide } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'
import { useAuthStore } from 'src/stores/auth'
import itdaSvg from 'src/assets/itda.svg'

const $q = useQuasar()
const router = useRouter()
const authStore = useAuthStore()

const leftDrawerOpen = ref(false)

const fallbackUser = {
  id: 1,
  name: '홍길동',
  department: '수행1팀',
  email: 'hong@ligaccuver.com',
  role: 'ADMIN',
}

const currentUser = computed(() => authStore.user.value || fallbackUser)
const isAdmin = computed(() => authStore.isAdmin.value)

provide('currentUser', currentUser)

function toggleLeftDrawer() {
  leftDrawerOpen.value = !leftDrawerOpen.value
}

function handleLogout() {
  authStore.logout()
  $q.notify({
    type: 'info',
    message: '로그아웃 되었습니다.',
    icon: 'info',
  })
  router.push('/login')
}
</script>

<style scoped>
@media (max-width: 599px) {
  .hide-mobile {
    display: none;
  }
}
</style>
