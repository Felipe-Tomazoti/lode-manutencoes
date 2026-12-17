import type { StatusEquipamento, TipoEquipamento } from '../types/equipamento'

export const TIPO_LABELS: Record<TipoEquipamento, string> = {
  BOMBA: 'Bomba',
  PAINEL: 'Painel',
  TUBULACAO: 'Tubulação',
}

export const STATUS_LABELS: Record<StatusEquipamento, string> = {
  OPERACIONAL: 'Operacional',
  MANUTENCAO_NECESSARIA: 'Manutenção Necessária',
  CRITICO: 'Crítico',
}

export const TIPO_OPTIONS: { value: TipoEquipamento; label: string }[] = [
  { value: 'BOMBA', label: TIPO_LABELS.BOMBA },
  { value: 'PAINEL', label: TIPO_LABELS.PAINEL },
  { value: 'TUBULACAO', label: TIPO_LABELS.TUBULACAO },
]

export const STATUS_OPTIONS: { value: StatusEquipamento; label: string }[] = [
  { value: 'OPERACIONAL', label: STATUS_LABELS.OPERACIONAL },
  { value: 'MANUTENCAO_NECESSARIA', label: STATUS_LABELS.MANUTENCAO_NECESSARIA },
  { value: 'CRITICO', label: STATUS_LABELS.CRITICO },
]