const useResumeStore = defineStore('resume', {
  state: () => ({
    currentResumeId: 1,
    resumeList: [
      { id: 1, name: '人工智能技术_智能生成简历_v2.pdf', type: 'generated' },
      { id: 2, name: '林晓_个人简历.pdf', type: 'uploaded' },
      { id: 3, name: '林晓_原始简历.pdf', type: 'original' },
      { id: 4, name: '人工智能技术_林晓_智能生成简历.pdf', type: 'generated' },
    ],
  }),
  actions: {
    setCurrentResume(id) {
      this.currentResumeId = id
    },
    addResume(resume) {
      this.resumeList.unshift(resume)
    },
  },
})

export default useResumeStore
