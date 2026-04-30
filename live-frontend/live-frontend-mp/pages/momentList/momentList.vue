<template>
	<view class="list-container">
		<view 
			v-if="pageType === 'TOPIC_MOMENT_LIST'" 
			class="topic-header" 
			:style="{ backgroundImage: 'url(' + (topic.coverUrl || '../../static/default-topic-bg.jpg') + ')' }"
			@click="updateTopicCoverUrl"
		>
			<view class="topic-mask">
				<view class="topic-content">
					<view class="topic-tag"># {{topic.name || topicName}} #</view>
					<view class="topic-stats">
						<text class="stats-num">{{topic.userCount || 0}}</text> 人参与讨论
					</view>
					<view v-if="isOwner" class="edit-tip">点击更换背景图</view>
				</view>
			</view>
		</view>

		<view class="list-content">
			<view class="section-title" v-if="pageType === 'TOPIC_MOMENT_LIST'">最新动态</view>
			
			<view class="moment-wrapper">
				<moment 
					v-for="(item, index) in momentInfo.momentList" 
					:key="item.id" 
					:moment="item" 
					momentPageType="LIST" 
					@updateMomentLikeCount="val => item.likeCount = val"
					@updateMomentHasLiked="val => item.hasLiked = val"
				/>
			</view>

			<view class="load-more-tip">
				<text v-if="loading">正在加载...</text>
				<text v-else-if="momentInfo.momentList.length === 0">暂无动态，快去发布吧~</text>
				<text v-else-if="isFinished">— 已经到底啦 —</text>
			</view>
		</view>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';
	import moment from '../../components/moment/moment.vue';

	export default {
		components: { moment },
		data() {
			return {
				pageType: "", // FRIEND_MOMENT_LIST, ACTIVITY_MOMENT_LIST, TOPIC_MOMENT_LIST
				activityId: null,
				topicName: null,
				topic: {},
				momentInfo: {
					pageNo: 1,
					pageSize: 15,
					momentList: []
				},
				loading: false,
				isFinished: false
			}
		},

		computed: {
			// 判断当前用户是否为话题创建者
			isOwner() {
				const loginUser = uni.getStorageSync("loginUser");
				return this.topic.createUserId === (loginUser && loginUser.userId);
			}
		},

		async onLoad(options) {
			this.pageType = options.pageType;
			this.activityId = options.activityId;
			this.topicName = options.topicName;

			// 初始加载
			await this.loadMomentInfo();
			
			// 注册全局事件
			uni.$on('updateMomentHasFollowed', this.handleFollowUpdate);
		},

		onUnload() {
			// ！！极其重要：销毁监听，防止内存泄漏和重复触发
			uni.$off('updateMomentHasFollowed', this.handleFollowUpdate);
		},

		async onPullDownRefresh() {
			this.resetPagination();
			await this.loadMomentInfo();
			uni.stopPullDownRefresh();
		},

		async onReachBottom() {
			if (!this.isFinished && !this.loading) {
				await this.loadMomentInfo();
			}
		},

		methods: {
			resetPagination() {
				this.momentInfo.pageNo = 1;
				this.momentInfo.momentList = [];
				this.isFinished = false;
			},

			handleFollowUpdate(event) {
				const target = this.momentInfo.momentList.find(m => m.id === event.id);
				if (target) target.hasFollowed = event.hasFollowed;
			},

			// 动态加载核心逻辑
			async loadMomentInfo() {
				if (this.loading || this.isFinished) return;
				this.loading = true;

				try {
					let apiUrl = "";
					let params = {
						pageNo: this.momentInfo.pageNo,
						pageSize: this.momentInfo.pageSize
					};

					// 策略模式处理不同接口
					switch(this.pageType) {
						case 'FRIEND_MOMENT_LIST':
							apiUrl = "/discover/queryFriendMoment";
							break;
						case 'ACTIVITY_MOMENT_LIST':
							apiUrl = "/square/querySquareMoment";
							params.activityId = this.activityId;
							break;
						case 'TOPIC_MOMENT_LIST':
							await this.fetchTopicDetail(); // 确保有topicId
							apiUrl = "/topic/queryTopicMoment";
							params.topicId = this.topic.id;
							break;
					}

					const [res] = await httpUtils.postJson(apiUrl, params);
					if (res && res.body) {
						const newList = res.body;
						this.momentInfo.momentList = this.momentInfo.momentList.concat(newList);
						
						// 判断是否加载完
						if (newList.length < this.momentInfo.pageSize) {
							this.isFinished = true;
						}
						this.momentInfo.pageNo++;
					}
				} catch (e) {
					console.error("加载列表失败", e);
				} finally {
					this.loading = false;
				}
			},

			async fetchTopicDetail() {
				if (this.topic.id) return;
				const [res] = await httpUtils.postJson("/topic/getTopicDetail", { name: this.topicName });
				if (res && res.body) this.topic = res.body;
			},

			updateTopicCoverUrl() {
				if (!this.isOwner) return;

				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album'],
					success: async (res) => {
						uni.showLoading({ title: '上传中...' });
						const [url] = await httpUtils.uploadFile(res.tempFilePaths[0]);
						await httpUtils.postJson("/topic/updateTopicCoverUrl", {
							topicId: this.topic.id,
							coverUrl: url
						});
						this.topic.coverUrl = url;
						uni.hideLoading();
						uni.showToast({ title: '封面已更新' });
					}
				});
			}
		}
	}
</script>

<style>
	page {
		background-color: #f8f8f8;
	}

	.list-container {
		min-height: 100vh;
	}

	/* 话题头部 - 电影质感设计 */
	.topic-header {
		height: 480rpx;
		background-size: cover;
		background-position: center;
		position: relative;
	}

	.topic-mask {
		position: absolute;
		width: 100%;
		height: 100%;
		background: rgba(0, 0, 0, 0.4); /* 暗化遮罩 */
		backdrop-filter: blur(2px); /* 轻微模糊 */
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.topic-content {
		text-align: center;
		color: #ffffff;
		padding: 0 40rpx;
	}

	.topic-tag {
		font-size: 44rpx;
		font-weight: bold;
		margin-bottom: 20rpx;
		text-shadow: 0 2rpx 10rpx rgba(0,0,0,0.5);
	}

	.topic-stats {
		font-size: 26rpx;
		opacity: 0.9;
	}

	.stats-num {
		font-size: 32rpx;
		font-weight: bold;
		margin-right: 4rpx;
	}

	.edit-tip {
		margin-top: 30rpx;
		font-size: 22rpx;
		background: rgba(255,255,255,0.2);
		padding: 6rpx 20rpx;
		border-radius: 20rpx;
		display: inline-block;
	}

	/* 列表区域 */
	.list-content {
		position: relative;
		top: -30rpx; /* 列表向上微调，压住header边缘，增加设计感 */
		background: #f8f8f8;
		border-radius: 30rpx 30rpx 0 0;
		padding: 30rpx 0;
	}

	.section-title {
		padding: 10rpx 30rpx 20rpx;
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}

	.load-more-tip {
		text-align: center;
		padding: 40rpx 0;
		font-size: 24rpx;
		color: #bbb;
	}
	
	.moment-wrapper {
		/* 给动态组件加一点间距 */
	}
</style>