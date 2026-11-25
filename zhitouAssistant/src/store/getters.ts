import store from "./index";

const getters = {
  /* 系统管理模块 */
  menus: (state) => state.user.menus,
  currentUser: (state) => state.user.currentUser,
  roles: (state) => state.user.roles,
  usermModelList: (state) => state.user.usermModelList,
  permissions: (state) => state.user.permissions,
  SEX_TYPE: (state) => state.dict.SEX_TYPE,
  menusActive: (state) => state.user.menusActive,
  rightHeaderNav: (state) => state.user.rightHeaderNav,
  currentRoute: (state) => state.user.currentRoute, //当前路由
  MODEL_TYPE: (state) => state.dict.MODEL_TYPE,
  evaluate_type: (state) => state.dict.evaluate_type,
  audit_status: (state) => state.dict.audit_status,
  BOOLEAN_TRUE_FALSE: (state) => state.dict.BOOLEAN_TRUE_FALSE,
  USE_TYPE: (state) => state.dict.USE_TYPE,
  modelList: (state) => state.dict.modelList,
  data_source: (state) => state.dict.data_source,
  handle_result: (state) => state.dict.handle_result,
  feedback_type: (state) => state.dict.feedback_type,
  login_status: (state) => state.dict.login_status,
  stream_type: (state) => state.dict.stream_type,
  request_method: (state) => state.dict.request_method,
  law_file: (state) => state.dict.law_file,
  data_category: (state) => state.dict.data_category,
  publish_org: (state) => state.dict.publish_org,
  system_preference: (state) => state.dict.system_preference,
  aiDoc_chat_config: (state) => state.dict.aiDoc_chat_config,
  system_theme: (state) => state.dict.system_theme,

  sseRequesting: (state) => state.doc.sseRequesting,
  askQContent: (state) => state.doc.askQContent,
  docInserting: (state) => state.doc.docInserting,

  stopTTSCount: (state) => state.others.stopTTSCount,
  isMenuCollapse: (state) => state.others.isMenuCollapse,

  menuTileData: (state) => state.dict.menuTileData,
  menuTileDataRoot: (state) => state.dict.menuTileDataRoot,
  menuTreeData: (state) => state.dict.menuTreeData,
  menuTreeDataRoot: (state) => state.dict.menuTreeDataRoot,
  tts_capability: (state) => state.dict.tts_capability,
  chatModelType: (state) => state.assistant.chatModelType,
  vuexIsHandleTalk: (state) => state.assistant.vuexIsHandleTalk,
  document_display_text: (state) => state.dict.document_display_text,
};
export default getters
