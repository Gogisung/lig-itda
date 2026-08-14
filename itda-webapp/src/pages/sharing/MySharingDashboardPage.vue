<template>
  <q-page class="q-pa-md max-width-wrapper">
    <!-- Header Banner -->
    <div class="q-mb-lg row items-center justify-between">
      <div>
        <div class="text-h4 text-weight-bolder text-primary flex items-center">
          <q-icon name="dashboard" size="36px" class="q-mr-sm" />
          마이 공유·대여 대시보드
        </div>
        <div class="text-subtitle1 text-grey-7 q-mt-xs">
          내가 신청한 대여 내역과 내 물품에 들어온 대여 요청을 한눈에 관리할 수 있습니다.
        </div>
      </div>
      <q-btn color="primary" icon="add" label="새 물품 등록" unelevated to="/sharing/new" />
    </div>

    <!-- Tabs Navigation -->
    <q-card flat bordered class="rounded-borders">
      <q-tabs
        v-model="activeTab"
        dense
        class="text-grey-8 bg-grey-1"
        active-color="primary"
        active-bg-color="white"
        indicator-color="primary"
        align="left"
        narrow-indicator
      >
        <q-tab name="my-requests" label="내가 신청한 대여" icon="front_hand">
          <q-badge color="primary" floating v-if="myRequests.length">{{
            myRequests.length
          }}</q-badge>
        </q-tab>
        <q-tab name="my-items-requests" label="내 물품 요청 관리" icon="inbox">
          <q-badge color="deep-orange" floating v-if="pendingReceivedCount">{{
            pendingReceivedCount
          }}</q-badge>
        </q-tab>
        <q-tab name="my-registered-items" label="내가 등록한 물품" icon="inventory_2" />
      </q-tabs>

      <q-separator />

      <q-tab-panels v-model="activeTab" animated class="q-pa-md">
        <!-- Tab 1: 내가 신청한 대여 -->
        <q-tab-panel name="my-requests" class="q-pa-none">
          <div v-if="loadingRequests" class="row justify-center q-my-lg">
            <q-spinner-dots color="primary" size="40px" />
          </div>

          <div v-else-if="myRequests.length === 0" class="text-center q-pa-xl text-grey-6">
            <q-icon name="assignment_late" size="48px" />
            <div class="text-subtitle1 q-mt-md">아직 신청한 대여 내역이 없습니다.</div>
            <q-btn color="primary" flat label="공유 물품 둘러보기" to="/sharing" class="q-mt-sm" />
          </div>

          <div v-else class="q-gutter-y-md">
            <q-card
              v-for="req in myRequests"
              :key="req.id"
              flat
              bordered
              class="rounded-borders shadow-1"
            >
              <q-card-section class="q-pb-none">
                <div class="row items-center justify-between">
                  <div class="flex items-center">
                    <q-chip dense color="primary" text-color="white" class="text-weight-bold">
                      신청 번호 #{{ req.id }}
                    </q-chip>
                    <span class="text-caption text-grey-7 q-ml-sm"
                      >신청일: {{ formatDate(req.createdAt) }}</span
                    >
                  </div>
                  <q-badge color="indigo" class="text-weight-bold">
                    {{ req.statusName || req.status }}
                  </q-badge>
                </div>

                <!-- Item & Owner Info -->
                <div class="row items-center q-mt-sm bg-grey-2 q-pa-sm rounded-borders">
                  <q-avatar square size="56px" class="rounded-borders q-mr-md overflow-hidden">
                    <img :src="req.item ? req.item.imageUrls || defaultImage : defaultImage" />
                  </q-avatar>
                  <div class="col">
                    <div
                      class="text-subtitle1 text-weight-bold cursor-pointer hover-primary"
                      @click="$router.push(`/sharing/${req.itemId}`)"
                    >
                      {{ req.item ? req.item.title : '물품 정보' }}
                    </div>
                    <div class="text-caption text-grey-8">
                      제공자: {{ req.owner ? req.owner.name : '홍길동' }} ({{
                        req.owner ? req.owner.department : '소속'
                      }}) | 연락처: {{ req.owner ? req.owner.phone : '010-1234-5678' }}
                    </div>
                    <div class="text-caption text-primary text-weight-bold q-mt-xs">
                      대여 예정 기간: {{ req.startDate }} ~ {{ req.endDate }}
                    </div>
                  </div>
                </div>
              </q-card-section>

              <!-- Stepper -->
              <q-card-section>
                <RentalStatusStepper :status="req.status" :reject-reason="req.rejectReason" />
              </q-card-section>

              <!-- Actions -->
              <q-card-actions class="bg-grey-1 justify-end q-px-md">
                <!-- If APPROVED: Confirm Handover -->
                <q-btn
                  v-if="req.status === 'APPROVED'"
                  color="positive"
                  icon="check"
                  label="물품 인수 확인 (사용 시작)"
                  unelevated
                  @click="onConfirmHandover(req.id)"
                />

                <!-- If IN_USE: Request Return -->
                <q-btn
                  v-if="req.status === 'IN_USE'"
                  color="warning"
                  icon="assignment_return"
                  label="반납 신청 완료하기"
                  unelevated
                  @click="onRequestReturn(req.id)"
                />

                <!-- If PENDING or APPROVED: Cancel -->
                <q-btn
                  v-if="req.status === 'PENDING' || req.status === 'APPROVED'"
                  color="grey-7"
                  flat
                  label="신청 취소"
                  @click="onCancelRequest(req.id)"
                />
              </q-card-actions>
            </q-card>
          </div>
        </q-tab-panel>

        <!-- Tab 2: 내 물품 요청 관리 (Received for my items) -->
        <q-tab-panel name="my-items-requests" class="q-pa-none">
          <div v-if="loadingReceived" class="row justify-center q-my-lg">
            <q-spinner-dots color="primary" size="40px" />
          </div>

          <div v-else-if="receivedRequests.length === 0" class="text-center q-pa-xl text-grey-6">
            <q-icon name="move_to_inbox" size="48px" />
            <div class="text-subtitle1 q-mt-md">내 물품에 들어온 대여 신청이 없습니다.</div>
          </div>

          <div v-else class="q-gutter-y-md">
            <q-card
              v-for="req in receivedRequests"
              :key="req.id"
              flat
              bordered
              class="rounded-borders shadow-1"
            >
              <q-card-section class="q-pb-none">
                <div class="row items-center justify-between">
                  <div class="flex items-center">
                    <q-chip dense color="deep-orange" text-color="white" class="text-weight-bold">
                      대여 요청 #{{ req.id }}
                    </q-chip>
                    <span class="text-caption text-grey-7 q-ml-sm"
                      >신청일: {{ formatDate(req.createdAt) }}</span
                    >
                  </div>
                  <q-badge color="indigo" class="text-weight-bold">
                    {{ req.statusName || req.status }}
                  </q-badge>
                </div>

                <!-- Requester Info & Message -->
                <div class="row items-center q-mt-sm bg-blue-1 q-pa-md rounded-borders">
                  <q-avatar
                    color="primary"
                    text-color="white"
                    size="40px"
                    class="q-mr-md text-weight-bold"
                  >
                    {{ req.requester ? req.requester.name.charAt(0) : '이' }}
                  </q-avatar>
                  <div class="col">
                    <div class="text-body1 text-weight-bold">
                      신청자: {{ req.requester ? req.requester.name : '이용자' }} ({{
                        req.requester ? req.requester.department : '사내'
                      }})
                      <span class="text-caption text-grey-8 q-ml-sm"
                        >☎ {{ req.requester ? req.requester.phone : '' }}</span
                      >
                    </div>
                    <div class="text-caption text-indigo-9 text-weight-bold">
                      신청 물품: {{ req.item ? req.item.title : '물품' }} | 기간:
                      {{ req.startDate }} ~ {{ req.endDate }}
                    </div>
                    <div v-if="req.requestMessage" class="text-caption text-grey-9 q-mt-xs">
                      💬 "{{ req.requestMessage }}"
                    </div>
                  </div>
                </div>
              </q-card-section>

              <!-- Stepper -->
              <q-card-section>
                <RentalStatusStepper :status="req.status" :reject-reason="req.rejectReason" />
              </q-card-section>

              <!-- Provider Actions -->
              <q-card-actions class="bg-grey-1 justify-end q-px-md q-gutter-x-sm">
                <!-- PENDING Actions: Approve / Reject -->
                <template v-if="req.status === 'PENDING'">
                  <q-btn
                    color="positive"
                    icon="thumb_up"
                    label="대여 승인"
                    unelevated
                    @click="onApproveRequest(req.id)"
                  />
                  <q-btn
                    color="negative"
                    outline
                    icon="thumb_down"
                    label="거절 사유 입력 후 거절"
                    @click="onRejectRequest(req.id)"
                  />
                </template>

                <!-- RETURN_PENDING or IN_USE Action: Confirm Return -->
                <template v-if="req.status === 'RETURN_PENDING' || req.status === 'IN_USE'">
                  <q-btn
                    color="primary"
                    icon="task_alt"
                    label="반납 확인 완료 (물품 회수)"
                    unelevated
                    @click="onConfirmReturn(req.id)"
                  />
                </template>
              </q-card-actions>
            </q-card>
          </div>
        </q-tab-panel>

        <!-- Tab 3: 내가 등록한 물품 -->
        <q-tab-panel name="my-registered-items" class="q-pa-none">
          <div v-if="loadingMyItems" class="row justify-center q-my-lg">
            <q-spinner-dots color="primary" size="40px" />
          </div>

          <div v-else-if="myItems.length === 0" class="text-center q-pa-xl text-grey-6">
            <q-icon name="inventory" size="48px" />
            <div class="text-subtitle1 q-mt-md">내가 등록한 공유 물품이 없습니다.</div>
            <q-btn
              color="primary"
              icon="add"
              label="첫 물품 등록하기"
              unelevated
              to="/sharing/new"
              class="q-mt-sm"
            />
          </div>

          <div v-else class="row q-col-gutter-md">
            <div v-for="item in myItems" :key="item.id" class="col-12 col-sm-6 col-md-4">
              <q-card flat bordered class="rounded-borders shadow-1">
                <q-img :src="item.imageUrls || defaultImage" height="160px" fit="cover" />
                <q-card-section>
                  <div class="text-subtitle1 text-weight-bold line-clamp-1">{{ item.title }}</div>
                  <div class="text-caption text-grey-7">{{ item.location }}</div>
                </q-card-section>
                <q-card-actions justify="between" class="bg-grey-1">
                  <q-btn flat color="primary" label="상세보기" :to="`/sharing/${item.id}`" />
                  <q-btn flat color="secondary" label="수정" :to="`/sharing/${item.id}/edit`" />
                </q-card-actions>
              </q-card>
            </div>
          </div>
        </q-tab-panel>
      </q-tab-panels>
    </q-card>
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { sharingApi } from 'src/api/sharingApi'
import RentalStatusStepper from 'src/components/sharing/RentalStatusStepper.vue'
import { useQuasar } from 'quasar'

