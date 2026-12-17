<script setup lang="ts">
import BaseModal from './BaseModal.vue'

defineProps<{ title: string; message: string; confirmLabel: string }>()
const emit = defineEmits<{ confirm: []; cancel: [] }>()
</script>

<template>
  <BaseModal role="alertdialog" labelledby="confirm-title" @close="emit('cancel')">
    <h2 id="confirm-title" class="title">{{ title }}</h2>
    <p class="message">{{ message }}</p>
    <div class="actions">
      <button type="button" class="btn btn-secondary" data-autofocus @click="emit('cancel')">Cancelar</button>
      <button type="button" class="btn btn-danger" @click="emit('confirm')">{{ confirmLabel }}</button>
    </div>
  </BaseModal>
</template>

<style scoped>
.title { margin: 0; font-size: 1.15rem; }
.message { margin: 8px 0 24px; color: var(--color-text-muted); overflow-wrap: anywhere; }
.actions { display: flex; justify-content: flex-end; gap: 10px; }
</style>
