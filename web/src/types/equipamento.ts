export type TipoEquipamento = 'BOMBA' | 'PAINEL' | 'TUBULACAO'

export type StatusEquipamento =
  | 'OPERACIONAL'
  | 'MANUTENCAO_NECESSARIA'
  | 'CRITICO'

export interface Equipamento {
  id: number
  nome: string
  tipo: TipoEquipamento
  dataInstalacao: string 
  status: StatusEquipamento
}

export interface EquipamentoPayload {
  nome: string
  tipo: TipoEquipamento
  dataInstalacao: string
  status: StatusEquipamento
}