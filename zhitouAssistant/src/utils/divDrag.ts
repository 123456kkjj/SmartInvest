
const divDrag = {
  install(app){
    app.directive('divDrag', {
      // 当被绑定的元素挂载到 DOM 中时……
      mounted(el) {
        // 聚焦元素
        drag(el);
      }
    })
  }
}

export const drag = (el: any) => {
  const dragBox = el; //获取当前元素
  // dragBox.style.cssText += ';cursor:move;'
  const dragBoxLeft = document.getElementsByClassName("drag-border-left")[0]
  dragBox.onmousedown = function (e: any) {
    //算出鼠标相对元素的位置
    const disX = e.clientX - dragBox.offsetLeft;
    const disY = e.clientY - dragBox.offsetTop;

    //按下选中div头部drag-class才拖拽
    if (e.target.className == 'drag-header') {
      document.onmousemove = function (e: any) {
        //用鼠标的位置减去鼠标相对元素的位置，得到元素的位置
        const left = e.clientX - disX;
        const top = e.clientY - disY;
        //移动当前元素
        dragBox.style.left = left + "px";
        dragBox.style.top = top + "px";
        (dragBoxLeft as any).style.left = -2+left + "px";
        (dragBoxLeft as any).style.top = top + "px";
      };
      document.onmouseup = function (e: any) {
        //鼠标弹起来的时候不再移动
        document.onmousemove = null;
        //预防鼠标弹起来后还会循环（即预防鼠标放上去的时候还会移动）
        document.onmouseup = null;
      };
    }
    if (e.target.className == 'drag-border') {
      const startX = e.clientX //鼠标点击位置相对于浏览器可视区的水平距离
      document.onmousemove = function (e: any) {
        //用鼠标的位置减去鼠标相对元素的位置，得到元素的位置
        const left = startX - e.clientX ;
        const top = e.clientY - disY;
        //移动当前元素
        const width = dragBox.offsetWidth
        console.log("dragBox.offsetWidth",dragBox.offsetWidth)
        dragBox.style.width = 600 + left + "px";
        // dragBox.style.top = top + "px";
      };
      document.onmouseup = function (e: any) {
        //鼠标弹起来的时候不再移动
        document.onmousemove = null;
        //预防鼠标弹起来后还会循环（即预防鼠标放上去的时候还会移动）
        document.onmouseup = null;
      };
    }
  };
}
export default divDrag;