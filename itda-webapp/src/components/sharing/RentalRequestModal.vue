<template>
  <q-dialog v-model="isOpen" persistent>
    <q-card style="width: 500px; max-width: 90vw" class="rounded-borders">
      <q-card-section class="row items-center bg-primary text-white q-pb-md">
        <q-icon name="handshake" size="28px" class="q-mr-sm" />
        <div class="text-h6 text-weight-bold">대여 신청하기</div>
        <q-space />
        <q-btn icon="close" flat round dense v-close-popup />
      </q-card-section>

      <q-card-section class="q-pt-md">
        <!-- Item Info Summary -->
        <div class="bg-grey-2 q-pa-sm rounded-borders q-mb-md row items-center">
          <q-avatar square size="48px" class="rounded-borders q-mr-sm overflow-hidden">
            <img :src="item.imageUrls || defaultImage" />
          </q-avatar>
          <div>
            <div class="text-weight-bold">{{ item.title }}</div>
            <div class="text-caption text-grey-7">
              소유자: {{ item.owner ? item.owner.name : '제공자' }} ({{
                item.owner ? item.owner.department : '사내'
              }}) | 최대 {{ item.maxRentalDays }}일
            </div>
          </div>
        </div>

        <q-form @submit="onSubmit" class="q-gutter-md">
          <!-- Date Range Pickers -->
          <div class="row q-col-gutter-sm">
            <div class="col-12 col-sm-6">
              <q-input
                v-model="startDate"
                label="대여 시작일"
                type="date"
                outlined
                dense
                required
                :min="todayStr"
              />
            </div>
            <div class="col-12 col-sm-6">
              <q-input
                v-model="endDate"
                label="반납 예정일"
                type="date"
                outlined
                dense
                required
                :min="startDate || todayStr"
              />
            </div>
          </div>

          <!-- Calculated Rental Days Chip -->
          <div
            v-if="calculatedDays > 0"
            class="flex items-center justify-between bg-blue-1 q-pa-sm rounded-borders"
          >
            <span class="text-caption text-primary text-weight-bold">신청 대여 기간</span>
            <q-chip
              dense
              :color="calculatedDays <= item.maxRentalDays ? 'primary' : 'negative'"
              text-color="white"
              class="text-weight-bold"
            >
              총 {{ calculatedDays }}일
              <span v-if="calculatedDays > item.maxRentalDays" class="q-ml-xs"
                >(최대 {{ item.maxRentalDays }}일 초과)</span
              >
            </q-chip>
          </div>

          <!-- Request Message -->
          <q-input
            v-model="requestMessage"
            label="신청 메시지 / 사용 목적"
            placeholder="예: 업무 테스트용으로 대여 원합니다. 전달장소는 5층에서 뵙겠습니다."
            type="textarea"
            rows="3"
            outlined
            dense
          />

          <!-- Direct Agreement Banner -->
          <q-banner dense class="bg-amber-1 text-amber-10 rounded-borders text-caption">
            <template v-slot:avatar>
              <q-icon name="info" color="amber-9" />
            </template>
            세부 수령/반납 일정 및 방식은 제공자와 직접 협의하는 것이 원칙입니다.
          </q-banner>

          <div class="row justify-end q-gutter-sm q-pt-sm">
            <q-btn label="취소" flat color="grey-7" v-close-popup />
            <q-btn
              label="신청 완료"
              type="submit"
              color="primary"
              unelevated
              :loading="submitting"
              :disable="calculatedDays > item.maxRentalDays || calculatedDays <= 0"
            />
          </div>
        </q-form>
      </q-card-section>
    </q-card>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  item: {
    type: Object,
    required: true,
  },
  submitting: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue', 'submit'])

const isOpen = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
})

const defaultImage =
  'https://images.unsplash.com/photo-1586769852044-692d6e3703f0?auto=format&fit=crop&w=600&q=80'

const todayStr = new Date().toISOString().split('T')[0]
const startDate = ref(todayStr)
const endDate = ref('')
const requestMessage = ref('')

// Pre-fill end date with maxRentalDays default
watch(
  () => props.item,
  (newItem) => {
    if (newItem && newItem.maxRentalDays) {
      const d = new Date()
      d.setDate(d.getDate() + Math.min(newItem.maxRentalDays, 7))
      endDate.value = d.toISOString().split('T')[0]
    }
  },
  { immediate: true },
)

const calculatedDays = computed(() => {
  if (!startDate.value || !endDate.value) return 0
  const start = new Date(startDate.value)
  const end = new Date(endDate.value)
  const diffTime = end.getTime() - start.getTime()
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1
  return diffDays > 0 ? diffDays : 0
})

function onSubmit() {
  emit('submit', {
    itemId: props.item.id,
    startDate: startDate.value,
    endDate: endDate.value,
    requestMessage: requestMessage.value,
  })
}
</script>
