<template>
	<view class="activity-list-root">
		<view class="list-container" v-if="activityInfo.activityList.length > 0">
			<view 
				class="activity-card" 
				v-for="(activity, index) in activityInfo.activityList" 
				:key="activity.id" 
				@click="goToActivityMomentList(activity.id)"
			>
				<view class="poster-box">
					<image class="poster-image" :src="activity.posterImage" mode="aspectFill"></image>
					<view class="status-tag" v-if="activity.hasJoined">
						<text>已参加</text>
					</view>
				</view>

				<view class="info-box">
					<view class="name-text">{{activity.name}}</view>
					
					<view class="meta-info">
						<view class="meta-item">
							<text class="meta-icon">📍</text>
							<text class="text-cut">{{activity.venueCity}} · {{activity.venueName}}</text>
						</view>
						<view class="meta-item">
							<text class="meta-icon">🕒</text>
							<text>{{activity.showStartTime}}</text>
						</view>
					</view>

					<view class="action-bar">
						<view 
							:class="activity.hasJoined ? 'btn-joined' : 'btn-join'" 
							@click.stop="joinedActivity(activity)"
						>
							{{activity.hasJoined ? '已去过' : '想去过'}}
						</view>
					</view>
				</view>
			</view>
			
			<view class="load-more">已经到底啦 ~</view>
		</view>

		<view class="empty-box" v-else-if="!loading">
			<view class="empty-visual">📭</view>
			<text>暂无相关演出活动</text>
		</view>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';

	export default {
		data() {
			return {
				pageType: "", // ALL 或 JOINED
				loading: false,
				activityInfo: {
					pageNo: 1,
					pageSize: 10,
					activityList: []
				}
			}
		},
		async onLoad(options) {
			this.pageType = options.pageType || 'ALL';
			// 动态设置标题
			uni.setNavigationBarTitle({
				title: this.pageType === 'ALL' ? '全城演出' : '我参加的'
			});
			await this.loadActivityInfo();
		},
		// 下拉刷新
		async onPullDownRefresh() {
			this.activityInfo.pageNo = 1;
			this.activityInfo.activityList = [];
			await this.loadActivityInfo();
			uni.stopPullDownRefresh();
		},
		// 触底加载
		async onReachBottom() {
			await this.loadActivityInfo();
		},
		methods: {
			// 加载数据
			async loadActivityInfo() {
				if (this.loading) return; // 防抖
				this.loading = true;
				uni.showLoading({ title: '加载中...' });

				const api = this.pageType === "ALL" ? "/activity/queryActivity" : "/activity/queryJoinedActivity";

				try {
					let [data] = await httpUtils.postJson(api, {
						pageNo: this.activityInfo.pageNo,
						pageSize: this.activityInfo.pageSize
					});
					
					if (data && data.body) {
						if (data.body.length > 0) {
							this.activityInfo.activityList = this.activityInfo.activityList.concat(data.body);
							this.activityInfo.pageNo++;
						}
					}
				} catch (e) {
					console.error("加载失败", e);
				} finally {
					this.loading = false;
					uni.hideLoading();
				}
			},

			// 跳转详情
			goToActivityMomentList(activityId) {
				uni.navigateTo({
					url: `/pages/momentList/momentList?pageType=ACTIVITY_MOMENT_LIST&activityId=${activityId}`
				});
			},

			// 切换参加状态
			async joinedActivity(activity) {
				uni.vibrateShort(); // 点击反馈
				
				const targetStatus = !activity.hasJoined;
				try {
					await httpUtils.postJson("/activity/joinedActivity", {
						activityId: activity.id,
						hasJoined: targetStatus
					});
					
					// 响应式更新状态
					activity.hasJoined = targetStatus;
					
					uni.showToast({
						title: targetStatus ? '已标记参加' : '已取消标记',
						icon: 'none'
					});
				} catch (e) {
					uni.showToast({ title: '操作失败', icon: 'none' });
				}
			}
		}
	}
</script>

<style>
	/* 页面基础背景色 */
	page {
		background-color: #f8f9fb;
	}

	.activity-list-root {
		padding: 30rpx;
	}

	/* 卡片整体样式 */
	.activity-card {
		background-color: #ffffff;
		border-radius: 24rpx;
		display: flex;
		padding: 24rpx;
		margin-bottom: 30rpx;
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.04);
		transition: transform 0.2s cubic-bezier(0.25, 0.8, 0.25, 1);
	}

	.activity-card:active {
		transform: scale(0.98);
	}

	/* 海报容器 */
	.poster-box {
		position: relative;
		width: 200rpx;
		height: 280rpx;
		flex-shrink: 0;
	}

	.poster-image {
		width: 100%;
		height: 100%;
		border-radius: 16rpx;
		background-color: #f0f0f0;
	}

	/* 海报上的标签 */
	.status-tag {
		position: absolute;
		top: 12rpx;
		left: 12rpx;
		background: rgba(0, 0, 0, 0.55);
		color: #ffffff;
		font-size: 20rpx;
		padding: 4rpx 12rpx;
		border-radius: 8rpx;
		backdrop-filter: blur(4px);
	}

	/* 文字信息容器 */
	.info-box {
		flex: 1;
		margin-left: 28rpx;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.name-text {
		font-size: 32rpx;
		font-weight: bold;
		color: #1a1a1a;
		line-height: 1.4;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
	}

	.meta-info {
		margin: 10rpx 0;
	}

	.meta-item {
		display: flex;
		align-items: center;
		font-size: 24rpx;
		color: #999;
		margin-bottom: 6rpx;
	}

	.meta-icon {
		margin-right: 8rpx;
		font-size: 24rpx;
	}

	.text-cut {
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
		max-width: 380rpx;
	}

	/* 按钮容器 */
	.action-bar {
		display: flex;
		justify-content: flex-end;
	}

	/* 按钮：默认态（渐变红） */
	.btn-join {
		background: linear-gradient(135deg, #ff4d4f, #ff7875);
		color: #ffffff;
		font-size: 24rpx;
		padding: 12rpx 32rpx;
		border-radius: 30rpx;
		box-shadow: 0 4rpx 12rpx rgba(255, 77, 79, 0.3);
	}

	/* 按钮：已参加态（灰色） */
	.btn-joined {
		background: #ffffff;
		color: #bbbbbb;
		font-size: 24rpx;
		padding: 10rpx 30rpx;
		border-radius: 30rpx;
		border: 2rpx solid #e8e8e8;
	}

	.load-more {
		text-align: center;
		font-size: 24rpx;
		color: #ccc;
		padding: 40rpx 0;
	}

	/* 空状态布局 */
	.empty-box {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding-top: 260rpx;
		color: #bbbbbb;
	}

	.empty-visual {
		font-size: 100rpx;
		margin-bottom: 20rpx;
		opacity: 0.6;
	}
</style>