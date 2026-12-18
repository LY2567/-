<template>
  <div class="image-uploader">
    <div v-for="(url, index) in urls" :key="url + index" class="thumb">
      <el-image
        :src="url"
        :preview-src-list="urls"
        :initial-index="index"
        fit="cover"
        preview-teleported
      />
      <button type="button" class="remove" @click="remove(index)">
        <el-icon><Close /></el-icon>
      </button>
    </div>

    <el-upload
      v-if="urls.length < limit"
      class="add"
      :show-file-list="false"
      :http-request="doUpload"
      accept="image/png,image/jpeg,image/webp,image/gif"
    >
      <div class="add-inner" :class="{ loading }">
        <el-icon v-if="!loading"><Plus /></el-icon>
        <el-icon v-else class="is-loading"><Loading /></el-icon>
        <span>{{ loading ? '上传中' : '添加照片' }}</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fileApi } from '../api'
import { splitImages } from '../utils/constants'

const props = defineProps({
  limit: { type: Number, default: 6 }
})

const model = defineModel({ type: String, default: '' })
const loading = ref(false)

const urls = computed(() => splitImages(model.value))

const doUpload = async ({ file }) => {
  loading.value = true
  try {
    const data = await fileApi.upload(file)
    const list = [...urls.value, data.url]
    model.value = list.join(',')
    ElMessage.success('照片已上传')
  } finally {
    loading.value = false
  }
}

const remove = (index) => {
  const list = [...urls.value]
  list.splice(index, 1)
  model.value = list.join(',')
}
</script>

<style scoped>
.image-uploader {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.thumb {
  position: relative;
  width: 92px;
  height: 92px;
  border-radius: 14px;
  overflow: hidden;
  border: 1px solid var(--line);
}

.thumb :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.thumb .remove {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 22px;
  height: 22px;
  border: none;
  border-radius: 50%;
  background: rgba(20, 35, 28, 0.55);
  color: #fff;
  display: grid;
  place-items: center;
  cursor: pointer;
  padding: 0;
}

.add-inner {
  width: 92px;
  height: 92px;
  border-radius: 14px;
  border: 1.5px dashed #c8d6cd;
  background: #f8faf6;
  color: var(--muted);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.add-inner:hover {
  border-color: var(--brand);
  color: var(--brand);
  background: var(--brand-soft);
}

.add-inner.loading {
  pointer-events: none;
  opacity: 0.7;
}
</style>
