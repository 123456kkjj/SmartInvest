import { getLineToSquare } from './linearTransform'
const limit = 5 //线条扩展的长方形的宽
//计算平均距离
export function calAverageDis(pos, points) {
    let distance = 0
    const len = points.length
    //对于线条直接采用limit作为距离表示
    if(len == 2){
        return limit
    }
    for (let i = 0; i < len; i++) {
        distance += calDistance(pos, points[i])
    }
    return distance / len
}
//计算两点距离
export function calDistance(pos, point) {
    const distance = Math.sqrt(Math.pow(Math.abs(pos.x - point.x), 2) + Math.pow(Math.abs(pos.y - point.y), 2))
    return distance
}

//判断点是否在圆内
export function judgePointInCircle(pos, feature, radius){
    const distance = Math.sqrt(Math.pow((feature[0].x - pos.x), 2)+Math.pow((feature[0].y - pos.y), 2))
    if(distance < radius){
        feature.distance = distance
        return true
    }
    else{
        return false
    }
}
//使用一个平行四边形近似等于一条直线
export function expandLine(points){
    const index = points.index
    points = getLineToSquare(points, limit)
    points.index = index
    return points
}
//判断点是否在框内
export function judgePointInBox(pos, points) {
    if(!points || !points.length){
        return
    }
    let len = points.length
    let nCross = 0
    let point1 = { x: 0, y: 0 }
    let point2 = { x: 0, y: 0 }
    let tempX;
    if(len == 2){
      //对线条进行处理
      points = expandLine(points) 
      len = 4 
    }
    for (let i = 0; i < len; i++) {
        point1 = points[i]
        point2 = points[(i + 1) % len]
        if (point1.y == point2.y) {
            continue
        }
        if (pos.y < Math.min(point1.y, point2.y)) {
            continue
        }
        if (pos.y >= Math.max(point1.y, point2.y)) {
            continue
        }
        tempX = (pos.y - point1.y) * (point2.x - point1.x) / (point2.y - point1.y) + point1.x
        if (tempX > pos.x) {
            nCross++
        }
    }
    if ((nCross % 2) == 1) {
        return true
    } else {
        return false
    }
}

//获取合适的feature
export function getSuitableFeature(pos, feature) {
    if(!feature){
        return
    }
    let result = null
    let resDistance = Number.POSITIVE_INFINITY
    const boxs = feature
    boxs.forEach((item, index) => {
        item.index = index
        //根据不同类型框做出相对应处理
        if (judgePointInBox(pos, item.points)) {
            item.inner = true
        } else {
            item.inner = false
        }

    })
    //寻找最合适的框
    boxs.forEach((item, index) => {
        let distance = 0
        if (item.inner) {            
            distance = calAverageDis(pos, item.points)
            if (resDistance > distance) {
                resDistance = distance
                result = item.index
            }
        }
    })
    return result
}