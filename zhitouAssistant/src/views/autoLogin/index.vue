<template>
	<div class="login-bg">
		<div class="main rowFlexStart" style="position: relative;">
			<template v-if="!isNoBrandEnv">
				<img :src="getBrandLogoUrl" class="logo-position" v-if="getBrandLogoUrl" />
				<span class="tit logo-position" v-else>{{ getBrandName }}</span>
			</template>
			<div class="auto-login-box">
				<img class="auto-login-gif" src="@/assets/img/login/autoLogin.gif" alt="">
				<div class="auto-login-title">{{ errTip || loadingTip }}</div>
			</div>
		</div>
	</div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref,onBeforeMount,toRefs, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { hubLogin } from './service/api'
// import { ElNotification } from 'element-plus';
import store from '@/store'
import { toTalkConversion, removeLoginInfo, setDefaultModelInfo, setToken } from '@/utils/auth';
import { oaLogin } from '../login/api';
import { isNoBrandEnv, getBrandLogoUrl, getBrandName } from '@/utils/env'

export default defineComponent({
	name: "login",
	setup() {
		const state = reactive({
			loadingTip: '正在加载中，请耐心等候。',
			errTip: '',
		})
		const route = useRoute()
		const router = useRouter();

		const redirectPage = () => {
			const redirect = route.query.redirect
			if (redirect) {
				const url = `${window.location.origin}/#${decodeURIComponent(redirect as string)}`
				window.open(url, '_self')
				return
			}

			toTalkConversion()
		}
		// 自动登录
		const autoLogin = () => {
			const token = route.query.token
			const from = route.query.from
			const defaultModelCode = route.query.defaultModelCode
			switch (from) {
				case 'aihub':
					hubLogin({ token }).then(async res => {
						setToken(res.data.token)
						store.dispatch('user/getUserInfo').then(() => {

							// 需要指定默认模型
							if (defaultModelCode) {
								setDefaultModelInfo(defaultModelCode).then(() => {
									redirectPage()
								})
							}
							// 不指定
							else {
								redirectPage()
							}
						})
					}).catch(e => {
						state.errTip = e.response.data.message
					})
					break;

				case 'huadu':
					oaLogin({from: 'oa', modelCode: defaultModelCode }).then(async (res) => {
						setToken(res.data.token);
						store.dispatch('user/getUserInfo').then(() => {

							setDefaultModelInfo(defaultModelCode).then(() => {
								redirectPage()
							})
						})
					}).catch(e => {
						state.errTip = e.response.data.message
					})
					break;
			}
		}
		onBeforeMount(() =>{
			// 清除登录信息
			removeLoginInfo()

			// 自动登陆
			autoLogin()
		})
		onMounted(() => {
		})
		return {
			...toRefs(state),
			isNoBrandEnv,
			getBrandLogoUrl,
			getBrandName,
		}
	}

})
</script>
<style lang="scss">
.login-bg {
	width: 100%;
	height: 100%;
	min-height: 500px;
	overflow: auto;
	background-image: url('../../assets/img/login/login-bg.png');
	background-repeat: no-repeat;
	background-position: center center;
	background-attachment: fixed;
	background-size: cover;
	align-items: center;
}
.main {
	flex: none;
	width: 100%;
	justify-content: flex-end;
	border-radius: 4px;
	height: 100%;
}
.auto-login-box {
	position: absolute;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
	display: flex;
	flex-direction: column;
	align-items: center;
}
.auto-login-title {
	margin-top: 26px;
	color: #6d6f73;
}
.tit {
    min-width: 180px;
	font-weight: 500;
}
.logo-position {
	position: absolute;
	left: 26px;
	top:27px;
	height: 36px;
	box-sizing: border-box;
}
</style>