<template>
  <div class="pet-avatar" :class="size" :style="{ background: bg }">
    <img v-if="avatar" :src="avatar" :alt="name" />
    <span v-else>{{ emoji }}</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { SPECIES_EMOJI } from '../utils/constants'

const props = defineProps({
  species: { type: String, default: 'OTHER' },
  name: { type: String, default: '' },
  avatar: { type: String, default: '' },
  size: { type: String, default: '' }
})

const emoji = computed(() => SPECIES_EMOJI[props.species] || '🐾')
const bg = computed(() => {
  if (props.species === 'CAT') return 'linear-gradient(135deg, #f3e7d3, #ecd6b6)'
  if (props.species === 'DOG') return 'linear-gradient(135deg, #e2ece1, #cfe0cd)'
  return 'linear-gradient(135deg, #e8e6ef, #dcd9e6)'
})
</script>