const $q = useQuasar()
const activeTab = ref('my-requests')
const currentUserId = ref(1)

const myRequests = ref([])
const receivedRequests = ref([])
const myItems = ref([])

const loadingRequests = ref(false)
const loadingReceived = ref(false)
const loadingMyItems = ref(false)

const defaultImage =
  'https://images.unsplash.com/photo-1586769852044-692d6e3703f0?auto=format&fit=crop&w=600&q=80'

const pendingReceivedCount = computed(() => {
  return receivedRequests.value.filter((r) => r.status === 'PENDING').length
})

async function loadMyRequests() {
  loadingRequests.value = true
  try {
    myRequests.value = await sharingApi.getMyRequests(currentUserId.value)
  } catch (err) {
    console.error('Failed to load my requests:', err)
  } finally {
    loadingRequests.value = false
  }
}

async function loadReceivedRequests() {
  loadingReceived.value = true
  try {
    receivedRequests.value = await sharingApi.getMyReceivedRequests(currentUserId.value)
  } catch (err) {
    console.error('Failed to load received requests:', err)
  } finally {
    loadingReceived.value = false
  }
}

async function loadMyItems() {
  loadingMyItems.value = true
  try {
    myItems.value = await sharingApi.getMyShareItems(currentUserId.value)
  } catch (err) {
    console.error('Failed to load my items:', err)
  } finally {
    loadingMyItems.value = false
  }
}

