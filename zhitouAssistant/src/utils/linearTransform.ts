import {calDistance} from './selectPoint'
export function getTransformMatrix (theta) {
    const sin = Math.sin(2*theta*Math.PI/360)
    const cos = Math.cos(2*theta*Math.PI/360)        
    return [[cos, -sin],
            [sin,  cos]]
}
export function matrixMultiplication(matrix1, matrix2) {
    const len1 = matrix1.length
    const len2 = matrix2.length
    const result = [[], []]
    let temp = 0
    for(let i = 0;i<len1;i++){
        temp = 0
        for(let j = 0;j<len2;j++){
            temp+=matrix1[i][j]*matrix2[j][0]
        }
        result[i].push(temp)
    }
    return result
  }
export function getLineToSquare(points, limit) {
  //获取直线代表的向量
  const vector = [[points[0].x - points[1].x], [points[0].y - points[1].y]]
  //顺时针旋转90°的变换矩阵
  const transform = getTransformMatrix(90)
  //经过线性变换之后的向量
  const verticalVector: any =  matrixMultiplication(transform, vector)
  //对向量进行缩放
  const scale = limit / calDistance(points[0], points[1])
  const TransformVerticalVector = [verticalVector[0] * scale, verticalVector[1] * scale]
  //返回要求的长方形
  return joinVectorToSquare(points, TransformVerticalVector)
}
export function joinVectorToSquare (target, verticalVector) {
  const result = []
  //顺序不能乱 依次为左上 右上 右下 左下(以一条横线为例)
  result.push({x: target[0].x + verticalVector[0], y: target[0].y + verticalVector[1]})
  result.push({x: target[1].x + verticalVector[0], y: target[1].y + verticalVector[1]})
  result.push({x: target[1].x - verticalVector[0], y: target[1].y - verticalVector[1]})
  result.push({x: target[0].x - verticalVector[0], y: target[0].y - verticalVector[1]})
  return result
}