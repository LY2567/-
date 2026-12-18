<template>
  <span class="pill" :class="toneClass">{{ text }}</span>
</template>

<script setup>
import { computed } from 'vue'
import {
  APP_STATUS,
  DEMAND_STATUS,
  ORDER_STATUS,
  ORDER_STATUS_CLASS,
  VERIFY_STATUS,
  VERIFY_CLASS
} from '../utils/constants'

const props = defineProps({
  status: { type: String, default: '' },
  type: { type: String, default: 'order' }
})

const maps = {
  order: { text: ORDER_STATUS, tone: ORDER_STATUS_CLASS },
  demand: {
    text: DEMAND_STATUS,
    tone: {
      PUBLISHED: 'st-run',
      MATCHED: 'st-info',
      CANCELLED: 'st-muted',
      CLOSED: 'st-muted',
      DRAFT: 'st-muted'
    }
  },
  application: {
    text: APP_STATUS,
    tone: { PENDING: 'st-warn', SELECTED: 'st-run', REJECTED: 'st-muted' }
  },
  verify: { text: VERIFY_STATUS, tone: VERIFY_CLASS }
}

const text = computed(() => maps[props.type]?.text?.[props.status] || props.status || '—')
const toneClass = computed(() => maps[props.type]?.tone?.[props.status] || 'st-muted')
</script>
