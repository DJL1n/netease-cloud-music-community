<template>
	<view class="me-container">
		<view class="user-section">
			<view class="user-header">
				<image class="avatar" mode="aspectFill" :src="userInfo.avatarUrl || '/static/default-avatar.png'"></image>
				<view class="info-box">
					<view class="name-row">
						<text class="user-name">{{userInfo.name || '未登录'}}</text>
						<image v-if="userInfo.gender" class="gender-tag" :src="userInfo.gender === 1 ? '../../static/icon/gender-boy.png' : '../../static/icon/gender-girl.png'"></image>
					</view>
					<view class="user-id">账号ID: {{userInfo.id || '---'}}</view>
					<view class="user-bio">{{userInfo.description || '这人很懒，什么都没留下~'}}</view>
				</view>
				<view class="edit-btn">编辑</view>
			</view>
			
			<view class="stats-bar">
				<navigator class="stats-item" url="/pages/friendList/friendList?tab=0">
					<text class="num">{{userInfo.followCount || 0}}</text>
					<text class="label">关注</text>
				</navigator>
				<navigator class="stats-item" url="/pages/friendList/friendList?tab=1">
					<text class="num">{{userInfo.fansCount || 0}}</text>
					<text class="label">粉丝</text>
				</navigator>
				<view class="stats-item">
					<text class="num">{{userInfo.likeCount || 0}}</text>
					<text class="label">获赞</text>
				</view>
			</view>
		</view>

		<view class="menu-list">
			<view class="menu-group">
				<navigator class="menu-item" url="/pages/videoList/videoList?pageType=COLLECT_VIDEO_LIST">
					<image class="menu-icon" src="../../static/icon/me-collection.png"></image>
					<text class="menu-text">我的收藏</text>
					<view class="arrow-right"></view>
				</navigator>
				<navigator class="menu-item" url="/pages/activityList/activityList?pageType=JOINED">
					<image class="menu-icon" src="../../static/icon/discover-activity.png"></image>
					<text class="menu-text">演出活动</text>
					<view class="arrow-right"></view>
				</navigator>
			</view>

			<view class="menu-group">
				<navigator class="menu-item" url="/pages/notification/notification">
					<image class="menu-icon" src="../../static/icon/me-notification.png"></image>
					<text class="menu-text">消息通知</text>
					<view class="badge" v-if="userInfo.unreadCount">{{userInfo.unreadCount}}</view>
					<view class="arrow-right"></view>
				</navigator>
				<navigator class="menu-item" url="/pages/settingList/settingList">
					<image class="menu-icon" src="../../static/icon/me-setting.png"></image>
					<text class="menu-text">系统设置</text>
					<view class="arrow-right"></view>
				</navigator>
			</view>
		</view>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';

	export default {
		data() {
			return {
				userInfo: {}
			}
		},

		async onShow() {
			await this.loadUserInfo();
		},

		methods: {
			async loadUserInfo() {
				// 建议增加 loading 体验更好
				let [res] = await httpUtils.postJson("/user/getUserInfo", {});
				if (res && res.body) {
					this.userInfo = res.body;
				}
			},
		}
	}
</script>

<style>
	page {
		background-color: #f7f8fa;
		height: 100%;
	}

	.me-container {
		padding-bottom: 40rpx;
	}

	/* 用户头部卡片 */
	.user-section {
		background-color: #ffffff;
		padding: 40rpx 30rpx 30rpx;
		margin-bottom: 20rpx;
	}

	.user-header {
		display: flex;
		align-items: flex-start;
		position: relative;
	}

	.avatar {
		width: 130rpx;
		height: 130rpx;
		border-radius: 65rpx;
		background-color: #eee;
		border: 4rpx solid #fff;
		box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.08);
	}

	.info-box {
		flex: 1;
		margin-left: 30rpx;
		padding-top: 6rpx;
	}

	.name-row {
		display: flex;
		align-items: center;
		margin-bottom: 8rpx;
	}

	.user-name {
		font-size: 40rpx;
		font-weight: bold;
		color: #1a1a1a;
	}

	.gender-tag {
		width: 28rpx;
		height: 28rpx;
		margin-left: 12rpx;
	}
	
	.user-id {
		font-size: 22rpx;
		color: #999;
		margin-bottom: 12rpx;
	}

	.user-bio {
		font-size: 26rpx;
		color: #666;
		line-height: 1.4;
	}

	.edit-btn {
		position: absolute;
		right: 0;
		top: 10rpx;
		font-size: 24rpx;
		color: #888;
		padding: 10rpx 24rpx;
		background: #f5f5f5;
		border-radius: 30rpx;
	}

	/* 数据看板 */
	.stats-bar {
		display: flex;
		margin-top: 50rpx;
		padding: 20rpx 0;
	}

	.stats-item {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		position: relative;
	}
	
	.stats-item:not(:last-child)::after {
		content: '';
		position: absolute;
		right: 0;
		top: 20%;
		height: 60%;
		width: 1rpx;
		background-color: #eee;
	}

	.stats-item .num {
		font-size: 36rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 6rpx;
	}

	.stats-item .label {
		font-size: 24rpx;
		color: #999;
	}

	/* 功能列表样式 */
	.menu-list {
		padding: 0 30rpx;
	}

	.menu-group {
		background-color: #fff;
		border-radius: 24rpx;
		margin-bottom: 24rpx;
		overflow: hidden;
	}

	.menu-item {
		display: flex;
		align-items: center;
		padding: 34rpx 30rpx;
		position: relative;
	}

	.menu-item:active {
		background-color: #fafafa;
	}

	.menu-item:not(:last-child)::after {
		content: '';
		position: absolute;
		bottom: 0;
		right: 30rpx;
		left: 110rpx;
		height: 1rpx;
		background-color: #f2f2f2;
	}

	.menu-icon {
		width: 48rpx;
		height: 48rpx;
		margin-right: 30rpx;
	}

	.menu-text {
		font-size: 30rpx;
		color: #333;
		flex: 1;
	}

	.arrow-right {
		width: 14rpx;
		height: 14rpx;
		border-top: 3rpx solid #ccc;
		border-right: 3rpx solid #ccc;
		transform: rotate(45deg);
	}
	
	.badge {
		background-color: #f6423d;
		color: #fff;
		font-size: 20rpx;
		padding: 2rpx 12rpx;
		border-radius: 20rpx;
		margin-right: 10rpx;
	}
</style>