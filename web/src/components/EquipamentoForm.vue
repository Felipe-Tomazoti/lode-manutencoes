<script setup lang="ts">
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { STATUS_OPTIONS, TIPO_OPTIONS } from '../constants/equipamento'
import type {
  Equipamento,
  EquipamentoPayload,
  StatusEquipamento,
  TipoEquipamento,
} from '../types/equipamento'
import AppIcon from './ui/AppIcon.vue'
import BaseModal from './ui/BaseModal.vue'

const props = defineProps<{
  equipamento: Equipamento | null
  saving: boolean
  errorMessage?: string | null
  fieldErrors?: Record<string, string>
}>()

const emit = defineEmits<{
  submit: [payload: EquipamentoPayload]
  cancel: []
}>()

const isEditing = computed(() => props.equipamento !== null)
const localNameError = ref<string | null>(null)
const nameInput = ref<HTMLInputElement | null>(null)
const nameTouched = ref(false)

function getTodayIso(): string {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const form = reactive<{
  nome: string
  tipo: TipoEquipamento
  dataInstalacao: string
  status: StatusEquipamento
}>({
  nome: '',
  tipo: 'BOMBA',
  dataInstalacao: getTodayIso(),
  status: 'OPERACIONAL',
})

watch(
  () => props.equipamento,
  (item) => {
    localNameError.value = null
    nameTouched.value = false
    if (item) {
      form.nome = item.nome
      form.tipo = item.tipo
      form.dataInstalacao = item.dataInstalacao
      form.status = item.status
    } else {
      form.nome = ''
      form.tipo = 'BOMBA'
      form.dataInstalacao = getTodayIso()
      form.status = 'OPERACIONAL'
    }
  },
  { immediate: true },
)

const nomeError = computed(() => localNameError.value || props.fieldErrors?.nome)
const nomeValido = computed(() => nameTouched.value && !nomeError.value && form.nome.trim() !== '')

function onNameInput() {
  localNameError.value = null
  nameTouched.value = true
}

function handleSubmit() {
  localNameError.value = null

  if (!form.nome.trim()) {
    localNameError.value = 'O nome do equipamento é obrigatório.'
    nextTick(() => nameInput.value?.focus())
    return
  }

  emit('submit', {
    nome: form.nome.trim(),
    tipo: form.tipo,
    dataInstalacao: form.dataInstalacao,
    status: form.status,
  })
}
</script>

<template>
  <BaseModal labelledby="form-title" @close="emit('cancel')">
    <header class="modal-header">
      <div>
        <h2 id="form-title" class="modal-title">
          {{ isEditing ? 'Editar equipamento' : 'Novo equipamento' }}
        </h2>
        <p class="modal-subtitle">
          {{
            isEditing
              ? 'Atualize os dados técnicos do equipamento.'
              : 'Preencha os dados para cadastrar um novo equipamento.'
          }}
        </p>
      </div>
      <button
        type="button"
        class="btn-icon"
        aria-label="Fechar formulário"
        :disabled="saving"
        @click="emit('cancel')"
      >
        <AppIcon name="close" />
      </button>
    </header>

    <div v-if="errorMessage" class="alert-error" role="alert">
      <AppIcon name="alert" />
      <span>{{ errorMessage }}</span>
    </div>

    <form class="form" novalidate @submit.prevent="handleSubmit">
      <div class="field">
        <label for="nome">Nome do equipamento <span class="required" aria-hidden="true">*</span></label>
        <input
          id="nome"
          ref="nameInput"
          v-model="form.nome"
          data-autofocus
          type="text"
          maxlength="150"
          required
          autocomplete="off"
          placeholder="Ex.: Bomba Submersa Poço 01"
          class="control"
          :class="{ 'control--error': nomeError, 'control--success': nomeValido }"
          :disabled="saving"
          :aria-invalid="Boolean(nomeError)"
          :aria-describedby="nomeError ? 'nome-error' : undefined"
          @input="onNameInput"
        />
        <span v-if="nomeError" id="nome-error" class="field-error">{{ nomeError }}</span>
      </div>

      <div class="field-row">
        <div class="field">
          <label for="tipo">Tipo <span class="required" aria-hidden="true">*</span></label>
          <select
            id="tipo"
            v-model="form.tipo"
            class="control"
            :class="{ 'control--error': fieldErrors?.tipo }"
            :disabled="saving"
            :aria-invalid="Boolean(fieldErrors?.tipo)"
          >
            <option v-for="option in TIPO_OPTIONS" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
          <span v-if="fieldErrors?.tipo" class="field-error">{{ fieldErrors.tipo }}</span>
        </div>

        <div class="field">
          <label for="dataInstalacao">Data de instalação <span class="required" aria-hidden="true">*</span></label>
          <input
            id="dataInstalacao"
            v-model="form.dataInstalacao"
            type="date"
            class="control"
            :class="{ 'control--error': fieldErrors?.dataInstalacao }"
            :disabled="saving"
            :aria-invalid="Boolean(fieldErrors?.dataInstalacao)"
          />
          <span v-if="fieldErrors?.dataInstalacao" class="field-error">
            {{ fieldErrors.dataInstalacao }}
          </span>
        </div>
      </div>

      <div class="field">
        <label for="status">Status atual <span class="required" aria-hidden="true">*</span></label>
        <select
          id="status"
          v-model="form.status"
          class="control"
          :class="{ 'control--error': fieldErrors?.status }"
          :disabled="saving"
          :aria-invalid="Boolean(fieldErrors?.status)"
        >
          <option v-for="option in STATUS_OPTIONS" :key="option.value" :value="option.value">
            {{ option.label }}
          </option>
        </select>
        <span v-if="fieldErrors?.status" class="field-error">{{ fieldErrors.status }}</span>
      </div>

      <footer class="form-actions">
        <button type="button" class="btn btn-secondary" :disabled="saving" @click="emit('cancel')">
          Cancelar
        </button>
        <button type="submit" class="btn btn-primary" :disabled="saving">
          <span v-if="saving" class="spinner" aria-hidden="true" />
          {{ saving ? 'Salvando...' : isEditing ? 'Salvar alterações' : 'Cadastrar' }}
        </button>
      </footer>
    </form>
  </BaseModal>
</template>

<style scoped>
.modal-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; margin-bottom: 20px; }
.modal-title { margin: 0; font-size: 1.2rem; }
.modal-subtitle { margin: 4px 0 0; font-size: 0.875rem; color: var(--color-text-muted); }
.alert-error {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  padding: 10px 12px;
  border: 1px solid var(--status-critico-border);
  border-radius: var(--radius-sm);
  background: var(--color-danger-soft);
  color: var(--color-danger);
  font-size: 0.875rem;
}
.form { display: flex; flex-direction: column; gap: 16px; }
.field-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.field { display: flex; flex-direction: column; gap: 6px; min-width: 0; }
.field label { font-size: 0.85rem; font-weight: 600; }
.required, .field-error { color: var(--color-danger); }
.field-error { font-size: 0.8rem; }
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 8px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

@media (max-width: 540px) {
  .field-row { grid-template-columns: 1fr; }
  .form-actions .btn { flex: 1; }
}
</style>
