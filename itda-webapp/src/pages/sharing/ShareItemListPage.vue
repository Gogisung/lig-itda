<template>
  <q-page class="q-pa-md max-width-wrapper">
    <!-- Header Banner -->
    <div
      class="hero-banner bg-gradient-primary text-white q-pa-lg rounded-borders shadow-3 q-mb-lg"
    >
      <div class="row items-center justify-between">
        <div>
          <div class="text-h4 text-weight-bolder flex items-center">
            <q-icon name="inventory_2" size="36px" class="q-mr-sm" />
            취향을 나누고 즐거움을 더하는 Accuver만의 공유 공간
          </div>
          <div class="text-subtitle1 text-indigo-1 q-mt-xs">
            임직원이 자율적으로 개인 물품을 등록하고 공유·대여하는 시스템입니다.
          </div>
        </div>
        <q-btn
          color="white"
          text-color="primary"
          icon="add"
          label="물품 등록하기"
          unelevated
          size="lg"
          class="text-weight-bold shadow-2 q-mt-sm-none q-mt-md"
          to="/sharing/new"
        />
      </div>
    </div>

    <!-- Filter & Search Bar -->
    <q-card flat bordered class="q-mb-lg rounded-borders">
      <q-card-section class="q-py-sm">
        <div class="row items-center justify-between q-col-gutter-md">
          <!-- Category Tabs -->
          <div class="col-12 col-md-8">
            <q-tabs
              v-model="selectedCategory"
              dense
              class="text-grey-8"
              active-color="primary"
              indicator-color="primary"
              align="left"
              narrow-indicator
            >
              <q-tab name="" label="전체" />
              <q-tab name="IT" label="IT/전자기기" icon="devices" />
              <q-tab name="BOOK" label="도서" icon="menu_book" />
              <q-tab name="APPLIANCE" label="생활/가전" icon="home" />
              <q-tab name="LEISURE" label="레저/스포츠" icon="sports_soccer" />
              <q-tab name="ETC" label="기타" icon="more_horiz" />
            </q-tabs>
          </div>

          <!-- Search Input & Status Toggle -->
          <div class="col-12 col-md-4 row items-center q-gutter-x-sm">
            <q-input
              v-model="searchKeyword"
              placeholder="물품명, 설명 검색"
              dense
              outlined
              class="col"
              clearable
              @keyup.enter="loadItems"
            >
              <template v-slot:append>
                <q-icon name="search" class="cursor-pointer" @click="loadItems" />
              </template>
            </q-input>

            <q-toggle
              v-model="onlyAvailable"
              label="대여 가능만"
              color="positive"
              keep-color
              dense
              class="text-weight-bold"
            />
          </div>
        </div>
      </q-card-section>
    </q-card>

    <!-- Loading State -->
    <div v-if="loading" class="row justify-center q-my-xl">
      <q-spinner-dots color="primary" size="50px" />
    </div>

    <!-- Empty State -->
    <div v-else-if="items.length === 0" class="text-center q-pa-xl bg-grey-1 rounded-borders">
      <q-icon name="inbox" size="64px" color="grey-5" />
      <div class="text-h6 text-grey-7 q-mt-md">등록된 공유 물품이 없습니다.</div>
      <div class="text-caption text-grey-6 q-mb-md">
        가장 먼저 물품을 등록하고 사내 공유를 시작해보세요!
      </div>
      <q-btn color="primary" icon="add" label="물품 등록하기" unelevated to="/sharing/new" />
    </div>

    <!-- Item Cards Grid -->
    <div v-else class="row q-col-gutter-md">
      <div v-for="item in items" :key="item.id" class="col-12 col-sm-6 col-md-4 col-lg-3">
        <ShareItemCard :item="item" @click="goToDetail(item.id)" />
      </div>
    </div>

    <!-- Floating Action Button for Mobile / Quick Access -->
    <q-page-sticky position="bottom-right" :offset="[18, 18]">
      <q-btn fab icon="add" color="primary" shadow-4 to="/sharing/new" />
    </q-page-sticky>
  </q-page>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { sharingApi } from 'src/api/sharingApi'
import ShareItemCard from 'src/components/sharing/ShareItemCard.vue'

const router = useRouter()
const items = ref([])
const loading = ref(false)

const selectedCategory = ref('')
const searchKeyword = ref('')
const onlyAvailable = ref(false)

async function loadItems() {
  loading.value = true
  try {
    const params = {}
    if (selectedCategory.value) params.category = selectedCategory.value
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (onlyAvailable.value) params.status = 'AVAILABLE'

    items.value = await sharingApi.getShareItems(params)
  } catch (err) {
    console.error('Failed to load share items:', err)
  } finally {
    loading.value = false
  }
}

watch([selectedCategory, onlyAvailable], () => {
  loadItems()
})

function goToDetail(id) {
  router.push(`/sharing/${id}`)
}

onMounted(() => {
  loadItems()
})
</script>

<style scoped>
.max-width-wrapper {
  max-width: 1280px;
  margin: 0 auto;
}
.bg-gradient-primary {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 50%, #0d47a1 100%);
}
.hero-banner {
  border-radius: 16px;
}
</style>
