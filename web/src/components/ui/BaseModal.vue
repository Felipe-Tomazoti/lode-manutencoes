<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'

defineProps<{ labelledby: string; role?: 'dialog' | 'alertdialog' }>()
const emit = defineEmits<{ close: [] }>()

const card = ref<HTMLElement | null>(null)
let previousFocus: HTMLElement | null = null

function focusables(): HTMLElement[] {
  return Array.from(
    card.value?.querySelectorAll<HTMLElement>('button, input, select, [tabindex="0"]') ?? [],
  ).filter((el) => !el.hasAttribute('disabled'))
}

function onKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') return emit('close')
  if (event.key !== 'Tab') return

  const items = focusables()
  const first = items[0]
  const last = items[items.length - 1]
  if (!first || !last) return event.preventDefault()

  const active = document.activeElement
  const outside = !card.value?.contains(active)
  if (event.shiftKey && (active === first || outside)) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && (active === last || outside)) {
    event.preventDefault()
    first.focus()
  }
}

onMounted(() => {
  previousFocus = document.activeElement as HTMLElement | null
  document.body.style.overflow = 'hidden'
  document.addEventListener('keydown', onKeydown)
  const preferred = card.value?.querySelector<HTMLElement>('[data-autofocus]')
  ;(preferred ?? focusables()[0])?.focus()
})

onBeforeUnmount(() => {
  document.body.style.overflow = ''
  document.removeEventListener('keydown', onKeydown)
  previousFocus?.focus()
})
</script>

<template>
  <div class="backdrop" @mousedown.self="emit('close')">
    <div ref="card" class="modal" :role="role ?? 'dialog'" aria-modal="true" :aria-labelledby="labelledby">
      <slot />
    </div>
  </div>
</template>

<style scoped>
.backdrop {
  position: fixed;
  inset: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: rgb(16 24 40 / 0.5);
  animation: fade 0.15s ease-out;
}
.modal {
  width: 100%;
  max-width: 520px;
  max-height: calc(100dvh - 32px);
  overflow-y: auto;
  padding: 24px;
  border-radius: var(--radius-lg);
  background: var(--color-surface);
  box-shadow: var(--shadow-lg);
  animation: rise 0.18s ease-out;
}
@keyframes fade { from { opacity: 0; } }
@keyframes rise { from { opacity: 0; transform: translateY(8px); } }

@media (max-width: 540px) {
  .backdrop { align-items: flex-end; padding: 0; }
  .modal { max-width: none; max-height: 92dvh; padding: 20px; border-radius: var(--radius-lg) var(--radius-lg) 0 0; }
}
</style>
