<template>
	<view class="message-container">
		<view class="tab-header">
			<view class="tab-nav-list">
				<view 
					v-for="(tab, index) in tabs" 
					:key="index"
					class="tab-nav-item" 
					:class="{ 'active': curTabIndex === index }"
					@tap="handleTabClick(index)"
				>
					<text class="tab-text">{{tab.label}}</text>
					<view class="badge" v-if="tab.unread > 0">
						{{ tab.unread > 99 ? '99+' : tab.unread }}
					</view>
					<view class="active-line" v-if="curTabIndex === index"></view>
				</view>
			</view>
		</view>

		<swiper 
			class="swiper-content" 
			:current="curTabIndex" 
			@change="handleSwiperChange"
		>
			<swiper-item>
				<scroll-view scroll-y class="scroll-wrapper" @scrolltolower="loadMore">
					<view v-for="(item, index) in commentInfo.list" :key="index">
						<moment 
							v-if="item.type === 'COMMENT_TO_MOMENT'" 
							:moment="item.moment" 
							momentPageType="LIST"
							:fromNotification="true" 
							:notificationType="item.type" 
						/>
						<replyToMomentComment 
							v-if="item.type === 'REPLY_TO_MOMENT_COMMENT'" 
							:notification="item" 
						/>
					</view>
					<view class="status-bar">{{getLoadStatus(commentInfo)}}</view>
				</scroll-view>
			</swiper-item>

			<swiper-item>
				<scroll-view scroll-y class="scroll-wrapper" @scrolltolower="loadMore">
					<moment 
						v-for="(item, index) in atInfo.list" 
						:key="index"
						:moment="item.moment" 
						momentPageType="LIST"
						:fromNotification="true" 
						:notificationType="item.type" 
					/>
					<view class="status-bar">{{getLoadStatus(atInfo)}}</view>
				</scroll-view>
			</swiper-item>

			<swiper-item>
				<scroll-view scroll-y class="scroll-wrapper" @scrolltolower="loadMore">
					<view class="status-bar">{{getLoadStatus(notificationInfo)}}</view>
				</scroll-view>
			</swiper-item>
		</swiper>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';
	import moment from '../../components/moment/moment.vue';
	import replyToMomentComment from '../../components/replyToMomentComment/replyToMomentComment.vue';

	export default {
		components: { moment, replyToMomentComment },
		data() {
			return {
				curTabIndex: 0,
				countInfo: { commentUnread: 0, atUnread: 0, notificationUnread: 0 },
				// 统一管理三类数据
				commentInfo: { list: [], pageNo: 1, pageSize: 20, finished: false, loading: false, category: 'COMMENT' },
				atInfo: { list: [], pageNo: 1, pageSize: 20, finished: false, loading: false, category: 'AT' },
				notificationInfo: { list: [], pageNo: 1, pageSize: 20, finished: false, loading: false, category: 'NOTIFICATION' }
			}
		},
		computed: {
			tabs() {
				return [
					{ label: '评论', unread: this.countInfo.commentUnread },
					{ label: '@我', unread: this.countInfo.atUnread },
					{ label: '通知', unread: this.countInfo.notificationUnread }
				]
			}
		},
		async onLoad() {
			await this.loadCountInfo();
			this.fetchCurrentList();
		},
		methods: {
			async loadCountInfo() {
				const [res] = await httpUtils.postJson("/user/getUserInfo", {});
				if (res && res.body) this.countInfo = res.body;
			},

			handleTabClick(index) {
				this.curTabIndex = index;
			},

			handleSwiperChange(e) {
				this.curTabIndex = e.detail.current;
				this.fetchCurrentList();
			},

			async fetchCurrentList() {
				const info = this.getCurrentInfo();
				// 如果已经有数据了就不重复首屏加载，由下拉刷新或触底触发
				if (info.list.length === 0 && !info.finished) {
					await this.loadData();
				}
				// 切换即清空当前分类的未读数
				this.clearBadge(info.category);
			},

			async loadData() {
				const info = this.getCurrentInfo();
				if (info.loading || info.finished) return;
				
				info.loading = true;
				let apiUrl = "";
				switch(info.category) {
					case 'COMMENT': apiUrl = "/notification/queryCommentInfo"; break;
					case 'AT': apiUrl = "/notification/queryAtInfo"; break;
					case 'NOTIFICATION': apiUrl = "/notification/queryNotificationInfo"; break;
				}

				const [res] = await httpUtils.postJson(apiUrl, {
					pageNo: info.pageNo,
					pageSize: info.pageSize
				});

				if (res && res.body) {
					info.list = info.list.concat(res.body);
					if (res.body.length < info.pageSize) info.finished = true;
					info.pageNo++;
				}
				info.loading = false;
			},

			async clearBadge(category) {
				// 前端立即清除数字，提升响应感
				const keyMap = { 'COMMENT': 'commentUnread', 'AT': 'atUnread', 'NOTIFICATION': 'notificationUnread' };
				if (this.countInfo[keyMap[category]] > 0) {
					this.countInfo[keyMap[category]] = 0;
					// 异步通知服务器
					await httpUtils.postJson("/notification/clearNotificationCount", { category });
				}
			},

			loadMore() {
				this.loadData();
			},

			getCurrentInfo() {
				return [this.commentInfo, this.atInfo, this.notificationInfo][this.curTabIndex];
			},

			getLoadStatus(info) {
				if (info.loading) return '加载中...';
				if (info.finished) return info.list.length > 0 ? '— 到底啦 —' : '暂无消息';
				return '';
			}
		}
	}
</script>

<style scoped>
	page {
		height: 100%;
		background-color: #f8f8f8;
	}

	.message-container {
		display: flex;
		flex-direction: column;
		height: 100vh;
	}

	/* Tab 样式 */
	.tab-header {
		background-color: #fff;
		border-bottom: 1rpx solid #eeeeee;
	}

	.tab-nav-list {
		display: flex;
		height: 100rpx;
		justify-content: space-around;
		align-items: center;
	}

	.tab-nav-item {
		position: relative;
		padding: 20rpx 0;
		color: #999;
		transition: all 0.2s;
	}

	.tab-nav-item.active {
		color: #333;
		font-weight: bold;
	}

	.tab-text {
		font-size: 30rpx;
	}

	/* 气泡样式优化 */
	.badge {
		position: absolute;
		top: 10rpx;
		right: -24rpx;
		background-color: #f6423d;
		color: #ffffff;
		font-size: 20rpx;
		min-width: 32rpx;
		height: 32rpx;
		line-height: 32rpx;
		text-align: center;
		border-radius: 16rpx;
		padding: 0 6rpx;
		transform: scale(0.9);
	}

	.active-line {
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 40rpx;
		height: 4rpx;
		background-color: #f6423d;
		border-radius: 2rpx;
	}

	/* 内容区 */
	.swiper-content {
		flex: 1;
	}

	.scroll-wrapper {
		height: 100%;
	}

	.status-bar {
		padding: 40rpx;
		text-align: center;
		font-size: 24rpx;
		color: #ccc;
	}
</style>