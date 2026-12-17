<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { Toaster } from 'vue-sonner'
import 'vue-sonner/style.css'
import './styles/design-system.css'
import EquipamentoForm from './components/EquipamentoForm.vue'
import EquipamentoTable from './components/EquipamentoTable.vue'
import AppIcon, { type IconName } from './components/ui/AppIcon.vue'
import ConfirmDialog from './components/ui/ConfirmDialog.vue'
import PaginationBar from './components/ui/PaginationBar.vue'
import { notify } from './composables/useNotify'
import { ApiError, equipamentoService } from './services/equipamentoService'
import type {
  Equipamento,
  EquipamentoPayload,
  StatusEquipamento,
} from './types/equipamento'

const equipamentos = ref<Equipamento[]>([])
const busca = ref('')
const loading = ref(false)
const globalError = ref<string | null>(null)

const modalAberto = ref(false)
const equipamentoEmEdicao = ref<Equipamento | null>(null)
const salvando = ref(false)
const formError = ref<string | null>(null)
const formFieldErrors = ref<Record<string, string> | undefined>(undefined)

const updatingStatusId = ref<number | null>(null)

const equipamentoParaExcluir = ref<Equipamento | null>(null)
const deletingId = ref<number | null>(null)

const filtroStatus = ref<StatusEquipamento | null>(null)
const pagina = ref(1)
const POR_PAGINA = 10

let debounceTimer: ReturnType<typeof setTimeout> | null = null
let ultimaRequisicao = 0

const resumo = computed(() => {
  const lista = equipamentos.value
  return {
    total: lista.length,
    operacionais: lista.filter((e) => e.status === 'OPERACIONAL').length,
    manutencao: lista.filter((e) => e.status === 'MANUTENCAO_NECESSARIA').length,
    criticos: lista.filter((e) => e.status === 'CRITICO').length,
  }
})

const cards = computed<
  { label: string; valor: number; status: StatusEquipamento | null; icon: IconName; tom: string }[]
>(() => [
  { label: 'Total', valor: resumo.value.total, status: null, icon: 'layers', tom: 'total' },
  { label: 'Operacionais', valor: resumo.value.operacionais, status: 'OPERACIONAL', icon: 'check', tom: 'operacional' },
  { label: 'Manutenção necessária', valor: resumo.value.manutencao, status: 'MANUTENCAO_NECESSARIA', icon: 'wrench', tom: 'manutencao' },
  { label: 'Críticos', valor: resumo.value.criticos, status: 'CRITICO', icon: 'alert', tom: 'critico' },
])

const filtrados = computed(() =>
  filtroStatus.value
    ? equipamentos.value.filter((e) => e.status === filtroStatus.value)
    : equipamentos.value,
)
const totalPaginas = computed(() => Math.max(1, Math.ceil(filtrados.value.length / POR_PAGINA)))
const visiveis = computed(() =>
  filtrados.value.slice((pagina.value - 1) * POR_PAGINA, pagina.value * POR_PAGINA),
)

watch([busca, filtroStatus], () => {
  pagina.value = 1
})
watch(totalPaginas, (total) => {
  if (pagina.value > total) pagina.value = total
})

function limparFiltros() {
  busca.value = ''
  filtroStatus.value = null
}

async function carregarEquipamentos(termo?: string) {
  const requisicao = ++ultimaRequisicao
  loading.value = true
  globalError.value = null

  try {
    const lista = await equipamentoService.listar(termo)
    if (requisicao === ultimaRequisicao) equipamentos.value = lista
  } catch (err) {
    if (requisicao !== ultimaRequisicao) return
    globalError.value =
      err instanceof ApiError
        ? err.message
        : 'Não foi possível conectar à API. Verifique se o backend está em execução.'
    notify.error(globalError.value, 'listar')
  } finally {
    if (requisicao === ultimaRequisicao) loading.value = false
  }
}

watch(busca, (novoTermo) => {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    carregarEquipamentos(novoTermo)
  }, 300)
})

function abrirCriacao() {
  equipamentoEmEdicao.value = null
  formError.value = null
  formFieldErrors.value = undefined
  modalAberto.value = true
}

function abrirEdicao(equipamento: Equipamento) {
  equipamentoEmEdicao.value = equipamento
  formError.value = null
  formFieldErrors.value = undefined
  modalAberto.value = true
}

function fecharModal() {
  if (salvando.value) return
  modalAberto.value = false
  equipamentoEmEdicao.value = null
  formError.value = null
  formFieldErrors.value = undefined
}

async function handleSalvar(payload: EquipamentoPayload) {
  salvando.value = true
  formError.value = null
  formFieldErrors.value = undefined

  try {
    if (equipamentoEmEdicao.value) {
      await equipamentoService.atualizar(equipamentoEmEdicao.value.id, payload)
      notify.success('Equipamento atualizado com sucesso.', 'salvar')
    } else {
      await equipamentoService.criar(payload)
      notify.success('Equipamento cadastrado com sucesso.', 'salvar')
    }

    modalAberto.value = false
    equipamentoEmEdicao.value = null
    await carregarEquipamentos(busca.value)
  } catch (err) {
    if (err instanceof ApiError) {
      formError.value = err.message
      formFieldErrors.value = err.fieldErrors
    } else {
      formError.value = 'Erro inesperado ao salvar o equipamento.'
    }
    notify.error(formError.value, 'salvar')
  } finally {
    salvando.value = false
  }
}

