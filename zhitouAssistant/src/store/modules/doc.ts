import { Mutation, Action } from 'vuex';
import { Module } from 'vuex';
export interface StoreModuleType<S> extends Module<S, S> {
	namespaced: true;
	name: string;
}

export interface StateType {
	sseRequesting: boolean; // sse是否正在请求
	askQContent: object; // 问数的问答内容
	docInserting: boolean; // 编辑器的文档是否正在插入
}

export interface ModuleType extends StoreModuleType<StateType> {
	state: StateType;
	mutations: {
		setSseRequesting: Mutation<StateType>;
		setAskQContent: Mutation<StateType>;
		setDocInserting: Mutation<StateType>;
	};
	actions: {
	};
}

const initState: StateType = {
	docInserting: false,
	sseRequesting: false,
	askQContent: null,
};

const doc: ModuleType = {
	namespaced: true,
	name: 'doc',
	state: {
		...initState,
	},
	mutations: {
		setSseRequesting(state, payload) {
			state.sseRequesting = payload;
		},
		setAskQContent(state, payload) {
			state.askQContent = payload;
		},
		setDocInserting(state, payload) {
			state.docInserting = payload;
		},
	},
	actions: {
	},
};

export default doc;
