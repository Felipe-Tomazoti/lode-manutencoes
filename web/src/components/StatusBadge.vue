<script setup lang="ts">
import { computed } from 'vue'
import AppIcon from './ui/AppIcon.vue'
import { STATUS_LABELS } from '../constants/equipamento'
import type { StatusEquipamento } from '../types/equipamento'

const props = defineProps<{
  status: StatusEquipamento
  /** Exibe a seta que indica que o status pode ser alterado. */
  interactive?: boolean
}>()

const STATUS_CLASS_MAP: Record<StatusEquipamento, string> = {
  OPERACIONAL: 'badge--operacional',
  MANUTENCAO_NECESSARIA: 'badge--manutencao',
  CRITICO: 'badge--critico',
}

const label = computed(() => STATUS_LABELS[props.status])
const badgeClass = computed(() => STATUS_CLASS_MAP[props.status])
</script>

<template>
  <span class="badge" :class="badgeClass">
    <span class="badge__dot" aria-hidden="true" />
    {{ label }}
    <AppIcon v-if="interactive" name="chevronDown" :size="14" />
  </span>
</template>

<style scoped>
.badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: var(--radius-full);
  font-size: 0.78rem;
  font-weight: 600;
  border: 1px solid transparent;
  white-space: nowrap;
}

.badge__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background-color: currentColor;
}

.badge--operacional {
  background-color: var(--status-operacional-bg);
  color: var(--status-operacional-text);
  border-color: var(--status-operacional-border);
}

.badge--manutencao {
  background-color: var(--status-manutencao-bg);
  color: var(--status-manutencao-text);
  border-color: var(--status-manutencao-border);
}

.badge--critico {
  background-color: var(--status-critico-bg);
  color: var(--status-critico-text);
  border-color: var(--status-critico-border);
}
</style>