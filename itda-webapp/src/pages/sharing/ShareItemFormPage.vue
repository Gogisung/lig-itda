<template>
  <q-page class="q-pa-md max-width-wrapper">
    <div class="q-mb-md">
      <q-btn
        flat
        icon="arrow_back"
        label="취소하고 돌아가기"
        color="grey-7"
        @click="$router.back()"
      />
    </div>

    <q-card flat bordered class="rounded-borders q-pa-lg shadow-2">
      <div class="text-h5 text-weight-bold text-primary q-mb-md flex items-center">
        <q-icon :name="isEdit ? 'edit' : 'add_circle'" size="32px" class="q-mr-sm" />
        {{ isEdit ? '공유 물품 정보 수정' : '신규 공유 물품 등록' }}
      </div>
      <div class="text-caption text-grey-7 q-mb-lg">
        임직원들과 공유하고 싶은 소중한 물품 정보를 입력해주세요.
      </div>

      <q-separator class="q-mb-lg" />

      <q-form @submit="onSubmit" class="q-gutter-y-md">
        <!-- Title -->
        <q-input
          v-model="form.title"
          label="물품명 *"
          placeholder="예: 맥북 프로 16인치 / 캠핑 의자 세트"
          outlined
          dense
          required
          :rules="[(val) => !!val || '물품명을 입력해주세요.']"
        />

        <!-- Category & Item Condition -->
        <div class="row q-col-gutter-md">
          <div class="col-12 col-sm-6">
            <q-select
              v-model="form.category"
              :options="categoryOptions"
              option-value="value"
              option-label="label"
              emit-value
              map-options
              label="카테고리 *"
              outlined
              dense
              required
            />
          </div>
          <div class="col-12 col-sm-6">
            <q-select
              v-model="form.itemCondition"
              :options="conditionOptions"
              option-value="value"
              option-label="label"
              emit-value
              map-options
              label="물품 상태 *"
              outlined
              dense
              required
            />
          </div>
        </div>

        <!-- Location & Max Rental Days -->
        <div class="row q-col-gutter-md q-mt-md">
          <div class="col-12 col-sm-8">
            <q-input
              v-model="form.location"
              label="주요 수령 / 반납 장소 *"
              placeholder="예: 판교사옥 5층 탕비실 옆, 3층 개발팀 라운지"
              outlined
              dense
              required
            />
          </div>
          <div class="col-12 col-sm-4">
            <q-input
              v-model.number="form.maxRentalDays"
              label="최대 대여 가능 일수 (일) *"
              type="number"
              min="1"
              max="60"
              outlined
              dense
              required
            />
          </div>
        </div>

        <!-- Image URL -->
        <q-input
          v-model="form.imageUrls"
          label="물품 대표 이미지 URL"
          placeholder="https://example.com/image.jpg (미입력 시 기본 이미지 적용)"
          outlined
          dense
        >
          <template v-slot:append>
            <q-icon name="image" />
          </template>
        </q-input>

        <!-- Preview Image if provided -->
        <div v-if="form.imageUrls" class="q-mb-md text-center">
          <q-img
            :src="form.imageUrls"
            height="150px"
            fit="contain"
            class="rounded-borders bg-grey-2"
          />
        </div>

        <!-- Description -->
        <q-input
          v-model="form.description"
          label="상세 설명 및 대여 주의사항"
          placeholder="구성품 목록, 대여 조건, 조율 가능 시간 등 자유롭게 작성해주세요."
          type="textarea"
          rows="4"
          outlined
          dense
        />

        <div class="row justify-end q-gutter-sm q-pt-md">
          <q-btn label="취소" flat color="grey-7" @click="$router.back()" />
          <q-btn
            :label="isEdit ? '수정 완료' : '물품 등록 완료'"
            type="submit"
            color="primary"
            unelevated
            size="lg"
            class="text-weight-bold"
            :loading="submitting"
          />
        </div>
      </q-form>
    </q-card>
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { sharingApi } from 'src/api/sharingApi'
import { useQuasar } from 'quasar'

const route = useRoute()
const router = useRouter()
const $q = useQuasar()

const isEdit = computed(() => !!route.params.id)
const submitting = ref(false)
const currentUserId = ref(1)

const form = ref({
  title: '',
  category: 'IT',
  itemCondition: 'EXCELLENT',
  location: '',
  maxRentalDays: 7,
  imageUrls: '',
  description: '',
})

const categoryOptions = [
  { label: 'IT/전자기기', value: 'IT' },
  { label: '도서', value: 'BOOK' },
  { label: '생활/가전', value: 'APPLIANCE' },
  { label: '레저/스포츠', value: 'LEISURE' },
  { label: '기타', value: 'ETC' },
]

const conditionOptions = [
  { label: '새 상품급', value: 'NEW' },
  { label: '상태 양호 (기스 없음)', value: 'EXCELLENT' },
  { label: '사용감 있음', value: 'GOOD' },
  { label: '작동 가능 (사용감 다수)', value: 'FAIR' },
]

async function loadExistingItem() {
  if (!isEdit.value) return
  try {
    const data = await sharingApi.getShareItemDetail(route.params.id)
    form.value = {
      title: data.title,
      category: data.category,
      itemCondition: data.itemCondition,
      location: data.location,
      maxRentalDays: data.maxRentalDays,
      imageUrls: data.imageUrls || '',
      description: data.description || '',
    }
  } catch (err) {
    console.error('Failed to load item:', err)
    $q.notify({ type: 'negative', message: '물품 정보를 불러오는데 실패했습니다.' })
  }
}

async function onSubmit() {
  submitting.value = true
  try {
    if (isEdit.value) {
      await sharingApi.updateShareItem(route.params.id, form.value, currentUserId.value)
      $q.notify({ type: 'positive', message: '물품 정보가 수정되었습니다.' })
    } else {
      await sharingApi.createShareItem(form.value, currentUserId.value)
      $q.notify({ type: 'positive', message: '신규 물품이 등록되었습니다!' })
    }
    router.push('/sharing')
  } catch (err) {
    console.error('Failed to save item:', err)
    $q.notify({ type: 'negative', message: '저장 처리 중 오류가 발생했습니다.' })
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadExistingItem()
})
</script>

<style scoped>
.max-width-wrapper {
  max-width: 800px;
  margin: 0 auto;
}
</style>
