import request from '@/utils/request'


// 获取金句库分类列表
export function sentenceClassTypeTree(){
  return request({
    url: `/write/sentence/classification/tree`,
    method: 'get',
  })
}

// 分页查询金句库
export function sentencePageQuery(data?: any){
  return request({
    url: '/write/sentence/pageQuery',
    method: 'post',
    data,
  })
}

// 分页查询我的收藏列表
export function sentenceMyFavorList(data?: any){
  return request({
    url: '/write/sentence/myFavor/pageQuery',
    method: 'post',
    data,
  })
}

// 收藏金句 favor 去收藏 ； unFavor 取消收藏
export function sentenceCollect(type = 'favor', id) {
  const url = `/write/sentence/${type}?id=${id}`
  return request({
    url,
    method: 'get',
  })
}

export function docPageQuery(data?: any){
  return request({
    url: '/write/doc/pageQuery',
    method: 'post',
    data,
  })
}

export function docSave(data?: any){
  return request({
    url: '/write/ai/docSave',
    method: 'post',
    data,
  })
}
export function docDetail(id){
  return request({
    url: `/write/doc/${id}`,
    method: 'get',
  })
}
export function docDelete(id){
  return request({
    url: `/write/doc/${id}`,
    method: 'delete',
  })
}
export function batchDelete(data){
  return request({
    url: `/write/doc/batchDelete`,
    method: 'delete',
    data,
  })
}
