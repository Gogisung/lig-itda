<template>
  <q-page class="q-pa-md max-width-wrapper">
    <!-- Back Button & Breadcrumb -->
    <div class="q-mb-md">
      <q-btn flat icon="arrow_back" label="목록으로 돌아가기" color="primary" to="/sharing" />
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="row justify-center q-my-xl">
      <q-spinner-dots color="primary" size="50px" />
    </div>

    <!-- Content -->
    <div v-else-if="item" class="row q-col-gutter-lg">
      <!-- Left Column: Image Card -->
      <div class="col-12 col-md-6">
        <q-card flat bordered class="rounded-borders overflow-hidden shadow-2">
          <q-img :src="item.imageUrls || defaultImage" height="420px" fit="cover">
            <template v-slot:error>
              <div class="absolute-full flex flex-center bg-grey-3 text-grey-7">
                <q-icon name="inventory_2" size="64px" />
              </div>
            </template>
          </q-img>
        </q-card>
      </div>

      <!-- Right Column: Info & Actions -->
      <div class="col-12 col-md-6">
        <q-card flat bordered class="rounded-borders q-pa-md shadow-1">
          <!-- Category & Status -->
          <div class="row items-center justify-between q-mb-sm">
            <q-chip color="primary" text-color="white" class="text-weight-bold">
              {{ item.categoryName || item.category }}
            </q-chip>
            <q-badge
              :color="item.status === 'AVAILABLE' ? 'positive' : 'warning'"
              class="q-pa-xs text-weight-bold"
              style="font-size: 0.9rem"
            >
              {{ item.statusName || item.status }}
            </q-badge>
          </div>

          <!-- Title -->
          <div class="text-h4 text-weight-bolder text-grey-9 q-mb-md">
            {{ item.title }}
          </div>

          <!-- Key Meta Chips -->
          <div class="row q-gutter-xs q-mb-lg">
            <q-chip outline color="secondary" icon="sell">
              상태: {{ item.itemConditionName || item.itemCondition }}
            </q-chip>
            <q-chip outline color="indigo" icon="schedule">
              최대 대여: {{ item.maxRentalDays }}일
            </q-chip>
            <q-chip outline color="negative" icon="location_on">
              수령/반납 장소: {{ item.location }}
            </q-chip>
          </div>

          <q-separator class="q-my-md" />

          <!-- Item Description -->
          <div class="q-mb-lg">
            <div class="text-subtitle1 text-weight-bold text-grey-8 q-mb-xs">
              상세 설명 & 대여 조건
            </div>
            <div
              class="text-body1 text-grey-9 whitespace-pre-line bg-grey-1 q-pa-md rounded-borders"
            >
              {{ item.description || '상세 설명이 등록되지 않았습니다.' }}
            </div>
          </div>

          <!-- Owner Information Card (Direct Contact Principle) -->
          <q-card flat class="bg-blue-1 text-blue-10 q-pa-md rounded-borders q-mb-lg">
            <div class="text-subtitle2 text-weight-bold flex items-center q-mb-xs">
              <q-icon name="person" size="20px" class="q-mr-xs" />
              물품 제공자 정보 (직 직접 협의 대상)
            </div>
            <div class="row items-center justify-between q-mt-sm">
              <div>
                <div class="text-body1 text-weight-bold">
                  {{ item.owner ? item.owner.name : '홍길동' }}
                  <span class="text-caption text-grey-8"
                    >({{ item.owner ? item.owner.department : '소속' }})</span
                  >
                </div>
                <div class="text-caption text-grey-8 flex items-center q-mt-xs">
                  <q-icon name="email" size="14px" class="q-mr-xs" />
                  {{ item.owner ? item.owner.email : 'hong@ligaccuver.com' }}
                  <q-icon name="phone" size="14px" class="q-ml-sm q-mr-xs" />
                  {{ item.owner ? item.owner.phone : '010-1234-5678' }}
                </div>
              </div>
            </div>
          </q-card>

          <!-- Action Buttons -->
          <div class="row q-gutter-sm">
            <q-btn
              v-if="isOwner"
              label="물품 정보 수정"
              icon="edit"
              color="secondary"
              unelevated
              class="col"
              :to="`/sharing/${item.id}/edit`"
            />
            <q-btn
              v-if="!isOwner"
              label="대여 신청하기"
              icon="handshake"
              color="primary"
              unelevated
              size="lg"
              class="col text-weight-bold"
              :disable="item.status !== 'AVAILABLE'"
              @click="showRequestModal = true"
            />
            <q-btn
              v-if="isOwner || isAdmin"
              label="삭제"
              icon="delete"
              color="negative"
              flat
              @click="onDelete"
            />
          </div>
        </q-card>
      </div>
    </div>

    <!-- Rental Request Modal -->
    <RentalRequestModal
      v-if="item"
      v-model="showRequestModal"
      :item="item"
      :submitting="submitting"
      @submit="onRequestSubmit"
    />
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { sharingApi } from 'src/api/sharingApi'
import { useAuthStore } from 'src/stores/auth'
import RentalRequestModal from 'src/components/sharing/RentalRequestModal.vue'
import { useQuasar } from 'quasar'

const route = useRoute()
const router = useRouter()
const $q = useQuasar()
const authStore = useAuthStore()

const item = ref(null)
const loading = ref(true)
const submitting = ref(false)
const showRequestModal = ref(false)

const defaultImage =
  'https://images.unsplash.com/photo-1586769852044-692d6e3703f0?auto=format&fit=crop&w=600&q=80'

const isAdmin = computed(() => authStore.isAdmin.value)
const currentUserId = computed(() => authStore.user.value?.id)

const isOwner = computed(() => {
  return item.value && currentUserId.value && item.value.ownerId === currentUserId.value
})

async function loadDetail() {
  loading.value = true
  try {
    const itemId = route.params.id
    item.value = await sharingApi.getShareItemDetail(itemId)
  } catch (err) {
    console.error('Failed to load item detail:', err)
    $q.notify({ type: 'negative', message: err.message || '물품 정보를 불러오는데 실패했습니다.' })
  } finally {
    loading.value = false
  }
}

async function onRequestSubmit(payload) {
  submitting.value = true
  try {
    await sharingApi.createRentalRequest(payload, currentUserId.value)
    $q.notify({
      type: 'positive',
      message: '대여 신청이 완료되었습니다! 마이페이지에서 진행 상태를 확인하세요.',
      icon: 'check_circle',
    })
    showRequestModal.value = false
    router.push('/sharing/my')
  } catch (err) {
    console.error('Failed to submit rental request:', err)
    $q.notify({ type: 'negative', message: '대여 신청 중 오류가 발생했습니다.' })
  } finally {
    submitting.value = false
  }
}

async function onDelete() {
  $q.dialog({
    title: '물품 삭제 확인',
    message: '정말로 이 물품을 공유 목록에서 삭제(비활성화) 하시겠습니까?',
    cancel: true,
    persistent: true,
  }).onOk(async () => {
    try {
      await sharingApi.deleteShareItem(item.value.id, currentUserId.value)
      $q.notify({ type: 'positive', message: '물품이 삭제되었습니다.' })
      router.push('/sharing')
    } catch (err) {
      console.error('Failed to delete item:', err)
      $q.notify({ type: 'negative', message: '삭제 처리 중 오류가 발생했습니다.' })
    }
  })
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.max-width-wrapper {
  max-width: 1100px;
  margin: 0 auto;
}
.whitespace-pre-line {
  white-space: pre-line;
}
</style>
