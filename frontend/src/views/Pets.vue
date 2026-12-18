<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">宠物档案</div>
        <div class="page-sub">把毛孩子的脾气、忌口和用药交代清楚，寄养人才能照顾到位</div>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon> 新增宠物
      </el-button>
    </div>

    <div v-loading="loading" class="grid grid-cards">
      <article v-for="pet in pets" :key="pet.id" class="card card-hover pet-card">
        <div class="pet-head">
          <PetAvatar :species="pet.species" :avatar="pet.avatar" size="lg" />
          <div class="pet-title">
            <div class="name">{{ pet.name }}</div>
            <div class="breed">{{ pet.breed || SPECIES[pet.species] }} · {{ ageText(pet.birthday) }}</div>
          </div>
          <el-dropdown trigger="click">
            <button class="more"><el-icon><MoreFilled /></el-icon></button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="openEdit(pet)">编辑档案</el-dropdown-item>
                <el-dropdown-item divided @click="remove(pet)">删除档案</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <div class="chips">
          <span class="chip">{{ SPECIES[pet.species] }}</span>
          <span class="chip" :class="{ on: pet.vaccinated }">{{ pet.vaccinated ? '已接种疫苗' : '未接种疫苗' }}</span>
          <span class="chip" :class="{ on: pet.sterilized }">{{ pet.sterilized ? '已绝育' : '未绝育' }}</span>
          <span class="chip" v-if="pet.weight">{{ pet.weight }} kg</span>
        </div>

        <div class="info-list">
          <div class="info-row">
            <span>性格标签</span>
            <div class="tags">
              <span v-for="tag in tagList(pet.personalityTags)" :key="tag" class="tag">{{ tag }}</span>
              <span v-if="!pet.personalityTags" class="muted small">未填写</span>
            </div>
          </div>
          <div class="info-row">
            <span>过敏 / 忌口</span>
            <b>{{ pet.allergy || '无' }}</b>
          </div>
          <div class="info-row">
            <span>用药说明</span>
            <b>{{ pet.medicine || '无' }}</b>
          </div>
        </div>

        <div class="pet-foot">
          <span class="muted small">档案编号 #{{ pet.id }}</span>
          <span class="link" @click="openEdit(pet)">编辑 →</span>
        </div>
      </article>

      <div v-if="!loading && pets.length === 0" class="card empty-card">
        <el-empty description="还没有宠物档案，先添加一只吧">
          <el-button type="primary" @click="openCreate">新增宠物</el-button>
        </el-empty>
      </div>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑宠物档案' : '新增宠物档案'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <div class="form-row">
          <el-form-item label="名字" prop="name">
            <el-input v-model="form.name" placeholder="如：布丁" />
          </el-form-item>
          <el-form-item label="类型" prop="species">
            <el-select v-model="form.species" class="full">
              <el-option label="猫咪" value="CAT" />
              <el-option label="狗狗" value="DOG" />
              <el-option label="其他" value="OTHER" />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="品种">
            <el-input v-model="form.breed" placeholder="如：英国短毛猫" />
          </el-form-item>
          <el-form-item label="生日">
            <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" class="full" />
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="体重(kg)">
            <el-input-number v-model="form.weight" :min="0" :precision="2" :step="0.1" class="full" />
          </el-form-item>
          <el-form-item label="健康">
            <el-checkbox v-model="form.vaccinated">已接种疫苗</el-checkbox>
            <el-checkbox v-model="form.sterilized">已绝育</el-checkbox>
          </el-form-item>
        </div>
        <el-form-item label="过敏 / 忌口">
          <el-input v-model="form.allergy" placeholder="如：鸡肉过敏" />
        </el-form-item>
        <el-form-item label="用药说明">
          <el-input v-model="form.medicine" placeholder="药名、剂量、时间；没有可留空" />
        </el-form-item>
        <el-form-item label="性格标签">
          <el-input v-model="form.personalityTags" placeholder="用逗号分隔，如：亲人,怕生,贪吃" />
        </el-form-item>
        <el-form-item label="头像">
          <ImageUploader v-model="form.avatar" :limit="1" />
        </el-form-item>
        <el-form-item label="生活照">
          <ImageUploader v-model="form.images" :limit="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存档案</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { petApi } from '../api'
import { SPECIES } from '../utils/constants'
import { ageText } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import ImageUploader from '../components/ImageUploader.vue'

const pets = ref([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const formRef = ref()

const emptyForm = () => ({
  id: null,
  name: '',
  species: 'CAT',
  breed: '',
  birthday: '',
  weight: undefined,
  vaccinated: false,
  sterilized: false,
  allergy: '',
  medicine: '',
  personalityTags: '',
  avatar: '',
  images: ''
})

const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请填写宠物名字', trigger: 'blur' }],
  species: [{ required: true, message: '请选择宠物类型', trigger: 'change' }]
}

const tagList = (value) => (value || '').split(/[,，]/).map((t) => t.trim()).filter(Boolean)

const load = async () => {
  loading.value = true
  try {
    pets.value = await petApi.list()
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  Object.assign(form, emptyForm())
  dialog.value = true
}

const openEdit = (pet) => {
  Object.assign(form, {
    ...emptyForm(),
    ...pet,
    birthday: pet.birthday || '',
    weight: pet.weight ? Number(pet.weight) : undefined
  })
  dialog.value = true
}

const save = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form }
    delete payload.id
    if (form.id) {
      await petApi.update(form.id, payload)
      ElMessage.success('档案已更新')
    } else {
      await petApi.create(payload)
      ElMessage.success('宠物档案已创建')
    }
    dialog.value = false
    load()
  } finally {
    saving.value = false
  }
}

const remove = async (pet) => {
  await ElMessageBox.confirm(`确定删除「${pet.name}」的档案吗？已有需求或订单的宠物不能删除。`, '删除档案', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await petApi.remove(pet.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.pet-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.pet-head {
  display: flex;
  align-items: center;
  gap: 14px;
}

.pet-title {
  flex: 1;
  min-width: 0;
}

.name {
  font-size: 19px;
  font-weight: 750;
}

.breed {
  font-size: 12.5px;
  color: var(--muted);
  margin-top: 4px;
}

.more {
  border: none;
  background: transparent;
  color: var(--muted);
  cursor: pointer;
  padding: 6px;
  border-radius: 8px;
}

.more:hover {
  background: #f2f5ef;
  color: var(--ink);
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.chip {
  font-size: 11.5px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #f1f3ee;
  color: #7b8b84;
}

.chip.on {
  background: var(--brand-soft);
  color: var(--brand);
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  border-top: 1px dashed var(--line);
  padding-top: 12px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 12.5px;
}

.info-row > span {
  color: var(--muted);
  flex: none;
}

.info-row b {
  font-weight: 550;
  text-align: right;
}

.tags {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 6px;
  background: #f8f3e9;
  color: #a9751f;
}

.pet-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed var(--line);
  padding-top: 12px;
}

.empty-card {
  grid-column: 1 / -1;
  padding: 50px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.full {
  width: 100%;
}
</style>
