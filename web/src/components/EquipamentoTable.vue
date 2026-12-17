<script setup lang="ts">
import { STATUS_OPTIONS, TIPO_LABELS } from '../constants/equipamento'
import type { Equipamento, StatusEquipamento } from '../types/equipamento'
import StatusBadge from './StatusBadge.vue'
import AppIcon from './ui/AppIcon.vue'

defineProps<{
  equipamentos: Equipamento[]
  loading: boolean
  updatingStatusId: number | null
  deletingId: number | null
  hasFilter: boolean
}>()

const emit = defineEmits<{
  'change-status': [id: number, status: StatusEquipamento]
  edit: [equipamento: Equipamento]
  delete: [equipamento: Equipamento]
  create: []
  'clear-filters': []
}>()

function formatDate(isoDate: string): string {
  const parts = isoDate.split('-')
  if (parts.length !== 3) return isoDate
  const [year, month, day] = parts
  return `${day}/${month}/${year}`
}

function handleStatusChange(id: number, event: Event) {
  const target = event.target as HTMLSelectElement
  emit('change-status', id, target.value as StatusEquipamento)
}
</script>

<template>
  <div v-if="loading && equipamentos.length === 0" class="skeletons" role="status">
    <span class="sr-only">Carregando equipamentos...</span>
    <div v-for="n in 5" :key="n" class="skeleton" aria-hidden="true" />
  </div>

  <div v-else-if="equipamentos.length === 0" class="state-box">
    <span class="state-icon"><AppIcon :name="hasFilter ? 'search' : 'layers'" :size="24" /></span>
    <p class="state-title">
      {{ hasFilter ? 'Nenhum equipamento encontrado' : 'Nenhum equipamento cadastrado' }}
    </p>
    <p class="state-description">
      {{
        hasFilter
          ? 'Tente ajustar a busca ou o filtro de status.'
          : 'Cadastre o primeiro equipamento para começar a acompanhar.'
      }}
    </p>
    <button v-if="hasFilter" type="button" class="btn btn-secondary" @click="emit('clear-filters')">
      Limpar filtros
    </button>
    <button v-else type="button" class="btn btn-primary" @click="emit('create')">
      <AppIcon name="plus" /> Novo equipamento
    </button>
  </div>

  <table v-else class="table">
    <thead>
      <tr>
        <th scope="col">Equipamento</th>
        <th scope="col">Tipo</th>
        <th scope="col">Instalação</th>
        <th scope="col">Status</th>
        <th scope="col" class="col-actions">Ações</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="item in equipamentos" :key="item.id" :class="{ 'row--busy': deletingId === item.id }">
        <td class="cell-name">{{ item.nome }}</td>
        <td data-label="Tipo">{{ TIPO_LABELS[item.tipo] }}</td>
        <td data-label="Instalação" class="cell-date">{{ formatDate(item.dataInstalacao) }}</td>
        <td data-label="Status">
          <span class="status-control">
            <StatusBadge :status="item.status" interactive />
            <span v-if="updatingStatusId === item.id" class="spinner" aria-hidden="true" />
            <select
              :value="item.status"
              :disabled="updatingStatusId === item.id || deletingId === item.id"
              :aria-label="`Alterar status de ${item.nome}`"
              title="Alterar status"
              @change="handleStatusChange(item.id, $event)"
            >
              <option v-for="opt in STATUS_OPTIONS" :key="opt.value" :value="opt.value">
                {{ opt.label }}
              </option>
            </select>
          </span>
        </td>
        <td class="col-actions">
          <button
            type="button"
            class="btn-icon"
            :aria-label="`Editar ${item.nome}`"
            title="Editar"
            :disabled="deletingId === item.id"
            @click="emit('edit', item)"
          >
            <AppIcon name="edit" />
          </button>
          <button
            type="button"
            class="btn-icon btn-icon--danger"
            :aria-label="`Excluir ${item.nome}`"
            title="Excluir"
            :disabled="deletingId === item.id"
            @click="emit('delete', item)"
          >
            <AppIcon name="trash" />
          </button>
        </td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.table { width: 100%; border-collapse: collapse; text-align: left; font-size: 0.9rem; }
.table th {
  padding: 12px 20px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-surface-muted);
  color: var(--color-text-muted);
  font-size: 0.8rem;
  font-weight: 600;
}
.table td { padding: 12px 20px; border-bottom: 1px solid var(--color-border); }
.table tbody tr { transition: background-color 0.15s; }
.table tbody tr:hover { background: var(--color-surface-muted); }
.table tbody tr:last-child td { border-bottom: 0; }
.row--busy { opacity: 0.5; }
.cell-name { font-weight: 600; overflow-wrap: anywhere; }
.cell-date { color: var(--color-text-muted); white-space: nowrap; font-variant-numeric: tabular-nums; }
.table .col-actions { width: 1%; text-align: right; white-space: nowrap; }

/* O select transparente cobre o badge: mantém o controle nativo e acessível. */
.status-control { position: relative; display: inline-flex; align-items: center; gap: 8px; border-radius: var(--radius-full); }
.status-control select { position: absolute; inset: -4px 0; width: 100%; opacity: 0; }
.status-control:hover { filter: brightness(0.96); }
.status-control:focus-within { outline: 2px solid var(--color-primary); outline-offset: 2px; }

.state-box { display: flex; flex-direction: column; align-items: center; padding: 56px 24px; text-align: center; }
.state-icon {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  margin-bottom: 12px;
  border-radius: var(--radius-md);
  background: var(--color-surface-muted);
  color: var(--color-text-muted);
}
.state-title { margin: 0; font-weight: 600; }
.state-description { margin: 4px 0 20px; font-size: 0.9rem; color: var(--color-text-muted); }

.skeletons { padding: 8px 20px; }
.skeleton {
  height: 20px;
  margin: 18px 0;
  border-radius: var(--radius-sm);
  background: var(--color-surface-muted);
  animation: pulse 1.2s ease-in-out infinite alternate;
}
@keyframes pulse { to { opacity: 0.45; } }
.sr-only { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); }

@media (max-width: 720px) {
  .table, .table tbody { display: block; }
  .table thead { display: none; }
  .table tbody tr {
    display: grid;
    grid-template-columns: 1fr auto;
    gap: 8px;
    padding: 16px;
    border-bottom: 1px solid var(--color-border);
  }
  .table tbody tr:last-child { border-bottom: 0; }
  .table td { padding: 0; border: 0; }
  .table td[data-label] { grid-column: 1 / -1; display: flex; justify-content: space-between; align-items: center; }
  .table td[data-label]::before { content: attr(data-label); color: var(--color-text-muted); font-size: 0.82rem; }
  .cell-name { grid-area: 1 / 1; align-self: center; }
  .table td.col-actions { grid-area: 1 / 2; width: auto; }
  .btn-icon { width: 44px; height: 44px; }
}
</style>
