export interface FormItem {
  rows?: number                                  /** 仅用于多行文本框，默认4行 */
  defaultProps?: {[key:string]: any }            /** 菜单tree需要格式化时用到 */
  dict?:string,                                  /** store查询字典 */
  disabled?:boolean,                             /** 是否可编辑 */
  width?: string,                                /** 表单宽度 */
  parlabel?: string,                                /** 表单项名 */
  prop: string,                                  /** 表单项字段 */
  value?: any,                                   /** 表单项值 */ 
  placeholder?: string,                          /** 表单项提示文字 */
  type: string                                   /** 表单类型 */
  arrData?: any[],                                /** 用于下来菜单 多选，单选 等内容项 */
  activeValue?:any,                            /** 开发默认开启赋值 */
  inactiveValue?:any,                            /** 开发默认关闭赋值 */
  autosize? : {[key:string]: any }               /** 用于复选框里面的框的大小 textarea */
  valueType?:any,                              /** 数值类型 */
  isTree?:boolean,                             /** 是否是树形结构 */
  label?:any                                    /** 树中文显示*/

}