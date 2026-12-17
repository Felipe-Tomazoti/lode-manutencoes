import type { ApiProblemDetail } from '../types/api'
import type {
  Equipamento,
  EquipamentoPayload,
  StatusEquipamento,
} from '../types/equipamento'

const API_BASE_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080/api').replace(/\/$/, '')
const RESOURCE_URL = `${API_BASE_URL}/equipamentos`

export class ApiError extends Error {
  status: number
  fieldErrors?: Record<string, string>

  constructor(message: string, status: number, fieldErrors?: Record<string, string>) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let message = 'Erro ao comunicar com o servidor.'
    let fieldErrors: Record<string, string> | undefined

    try {
      const problem: ApiProblemDetail = await response.json()
      message = problem.detail || problem.title || message
      fieldErrors = problem.errors
    } catch {
    }

    throw new ApiError(message, response.status, fieldErrors)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}

export const equipamentoService = {
  async listar(nome?: string): Promise<Equipamento[]> {
    const query = nome?.trim() ? `?nome=${encodeURIComponent(nome.trim())}` : ''
    const response = await fetch(`${RESOURCE_URL}${query}`)
    return handleResponse<Equipamento[]>(response)
  },

  async buscarPorId(id: number): Promise<Equipamento> {
    const response = await fetch(`${RESOURCE_URL}/${id}`)
    return handleResponse<Equipamento>(response)
  },

  async criar(payload: EquipamentoPayload): Promise<Equipamento> {
    const response = await fetch(RESOURCE_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })
    return handleResponse<Equipamento>(response)
  },

  async atualizar(id: number, payload: EquipamentoPayload): Promise<Equipamento> {
    const response = await fetch(`${RESOURCE_URL}/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })
    return handleResponse<Equipamento>(response)
  },

  async alterarStatus(id: number, status: StatusEquipamento): Promise<Equipamento> {
    const response = await fetch(`${RESOURCE_URL}/${id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status }),
    })
    return handleResponse<Equipamento>(response)
  },

  async deletar(id: number): Promise<void> {
    const response = await fetch(`${RESOURCE_URL}/${id}`, {
      method: 'DELETE',
    })
    return handleResponse<void>(response)
  },
}