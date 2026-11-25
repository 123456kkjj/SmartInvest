import { Mutation, Action } from 'vuex';
import { getToken } from '@/utils/auth';
import { Module } from 'vuex';
import { userRoles, userInfo, getPermissionInfo } from '@/api/com'
import { ResponseData } from '@/config/data.d';
export interface StoreModuleType<S> extends Module<S, S> {
	namespaced: true;
	name: string;
}
export interface CurrentUser {
	id: number;
	workNum: string;
	avatar: string;
	nickName: string;
	username: string;
}

export interface StateType {
	currentUser: CurrentUser;
	message: number;
	LOGIN_USER_BUTTON_AUTH: any[],
	LOGIN_USER_MENU_AUTH:any[],
	menus: any[],
	roles: any[],
	usermModelList: any[],
	permissions: any[],
	rightHeaderNav: any[],
	menusActive: {},
	currentRoute:string,
	watermark: {
		type: number,
		text: '',
        fontSize: '',
		color: '',
		opacity: ''
	};
}

export interface ModuleType extends StoreModuleType<StateType> {
	state: StateType;
	mutations: {
		setCurrentRoute: Mutation<StateType>;
		setUserModelList: Mutation<StateType>;
		saveBtnRoles: Mutation<StateType>;
		saveMenuRoles: Mutation<StateType>;
		saveCurrentUser: Mutation<StateType>;
		addRightHeaderNav: Mutation<StateType>;
		changeMenuActive: Mutation<StateType>;
		saveWatermark: Mutation<StateType>;
	};
	actions: {
		fetchRoles: Action<StateType, StateType>;
		getUserInfo: Action<StateType, StateType>;
		logout: Action<StateType, StateType>;
	};
}

const initState: StateType = {
	currentUser: {
		id: 0,
		workNum: '',
		avatar: '',
		nickName: '',
		username: '',
	},
	menus: [],
	roles: [],
	usermModelList:[],
	permissions:[],
	message: 0,
	LOGIN_USER_BUTTON_AUTH: [],
	LOGIN_USER_MENU_AUTH: [],
	rightHeaderNav: [], //右侧导航条标签页数据
	menusActive: {},//当前活跃的组件
	currentRoute:'',
	watermark: {
		type: 1,
		text: '',
        fontSize: '',
		color: '',
		opacity: ''
	},
};

const user: ModuleType = {
	namespaced: true,
	name: 'user',
	state: {
		...initState,
	},
	mutations: {
		saveBtnRoles(state, payload) {
			state.LOGIN_USER_BUTTON_AUTH = payload;
		},
		saveMenuRoles(state, payload) {
			state.LOGIN_USER_MENU_AUTH = payload;
		},
		saveCurrentUser(state, payload) {
			state.currentUser = payload.user;
			state.menus = payload.menus;
			state.usermModelList = payload.modelList;
			state.permissions = payload.permissions;
			state.roles = payload.roles

			localStorage.setItem('systemMenus', JSON.stringify(payload.menus));
		},
		setCurrentRoute(state, payload) {
			state.currentRoute = payload;
		},
		setUserModelList(state, payload) {
			state.usermModelList = payload;
		},
		// 增加右侧导航条的标签页
		addRightHeaderNav(state, payload) {
			state.menusActive = payload
			const result = state.rightHeaderNav.findIndex(item => item.id === payload.id)
			if (result === -1) {
				state.rightHeaderNav.push(payload)
			}
		},
		// 修改当前活跃的导航
		changeMenuActive(state, payload) {
			state.menusActive = payload
		},
		saveWatermark(state, payload) {
			state.watermark.type = payload.type;
			state.watermark.color = payload.color;
			state.watermark.fontSize = payload.fontSize;
			state.watermark.opacity = payload.opacity;
			state.watermark.text = payload.text;
		},
	},
	actions: {
		getUserInfo({ commit, dispatch }) {
			const token: string = getToken()
			if (!token) {
				return
			}
			return new Promise((resolve, reject) => {
				getPermissionInfo().then((res) => {

					localStorage.setItem('username', res?.data?.user?.nickName);
					localStorage.setItem('userId', res?.data?.user?.id);
					commit('saveCurrentUser', res?.data || {})
					resolve(res?.data)
				}).catch(error => {
					reject(error);
				});
			});
		},
		fetchRoles({ commit, dispatch }) {
			const token: string = getToken()
			return new Promise((resolve, reject) => {
				userRoles(localStorage.getItem('userId')).then((res) => {
					const btnAuth:any[] = []
					const menuAuth:any[] = []
					res.data.forEach((item,index) =>{
						if(item.type ==1){
							btnAuth.push(item)
						}else{
							menuAuth.push(item)
						}
					})
					localStorage.setItem('LOGIN_USER_MENU_AUTH', JSON.stringify(menuAuth))
					localStorage.setItem('LOGIN_USER_BUTTON_AUTH', JSON.stringify(btnAuth))
					commit('saveMenuRoles', menuAuth)
					commit('saveBtnRoles', btnAuth)
					resolve(res.data)
				}).catch(error => {
					reject(error);
				});
			});
		},
		logout({ commit }) {
			commit('saveCurrentUser', { user: initState.currentUser, ...initState.menus, ...initState.usermModelList, ...initState.permissions, ...initState.roles });
		},
	},
};

export default user;
