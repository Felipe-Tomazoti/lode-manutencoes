import { toast } from 'vue-sonner'

export const notify = {
  loading: (message: string, id: string) => toast.loading(message, { id, duration: Infinity }),
  success: (message: string, id: string = message) => toast.success(message, { id, duration: 3500 }),
  error: (message: string, id: string = message) => toast.error(message, { id, duration: 6000 }),
}