async function handleAlterarStatus(id: number, novoStatus: StatusEquipamento) {
  updatingStatusId.value = id
  const toastId = `status-${id}`
  notify.loading('Atualizando status...', toastId)

  try {
    const atualizado = await equipamentoService.alterarStatus(id, novoStatus)
    equipamentos.value = equipamentos.value.map((item) =>
      item.id === id ? atualizado : item,
    )
    notify.success(`Status de "${atualizado.nome}" atualizado.`, toastId)
  } catch (err) {
    notify.error(
      err instanceof ApiError ? err.message : 'Erro ao atualizar o status do equipamento.',
      toastId,
    )
    await carregarEquipamentos(busca.value)
  } finally {
    updatingStatusId.value = null
  }
}

async function handleExcluir() {
  const equipamento = equipamentoParaExcluir.value
  if (!equipamento) return

  equipamentoParaExcluir.value = null
  deletingId.value = equipamento.id
  const toastId = `excluir-${equipamento.id}`
  notify.loading('Excluindo equipamento...', toastId)

  try {
    await equipamentoService.deletar(equipamento.id)
    equipamentos.value = equipamentos.value.filter((item) => item.id !== equipamento.id)
    notify.success(`Equipamento "${equipamento.nome}" removido.`, toastId)
  } catch (err) {
    notify.error(
      err instanceof ApiError ? err.message : 'Erro ao excluir o equipamento.',
      toastId,
    )
  } finally {
    deletingId.value = null
  }
}

onMounted(() => {
  carregarEquipamentos()
})

onBeforeUnmount(() => {
  if (debounceTimer) clearTimeout(debounceTimer)
})
</script>

<template>
  <div class="page">
    <header class="topbar">
      <div class="container topbar__inner">
        <div>
          <span class="brand-tag">Lode Manutenções</span>
          <h1 class="page-title">Gestão de Equipamentos</h1>
        </div>
        <button type="button" class="btn btn-primary" @click="abrirCriacao">
          <AppIcon name="plus" /> Novo equipamento
        </button>
      </div>
    </header>

    <main class="container main-content">
      <section class="summary-grid" aria-label="Resumo e filtro por status">
        <button
          v-for="card in cards"
          :key="card.tom"
          type="button"
          class="summary-card"
          :class="[`summary-card--${card.tom}`, { 'summary-card--active': filtroStatus === card.status }]"
          :aria-pressed="filtroStatus === card.status"
          @click="filtroStatus = card.status"
        >
          <span class="summary-icon"><AppIcon :name="card.icon" :size="20" /></span>
          <span class="summary-text">
            <strong class="summary-value">{{ card.valor }}</strong>
            <span class="summary-label">{{ card.label }}</span>
          </span>
        </button>
      </section>

      <section class="panel" aria-label="Lista de equipamentos">
        <div class="toolbar">
          <div class="search-box">
            <AppIcon name="search" class="search-icon" />
            <input
              v-model="busca"
              type="search"
              class="control"
              placeholder="Buscar por nome..."
              aria-label="Buscar equipamento por nome"
            />
          </div>
          <span v-if="loading && equipamentos.length > 0" class="sync-indicator" role="status">
            <span class="spinner" aria-hidden="true" /> Atualizando...
          </span>
        </div>

        <div v-if="globalError" class="banner" role="alert">
          <AppIcon name="alert" />
          <span class="banner__text">{{ globalError }}</span>
          <button type="button" class="btn btn-secondary" @click="carregarEquipamentos(busca)">
            Tentar novamente
          </button>
        </div>

        <EquipamentoTable
          v-if="!globalError || equipamentos.length > 0"
          :equipamentos="visiveis"
          :loading="loading"
          :updating-status-id="updatingStatusId"
          :deleting-id="deletingId"
          :has-filter="busca.trim().length > 0 || filtroStatus !== null"
          @change-status="handleAlterarStatus"
          @edit="abrirEdicao"
          @delete="equipamentoParaExcluir = $event"
          @create="abrirCriacao"
          @clear-filters="limparFiltros"
        />

        <PaginationBar
          v-if="filtrados.length > 0"
          v-model:page="pagina"
          :total-pages="totalPaginas"
          :total-items="filtrados.length"
          :page-size="POR_PAGINA"
        />
      </section>
    </main>

    <EquipamentoForm
      v-if="modalAberto"
      :equipamento="equipamentoEmEdicao"
      :saving="salvando"
      :error-message="formError"
      :field-errors="formFieldErrors"
      @submit="handleSalvar"
      @cancel="fecharModal"
    />

    <ConfirmDialog
      v-if="equipamentoParaExcluir"
      title="Excluir equipamento?"
      :message="`Tem certeza que deseja excluir o equipamento &quot;${equipamentoParaExcluir.nome}&quot;? Essa ação não pode ser desfeita.`"
      confirm-label="Excluir"
      @confirm="handleExcluir"
      @cancel="equipamentoParaExcluir = null"
    />

    <Toaster position="bottom-right" rich-colors close-button :visible-toasts="4" />
  </div>
</template>

<style scoped src="./App.css"></style>