function formatDate(isoStr) {
  if (!isoStr) return ''
  return isoStr.split('T')[0]
}

// Workflow Actions
async function onConfirmHandover(requestId) {
  try {
    await sharingApi.confirmHandover(requestId, currentUserId.value)
    $q.notify({ type: 'positive', message: '인수 확인이 완료되어 대여(사용)가 시작되었습니다.' })
    loadMyRequests()
  } catch (err) {
    console.error('Failed to confirm handover:', err)
    $q.notify({ type: 'negative', message: '처리에 실패했습니다.' })
  }
}

async function onRequestReturn(requestId) {
  try {
    await sharingApi.requestReturn(requestId, currentUserId.value)
    $q.notify({
      type: 'positive',
      message: '반납 신청이 완료되었습니다. 제공자가 반납을 확인하면 완료됩니다.',
    })
    loadMyRequests()
  } catch (err) {
    console.error('Failed to request return:', err)
    $q.notify({ type: 'negative', message: '처리에 실패했습니다.' })
  }
}

async function onCancelRequest(requestId) {
  try {
    await sharingApi.cancelRentalRequest(requestId, currentUserId.value)
    $q.notify({ type: 'info', message: '대여 신청이 취소되었습니다.' })
    loadMyRequests()
  } catch (err) {
    console.error('Failed to cancel request:', err)
    $q.notify({ type: 'negative', message: '처리에 실패했습니다.' })
  }
}

