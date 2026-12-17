export interface ApiProblemDetail {
  title?: string
  status?: number
  detail?: string
  errors?: Record<string, string>
}