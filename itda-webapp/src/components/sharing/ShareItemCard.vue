<template>
  <q-card class="share-item-card cursor-pointer transition-generic" @click="$emit('click')">
    <div class="relative-position image-container overflow-hidden">
      <q-img :src="item.imageUrls || defaultImage" height="200px" fit="cover" class="card-image">
        <template v-slot:loading>
          <q-spinner-dots color="primary" />
        </template>
        <template v-slot:error>
          <div class="absolute-full flex flex-center bg-grey-3 text-grey-7">
            <q-icon name="inventory_2" size="48px" />
          </div>
        </template>
      </q-img>

      <!-- Category Chip -->
      <q-chip
        dense
        color="primary"
        text-color="white"
        class="absolute-top-left q-ma-sm text-weight-bold"
      >
        {{ item.categoryName || item.category }}
      </q-chip>

      <!-- Status Badge -->
      <q-badge
        :color="statusColor"
        class="absolute-top-right q-ma-sm q-pa-xs text-weight-bold shadow-2"
        style="font-size: 0.8rem"
      >
        {{ item.statusName || item.status }}
      </q-badge>
    </div>

    <q-card-section class="q-pb-xs">
      <div class="text-h6 text-weight-bold text-ellipsis line-clamp-1">
        {{ item.title }}
      </div>
      <div class="text-caption text-grey-7 flex items-center q-mt-xs">
        <q-icon name="location_on" color="negative" size="16px" class="q-mr-xs" />
        <span class="text-ellipsis">{{ item.location }}</span>
      </div>
    </q-card-section>

    <q-card-section class="q-pt-xs q-pb-sm">
      <div class="row items-center justify-between text-caption text-grey-8">
        <div class="flex items-center">
          <q-chip outline dense color="secondary" icon="sell">
            {{ item.itemConditionName || item.itemCondition }}
          </q-chip>
        </div>
        <div class="text-primary text-weight-bold">최대 {{ item.maxRentalDays }}일 대여</div>
      </div>
    </q-card-section>

    <q-separator />

    <q-card-actions class="bg-grey-1 q-px-md justify-between items-center">
      <div class="flex items-center text-caption text-grey-8">
        <q-avatar size="24px" color="indigo-1 text-indigo-9" class="q-mr-xs text-weight-bold">
          {{ ownerInitial }}
        </q-avatar>
        <span
          >{{ item.owner ? item.owner.name : '제공자' }} ({{
            item.owner ? item.owner.department : '사내'
          }})</span
        >
      </div>
      <q-btn flat round color="primary" icon="chevron_right" dense />
    </q-card-actions>
  </q-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  item: {
    type: Object,
    required: true,
  },
})

defineEmits(['click'])

const defaultImage =
  'https://images.unsplash.com/photo-1586769852044-692d6e3703f0?auto=format&fit=crop&w=600&q=80'

const statusColor = computed(() => {
  switch (props.item.status) {
    case 'AVAILABLE':
      return 'positive'
    case 'RENTED':
      return 'warning'
    case 'INACTIVE':
      return 'grey-6'
    default:
      return 'primary'
  }
})

const ownerInitial = computed(() => {
  if (props.item.owner && props.item.owner.name) {
    return props.item.owner.name.charAt(0)
  }
  return '사'
})
</script>

<style scoped>
.share-item-card {
  border-radius: 12px;
  overflow: hidden;
  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease;
  border: 1px solid rgba(0, 0, 0, 0.08);
}
.share-item-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.12);
}
.card-image {
  transition: transform 0.3s ease;
}
.share-item-card:hover .card-image {
  transform: scale(1.05);
}
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
