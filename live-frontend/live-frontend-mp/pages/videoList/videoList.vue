<template>
	<view class="video-list-root">
		<videoItem 
			v-for="(moment) in videoInfo.momentList" 
			:key="moment.id" 
			:moment="moment" 
			@updateMomentLikeCount="updateMomentLikeCount($event, moment)"
			@updateMomentHasLiked="updateMomentHasLiked($event, moment)"
		></videoItem>

		<view class="load-status" v-if="videoInfo.momentList.length > 0">
			<text v-if="videoInfo.isLoading">加载中...</text>
			<text v-if="videoInfo.isFinished">—— 已经到底啦 ——</text>
		</view>

		<view class="empty-box" v-if="videoInfo.momentList.length === 0 && !videoInfo.isLoading">
			<image src="/static/icon/empty-collect.png" mode="aspectFit"></image>
			<text>还没有收藏过视频哦~</text>
		</view>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';
	import videoItem from '../../components/videoItem/videoItem.vue';

	export default {
		components: { videoItem },

		data() {
			return {
				pageType: "",
				videoInfo: {
					pageNo: 1,
					pageSize: 20,
					momentList: [],
					isLoading: false,   // 加载锁
					isFinished: false   // 是否全部加载完
				},
			}
		},

		async onLoad(options) {
			this.pageType = options.pageType || 'COLLECT_VIDEO_LIST';
			this.loadVideoInfo();

			// 监听全局关注状态同步
			uni.$on('updateMomentHasFollowed', this.handleFollowEvent);
		},

		// 重要：页面卸载时注销全局监听
		onUnload() {
			uni.$off('updateMomentHasFollowed', this.handleFollowEvent);
		},

		async onPullDownRefresh() {
			// 重置所有状态
			this.videoInfo.pageNo = 1;
			this.videoInfo.isFinished = false;
			this.videoInfo.momentList = [];
			
			await this.loadVideoInfo();
			uni.stopPullDownRefresh();
		},

		async onReachBottom() {
			// 如果正在加载或已全部加载完，不再请求
			if (this.videoInfo.isLoading || this.videoInfo.isFinished) return;
			await this.loadVideoInfo();
		},

		methods: {
			// 关注状态同步处理器
			handleFollowEvent(event) {
				const target = this.videoInfo.momentList.find(m => m.id === event.id);
				if (target) {
					target.hasFollowed = event.hasFollowed;
				}
			},

			updateMomentLikeCount(count, moment) {
				moment.likeCount = count;
			},

			updateMomentHasLiked(status, moment) {
				moment.hasLiked = status;
			},

			async loadVideoInfo() {
				if (this.videoInfo.isFinished) return;

				this.videoInfo.isLoading = true;
				try {
					let url = "";
					if (this.pageType === 'COLLECT_VIDEO_LIST') {
						url = "/collect/queryCollectVideo";
					}
					// 这里可以扩展其他 pageType 的 URL

					const [res] = await httpUtils.postJson(url, {
						pageNo: this.videoInfo.pageNo,
						pageSize: this.videoInfo.pageSize
					});

					const newList = res.body || [];
					
					// 判断是否还有下一页
					if (newList.length < this.videoInfo.pageSize) {
						this.videoInfo.isFinished = true;
					}

					this.videoInfo.momentList = this.videoInfo.momentList.concat(newList);
					this.videoInfo.pageNo++;
				} catch (e) {
					console.error("加载失败", e);
				} finally {
					this.videoInfo.isLoading = false;
				}
			}
		}
	}
</script>

<style>
	.video-list-root {
		padding-top: 10rpx;
		background-color: #f8f8f8;
		min-height: 100vh;
	}
	
	.load-status {
		padding: 30rpx;
		text-align: center;
		color: #999;
		font-size: 24rpx;
	}
	
	.empty-box {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding-top: 200rpx;
		color: #999;
		font-size: 28rpx;
	}
	
	.empty-box image {
		width: 200rpx;
		height: 200rpx;
		margin-bottom: 20rpx;
		opacity: 0.6;
	}
</style>