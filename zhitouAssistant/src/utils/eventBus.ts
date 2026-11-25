import { reactive } from 'vue'

const EventBus = reactive({
  events: {} as Record<string, Array<Function>>,
  emit(event: string, data?: any) {
    const callbacks = this.events[event]
    if (callbacks) {
      // 使用传统的 for 循环代替 forEach 避免可能的迭代器问题
      for (let i = 0; i < callbacks.length; i++) {
        try {
          callbacks[i](data)
        } catch (e) {
          console.error(`EventBus error executing callback for ${event}:`, e)
        }
      }
    }
  },
  on(event: string, callback: Function) {
    if (!this.events[event]) {
      this.events[event] = []
    }
    this.events[event].push(callback)
  },
  off(event: string, callback?: Function) {
    if (!this.events[event]) return
    if (!callback) {
      delete this.events[event]
    } else {
      this.events[event] = this.events[event].filter(cb => cb !== callback)
    }
  }
})

export default EventBus