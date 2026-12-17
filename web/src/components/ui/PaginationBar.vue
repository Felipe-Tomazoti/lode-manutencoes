<script setup lang="ts">
import { computed } from 'vue'
import AppIcon from './AppIcon.vue'

const props = defineProps<{ page: number; totalPages: number; totalItems: number; pageSize: number }>()
const emit = defineEmits<{ 'update:page': [page: number] }>()

const inicio = computed(() => (props.page - 1) * props.pageSize + 1)
const fim = computed(() => Math.min(props.page * props.pageSize, props.totalItems))
</script>

<template>
  <nav class="pagination" aria-label="Paginação">
    <span aria-live="polite">{{ inicio }}–{{ fim }} de {{ totalItems }}</span>
    <div v-if="totalPages > 1" class="controls">
      <button type="button" class="btn-icon" aria-label="Página anterior" :disabled="page <= 1" @click="emit('update:page', page - 1)">
        <AppIcon name="chevronLeft" />
      </button>
      <span>Página {{ page }} de {{ totalPages }}</span>
      <button type="button" class="btn-icon" aria-label="Próxima página" :disabled="page >= totalPages" @click="emit('update:page', page + 1)">
        <AppIcon name="chevronRight" />
      </button>
    </div>
  </nav>
</template>

<style scoped>
.pagination {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  min-height: 56px;
  padding: 8px 20px;
  border-top: 1px solid var(--color-border);
  color: var(--color-text-muted);
  font-size: 0.85rem;
}
.controls { display: flex; align-items: center; gap: 8px; }
</style>
