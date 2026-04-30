<template>
	<view class="setting-container">
		<view class="setting-group">
			<navigator class="setting-item" url="/pages/userInfo/userInfo" hover-class="item-hover">
				<image class="item-icon" src="../../static/icon/setting-user-info.png" mode="aspectFill"></image>
				<text class="item-label">个人信息</text>
				<view class="arrow-right"></view>
			</navigator>
			
			<view class="divider"></view>
			
			<navigator class="setting-item" url="/pages/security/security" hover-class="item-hover">
				<image class="item-icon" src="../../static/icon/setting-security.png" mode="aspectFill"></image>
				<text class="item-label">账号与安全</text>
				<view class="arrow-right"></view>
			</navigator>
		</view>

		<view class="setting-group">
			<navigator class="setting-item" url="/pages/feedback/feedback" hover-class="item-hover">
				<image class="item-icon" src="../../static/icon/setting-feedback.png" mode="aspectFill"></image>
				<text class="item-label">意见反馈</text>
				<view class="arrow-right"></view>
			</navigator>
			
			<view class="divider"></view>
			
			<view class="setting-item" @tap="checkUpdate" hover-class="item-hover">
				<image class="item-icon" src="../../static/icon/setting-about.png" mode="aspectFill"></image>
				<text class="item-label">检查更新</text>
				<text class="item-value">v1.0.2</text>
				<view class="arrow-right"></view>
			</view>
		</view>

		<view class="logout-section">
			<button class="logout-btn" @tap="handleLogout">退出登录</button>
		</view>
	</view>
</template>

<script>
	export default {
		methods: {
			checkUpdate() {
				uni.showLoading({ title: '检查中...' });
				setTimeout(() => {
					uni.hideLoading();
					uni.showToast({ title: '当前已是最新版本', icon: 'none' });
				}, 800);
			},
			
			handleLogout() {
				uni.showModal({
					title: '提示',
					content: '确定要退出登录吗？',
					confirmColor: '#f6423d',
					success: (res) => {
						if (res.confirm) {
							// 1. 清除本地缓存
							uni.removeStorageSync('loginUser');
							uni.removeStorageSync('token');
							
							// 2. 跳转至登录页或首页
							uni.reLaunch({
								url: '/pages/login/login'
							});
						}
					}
				});
			}
		}
	}
</script>

<style scoped>
	.setting-container {
		min-height: 100vh;
		background-color: #f7f7f7;
		padding-top: 20rpx;
	}

	.setting-group {
		background-color: #ffffff;
		margin-bottom: 20rpx;
		/* 移除外层 margin 增加包裹感 */
	}

	.setting-item {
		display: flex;
		flex-direction: row;
		align-items: center;
		padding: 30rpx 40rpx;
		position: relative;
	}

	.item-hover {
		background-color: #f1f1f1;
	}

	.item-icon {
		width: 44rpx;
		height: 44rpx;
		margin-right: 24rpx;
	}

	.item-label {
		flex: 1;
		font-size: 30rpx;
		color: #333;
	}
	
	.item-value {
		font-size: 26rpx;
		color: #999;
		margin-right: 30rpx;
	}

	/* 分割线 */
	.divider {
		height: 1rpx;
		background-color: #f0f0f0;
		margin-left: 108rpx; /* 图标对齐间距 */
	}

	/* 右侧箭头 */
	.arrow-right {
		width: 16rpx;
		height: 16rpx;
		border-top: 3rpx solid #cccccc;
		border-right: 3rpx solid #cccccc;
		transform: rotate(45deg);
	}

	/* 退出登录区域 */
	.logout-section {
		margin-top: 60rpx;
		padding: 0 40rpx;
	}

	.logout-btn {
		background-color: #ffffff;
		color: #f6423d;
		font-size: 32rpx;
		height: 100rpx;
		line-height: 100rpx;
		border-radius: 12rpx;
		border: none;
	}

	.logout-btn::after {
		border: none;
	}
	
	.logout-btn:active {
		background-color: #fff0f0;
	}
</style>