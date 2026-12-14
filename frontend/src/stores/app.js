import { defineStore } from 'pinia'
import request from '../utils/request'

/** 字典数据缓存（分类、地区等） */
export const useAppStore = defineStore('app', {
  state: () => ({
    categories: [],
    regions: [],
    banners: []
  }),
  actions: {
    async fetchCategories() {
      const res = await request({ url: '/category/list', method: 'get' })
      this.categories = res.data || []
    },
    async fetchRegions() {
      const res = await request({ url: '/region/list', method: 'get' })
      this.regions = res.data || []
    },
    async fetchBanners() {
      const res = await request({ url: '/banner/list', method: 'get' })
      this.banners = res.data || []
    },
    /** 启动时批量加载 */
    async initAll() {
      await Promise.allSettled([this.fetchCategories(), this.fetchRegions(), this.fetchBanners()])
    }
  }
})
