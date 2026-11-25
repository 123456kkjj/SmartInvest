import request from '@/utils/request'


// 获取范文库分类列表
export function articleClassTypeTree(){
  return request({
    url: `/write/article/classification/tree`,
    method: 'get',
  })
}

// 分页查询范文库
export function articlePageQuery(data?: any){
  return request({
    url: '/write/article/pageQuery',
    method: 'post',
    data,
  })
}

// 分页查询我的收藏列表
export function articleMyFavorList(data?: any){
  return request({
    url: '/write/article/myFavor/pageQuery',
    method: 'post',
    data,
  })
}

// 收藏金句 favor 去收藏 ； unFavor 取消收藏
export function articleCollect(type = 'favor', id) {
  const url = `/write/article/${type}?id=${id}`
  return request({
    url,
    method: 'get',
  })
}

// 查询范文详情
export function articleDetail(id) {
  return request({
    url: `/write/article/${id}`,
    method: 'get',
  })
}
