<template>
  <div class="rental-status-stepper q-pa-sm">
    <!-- Rejected or Cancelled Alert -->
    <q-banner v-if="isRejected" class="bg-red-1 text-negative rounded-borders q-mb-md">
      <template v-slot:avatar>
        <q-icon name="cancel" color="negative" />
      </template>
      <div class="text-weight-bold">대여가 거절되었습니다.</div>
      <div v-if="statusReason" class="text-caption q-mt-xs">사유: {{ statusReason }}</div>
    </q-banner>

    <q-banner v-else-if="isCancelled" class="bg-grey-3 text-grey-8 rounded-borders q-mb-md">
      <template v-slot:avatar>
        <q-icon name="do_not_disturb_on" color="grey-7" />
      </template>
      <div class="text-weight-bold">대여 신청이 취소되었습니다.</div>
    </q-banner>

    <!-- Normal 6-Step Workflow Stepper -->
    <div v-else class="row items-center justify-between stepper-container">
      <div
        v-for="(step, index) in steps"
        :key="step.key"
        class="step-item text-center flex column items-center col"
        :class="{ active: currentStepIndex >= index, current: currentStepIndex === index }"
      >
        <div class="step-circle q-mb-xs shadow-1">
          <q-icon :name="step.icon" size="18px" />
        </div>
        <div class="step-label text-caption text-weight-bold q-mt-xs">
          {{ step.label }}
        </div>
        <div v-if="index < steps.length - 1" class="step-line"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: {
    type: String,
    required: true,
  },
  rejectReason: {
    type: String,
    default: '',
  },
})

const steps = [
  { key: 'PENDING', label: '1. 신청 대기', icon: 'schedule' },
  { key: 'APPROVED', label: '2. 승인 완료', icon: 'thumb_up' },
  { key: 'IN_USE', label: '3. 인수/사용중', icon: 'front_hand' },
  { key: 'RETURN_PENDING', label: '4. 반납 신청', icon: 'assignment_return' },
  { key: 'RETURNED', label: '5. 반납 완료', icon: 'check_circle' },
]

const currentStepIndex = computed(() => {
  switch (props.status) {
    case 'PENDING':
      return 0
    case 'APPROVED':
      return 1
    case 'IN_USE':
      return 2
    case 'RETURN_PENDING':
      return 3
    case 'RETURNED':
      return 4
    default:
      return -1
  }
})

const isRejected = computed(() => props.status === 'REJECTED')
const isCancelled = computed(() => props.status === 'CANCELLED')
const statusReason = computed(() => props.rejectReason)
</script>

<style scoped>
.stepper-container {
  position: relative;
  padding: 8px 0;
}
.step-item {
  position: relative;
  z-index: 1;
}
.step-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e0e0e0;
  color: #757575;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}
.step-item.active .step-circle {
  background: #1976d2;
  color: white;
}
.step-item.current .step-circle {
  background: #4caf50;
  color: white;
  transform: scale(1.15);
  box-shadow: 0 0 10px rgba(76, 175, 80, 0.5);
}
.step-label {
  font-size: 0.75rem;
  color: #757575;
  white-space: nowrap;
}
.step-item.active .step-label {
  color: #1976d2;
}
.step-item.current .step-label {
  color: #4caf50;
}
.step-line {
  position: absolute;
  top: 18px;
  left: 50%;
  width: 100%;
  height: 3px;
  background: #e0e0e0;
  z-index: -1;
}
.step-item.active .step-line {
  background: #1976d2;
}
</style>
