export interface FormItem {
  label?: string,                                 /** 表单项名 */
  prop: string,                                  /** 表单项字段 */
  value?: any,                                    /** 表单项值 */ 
  placeholder?: string,                           /** 表单项提示文字 */
  type: string                                   /** 表单类型 */
  arrData?: any[]                                /** 用于下来菜单 多选，单选 等内容项 */
  autosize? : {[key:string]: any }               /** 用于复选框里面的框的大小 textarea */

}