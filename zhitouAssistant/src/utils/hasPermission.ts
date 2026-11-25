
const hasPermission = {
    install(app){
      app.directive('has', {
        // 当被绑定的元素挂载到 DOM 中时……
        mounted(el, binding, vnode) {
          // 聚焦元素
          filterGlobalPermission(el, binding, vnode);
        }
      })
    }
  }

/**
 * 全局权限控制
 */
 export const filterGlobalPermission = (el, binding, vnode) => {
  const permissionList:any[] = []
  const authList :any[]  = JSON.parse(localStorage.getItem('LOGIN_USER_BUTTON_AUTH') || "[]");
  for (const auth of authList) {
      permissionList.push(auth);
  }
  if (!permissionList.length) {
      el.parentNode.removeChild(el);
      return;
  }
  const permissions:any[] = []
  for (const item of permissionList) {
      permissions.push(item.perms);
  }
  if (!permissions.includes(binding.value)) {
      el.parentNode.removeChild(el);
  }
}
export default hasPermission;