async function onApproveRequest(requestId) {
  try {
    await sharingApi.approveRentalRequest(requestId, currentUserId.value)
    $q.notify({ type: 'positive', message: '대여 신청을 승인하였습니다!' })
    loadReceivedRequests()
  } catch (err) {
    console.error('Failed to approve request:', err)
    $q.notify({ type: 'negative', message: '승인 처리에 실패했습니다.' })
  }
}

function onRejectRequest(requestId) {
  $q.dialog({
    title: '대여 거절 사유 입력',
    message: '이용자에게 전달할 거절 사유를 작성해주세요.',
    prompt: {
      model: '해당 일정에 물품 사용 예정이 있어 거절합니다.',
      type: 'text',
    },
    cancel: true,
    persistent: true,
  }).onOk(async (reason) => {
    try {
      await sharingApi.rejectRentalRequest(requestId, reason, currentUserId.value)
      $q.notify({ type: 'warning', message: '대여 신청이 거절되었습니다.' })
      loadReceivedRequests()
    } catch (err) {
      console.error('Failed to reject request:', err)
      $q.notify({ type: 'negative', message: '거절 처리에 실패했습니다.' })
    }
  })
}

async function onConfirmReturn(requestId) {
  try {
    await sharingApi.confirmReturn(requestId, currentUserId.value)
    $q.notify({
      type: 'positive',
      message: '반납 확인이 완료되어 물품 상태가 대여 가능으로 복구되었습니다!',
    })
    loadReceivedRequests()
  } catch (err) {
    console.error('Failed to confirm return:', err)
    $q.notify({ type: 'negative', message: '반납 확인 처리에 실패했습니다.' })
  }
}

watch(activeTab, (tab) => {
  if (tab === 'my-requests') loadMyRequests()
  if (tab === 'my-items-requests') loadReceivedRequests()
  if (tab === 'my-registered-items') loadMyItems()
})

onMounted(() => {
  loadMyRequests()
  loadReceivedRequests()
  loadMyItems()
})
</script>

<style scoped>
.max-width-wrapper {
  max-width: 1200px;
  margin: 0 auto;
}
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hover-primary:hover {
  color: #1976d2;
}
</style>
